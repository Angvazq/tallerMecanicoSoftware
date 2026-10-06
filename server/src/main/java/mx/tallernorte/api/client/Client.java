package mx.tallernorte.api.client;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.Instant;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/** Persists the complete profile and address of a workshop customer. */
@Entity @Table(name = "clientes", uniqueConstraints = {
  @UniqueConstraint(name="uk_clientes_email", columnNames="email"),
  @UniqueConstraint(name="uk_clientes_work_email", columnNames="work_email"),
  @UniqueConstraint(name="uk_clientes_personal_phone", columnNames="personal_phone"),
  @UniqueConstraint(name="uk_clientes_work_phone", columnNames="work_phone") })
public class Client {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
  @Column(nullable=false,length=120) private String fullName;
  @Column(nullable=false,length=120) private String alternateContactName;
  @Column(nullable=false) private Integer age;
  @Column(nullable=false) private LocalDate birthDate;
  @Column(name="personal_phone",nullable=false,length=20) private String personalPhone;
  @Column(name="work_phone",nullable=false,length=20) private String workPhone;
  @Column(nullable=false,length=254) private String email;
  @Column(name="work_email",length=254) private String workEmail;
  @Lob @JdbcTypeCode(SqlTypes.LONGVARBINARY) @Column(nullable=false) private byte[] photoData;
  @Column(nullable=false,length=100) private String photoContentType;
  @Column(nullable=false,length=255) private String street;
  @Column(nullable=false,length=120) private String neighborhood;
  @Column(nullable=false,length=120) private String municipality;
  @Column(nullable=false,length=120) private String state;
  @Column(nullable=false,length=10) private String postalCode;
  @Column(nullable=false,updatable=false) private Instant createdAt=Instant.now();
  @Column(name="taller_id",nullable=false) private Long tallerId;
  @Column(nullable=false) private String estatus="ACTIVO";
  protected Client() {}
  /** Builds a customer record from validated input and image bytes. */
  public Client(ClientCreateRequest r, byte[] photo) { fullName=r.fullName(); alternateContactName=r.alternateContactName(); age=r.age(); birthDate=r.birthDate(); personalPhone=r.personalPhone(); workPhone=r.workPhone(); email=r.email(); workEmail=r.workEmail(); photoData=photo; photoContentType=r.photoContentType(); street=r.street(); neighborhood=r.neighborhood(); municipality=r.municipality(); state=r.state(); postalCode=r.postalCode(); tallerId=r.tallerId(); }
  public Long getId(){return id;} public String getFullName(){return fullName;} public String getEmail(){return email;}
  public String getAlternateContactName(){return alternateContactName;} public Integer getAge(){return age;} public LocalDate getBirthDate(){return birthDate;}
  public String getPersonalPhone(){return personalPhone;} public String getWorkPhone(){return workPhone;} public String getWorkEmail(){return workEmail;}
  public String getStreet(){return street;} public String getNeighborhood(){return neighborhood;} public String getMunicipality(){return municipality;}
  public String getState(){return state;} public String getPostalCode(){return postalCode;}
  public Long getTallerId(){return tallerId;} public String getEstatus(){return estatus;} public Instant getCreatedAt(){return createdAt;} public void suspend(){estatus="SUSPENDIDO";}
  /** Moves a customer to another existing workshop. */
  public void changeWorkshop(Long workshopId){tallerId=workshopId;}
  /** Replaces editable profile data while preserving the database identity and creation date. */
  public void update(ClientCreateRequest r, byte[] photo){fullName=r.fullName();alternateContactName=r.alternateContactName();age=r.age();birthDate=r.birthDate();personalPhone=r.personalPhone();workPhone=r.workPhone();email=r.email();workEmail=r.workEmail();street=r.street();neighborhood=r.neighborhood();municipality=r.municipality();state=r.state();postalCode=r.postalCode();tallerId=r.tallerId();if(photo!=null){photoData=photo;photoContentType=r.photoContentType();}}
  /** Returns the stored image bytes for the authenticated customer detail view. */
  public byte[] getPhotoData(){return photoData;} public String getPhotoContentType(){return photoContentType;}
}
