package mx.tallernorte.api.order;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import mx.tallernorte.api.client.Client;
import mx.tallernorte.api.client.ClientRepository;
import mx.tallernorte.api.user.User;
import mx.tallernorte.api.user.UserRepository;
import mx.tallernorte.api.user.UserRole;
import mx.tallernorte.api.vehicle.Vehicle;
import mx.tallernorte.api.vehicle.VehicleRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** Coordina las reglas transaccionales de recepción, asignación y traspaso interno. */
@Service
public class RepairOrderService {
    public static final Set<UserRole> VIEW_ROLES = Set.of(
        UserRole.ADMINISTRADOR, UserRole.RECEPCIONISTA, UserRole.ASESOR_SERVICIO, UserRole.MECANICO);
    public static final Set<UserRole> RECEPTION_ROLES = Set.of(UserRole.ADMINISTRADOR, UserRole.RECEPCIONISTA);
    public static final Set<UserRole> COORDINATION_ROLES = Set.of(UserRole.ADMINISTRADOR, UserRole.ASESOR_SERVICIO);

    private final RepairOrderRepository orders;
    private final OrderAuditRepository audits;
    private final ClientRepository clients;
    private final VehicleRepository vehicles;
    private final UserRepository users;

    public RepairOrderService(RepairOrderRepository orders, OrderAuditRepository audits,
                              ClientRepository clients, VehicleRepository vehicles, UserRepository users) {
        this.orders = orders;
        this.audits = audits;
        this.clients = clients;
        this.vehicles = vehicles;
        this.users = users;
    }

    /** Abre una orden únicamente cuando cliente, vehículo y empleado comparten taller y están activos. */
    @Transactional
    public Map<String, Object> create(OrderReceptionRequest request, byte[] evidence,
                                      String evidenceType, User actor) {
        requireWorkshop(actor);
        Client client = clients.findActiveForUpdate(request.clienteId())
            .orElseThrow(() -> notFound("Cliente no encontrado."));
        Vehicle vehicle = vehicles.findByIdAndDeletedAtIsNull(request.vehiculoId())
            .orElseThrow(() -> notFound("Vehículo no encontrado o desactivado."));
        validateActiveAssociations(actor, client, vehicle);
        RepairOrder order = new RepairOrder(generateFolio(), actor.getTallerId(), client, vehicle,
            actor, request, evidence, evidenceType);
        orders.saveAndFlush(order);
        audits.save(new OrderAudit(order, "APERTURA",
            "Orden abierta en recepción para el vehículo " + vehicle.getId() + ".", actor));
        return detailMap(order);
    }

    /** Consulta el detalle aplicando aislamiento por taller y por asignación para el Mecánico. */
    @Transactional(readOnly = true)
    public Map<String, Object> detail(Long id, User actor) {
        RepairOrder order = orders.findByIdAndDeletedAtIsNull(id)
            .orElseThrow(() -> notFound("Orden no encontrada."));
        requireVisible(order, actor);
        return detailMap(order);
    }

    /** Corrige datos de ingreso antes del diagnóstico y registra el evento en la misma transacción. */
    @Transactional
    public Map<String, Object> correct(Long id, OrderReceptionRequest request, byte[] evidence,
                                       String evidenceType, User actor) {
        RepairOrder order = lockedVisible(id, actor);
        if (!RECEPTION_ROLES.contains(actor.getRole())) throw forbidden();
        if (order.getEstado() == RepairOrderStatus.DIAGNOSTICO
            || order.getEstado() == RepairOrderStatus.CANCELADA) {
            throw conflict("La orden ya no permite corregir datos de ingreso.");
        }
        if (!order.getClient().getId().equals(request.clienteId())
            || !order.getVehicle().getId().equals(request.vehiculoId())) {
            throw badRequest("La corrección no puede cambiar el cliente ni el vehículo de la orden.");
        }
        order.correctReception(request, evidence, evidenceType);
        orders.saveAndFlush(order);
        audits.save(new OrderAudit(order, "CORRECCION_INGRESO",
            "Se corrigieron los datos de recepción sin modificar asociaciones ni estado.", actor));
        return detailMap(order);
    }

    /** Asigna un Mecánico habilitado del mismo taller mediante bloqueo de la orden. */
    @Transactional
    public Map<String, Object> assign(Long id, Long mechanicId, User actor) {
        RepairOrder order = lockedVisible(id, actor);
        if (!COORDINATION_ROLES.contains(actor.getRole())) throw forbidden();
        if (order.getEstado() == RepairOrderStatus.DIAGNOSTICO
            || order.getEstado() == RepairOrderStatus.CANCELADA) {
            throw conflict("La orden ya no permite asignar un responsable.");
        }
        User mechanic = users.findByIdAndTallerIdAndRoleAndDeletedAtIsNull(
            mechanicId, order.getTallerId(), UserRole.MECANICO)
            .orElseThrow(() -> badRequest("El responsable debe ser un Mecánico habilitado del mismo taller."));
        order.assign(mechanic);
        orders.saveAndFlush(order);
        audits.save(new OrderAudit(order, "ASIGNACION",
            "Responsable asignado: usuario " + mechanic.getId() + ".", actor));
        return detailMap(order);
    }

