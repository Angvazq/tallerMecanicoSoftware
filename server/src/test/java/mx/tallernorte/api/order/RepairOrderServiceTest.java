package mx.tallernorte.api.order;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.Optional;
import mx.tallernorte.api.client.Client;
import mx.tallernorte.api.client.ClientRepository;
import mx.tallernorte.api.status.StatusCatalog;
import mx.tallernorte.api.user.User;
import mx.tallernorte.api.user.UserRepository;
import mx.tallernorte.api.user.UserRole;
import mx.tallernorte.api.vehicle.Vehicle;
import mx.tallernorte.api.vehicle.VehicleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/** Pruebas unitarias de reglas y transiciones del incremento de recepción. */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class RepairOrderServiceTest {
    @Mock RepairOrderRepository orders;
    @Mock OrderAuditRepository audits;
    @Mock ClientRepository clients;
    @Mock VehicleRepository vehicles;
    @Mock UserRepository users;
    private RepairOrderService service;

    @BeforeEach
    void setUp() {
        service = new RepairOrderService(orders, audits, clients, vehicles, users);
    }

    @Test
    void createLinksActiveClientVehicleAndAuditsOpening() {
        User receptionist = user(2L, UserRole.RECEPCIONISTA, 1L);
        Client client = activeClient(7L, 1L);
        Vehicle vehicle = activeVehicle(11L, client);
        when(clients.findActiveForUpdate(7L)).thenReturn(Optional.of(client));
        when(vehicles.findByIdAndDeletedAtIsNull(11L)).thenReturn(Optional.of(vehicle));

        var result = service.create(request(7L, 11L), null, null, receptionist);

        assertEquals(RepairOrderStatus.RECEPCION, result.get("estado"));
        assertTrue(result.get("folio").toString().startsWith("OT-"));
        verify(orders).saveAndFlush(any(RepairOrder.class));
        verify(audits).save(any(OrderAudit.class));
    }

    @Test
    void createRejectsVehicleThatBelongsToAnotherClient() {
        User receptionist = user(2L, UserRole.RECEPCIONISTA, 1L);
        Client selected = activeClient(7L, 1L);
        Client owner = activeClient(8L, 1L);
        Vehicle vehicle = activeVehicle(11L, owner);
        when(clients.findActiveForUpdate(7L)).thenReturn(Optional.of(selected));
        when(vehicles.findByIdAndDeletedAtIsNull(11L)).thenReturn(Optional.of(vehicle));

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
            () -> service.create(request(7L, 11L), null, null, receptionist));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
        verify(orders, never()).save(any());
    }

    @Test
    void assignedOrderMovesToDiagnosisAndThenRejectsReceptionCorrection() {
        User receptionist = user(2L, UserRole.RECEPCIONISTA, 1L);
        User advisor = user(5L, UserRole.ASESOR_SERVICIO, 1L);
        User mechanic = user(4L, UserRole.MECANICO, 1L);
        Client client = activeClient(7L, 1L);
        Vehicle vehicle = activeVehicle(11L, client);
        RepairOrder order = new RepairOrder("OT-TEST", 1L, client, vehicle,
            receptionist, request(7L, 11L), null, null);
        when(orders.findForUpdate(anyLong())).thenReturn(Optional.of(order));
        when(users.findByIdAndTallerIdAndRoleAndDeletedAtIsNull(4L, 1L, UserRole.MECANICO))
            .thenReturn(Optional.of(mechanic));

        service.assign(1L, 4L, advisor);
        var delivered = service.deliverToDiagnosis(1L, advisor);
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
            () -> service.correct(1L, request(7L, 11L), null, null, receptionist));

        assertEquals(RepairOrderStatus.DIAGNOSTICO, delivered.get("estado"));
        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
        ArgumentCaptor<OrderAudit> events = ArgumentCaptor.forClass(OrderAudit.class);
        verify(audits, atLeast(2)).save(events.capture());
    }

    private OrderReceptionRequest request(Long clientId, Long vehicleId) {
        return new OrderReceptionRequest(clientId, vehicleId, 1200L, FuelLevel.MEDIO,
            "Ruido al circular", "Carrocería completa y llave recibida");
    }

    private User user(Long id, UserRole role, Long workshopId) {
        User user = mock(User.class);
        when(user.getId()).thenReturn(id);
        when(user.getRole()).thenReturn(role);
        when(user.getTallerId()).thenReturn(workshopId);
        when(user.getFullName()).thenReturn(role.name());
        return user;
    }

    private Client activeClient(Long id, Long workshopId) {
        Client client = mock(Client.class);
        StatusCatalog status = mock(StatusCatalog.class);
        when(status.getNombre()).thenReturn("activo");
        when(client.getId()).thenReturn(id);
        when(client.getTallerId()).thenReturn(workshopId);
        when(client.getStatus()).thenReturn(status);
        when(client.getFullName()).thenReturn("Cliente de prueba");
        return client;
    }

    private Vehicle activeVehicle(Long id, Client client) {
        Vehicle vehicle = mock(Vehicle.class);
        StatusCatalog status = mock(StatusCatalog.class);
        when(status.getNombre()).thenReturn("activo");
        when(vehicle.getId()).thenReturn(id);
        when(vehicle.getClient()).thenReturn(client);
        when(vehicle.getStatus()).thenReturn(status);
        when(vehicle.getMarca()).thenReturn("Marca");
        when(vehicle.getModelo()).thenReturn("Modelo");
        when(vehicle.getPlaca()).thenReturn("ABC-123-D");
        when(vehicle.getNumeroSerie()).thenReturn("1HGCM82633A004352");
        return vehicle;
    }
}
