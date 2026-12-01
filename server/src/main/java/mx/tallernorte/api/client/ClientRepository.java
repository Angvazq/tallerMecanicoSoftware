package mx.tallernorte.api.client;
import jakarta.persistence.LockModeType; import java.time.LocalDate; import java.util.Optional; import org.springframework.data.jpa.repository.*; import org.springframework.data.repository.query.Param; import org.springframework.transaction.annotation.Transactional;
/** Repositorio de clientes que excluye eliminados en operaciones funcionales. */
public interface ClientRepository extends JpaRepository<Client,Long>{
 @EntityGraph(attributePaths="status") Optional<Client> findByIdAndDeletedAtIsNull(Long id); boolean existsByStatusIdAndDeletedAtIsNull(Long id);
 boolean existsByEmailIgnoreCaseAndDeletedAtIsNull(String v); boolean existsByWorkEmailIgnoreCaseAndDeletedAtIsNull(String v); boolean existsByPersonalPhoneAndDeletedAtIsNull(String v); boolean existsByWorkPhoneAndDeletedAtIsNull(String v); boolean existsByFullNameIgnoreCaseAndBirthDateAndDeletedAtIsNull(String n,LocalDate d);
 boolean existsByEmailIgnoreCaseAndIdNotAndDeletedAtIsNull(String v,Long id); boolean existsByWorkEmailIgnoreCaseAndIdNotAndDeletedAtIsNull(String v,Long id); boolean existsByPersonalPhoneAndIdNotAndDeletedAtIsNull(String v,Long id); boolean existsByWorkPhoneAndIdNotAndDeletedAtIsNull(String v,Long id); boolean existsByFullNameIgnoreCaseAndBirthDateAndIdNotAndDeletedAtIsNull(String n,LocalDate d,Long id);
 @Query("select c from Client c where c.deletedAt is null and c.id<>:id and (lower(c.email)=lower(:email) or c.personalPhone=:phone or (lower(c.fullName)=lower(:name) and c.birthDate=:birth))") Optional<Client> findDuplicate(@Param("id")Long id,@Param("email")String email,@Param("phone")String phone,@Param("name")String name,@Param("birth")LocalDate birth);
 @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select c from Client c join fetch c.status where c.id=:id and c.deletedAt is null") Optional<Client> findActiveForUpdate(@Param("id")Long id);
 @Modifying @Transactional @Query("update Client c set c.status.id=:sid,c.updatedAt=CURRENT_TIMESTAMP where c.id=:id and c.deletedAt is null and c.status.id<>:sid") int suspendIfNotSuspended(@Param("id")Long id,@Param("sid")Long sid);
}
