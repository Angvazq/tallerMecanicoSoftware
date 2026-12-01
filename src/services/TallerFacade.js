import { ApiRepository } from '../repositories/ApiRepository'
/** Facade used by Vue to coordinate authentication and client operations. */
class TallerFacade {
  constructor() { this.repository = new ApiRepository() }
  /** Delegates login to the REST repository. */ login(email, password) { return this.repository.login({ email, password }) }
  /** Delegates account registration to the REST repository. */ register(fullName, email, password, role) { return this.repository.register({ fullName, email, password, role }) }
  /** Delegates password recovery to the REST repository. */ forgotPassword(email) { return this.repository.forgotPassword(email) }
  /** Checks whether a session role can register customers. */ canRegisterClients(session) { return ['ADMINISTRADOR', 'RECEPCIONISTA'].includes(session?.role) }
  /** Checks whether the authenticated role belongs to this operational increment. */ canAccessSystem(session) { return ['ADMINISTRADOR','RECEPCIONISTA','ASESOR_SERVICIO','MECANICO'].includes(session?.role) }
  /** Delegates customer creation to the REST repository. */ createClient(client, photo, accessToken) { return this.repository.createClient(client, photo, accessToken) }
  /** Delegates SEPOMEX lookup to the REST repository. */ postalCode(cp) { return this.repository.postalCode(cp) }
  /** Delegates workshop listing to the REST repository. */ workshops(token) { return this.repository.workshops(token) }
  /** Delegates administrator workshop creation to the REST repository. */ createWorkshop(taller,foto,token){return this.repository.createWorkshop(taller,foto,token)}
  /** Delegates paged customer queries to the REST repository. */ clients(query,token){return this.repository.clients(query,token)}
  /** Delegates active customer option retrieval. */ activeClientOptions(token){return this.repository.activeClientOptions(token)}
  /** Delegates workshop changes to the REST repository. */ moveClient(id,tallerId,token){return this.repository.moveClient(id,tallerId,token)}
  /** Delegates suspension to the REST repository. */ suspendClient(id,token){return this.repository.suspendClient(id,token)}
  /** Delegates status changes made from the customer table. */ changeClientStatus(id,estatusId,token){return this.repository.changeClientStatus(id,estatusId,token)}
  /** Delegates customer detail retrieval to the REST repository. */ clientDetail(id,token){return this.repository.clientDetail(id,token)}
  /** Delegates customer updates to the REST repository. */ updateClient(id,client,photo,token){return this.repository.updateClient(id,client,photo,token)}
  /** Delegates paginated status queries. */ statuses(query,token){return this.repository.statuses(query,token)}
  /** Delegates status option retrieval. */ statusOptions(token){return this.repository.statusOptions(token)}
  /** Delegates status creation. */ createStatus(status,token){return this.repository.createStatus(status,token)}
  /** Delegates status updates. */ updateStatus(id,status,token){return this.repository.updateStatus(id,status,token)}
  /** Delegates status soft deletion. */ deleteStatus(id,token){return this.repository.deleteStatus(id,token)}
  /** Delegates paginated vehicle queries. */ vehicles(clientId,query,token){return this.repository.vehicles(clientId,query,token)}
  /** Delegates filtered and paginated vehicle queries to the REST repository. */ vehicleCatalog(query,token){return this.repository.vehicleCatalog(query,token)}
  /** Delegates retrieval of the vehicle record used by the detail sheet. */ vehicleDetail(id,token){return this.repository.vehicleDetail(id,token)}
  /** Delegates validated and audited vehicle updates. */ updateVehicle(id,vehicle,token){return this.repository.updateVehicle(id,vehicle,token)}
  /** Delegates audited soft deactivation of a vehicle. */ deactivateVehicle(id,token){return this.repository.deactivateVehicle(id,token)}
  /** Delegates audited vehicle reactivation. */ activateVehicle(id,token){return this.repository.activateVehicle(id,token)}
  /** Delegates active-client vehicle registration. */ createVehicle(clientId,vehicle,token){return this.repository.createVehicle(clientId,vehicle,token)}
  /** Delegates reception registration with optional evidence. */ createOrder(order,evidence,token){return this.repository.createOrder(order,evidence,token)}
  /** Delegates repair-order pagination and filtering. */ orders(query,token){return this.repository.orders(query,token)}
  /** Delegates authorized repair-order detail retrieval. */ orderDetail(id,token){return this.repository.orderDetail(id,token)}
  /** Delegates reception correction without changing associations or status. */ correctOrder(id,order,evidence,token){return this.repository.correctOrder(id,order,evidence,token)}
  /** Delegates retrieval of enabled mechanics from the current workshop. */ orderMechanics(token){return this.repository.orderMechanics(token)}
  /** Delegates mechanic assignment. */ assignOrder(id,responsableId,token){return this.repository.assignOrder(id,responsableId,token)}
  /** Delegates internal delivery to diagnosis. */ deliverOrder(id,token){return this.repository.deliverOrder(id,token)}
  /** Delegates audited administrative cancellation. */ cancelOrder(id,motivo,token){return this.repository.cancelOrder(id,motivo,token)}
}
export const tallerFacade = new TallerFacade()
