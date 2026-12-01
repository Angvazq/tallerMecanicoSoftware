package mx.tallernorte.api.client;
import jakarta.persistence.*;
import java.time.*;
import mx.tallernorte.api.status.StatusCatalog;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
/** Cliente persistente con estatus relacional y eliminación suave. */
@Entity @Table(name="clientes") public class Client {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,length=120) private String fullName; @Column(nullable=false,length=120) private String alternateContactName; @Column(nullable=false) private Integer age; @Column(nullable=false) private LocalDate birthDate;
 @Column(name="personal_phone",nullable=false,length=20) private String personalPhone; @Column(name="work_phone",nullable=false,length=20) private String workPhone; @Column(nullable=false,length=254) private String email; @Column(name="work_email",length=254) private String workEmail;
 @Lob @JdbcTypeCode(SqlTypes.LONGVARBINARY) @Column(nullable=false) private byte[] photoData; @Column(nullable=false,length=100) private String photoContentType;
 @Column(nullable=false,length=255) private String street; @Column(nullable=false,length=120) private String neighborhood; @Column(nullable=false,length=120) private String municipality; @Column(nullable=false,length=120) private String state; @Column(nullable=false,length=10) private String postalCode;
 @Column(nullable=false,updatable=false) private Instant createdAt=Instant.now(); @Column(name="updated_at",nullable=false) private Instant updatedAt=Instant.now(); @Column(name="taller_id",nullable=false) private Long tallerId;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="estatus_id",nullable=false) private StatusCatalog status; @Column(name="deleted_at") private Instant deletedAt; @Column(name="deleted_by") private Long deletedBy;
 protected Client() {}
 /** Construye un cliente nuevo asociado al estatus activo. */ public Client(ClientCreateRequest r,byte[] photo,StatusCatalog active){apply(r);photoData=photo;photoContentType=r.photoContentType();tallerId=r.tallerId();status=active;}
 /** Actualiza datos principales sin modificar taller ni estatus. */ public void update(ClientUpdateRequest r,byte[] photo,String type){fullName=r.fullName().trim();alternateContactName=r.alternateContactName().trim();age=r.age();birthDate=r.birthDate();personalPhone=r.personalPhone().trim();workPhone=r.workPhone().trim();email=r.email().trim().toLowerCase();workEmail=blank(r.workEmail());street=r.street().trim();neighborhood=r.neighborhood().trim();municipality=r.municipality().trim();state=r.state().trim();postalCode=r.postalCode();updatedAt=Instant.now();if(photo!=null){photoData=photo;photoContentType=type;}}
 /** Aplica los campos compartidos del formulario de alta. */ private void apply(ClientCreateRequest r){fullName=r.fullName().trim();alternateContactName=r.alternateContactName().trim();age=r.age();birthDate=r.birthDate();personalPhone=r.personalPhone().trim();workPhone=r.workPhone().trim();email=r.email().trim().toLowerCase();workEmail=blank(r.workEmail());street=r.street().trim();neighborhood=r.neighborhood().trim();municipality=r.municipality().trim();state=r.state().trim();postalCode=r.postalCode();}
 private String blank(String v){return v==null||v.isBlank()?null:v.trim().toLowerCase();} public void changeWorkshop(Long value){tallerId=value;updatedAt=Instant.now();}
 /** Cambia únicamente el estatus relacional y conserva los demás datos del cliente. */ public void changeStatus(StatusCatalog value){status=value;updatedAt=Instant.now();}
 public Long getId(){return id;} public String getFullName(){return fullName;} public String getAlternateContactName(){return alternateContactName;} public Integer getAge(){return age;} public LocalDate getBirthDate(){return birthDate;} public String getPersonalPhone(){return personalPhone;} public String getWorkPhone(){return workPhone;} public String getEmail(){return email;} public String getWorkEmail(){return workEmail;} public byte[] getPhotoData(){return photoData;} public String getPhotoContentType(){return photoContentType;} public String getStreet(){return street;} public String getNeighborhood(){return neighborhood;} public String getMunicipality(){return municipality;} public String getState(){return state;} public String getPostalCode(){return postalCode;} public Instant getCreatedAt(){return createdAt;} public Long getTallerId(){return tallerId;} public StatusCatalog getStatus(){return status;} public Instant getDeletedAt(){return deletedAt;}
}
