/** Repository that owns REST requests; Vue components never call fetch directly. */
export class ApiRepository {
  /** Sends a request and converts API errors to regular exceptions. */
  async request(path, options = {}) { const response = await fetch(path, options); const data = await response.json().catch(() => ({})); if (!response.ok) throw new Error(data.message || 'No fue posible completar la solicitud.'); return data }
  /** Authenticates a user through the REST API. */
  login(credentials) { return this.request('/api/auth/login', { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(credentials) }) }
  /** Creates an account through the REST API. */
  register(account) { return this.request('/api/auth/register', { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(account) }) }
  /** Starts the password recovery flow through the REST API. */
  forgotPassword(email) { return this.request('/api/auth/forgot-password', { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ email }) }) }
  /** Sends a multipart customer request with its authorization token. */
  createClient(client, photo, accessToken) { const data = new FormData(); data.append('cliente', new Blob([JSON.stringify({ ...client, photoContentType: photo.type })], { type: 'application/json' })); data.append('photo', photo); return this.request('/api/clientes', { method: 'POST', headers: { Authorization: `Bearer ${accessToken}` }, body: data }) }
  /** Gets SEPOMEX data for a five digit postal code. */ postalCode(cp) { return this.request(`/api/codigos-postales/${cp}`) }
  /** Lists workshops available to an authorized user. */ workshops(token) { return this.request('/api/talleres', { headers: { Authorization: `Bearer ${token}` } }) }
  /** Creates a workshop as multipart REST data. */ createWorkshop(taller,foto,token){const data=new FormData();data.append('taller',new Blob([JSON.stringify(taller)],{type:'application/json'}));data.append('foto',foto);return this.request('/api/talleres',{method:'POST',headers:{Authorization:`Bearer ${token}`},body:data})}
  /** Reads one filtered and ordered customer page. */ clients(query,token){return this.request(`/api/clientes?${new URLSearchParams(query)}`,{headers:{Authorization:`Bearer ${token}`}})}
  /** Reads the active customers used by the vehicle association selector. */ activeClientOptions(token){return this.request('/api/clientes/opciones-activos',{headers:{Authorization:`Bearer ${token}`}})}
  /** Reassigns a customer to a workshop through the REST API. */ moveClient(id,tallerId,token){return this.request(`/api/clientes/${id}/taller`,{method:'PATCH',headers:{Authorization:`Bearer ${token}`,'Content-Type':'application/json'},body:JSON.stringify({tallerId})})}
  /** Suspends a customer through the administrator-only REST API. */ suspendClient(id,token){return this.request(`/api/clientes/${id}/suspender`,{method:'PATCH',headers:{Authorization:`Bearer ${token}`}})}
  /** Changes only the selected customer's status. */ changeClientStatus(id,estatusId,token){return this.request(`/api/clientes/${id}/estatus`,{method:'PATCH',headers:{Authorization:`Bearer ${token}`,'Content-Type':'application/json'},body:JSON.stringify({estatusId})})}
  /** Gets one protected customer detail. */ clientDetail(id,token){return this.request(`/api/clientes/${id}`,{headers:{Authorization:`Bearer ${token}`}})}
  /** Updates client profile fields without sending workshop or status. */ updateClient(id,client,photo,token){const data=new FormData();data.append('cliente',new Blob([JSON.stringify(client)],{type:'application/json'}));if(photo)data.append('photo',photo);return this.request(`/api/clientes/${id}`,{method:'PUT',headers:{Authorization:`Bearer ${token}`},body:data})}
  /** Reads a paginated status page. */ statuses(query,token){return this.request(`/api/estatus?${new URLSearchParams(query)}`,{headers:{Authorization:`Bearer ${token}`}})}
  /** Reads every active status as lightweight select options. */ statusOptions(token){return this.request('/api/estatus/opciones',{headers:{Authorization:`Bearer ${token}`}})}
  /** Creates a status catalog entry. */ createStatus(status,token){return this.request('/api/estatus',{method:'POST',headers:{Authorization:`Bearer ${token}`,'Content-Type':'application/json'},body:JSON.stringify(status)})}
  /** Updates a status catalog entry. */ updateStatus(id,status,token){return this.request(`/api/estatus/${id}`,{method:'PUT',headers:{Authorization:`Bearer ${token}`,'Content-Type':'application/json'},body:JSON.stringify(status)})}
  /** Soft-deletes a status after backend usage checks. */ deleteStatus(id,token){return this.request(`/api/estatus/${id}`,{method:'DELETE',headers:{Authorization:`Bearer ${token}`}})}
  /** Reads one client's paginated vehicles. */ vehicles(clientId,query,token){return this.request(`/api/clientes/${clientId}/vehiculos?${new URLSearchParams(query)}`,{headers:{Authorization:`Bearer ${token}`}})}
  /** Reads vehicles by optional ID, VIN or plate while preserving pagination and order. */ vehicleCatalog(query,token){return this.request(`/api/vehiculos?${new URLSearchParams(query)}`,{headers:{Authorization:`Bearer ${token}`}})}
  /** Reads the current vehicle record before editing or deactivation. */ vehicleDetail(id,token){return this.request(`/api/vehiculos/${id}`,{headers:{Authorization:`Bearer ${token}`}})}
  /** Replaces editable vehicle data after backend validation and audit. */ updateVehicle(id,vehicle,token){return this.request(`/api/vehiculos/${id}`,{method:'PUT',headers:{Authorization:`Bearer ${token}`,'Content-Type':'application/json'},body:JSON.stringify(vehicle)})}
  /** Requests an audited soft deactivation; no database row is physically deleted. */ deactivateVehicle(id,token){return this.request(`/api/vehiculos/${id}/desactivar`,{method:'PATCH',headers:{Authorization:`Bearer ${token}`}})}
  /** Reactivates a preserved vehicle after backend duplicate and client validation. */ activateVehicle(id,token){return this.request(`/api/vehiculos/${id}/activar`,{method:'PATCH',headers:{Authorization:`Bearer ${token}`}})}
  /** Registers a vehicle for an active client. */ createVehicle(clientId,vehicle,token){return this.request(`/api/clientes/${clientId}/vehiculos`,{method:'POST',headers:{Authorization:`Bearer ${token}`,'Content-Type':'application/json'},body:JSON.stringify(vehicle)})}
  /** Registers vehicle reception as multipart data with optional photographic evidence. */ createOrder(order,evidence,token){const data=new FormData();data.append('orden',new Blob([JSON.stringify(order)],{type:'application/json'}));if(evidence)data.append('evidencia',evidence);return this.request('/api/ordenes',{method:'POST',headers:{Authorization:`Bearer ${token}`},body:data})}
  /** Reads one filtered, ordered and paginated repair-order page. */ orders(query,token){return this.request(`/api/ordenes?${new URLSearchParams(query)}`,{headers:{Authorization:`Bearer ${token}`}})}
  /** Reads the authorized repair-order detail. */ orderDetail(id,token){return this.request(`/api/ordenes/${id}`,{headers:{Authorization:`Bearer ${token}`}})}
  /** Corrects reception data while preserving client, vehicle and workflow status. */ correctOrder(id,order,evidence,token){const data=new FormData();data.append('orden',new Blob([JSON.stringify(order)],{type:'application/json'}));if(evidence)data.append('evidencia',evidence);return this.request(`/api/ordenes/${id}/ingreso`,{method:'PUT',headers:{Authorization:`Bearer ${token}`},body:data})}
  /** Lists enabled mechanics from the authenticated user's workshop. */ orderMechanics(token){return this.request('/api/ordenes/responsables',{headers:{Authorization:`Bearer ${token}`}})}
  /** Assigns a same-workshop mechanic to an order. */ assignOrder(id,responsableId,token){return this.request(`/api/ordenes/${id}/responsable`,{method:'PATCH',headers:{Authorization:`Bearer ${token}`,'Content-Type':'application/json'},body:JSON.stringify({responsableId})})}
  /** Confirms internal delivery to diagnosis. */ deliverOrder(id,token){return this.request(`/api/ordenes/${id}/entregar-diagnostico`,{method:'PATCH',headers:{Authorization:`Bearer ${token}`}})}
  /** Cancels an order administratively while preserving its history. */ cancelOrder(id,motivo,token){return this.request(`/api/ordenes/${id}/cancelar`,{method:'PATCH',headers:{Authorization:`Bearer ${token}`,'Content-Type':'application/json'},body:JSON.stringify({motivo})})}
}
