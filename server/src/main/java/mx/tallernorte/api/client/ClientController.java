package mx.tallernorte.api.client;
import jakarta.validation.Valid;
import java.io.IOException;
import java.time.Period;
import mx.tallernorte.api.auth.AuthSessionService;
import mx.tallernorte.api.postal.PostalCodeRepository;
import mx.tallernorte.api.workshop.WorkshopRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

/** REST endpoint for authorized, duplicate-safe customer registration. */
@RestController @RequestMapping("/api/clientes")
public class ClientController {
  private static final long MAX_PHOTO_BYTES = 15L * 1024 * 1024;
  private final ClientRepository clients; private final AuthSessionService sessions; private final PostalCodeRepository cps; private final WorkshopRepository workshops;
  public ClientController(ClientRepository clients, AuthSessionService sessions,PostalCodeRepository cps, WorkshopRepository workshops){this.clients=clients;this.sessions=sessions;this.cps=cps;this.workshops=workshops;}

  /** Validates authorization, image and form details before atomically persisting a customer. */
  @PostMapping(consumes=MediaType.MULTIPART_FORM_DATA_VALUE)
  public ResponseEntity<?> create(@RequestHeader(value="Authorization",required=false) String authorization, @Valid @RequestPart("cliente") ClientCreateRequest request, @RequestPart("photo") MultipartFile photo) throws IOException {
    sessions.requireClientRegistrationAccess(authorization);
    if(!workshops.existsById(request.tallerId())) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"El taller seleccionado no existe.");
    if(cps.find(request.postalCode()).isPresent()&&!cps.matches(request.postalCode(),request.neighborhood(),request.municipality(),request.state()))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"CP, colonia, municipio y estado no coinciden con SEPOMEX.");
    validateAge(request); validatePhoto(request, photo);
    String email=request.email().trim().toLowerCase();
    if(clients.existsByEmailIgnoreCase(email)||(request.workEmail()!=null&&!request.workEmail().isBlank()&&clients.existsByWorkEmailIgnoreCase(request.workEmail().trim()))||clients.existsByPersonalPhone(request.personalPhone())||clients.existsByWorkPhone(request.workPhone())) throw new ResponseStatusException(HttpStatus.CONFLICT,"Ya existe un cliente con ese email o teléfono.");
    try { Client client=clients.save(new Client(new ClientCreateRequest(request.fullName().trim(),request.alternateContactName().trim(),request.age(),request.birthDate(),request.personalPhone().trim(),request.workPhone().trim(),email,blankToNull(request.workEmail()),photo.getContentType(),request.street().trim(),request.neighborhood().trim(),request.municipality().trim(),request.state().trim(),request.postalCode(),request.tallerId()),photo.getBytes())); return ResponseEntity.status(HttpStatus.CREATED).body(new ClientResponse(client.getId(),client.getFullName(),client.getEmail(),"Registro guardado exitosamente")); }
    catch(DataIntegrityViolationException ex){throw new ResponseStatusException(HttpStatus.CONFLICT,"Ya existe un cliente con ese email o teléfono.");}
  }
  /** Keeps the submitted age consistent with the birth date. */
  private void validateAge(ClientCreateRequest r){if(Period.between(r.birthDate(),java.time.LocalDate.now()).getYears()!=r.age())throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"La edad no coincide con la fecha de nacimiento.");}
  /** Accepts one real image under the maximum size and with a permitted MIME type. */
  private void validatePhoto(ClientCreateRequest r, MultipartFile photo) throws IOException {String type=photo.getContentType(); if(photo.isEmpty()||photo.getSize()>MAX_PHOTO_BYTES||type==null||!type.matches("image/(jpeg|png|webp|gif)")||!r.photoContentType().equals(type))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"La fotografía debe ser una imagen JPEG, PNG, WEBP o GIF de máximo 15 MB."); byte[] b=photo.getBytes(); if(b.length<4||!(isJpeg(b)||isPng(b)||isGif(b)||isWebp(b)))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"El archivo no contiene una imagen válida.");}
  /** Normalizes optional text to null before persistence. */
  private String blankToNull(String value){return value==null||value.isBlank()?null:value.trim().toLowerCase();}
  /** Recognizes the JPEG file signature. */
  private boolean isJpeg(byte[] b){return b[0]==(byte)0xFF&&b[1]==(byte)0xD8&&b[2]==(byte)0xFF;}
  /** Recognizes the PNG file signature. */
  private boolean isPng(byte[] b){return b[0]==(byte)0x89&&b[1]==0x50&&b[2]==0x4E&&b[3]==0x47;}
  /** Recognizes the GIF file signature. */
  private boolean isGif(byte[] b){return b[0]==0x47&&b[1]==0x49&&b[2]==0x46;}
  /** Recognizes the WEBP RIFF file signature. */
  private boolean isWebp(byte[] b){return b.length>11&&b[0]==0x52&&b[1]==0x49&&b[2]==0x46&&b[3]==0x46&&b[8]==0x57&&b[9]==0x45&&b[10]==0x42&&b[11]==0x50;}
  public record ClientResponse(Long id,String fullName,String email,String message){}
  /** Returns one filtered page (maximum ten) preserving the selected ordering. */
  @GetMapping public Object list(@RequestHeader(value="Authorization",required=false)String a,@RequestParam Long tallerId,@RequestParam(defaultValue="TODOS")String estatus,@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="fullName")String order,@RequestParam(defaultValue="asc")String direction){sessions.requireClientRegistrationAccess(a);String safeOrder=java.util.Set.of("fullName","createdAt","estatus").contains(order)?order:"fullName";var pageable=org.springframework.data.domain.PageRequest.of(Math.max(page,0),10,org.springframework.data.domain.Sort.by(direction.equalsIgnoreCase("desc")?org.springframework.data.domain.Sort.Direction.DESC:org.springframework.data.domain.Sort.Direction.ASC,safeOrder));var p="TODOS".equalsIgnoreCase(estatus)?clients.findByTallerId(tallerId,pageable):clients.findByTallerIdAndEstatus(tallerId,estatus,pageable);return java.util.Map.of("items",p.getContent().stream().map(c->java.util.Map.of("id",c.getId(),"nombre",c.getFullName(),"estatus",c.getEstatus(),"email",c.getEmail(),"tallerId",c.getTallerId(),"fechaRegistro",c.getCreatedAt().toString(),"foto",photoDataUri(c))).toList(),"total",p.getTotalElements(),"pages",p.getTotalPages());}
  /** Returns a complete client profile so the grid can show a detail view without exposing unauthenticated data. */
  @GetMapping("/{id}") public Object detail(@RequestHeader(value="Authorization",required=false)String a,@PathVariable Long id){sessions.requireClientRegistrationAccess(a);var c=clients.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Cliente no encontrado."));var result=new java.util.LinkedHashMap<String,Object>();result.put("id",c.getId());result.put("fullName",c.getFullName());result.put("alternateContactName",c.getAlternateContactName());result.put("age",c.getAge());result.put("birthDate",c.getBirthDate());result.put("personalPhone",c.getPersonalPhone());result.put("workPhone",c.getWorkPhone());result.put("email",c.getEmail());result.put("workEmail",c.getWorkEmail());result.put("street",c.getStreet());result.put("neighborhood",c.getNeighborhood());result.put("municipality",c.getMunicipality());result.put("state",c.getState());result.put("postalCode",c.getPostalCode());result.put("estatus",c.getEstatus());result.put("tallerId",c.getTallerId());result.put("foto",photoDataUri(c));return result;}
  /** Encodes a stored image for the authorized grid without an unauthenticated URL. */
  private String photoDataUri(Client c){return "data:"+c.getPhotoContentType()+";base64,"+java.util.Base64.getEncoder().encodeToString(c.getPhotoData());}
  /** Streams the customer photo for the authenticated grid without embedding image blobs in JSON. */
  @GetMapping("/{id}/foto") public ResponseEntity<byte[]> photo(@RequestHeader(value="Authorization",required=false)String a,@PathVariable Long id){sessions.requireClientRegistrationAccess(a);var c=clients.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Cliente no encontrado."));return ResponseEntity.ok().contentType(MediaType.parseMediaType(c.getPhotoContentType())).body(c.getPhotoData());}
  /** Updates customer data and supports workshop changes while excluding the current record from duplicate checks. */
  @PutMapping(value="/{id}",consumes=MediaType.MULTIPART_FORM_DATA_VALUE) public Object update(@RequestHeader(value="Authorization",required=false)String a,@PathVariable Long id,@Valid @RequestPart("cliente") ClientCreateRequest r,@RequestPart(value="photo",required=false) MultipartFile photo)throws IOException{sessions.requireClientRegistrationAccess(a);var c=clients.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Cliente no encontrado."));if(!workshops.existsById(r.tallerId()))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"El taller seleccionado no existe.");if(cps.find(r.postalCode()).isPresent()&&!cps.matches(r.postalCode(),r.neighborhood(),r.municipality(),r.state()))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"CP, colonia, municipio y estado no coinciden con SEPOMEX.");validateAge(r);if(photo!=null)validatePhoto(r,photo);if(clients.existsByEmailIgnoreCaseAndIdNot(r.email(),id)||(r.workEmail()!=null&&!r.workEmail().isBlank()&&clients.existsByWorkEmailIgnoreCaseAndIdNot(r.workEmail(),id))||clients.existsByPersonalPhoneAndIdNot(r.personalPhone(),id)||clients.existsByWorkPhoneAndIdNot(r.workPhone(),id))throw new ResponseStatusException(HttpStatus.CONFLICT,"Ya existe otro cliente con ese email o teléfono.");try{c.update(r,photo==null?null:photo.getBytes());clients.save(c);return java.util.Map.of("message","Cliente actualizado exitosamente");}catch(DataIntegrityViolationException ex){throw new ResponseStatusException(HttpStatus.CONFLICT,"Ya existe otro cliente con ese email o teléfono.");}}
  /** Suspends an existing customer; enforced for administrators in the backend. */
  @PatchMapping("/{id}/suspender") public Object suspend(@RequestHeader(value="Authorization",required=false)String a,@PathVariable Long id){var u=sessions.requireClientRegistrationAccess(a);if(u.getRole().name().equals("RECEPCIONISTA"))throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Solo Administrador puede suspender clientes.");var c=clients.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Cliente no encontrado."));c.suspend();clients.save(c);return java.util.Map.of("message","Cliente suspendido exitosamente");}
  /** Changes a customer's workshop after verifying both resources and the active session. */
  @PatchMapping("/{id}/taller") public Object move(@RequestHeader(value="Authorization",required=false)String a,@PathVariable Long id,@RequestBody WorkshopChange request){sessions.requireClientRegistrationAccess(a);if(!workshops.existsById(request.tallerId()))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"El taller seleccionado no existe.");var c=clients.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Cliente no encontrado."));c.changeWorkshop(request.tallerId());clients.save(c);return java.util.Map.of("message","Cliente asignado al taller correctamente.");}
  /** Payload for a safe workshop reassignment. */
  public record WorkshopChange(Long tallerId){}
}
