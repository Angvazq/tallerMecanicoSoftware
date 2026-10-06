import { ApiRepository } from '../repositories/ApiRepository'
/** Facade used by Vue to coordinate authentication and client operations. */
class TallerFacade {
  constructor() { this.repository = new ApiRepository() }
  /** Delegates login to the REST repository. */ login(email, password) { return this.repository.login({ email, password }) }
  /** Delegates account registration to the REST repository. */ register(fullName, email, password, role) { return this.repository.register({ fullName, email, password, role }) }
  /** Delegates password recovery to the REST repository. */ forgotPassword(email) { return this.repository.forgotPassword(email) }
  /** Checks whether a session role can register customers. */ canRegisterClients(session) { return ['ADMINISTRADOR', 'RECEPCIONISTA'].includes(session?.role) }
  /** Delegates customer creation to the REST repository. */ createClient(client, photo, accessToken) { return this.repository.createClient(client, photo, accessToken) }
  /** Delegates SEPOMEX lookup to the REST repository. */ postalCode(cp) { return this.repository.postalCode(cp) }
  /** Delegates workshop listing to the REST repository. */ workshops(token) { return this.repository.workshops(token) }
  /** Delegates administrator workshop creation to the REST repository. */ createWorkshop(taller,foto,token){return this.repository.createWorkshop(taller,foto,token)}
  /** Delegates paged customer queries to the REST repository. */ clients(query,token){return this.repository.clients(query,token)}
  /** Delegates workshop changes to the REST repository. */ moveClient(id,tallerId,token){return this.repository.moveClient(id,tallerId,token)}
  /** Delegates suspension to the REST repository. */ suspendClient(id,token){return this.repository.suspendClient(id,token)}
  /** Delegates customer detail retrieval to the REST repository. */ clientDetail(id,token){return this.repository.clientDetail(id,token)}
  /** Delegates customer updates to the REST repository. */ updateClient(id,client,photo,token){return this.repository.updateClient(id,client,photo,token)}
}
export const tallerFacade = new TallerFacade()
