package mx.tallernorte.api.workshop;
import jakarta.validation.constraints.*;
/** Validated workshop fields received with the business image. */
public record WorkshopRequest(@NotBlank String nombre,@NotBlank String calle,@NotBlank String colonia,@NotBlank String municipio,@NotBlank String estado,@Pattern(regexp="[0-9]{5}") String cp,@NotBlank String razonSocial,@Pattern(regexp="[0-9+() -]{7,20}") String telefono,@Pattern(regexp="^([A-ZÑ&]{3,4})([0-9]{6})([A-Z0-9]{3})$") String rfc,@Email String email){}
