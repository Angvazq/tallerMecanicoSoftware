package mx.tallernorte.api.vehicle;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Year;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** Coordina la ficha, edición y desactivación auditada de vehículos. */
@Service
public class VehicleManagementService {
    private final VehicleRepository vehicles;
    private final VehicleAuditRepository audits;
    private final ObjectMapper mapper;
    private final Pattern platePattern;

    public VehicleManagementService(
        VehicleRepository vehicles,
        VehicleAuditRepository audits,
        ObjectMapper mapper,
        @Value("${app.vehicle.plate-regex:^[A-Z]{3}-\\d{3}-[A-Z]$}") String plateRegex) {
        this.vehicles = vehicles;
        this.audits = audits;
        this.mapper = mapper;
        this.platePattern = Pattern.compile(plateRegex);
    }

    /** Devuelve la ficha con sus asociaciones, incluso cuando el vehículo está desactivado. */
    @Transactional(readOnly = true)
    public Map<String, Object> detail(Long id) {
        return snapshot(vehicles.findById(id)
            .orElseThrow(() -> notFound("Vehículo no encontrado.")));
    }

    /** Valida, actualiza la ficha vigente y conserva ambas versiones en la misma transacción. */
    @Transactional
    public Map<String, Object> update(Long id, VehicleRequest request, Long userId) {
        validate(request);
        Vehicle vehicle = vehicles.findForUpdate(id)
            .orElseThrow(() -> notFound("Vehículo no encontrado."));
        if (vehicle.getDeletedAt() != null) {
            throw conflict("El vehículo está desactivado y no puede editarse.");
        }
        String plate = request.placa().trim().toUpperCase();
        String vin = request.numeroSerie().trim().toUpperCase();
        vehicles.findDuplicateExcluding(id, vin, plate).ifPresent(existing -> {
            throw conflict("Vehículo existente: " + existing.getId()
                + " - placa " + existing.getPlaca() + ", VIN " + existing.getNumeroSerie() + ".");
        });
        String previous = json(snapshot(vehicle));
        vehicle.update(request);
        try {
            vehicles.saveAndFlush(vehicle);
            audits.save(new VehicleAudit(vehicle, "ACTUALIZAR", previous, json(snapshot(vehicle)), userId));
        } catch (DataIntegrityViolationException exception) {
            throw conflict("Ya existe un vehículo activo con ese VIN o placa.");
        }
        return snapshot(vehicle);
    }

    /** Desactiva el vehículo mediante eliminación suave y registra la versión preservada. */
    @Transactional
    public void deactivate(Long id, Long userId) {
        Vehicle vehicle = vehicles.findForUpdate(id)
            .orElseThrow(() -> notFound("Vehículo no encontrado."));
        if (vehicle.getDeletedAt() != null) {
            throw conflict("El vehículo ya está desactivado.");
        }
        String previous = json(snapshot(vehicle));
        vehicle.deactivate(userId);
        vehicles.saveAndFlush(vehicle);
        audits.save(new VehicleAudit(vehicle, "DESACTIVAR", previous, null, userId));
    }

    /** Reactiva un vehículo desactivado si su cliente está activo y sus identificadores siguen disponibles. */
    @Transactional
    public Map<String, Object> activate(Long id, Long userId) {
        Vehicle vehicle = vehicles.findForUpdate(id)
            .orElseThrow(() -> notFound("Vehículo no encontrado."));
        if (vehicle.getDeletedAt() == null) {
            throw conflict("El vehículo ya está activo.");
        }
        if (vehicle.getClient().getDeletedAt() != null
            || !"activo".equalsIgnoreCase(vehicle.getClient().getStatus().getNombre())) {
            throw conflict("El cliente asociado debe estar activo para reactivar el vehículo.");
        }
        vehicles.findDuplicateExcluding(id, vehicle.getNumeroSerie(), vehicle.getPlaca()).ifPresent(existing -> {
            throw conflict("No se puede reactivar: el vehículo " + existing.getId()
                + " usa la placa o VIN del registro desactivado.");
        });
        String previous = json(snapshot(vehicle));
        vehicle.activate();
        try {
            vehicles.saveAndFlush(vehicle);
            audits.save(new VehicleAudit(vehicle, "ACTIVAR", previous, json(snapshot(vehicle)), userId));
        } catch (DataIntegrityViolationException exception) {
            throw conflict("No se puede reactivar porque el VIN o la placa ya están en uso.");
        }
        return snapshot(vehicle);
    }

    /** Aplica las reglas de formato que dependen de configuración o del año en curso. */
    private void validate(VehicleRequest request) {
        if (!platePattern.matcher(request.placa()).matches()) {
            throw badRequest("placa: formato requerido ABC-123-D en mayúsculas.");
        }
        if (request.anio() > Year.now().getValue() + 1) {
            throw badRequest("anio: debe estar entre 1950 y el año actual más uno.");
        }
    }

    /** Construye una versión completa e independiente de la ficha para respuesta y auditoría. */
    private Map<String, Object> snapshot(Vehicle vehicle) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", vehicle.getId());
        data.put("clienteId", vehicle.getClient().getId());
        data.put("cliente", vehicle.getClient().getFullName());
        data.put("estatus", vehicle.getStatus().getNombre());
        data.put("placa", vehicle.getPlaca());
        data.put("marca", vehicle.getMarca());
        data.put("modelo", vehicle.getModelo());
        data.put("numeroSerie", vehicle.getNumeroSerie());
        data.put("anio", vehicle.getAnio());
        data.put("version", vehicle.getVersion());
        data.put("color", vehicle.getColor());
        data.put("kilometraje", vehicle.getKilometraje());
        data.put("createdAt", vehicle.getCreatedAt());
        data.put("updatedAt", vehicle.getUpdatedAt());
        data.put("activo", vehicle.getDeletedAt() == null);
        data.put("desactivadoEn", vehicle.getDeletedAt());
        return data;
    }

    private String json(Map<String, Object> data) {
        try {
            return mapper.writeValueAsString(data);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("No fue posible generar la auditoría del vehículo.", exception);
        }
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
}
