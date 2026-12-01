package mx.tallernorte.api.workshop;
import java.util.List; import org.springframework.data.jpa.repository.JpaRepository;
/** Repositorio de talleres no eliminados. */ public interface WorkshopRepository extends JpaRepository<Workshop,Long>{boolean existsByIdAndDeletedAtIsNull(Long id);boolean existsByRfcAndDeletedAtIsNull(String rfc);boolean existsByNombreAndCalleAndColoniaAndMunicipioAndEstadoAndCpAndDeletedAtIsNull(String n,String c,String co,String m,String e,String cp);List<Workshop> findByDeletedAtIsNullOrderByNombreAsc();}
