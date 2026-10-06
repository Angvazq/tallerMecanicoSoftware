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
  /** Reassigns a customer to a workshop through the REST API. */ moveClient(id,tallerId,token){return this.request(`/api/clientes/${id}/taller`,{method:'PATCH',headers:{Authorization:`Bearer ${token}`,'Content-Type':'application/json'},body:JSON.stringify({tallerId})})}
  /** Suspends a customer through the administrator-only REST API. */ suspendClient(id,token){return this.request(`/api/clientes/${id}/suspender`,{method:'PATCH',headers:{Authorization:`Bearer ${token}`}})}
  /** Gets one protected customer detail. */ clientDetail(id,token){return this.request(`/api/clientes/${id}`,{headers:{Authorization:`Bearer ${token}`}})}
  /** Updates a client using multipart REST data. */ updateClient(id,client,photo,token){const data=new FormData();data.append('cliente',new Blob([JSON.stringify({...client,photoContentType:photo?.type||client.photoContentType||'image/png'})],{type:'application/json'}));if(photo)data.append('photo',photo);return this.request(`/api/clientes/${id}`,{method:'PUT',headers:{Authorization:`Bearer ${token}`},body:data})}
}
