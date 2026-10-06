package mx.tallernorte.api.postal;
import org.springframework.web.bind.annotation.*;
/** REST endpoint consumed through the Vue Facade to autocomplete SEPOMEX data. */
@RestController @RequestMapping("/api/codigos-postales") public class PostalCodeController {
 private final PostalCodeRepository repository; public PostalCodeController(PostalCodeRepository repository){this.repository=repository;}
 /** Gets state, municipality and colonias or a non-verified response when the CP is unknown. */
 @GetMapping("/{cp}") public PostalCodeRepository.PostalData get(@PathVariable String cp){return repository.find(cp).orElse(new PostalCodeRepository.PostalData(cp,"","",java.util.List.of()));}
}
