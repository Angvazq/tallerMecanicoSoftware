package mx.tallernorte.api.order;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import mx.tallernorte.api.user.User;
import mx.tallernorte.api.user.UserRole;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** Ejecuta el listado paginado con proyección SQL, filtros seguros y aislamiento por taller. */
@Service
public class RepairOrderQueryService {
    private final JdbcTemplate jdbc;

    public RepairOrderQueryService(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    /** Devuelve diez órdenes por página y restringe al Mecánico a sus propias asignaciones. */
    @Transactional(readOnly = true)
    public Object list(User actor, int page, String estado, String order, String direction) {
        if (actor.getTallerId() == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "El usuario no tiene un taller asignado.");
        }
        int current = Math.max(0, page);
        int offset = current * 10;
        String column = Map.of(
            "folio", "o.folio",
            "estado", "o.estado",
            "cliente", "c.full_name",
            "createdAt", "o.created_at").getOrDefault(order, "o.created_at");
        String dir = "asc".equalsIgnoreCase(direction) ? "ASC" : "DESC";
        String normalizedStatus = normalizeStatus(estado);

        StringBuilder where = new StringBuilder(" WHERE o.deleted_at IS NULL AND o.taller_id=?");
        List<Object> parameters = new ArrayList<>();
        parameters.add(actor.getTallerId());
        if (normalizedStatus != null) {
            where.append(" AND o.estado=?");
            parameters.add(normalizedStatus);
        }
        if (actor.getRole() == UserRole.MECANICO) {
            where.append(" AND o.responsable_id=?");
            parameters.add(actor.getId());
        }
        String joins = " FROM ordenes_reparacion o JOIN clientes c ON c.id=o.cliente_id "
            + "JOIN vehiculos v ON v.id=o.vehiculo_id LEFT JOIN users r ON r.id=o.responsable_id";
        Long total = jdbc.queryForObject("SELECT COUNT(*)" + joins + where, Long.class, parameters.toArray());
        List<Object> pageParameters = new ArrayList<>(parameters);
        pageParameters.add(offset);
        var items = jdbc.query(
            "SELECT o.id,o.folio,o.estado,o.kilometraje_ingreso,o.nivel_combustible,"
                + "o.created_at,c.id cliente_id,c.full_name cliente,v.id vehiculo_id,v.placa,"
                + "v.marca,v.modelo,r.id responsable_id,r.full_name responsable"
                + joins + where + " ORDER BY " + column + " " + dir + ",o.id " + dir
                + " LIMIT 10 OFFSET ?",
            (rs, row) -> {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("id", rs.getLong("id"));
                item.put("folio", rs.getString("folio"));
                item.put("estado", rs.getString("estado"));
                item.put("kilometrajeIngreso", rs.getLong("kilometraje_ingreso"));
                item.put("nivelCombustible", rs.getString("nivel_combustible"));
                item.put("createdAt", rs.getTimestamp("created_at").toInstant());
                item.put("clienteId", rs.getLong("cliente_id"));
                item.put("cliente", rs.getString("cliente"));
                item.put("vehiculoId", rs.getLong("vehiculo_id"));
                item.put("vehiculo", rs.getString("marca") + " " + rs.getString("modelo"));
                item.put("placa", rs.getString("placa"));
                item.put("responsableId", rs.getObject("responsable_id"));
                item.put("responsable", rs.getString("responsable"));
                return item;
            }, pageParameters.toArray());
        return Map.of("items", items, "total", total, "pages", (total + 9) / 10, "page", current);
    }

    private String normalizeStatus(String value) {
        if (value == null || value.isBlank() || "TODOS".equalsIgnoreCase(value)) return null;
        try {
            return RepairOrderStatus.valueOf(value.toUpperCase()).name();
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El estado solicitado no es válido.");
        }
    }
}
