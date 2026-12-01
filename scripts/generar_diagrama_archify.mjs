import archifyModule from 'archify'
import { writeFile } from 'node:fs/promises'

const archify = archifyModule.default
const graph = {
  'Recepción y traspaso interno': ['Actores y permisos', 'Interfaz Vue', 'Capa de aplicación', 'API REST Spring Boot', 'Persistencia MariaDB', 'Resultado del incremento'],
  'Actores y permisos': ['Administrador: consulta y cancela', 'Recepcionista: abre y corrige', 'Asesor: asigna y entrega', 'Mecánico: consulta asignadas'],
  'Interfaz Vue': ['Registrar recepción', 'Consultar y corregir ingreso', 'Asignar responsable', 'Confirmar entrega a diagnóstico'],
  'Capa de aplicación': ['TallerFacade', 'ApiRepository RESTful'],
  'API REST Spring Boot': ['AuthSessionService: rol y taller', 'RepairOrderController', 'RepairOrderService: transacciones', 'RepairOrderQueryService: paginación'],
  'Persistencia MariaDB': ['ordenes_reparacion', 'ordenes_auditoria', 'clientes y vehiculos', 'users con contexto de taller'],
  'Resultado del incremento': ['Folio único', 'Orden vinculada', 'Entrega interna auditada', 'Diagnóstico y cotización: siguiente incremento']
}

// Devuelve los hijos que archify utiliza para construir el árbol de componentes.
function childrenOf(parent, data) { return (data[parent] ?? []).map(label => ({ label })) }

// Genera el modelo estructurado utilizado por el diagrama HTML.
const tree = archify('Recepción y traspaso interno', graph, childrenOf)
await writeFile('docs/diagrama_componentes_archify.json', JSON.stringify(tree, null, 2) + '\n')
