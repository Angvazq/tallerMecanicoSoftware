import archifyModule from 'archify'
import { writeFile } from 'node:fs/promises'

const archify = archifyModule.default
const graph = {
  'Registro de clientes': ['Interfaz Vue', 'Capa de aplicación', 'API REST Spring Boot', 'Persistencia MariaDB'],
  'Interfaz Vue': ['App.vue', 'Validación de formulario', 'Carga de fotografía'],
  'Capa de aplicación': ['TallerFacade', 'ApiRepository'],
  'API REST Spring Boot': ['AuthController', 'AuthSessionService', 'ClientController', 'ClientRepository'],
  'Persistencia MariaDB': ['users', 'clientes']
}

// Devuelve los hijos que archify utiliza para construir el árbol de componentes.
function childrenOf(parent, data) { return (data[parent] ?? []).map(label => ({ label })) }

// Genera el modelo estructurado utilizado por el diagrama HTML.
const tree = archify('Registro de clientes', graph, childrenOf)
await writeFile('docs/diagrama_componentes_archify.json', JSON.stringify(tree, null, 2) + '\n')
