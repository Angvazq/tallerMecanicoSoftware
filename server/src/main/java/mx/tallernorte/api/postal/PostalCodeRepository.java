package mx.tallernorte.api.postal;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
/** Repository for SEPOMEX lookups used by forms and backend validation. */
@Repository public class PostalCodeRepository {
  private final JdbcTemplate jdbc; public PostalCodeRepository(JdbcTemplate jdbc){this.jdbc=jdbc;}
  /** Returns the state, municipality and colonias for a five digit postal code. */
  public Optional<PostalData> find(String cp){var rows=jdbc.query("SELECT colonia,municipio,estado FROM codigos_postales WHERE cp=? AND deleted_at IS NULL ORDER BY colonia",(rs,n)->new String[]{rs.getString(1),rs.getString(2),rs.getString(3)},cp); if(rows.isEmpty())return Optional.empty(); var first=rows.get(0); return Optional.of(new PostalData(cp,first[2],first[1],rows.stream().map(r->r[0]).distinct().toList()));}
  /** Confirms that address components correspond to a catalog row. */
  public boolean matches(String cp,String colonia,String municipio,String estado){return jdbc.queryForObject("SELECT COUNT(*) FROM codigos_postales WHERE cp=? AND colonia=? AND municipio=? AND estado=? AND deleted_at IS NULL",Integer.class,cp,colonia,municipio,estado)>0;}
  public record PostalData(String cp,String estado,String municipio,List<String> colonias){}
}
