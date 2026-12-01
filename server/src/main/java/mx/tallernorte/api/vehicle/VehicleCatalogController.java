package mx.tallernorte.api.vehicle;

import java.util.LinkedHashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import mx.tallernorte.api.auth.AuthSessionService;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/** Consulta REST global y paginada de vehículos con su cliente y estatus. */
@RestController
@RequestMapping("/api/vehiculos")
public class VehicleCatalogController {
  private static final String VIN_PATTERN = "^[A-HJ-NPR-Z0-9]{17}$";
  private static final String PLATE_PATTERN = "^[A-Z]{3}-\\d{3}-[A-Z]$";
  private final AuthSessionService sessions;
  private final JdbcTemplate jdbc;

  public VehicleCatalogController(AuthSessionService sessions,JdbcTemplate jdbc){this.sessions=sessions;this.jdbc=jdbc;}

  /**
   * Devuelve hasta diez vehículos y permite limitar la consulta por ID, VIN o placa exactos.
   * La proyección incluye el cliente y el estatus asociados sin consultas N+1.
   */
  @GetMapping
  public Object list(
      @RequestHeader(value = "Authorization", required = false) String auth,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "createdAt") String order,
      @RequestParam(defaultValue = "desc") String direction,
      @RequestParam(required = false) Long id,
      @RequestParam(required = false) String vin,
      @RequestParam(required = false) String placa) {
    sessions.requireClientRegistrationAccess(auth);
    int current = Math.max(0, page);
    int offset = current * 10;
    String column = Map.of(
        "id", "v.id",
        "placa", "v.placa",
        "marca", "v.marca",
        "anio", "v.anio",
        "createdAt", "v.created_at",
        "cliente", "c.full_name").getOrDefault(order, "v.created_at");
    String dir = "asc".equalsIgnoreCase(direction) ? "ASC" : "DESC";

    String normalizedVin = normalize(vin);
    String normalizedPlate = normalize(placa);
    validateFilters(id, normalizedVin, normalizedPlate);

    StringBuilder where = new StringBuilder(" WHERE 1=1");
    List<Object> parameters = new ArrayList<>();
    if (id != null) {
      where.append(" AND v.id=?");
      parameters.add(id);
    }
    if (normalizedVin != null) {
      where.append(" AND v.numero_serie=?");
      parameters.add(normalizedVin);
    }
    if (normalizedPlate != null) {
      where.append(" AND v.placa=?");
      parameters.add(normalizedPlate);
    }

    String joins = " FROM vehiculos v JOIN clientes c ON c.id=v.cliente_id "
        + "JOIN estatus e ON e.id=v.estatus_id";
    Long total = jdbc.queryForObject(
        "SELECT COUNT(*)" + joins + where,
        Long.class,
        parameters.toArray());

    List<Object> pageParameters = new ArrayList<>(parameters);
    pageParameters.add(offset);
    var items = jdbc.query(
        "SELECT v.id,v.cliente_id,c.full_name cliente,v.placa,v.marca,v.modelo,"
            + "v.numero_serie,v.anio,v.version,v.color,v.kilometraje,e.nombre estatus,"
            + "v.created_at,v.deleted_at"
            + joins + where + " ORDER BY " + column + " " + dir + ",v.id " + dir
            + " LIMIT 10 OFFSET ?",
        (rs, n) -> {
          var item = new LinkedHashMap<String, Object>();
          item.put("id", rs.getLong("id"));
          item.put("clienteId", rs.getLong("cliente_id"));
          item.put("cliente", rs.getString("cliente"));
          item.put("placa", rs.getString("placa"));
          item.put("marca", rs.getString("marca"));
          item.put("modelo", rs.getString("modelo"));
          item.put("numeroSerie", rs.getString("numero_serie"));
          item.put("anio", rs.getInt("anio"));
          item.put("version", rs.getString("version"));
          item.put("color", rs.getString("color"));
          item.put("kilometraje", rs.getObject("kilometraje"));
          item.put("estatus", rs.getString("estatus"));
          item.put("activo", rs.getTimestamp("deleted_at") == null);
          item.put("desactivadoEn", rs.getTimestamp("deleted_at") == null
              ? null : rs.getTimestamp("deleted_at").toInstant().toString());
          item.put("fechaRegistro", rs.getTimestamp("created_at").toInstant().toString());
          return item;
        },
        pageParameters.toArray());
    return Map.of("items", items, "total", total, "pages", (total + 9) / 10, "page", current);
  }

  /** Normaliza identificadores alfanuméricos opcionales para búsquedas exactas. */
  private String normalize(String value) {
    if (value == null || value.isBlank()) {
      return null;
    }
    return value.trim().toUpperCase();
  }

  /** Rechaza filtros mal formados antes de consultar la base de datos. */
  private void validateFilters(Long id, String vin, String plate) {
    if (id != null && id < 1) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El ID debe ser mayor que cero.");
    }
    if (vin != null && !vin.matches(VIN_PATTERN)) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El VIN debe contener 17 caracteres válidos.");
    }
    if (plate != null && !plate.matches(PLATE_PATTERN)) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La placa debe usar el formato ABC-123-D.");
    }
  }
}
