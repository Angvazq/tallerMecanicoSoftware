package mx.tallernorte.api.order;

import jakarta.validation.Valid;
import java.io.IOException;
import java.util.Map;
import mx.tallernorte.api.auth.AuthSessionService;
import mx.tallernorte.api.user.UserRole;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

/** API REST para recepción, consulta, asignación, traspaso y cancelación de órdenes. */
@RestController
@RequestMapping("/api/ordenes")
public class RepairOrderController {
    private static final long MAX_EVIDENCE_BYTES = 15L * 1024 * 1024;
    private final AuthSessionService sessions;
    private final RepairOrderService orders;
    private final RepairOrderQueryService queries;

    public RepairOrderController(AuthSessionService sessions, RepairOrderService orders,
                                 RepairOrderQueryService queries) {
        this.sessions = sessions;
        this.orders = orders;
        this.queries = queries;
    }

    /** Registra la recepción y devuelve la orden con su folio generado. */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> create(
        @RequestHeader(value = "Authorization", required = false) String authorization,
        @Valid @RequestPart("orden") OrderReceptionRequest request,
        @RequestPart(value = "evidencia", required = false) MultipartFile evidence) throws IOException {
        var actor = sessions.requireRoles(authorization, RepairOrderService.RECEPTION_ROLES);
        validateEvidence(evidence);
        var result = orders.create(request, bytes(evidence), type(evidence), actor);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
            "message", "Orden registrada exitosamente",
            "orden", result));
    }

    /** Consulta órdenes paginadas conservando filtro y orden, siempre dentro del taller autorizado. */
    @GetMapping
    public Object list(
        @RequestHeader(value = "Authorization", required = false) String authorization,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "TODOS") String estado,
        @RequestParam(defaultValue = "createdAt") String order,
        @RequestParam(defaultValue = "desc") String direction) {
        var actor = sessions.requireRoles(authorization, RepairOrderService.VIEW_ROLES);
        return queries.list(actor, page, estado, order, direction);
    }

    /** Devuelve la ficha completa de una orden visible para el usuario. */
    @GetMapping("/{id}")
    public Object detail(
        @RequestHeader(value = "Authorization", required = false) String authorization,
        @PathVariable Long id) {
        var actor = sessions.requireRoles(authorization, RepairOrderService.VIEW_ROLES);
        return orders.detail(id, actor);
    }

    /** Lista Mecánicos habilitados del taller para el selector de responsable. */
    @GetMapping("/responsables")
    public Object mechanics(
        @RequestHeader(value = "Authorization", required = false) String authorization) {
        var actor = sessions.requireRoles(authorization, RepairOrderService.COORDINATION_ROLES);
        return orders.mechanics(actor);
    }

    /** Corrige la recepción sin permitir cambios de cliente, vehículo o estado. */
    @PutMapping(value = "/{id}/ingreso", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Object correct(
        @RequestHeader(value = "Authorization", required = false) String authorization,
        @PathVariable Long id,
        @Valid @RequestPart("orden") OrderReceptionRequest request,
        @RequestPart(value = "evidencia", required = false) MultipartFile evidence) throws IOException {
        var actor = sessions.requireRoles(authorization, RepairOrderService.RECEPTION_ROLES);
        validateEvidence(evidence);
        return Map.of("message", "Datos de ingreso actualizados exitosamente",
            "orden", orders.correct(id, request, bytes(evidence), type(evidence), actor));
    }

    /** Asigna un Mecánico habilitado del mismo taller. */
    @PatchMapping("/{id}/responsable")
    public Object assign(
        @RequestHeader(value = "Authorization", required = false) String authorization,
        @PathVariable Long id,
        @Valid @RequestBody OrderAssignmentRequest request) {
        var actor = sessions.requireRoles(authorization, RepairOrderService.COORDINATION_ROLES);
        return Map.of("message", "Responsable asignado exitosamente",
            "orden", orders.assign(id, request.responsableId(), actor));
    }

    /** Confirma la entrega interna de una orden asignada al área de diagnóstico. */
    @PatchMapping("/{id}/entregar-diagnostico")
    public Object deliver(
        @RequestHeader(value = "Authorization", required = false) String authorization,
        @PathVariable Long id) {
        var actor = sessions.requireRoles(authorization, RepairOrderService.COORDINATION_ROLES);
        return Map.of("message", "Orden entregada al área de diagnóstico",
            "orden", orders.deliverToDiagnosis(id, actor));
    }

    /** Cancela administrativamente una orden sin eliminar su historial. */
    @PatchMapping("/{id}/cancelar")
    public Object cancel(
        @RequestHeader(value = "Authorization", required = false) String authorization,
        @PathVariable Long id,
        @Valid @RequestBody OrderCancellationRequest request) {
        var actor = sessions.requireRoles(authorization, java.util.Set.of(UserRole.ADMINISTRADOR));
        return Map.of("message", "Orden cancelada exitosamente",
            "orden", orders.cancel(id, request.motivo(), actor));
    }

    /** Verifica MIME, tamaño y firma binaria de la evidencia antes de persistirla. */
    private void validateEvidence(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) return;
        String contentType = file.getContentType();
        if (file.getSize() > MAX_EVIDENCE_BYTES || contentType == null
            || !contentType.matches("image/(jpeg|png|webp|gif)")) {
            throw badRequest("La evidencia debe ser JPEG, PNG, WEBP o GIF de máximo 15 MB.");
        }
        byte[] content = file.getBytes();
        boolean jpeg = content.length > 2 && content[0] == (byte) 0xff && content[1] == (byte) 0xd8;
        boolean png = content.length > 3 && content[0] == (byte) 0x89 && content[1] == 0x50
            && content[2] == 0x4e && content[3] == 0x47;
        boolean gif = content.length > 2 && content[0] == 0x47 && content[1] == 0x49 && content[2] == 0x46;
        boolean webp = content.length > 11 && content[0] == 0x52 && content[1] == 0x49
            && content[2] == 0x46 && content[3] == 0x46 && content[8] == 0x57
            && content[9] == 0x45 && content[10] == 0x42 && content[11] == 0x50;
        if (!(jpeg || png || gif || webp)) throw badRequest("La evidencia no contiene una imagen válida.");
    }

    private byte[] bytes(MultipartFile file) throws IOException {
        return file == null || file.isEmpty() ? null : file.getBytes();
    }
    private String type(MultipartFile file) { return file == null || file.isEmpty() ? null : file.getContentType(); }
    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
