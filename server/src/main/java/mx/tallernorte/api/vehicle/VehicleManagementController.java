package mx.tallernorte.api.vehicle;

import jakarta.validation.Valid;
import java.util.Map;
import mx.tallernorte.api.auth.AuthSessionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** Expone la ficha, actualización y desactivación suave de vehículos autorizados. */
@RestController
@RequestMapping("/api/vehiculos/{vehicleId}")
public class VehicleManagementController {
    private final VehicleManagementService management;
    private final AuthSessionService sessions;

    public VehicleManagementController(VehicleManagementService management, AuthSessionService sessions) {
        this.management = management;
        this.sessions = sessions;
    }

    /** Consulta la ficha vigente para iniciar el flujo ficha → editar. */
    @GetMapping
    public Map<String, Object> detail(
        @RequestHeader(value = "Authorization", required = false) String authorization,
        @PathVariable Long vehicleId) {
        sessions.requireClientRegistrationAccess(authorization);
        return management.detail(vehicleId);
    }

    /** Actualiza la ficha después de validar todos los campos obligatorios y audita el cambio. */
    @PutMapping
    public ResponseEntity<?> update(
        @RequestHeader(value = "Authorization", required = false) String authorization,
        @PathVariable Long vehicleId,
        @Valid @RequestBody VehicleRequest request) {
        var user = sessions.requireClientRegistrationAccess(authorization);
        return ResponseEntity.ok(Map.of(
            "message", "Ficha del vehículo actualizada exitosamente",
            "vehicle", management.update(vehicleId, request, user.getId())));
    }

    /** Ejecuta la desactivación confirmada sin borrar el registro físico y deja auditoría. */
    @PatchMapping("/desactivar")
    public ResponseEntity<?> deactivate(
        @RequestHeader(value = "Authorization", required = false) String authorization,
        @PathVariable Long vehicleId) {
        var user = sessions.requireClientRegistrationAccess(authorization);
        management.deactivate(vehicleId, user.getId());
        return ResponseEntity.ok(Map.of("message", "Vehículo desactivado exitosamente"));
    }

    /** Reactiva el registro preservado después de validar cliente, VIN y placa, y audita la acción. */
    @PatchMapping("/activar")
    public ResponseEntity<?> activate(
        @RequestHeader(value = "Authorization", required = false) String authorization,
        @PathVariable Long vehicleId) {
        var user = sessions.requireClientRegistrationAccess(authorization);
        return ResponseEntity.ok(Map.of(
            "message", "Vehículo activado exitosamente",
            "vehicle", management.activate(vehicleId, user.getId())));
    }
}