    /** Entrega internamente una orden asignada y evita repetir o adelantar la transición. */
    @Transactional
    public Map<String, Object> deliverToDiagnosis(Long id, User actor) {
        RepairOrder order = lockedVisible(id, actor);
        if (!COORDINATION_ROLES.contains(actor.getRole())) throw forbidden();
        if (order.getEstado() != RepairOrderStatus.ASIGNADA || order.getResponsable() == null) {
            throw conflict("La orden debe estar asignada antes de entregarse a diagnóstico.");
        }
        order.deliverToDiagnosis(actor);
        orders.saveAndFlush(order);
        audits.save(new OrderAudit(order, "ENTREGA_DIAGNOSTICO",
            "Orden entregada internamente al área de diagnóstico.", actor));
        return detailMap(order);
    }

    /** Cancela con motivo obligatorio y conserva el registro para trazabilidad. */
    @Transactional
    public Map<String, Object> cancel(Long id, String reason, User actor) {
        RepairOrder order = lockedVisible(id, actor);
        if (actor.getRole() != UserRole.ADMINISTRADOR) throw forbidden();
        if (order.getEstado() == RepairOrderStatus.CANCELADA) {
            throw conflict("La orden ya está cancelada.");
        }
        order.cancel(actor, reason);
        orders.saveAndFlush(order);
        audits.save(new OrderAudit(order, "CANCELACION", "Motivo: " + reason.trim(), actor));
        return detailMap(order);
    }

    /** Lista los Mecánicos que pueden ser responsables dentro del taller del actor. */
    @Transactional(readOnly = true)
    public Object mechanics(User actor) {
        requireWorkshop(actor);
        return users.findByTallerIdAndRoleAndDeletedAtIsNullOrderByFullNameAsc(
            actor.getTallerId(), UserRole.MECANICO).stream()
            .map(user -> Map.of("id", user.getId(), "nombre", user.getFullName())).toList();
    }

    private RepairOrder lockedVisible(Long id, User actor) {
        RepairOrder order = orders.findForUpdate(id)
            .orElseThrow(() -> notFound("Orden no encontrada."));
        requireVisible(order, actor);
        return order;
    }

    private void validateActiveAssociations(User actor, Client client, Vehicle vehicle) {
        if (!actor.getTallerId().equals(client.getTallerId())) {
            throw forbidden("El cliente no pertenece al taller de la sesión.");
        }
        if (!"activo".equalsIgnoreCase(client.getStatus().getNombre())) {
            throw conflict("El cliente debe estar activo para abrir una orden.");
        }
        if (!vehicle.getClient().getId().equals(client.getId())) {
            throw badRequest("El vehículo no pertenece al cliente seleccionado.");
        }
        if (!"activo".equalsIgnoreCase(vehicle.getStatus().getNombre())) {
            throw conflict("El vehículo debe estar activo para abrir una orden.");
        }
    }

    private void requireVisible(RepairOrder order, User actor) {
        requireWorkshop(actor);
        if (!order.getTallerId().equals(actor.getTallerId())) {
            throw forbidden("La orden pertenece a otro taller.");
        }
        if (actor.getRole() == UserRole.MECANICO
            && (order.getResponsable() == null || !order.getResponsable().getId().equals(actor.getId()))) {
            throw forbidden("El Técnico solo puede consultar órdenes que tiene asignadas.");
        }
    }

    private void requireWorkshop(User actor) {
        if (actor.getTallerId() == null) {
            throw forbidden("El usuario no tiene un taller asignado.");
        }
    }

    private String generateFolio() {
        return "OT-" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + "-"
            + UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase();
    }

    /** Proyecta únicamente datos necesarios para la ficha y evita exponer entidades JPA. */
    private Map<String, Object> detailMap(RepairOrder order) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", order.getId());
        data.put("folio", order.getFolio());
        data.put("tallerId", order.getTallerId());
        data.put("clienteId", order.getClient().getId());
        data.put("cliente", order.getClient().getFullName());
        data.put("vehiculoId", order.getVehicle().getId());
        data.put("vehiculo", order.getVehicle().getMarca() + " " + order.getVehicle().getModelo());
        data.put("placa", order.getVehicle().getPlaca());
        data.put("vin", order.getVehicle().getNumeroSerie());
        data.put("estado", order.getEstado());
        data.put("kilometrajeIngreso", order.getKilometrajeIngreso());
        data.put("nivelCombustible", order.getNivelCombustible());
        data.put("motivoIngreso", order.getMotivoIngreso());
        data.put("condicionesIngreso", order.getCondicionesIngreso());
        data.put("abiertoPor", order.getAbiertoPor().getFullName());
        data.put("responsableId", order.getResponsable() == null ? null : order.getResponsable().getId());
        data.put("responsable", order.getResponsable() == null ? null : order.getResponsable().getFullName());
        data.put("entregadoDiagnosticoAt", order.getEntregadoDiagnosticoAt());
        data.put("canceladoAt", order.getCanceladoAt());
        data.put("motivoCancelacion", order.getMotivoCancelacion());
        data.put("createdAt", order.getCreatedAt());
        data.put("updatedAt", order.getUpdatedAt());
        if (order.getEvidencia() != null && order.getEvidenciaTipo() != null) {
            data.put("evidencia", "data:" + order.getEvidenciaTipo() + ";base64,"
                + Base64.getEncoder().encodeToString(order.getEvidencia()));
        }
        return data;
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
    private ResponseStatusException notFound(String message) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, message);
    }
    private ResponseStatusException conflict(String message) {
        return new ResponseStatusException(HttpStatus.CONFLICT, message);
    }
    private ResponseStatusException forbidden() { return forbidden("No tienes autorización para esta operación."); }
    private ResponseStatusException forbidden(String message) {
        return new ResponseStatusException(HttpStatus.FORBIDDEN, message);
    }
}
