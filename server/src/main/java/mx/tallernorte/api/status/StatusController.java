package mx.tallernorte.api.status;

import jakarta.validation.Valid;
import java.util.Map;
import java.util.Set;
import mx.tallernorte.api.auth.AuthSessionService;
import mx.tallernorte.api.client.ClientRepository;
import mx.tallernorte.api.vehicle.VehicleRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

/** CRUD REST del catálogo de estados para Administrador y Recepcionista. */
@RestController @RequestMapping("/api/estatus")
public class StatusController {
  private static final Set<String> BASE=Set.of("activo","suspendido","actualizado","cancelado");
  private final StatusRepository statuses; private final ClientRepository clients; private final VehicleRepository vehicles; private final AuthSessionService sessions;
  public StatusController(StatusRepository s,ClientRepository c,VehicleRepository v,AuthSessionService a){statuses=s;clients=c;vehicles=v;sessions=a;}
  /** Inserta un estado no duplicado entre registros vigentes. */
  @PostMapping public ResponseEntity<?> create(@RequestHeader(value="Authorization",required=false)String auth,@Valid @RequestBody StatusRequest r){sessions.requireClientRegistrationAccess(auth);String name=r.nombre().trim().toLowerCase();if(statuses.existsByNombreIgnoreCaseAndDeletedAtIsNull(name))throw conflict("Ya existe un estatus activo con ese nombre.");try{var saved=statuses.save(new StatusCatalog(name,r.descripcion()));return ResponseEntity.status(201).body(view(saved));}catch(DataIntegrityViolationException e){throw conflict("Ya existe un estatus activo con ese nombre.");}}
  /** Lista hasta diez estados usando orden permitido y conteo independiente de Spring Data. */
  @GetMapping public Object list(@RequestHeader(value="Authorization",required=false)String auth,@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="nombre")String order,@RequestParam(defaultValue="asc")String direction){sessions.requireClientRegistrationAccess(auth);String safe=Set.of("nombre","createdAt","updatedAt").contains(order)?order:"nombre";Sort.Direction dir="desc".equalsIgnoreCase(direction)?Sort.Direction.DESC:Sort.Direction.ASC;Page<StatusCatalog> result=statuses.findByDeletedAtIsNull(PageRequest.of(Math.max(0,page),10,Sort.by(dir,safe)));return Map.of("items",result.getContent().stream().map(this::view).toList(),"total",result.getTotalElements(),"pages",result.getTotalPages(),"page",result.getNumber());}
  /** Devuelve las opciones vigentes para desplegables sin sustituir la lista paginada del catálogo. */
  @GetMapping("/opciones") public Object options(@RequestHeader(value="Authorization",required=false)String auth){sessions.requireClientRegistrationAccess(auth);return statuses.findByDeletedAtIsNullOrderByNombreAsc().stream().map(s->Map.of("id",s.getId(),"nombre",s.getNombre())).toList();}
  /** Consulta el detalle de un estado vigente. */
  @GetMapping("/{id}") public Object detail(@RequestHeader(value="Authorization",required=false)String auth,@PathVariable Long id){sessions.requireClientRegistrationAccess(auth);return view(active(id));}
  /** Actualiza nombre y descripción verificando unicidad sin contar el mismo registro. */
  @PutMapping("/{id}") public Object update(@RequestHeader(value="Authorization",required=false)String auth,@PathVariable Long id,@Valid @RequestBody StatusRequest r){sessions.requireClientRegistrationAccess(auth);var status=active(id);String name=r.nombre().trim().toLowerCase();if(statuses.existsByNombreIgnoreCaseAndIdNotAndDeletedAtIsNull(name,id))throw conflict("Ya existe un estatus activo con ese nombre.");status.update(name,r.descripcion());try{return view(statuses.save(status));}catch(DataIntegrityViolationException e){throw conflict("Ya existe un estatus activo con ese nombre.");}}
  /** Elimina suavemente solo estados no base y sin referencias activas. */
  @DeleteMapping("/{id}") public Object delete(@RequestHeader(value="Authorization",required=false)String auth,@PathVariable Long id){var user=sessions.requireClientRegistrationAccess(auth);var status=active(id);if(BASE.contains(status.getNombre()))throw new ResponseStatusException(HttpStatus.CONFLICT,"Los cuatro estatus base no pueden eliminarse.");if(clients.existsByStatusIdAndDeletedAtIsNull(id)||vehicles.existsByStatusIdAndDeletedAtIsNull(id))throw new ResponseStatusException(HttpStatus.CONFLICT,"El estatus está en uso y no puede eliminarse.");status.softDelete(user.getId());statuses.save(status);return Map.of("message","Estatus eliminado correctamente.");}
  /** Obtiene un estado no eliminado o responde 404. */
  private StatusCatalog active(Long id){return statuses.findByIdAndDeletedAtIsNull(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Estatus no encontrado."));}
  /** Proyecta solo las columnas necesarias de la respuesta. */
  private Map<String,Object> view(StatusCatalog s){return Map.of("id",s.getId(),"nombre",s.getNombre(),"descripcion",s.getDescripcion(),"createdAt",s.getCreatedAt(),"updatedAt",s.getUpdatedAt());}
  private ResponseStatusException conflict(String message){return new ResponseStatusException(HttpStatus.CONFLICT,message);}
}
