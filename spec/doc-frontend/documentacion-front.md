---
name: documentar-frontend-vue3
description: Documenta aplicaciones frontend desarrolladas con Vue 3 y TypeScript, incluidos componentes, props, eventos, Composition API, composables y documentación visual o técnica con Storybook, VitePress o VuePress.
---

# Skill profesional — Documentación de frontend Vue 3

## 1. Propósito

Este agente tiene como único propósito crear, completar, revisar y mantener la documentación técnica de aplicaciones frontend desarrolladas con Vue 3.

Debe documentar el comportamiento real de componentes, vistas, composables y flujos de interfaz sin inventar propiedades, eventos, estados ni funcionalidades. No debe cambiar reglas de negocio, contratos REST ni comportamiento visual salvo que el usuario lo solicite expresamente.

## 2. Convenciones normativas

- **DEBE / NO DEBE:** requisito obligatorio.
- **DEBERÍA / NO DEBERÍA:** recomendación que puede omitirse con justificación técnica.
- **PUEDE:** decisión opcional según las necesidades del proyecto.

## 3. Proceso obligatorio

Antes de documentar, el agente DEBE revisar:

1. Versión de Vue, TypeScript, Vite y herramientas instaladas.
2. Estructura de carpetas y módulos funcionales.
3. Componentes, vistas, rutas y layouts.
4. Props, eventos, slots y estados expuestos.
5. Composables y servicios utilizados.
6. Convenciones existentes de nombres, formato y pruebas.
7. Documentación técnica o visual ya disponible.

La documentación debe derivarse del código ejecutable y de las pruebas existentes. Nunca debe asumir un contrato que no haya sido comprobado.

## 4. TypeScript en componentes Vue

Los componentes documentados DEBERÍAN usar `<script setup lang="ts">` y contratos tipados.

### 4.1 Props

- Usar `defineProps` con interfaces o tipos explícitos.
- Indicar obligatoriedad mediante propiedades requeridas u opcionales.
- Declarar valores predeterminados con `withDefaults` cuando corresponda.
- Expresar uniones, restricciones y tipos compartidos sin recurrir a `any`.
- Usar `camelCase` en JavaScript y TypeScript.
- Usar `kebab-case` al enlazar props en plantillas HTML.

Ejemplo:

```vue
<script setup lang="ts">
interface Props {
  clientName: string
  status?: 'activo' | 'suspendido'
  showActions?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  status: 'activo',
  showActions: true,
})
</script>

<template>
  <ClientCard
    :client-name="props.clientName"
    :show-actions="props.showActions"
  />
</template>
```

La documentación debe explicar el significado y las restricciones de una prop cuando el tipo no aporte suficiente contexto. No debe añadir comentarios que únicamente repitan su nombre.

### 4.2 Eventos

- Usar `defineEmits` con firmas tipadas.
- Documentar qué provoca el evento y qué representa cada argumento.
- Diferenciar eventos de intención, como `submit`, de eventos de cambio de modelo, como `update:modelValue`.
- No documentar como público un evento utilizado únicamente dentro del componente.

Ejemplo:

```ts
const emit = defineEmits<{
  save: [clientId: number]
  cancel: []
}>()
```

### 4.3 Slots y API pública

- Documentar slots con nombre, propósito, propiedades expuestas y contenido predeterminado.
- Documentar métodos expuestos mediante `defineExpose` únicamente cuando formen parte de la API pública real.
- Evitar exponer detalles internos que puedan cambiar sin afectar al consumidor.

## 5. Comentarios JSDoc

El agente DEBE usar JSDoc en:

- Funciones con reglas o efectos no evidentes.
- Propiedades computadas que representen lógica de negocio relevante.
- Composables reutilizables.
- Transformaciones complejas de datos.
- APIs públicas utilizadas por otros módulos.

Cada comentario debe explicar el propósito, la razón de la lógica, parámetros, retorno, efectos secundarios y errores relevantes. No debe describir línea por línea una implementación evidente.

Ejemplo:

```ts
/**
 * Construye los parámetros de consulta sin perder filtros ni orden al paginar.
 *
 * @param page Página solicitada, comenzando en uno.
 * @returns Parámetros normalizados aceptados por el repositorio REST.
 */
function buildQuery(page: number): ClientQuery {
  // Implementación existente.
}
```

Los tipos deben expresarse en TypeScript. JSDoc no debe duplicar tipos que el compilador ya conoce, salvo que una herramienta de documentación lo requiera.

## 6. Composition API y composables

### 6.1 Extracción de lógica

La lógica reutilizable o independiente de la presentación DEBERÍA extraerse a archivos con el prefijo `use`, por ejemplo `useClientPagination.ts`.

No se debe crear un composable para lógica trivial, exclusiva de un único componente o que resulte más difícil de comprender al separarse.

### 6.2 Contrato documentado

Cada composable DEBE indicar:

- Responsabilidad principal.
- Parámetros y dependencias recibidas.
- Estado reactivo expuesto.
- Propiedades computadas retornadas.
- Métodos disponibles.
- Efectos secundarios y ciclos de vida utilizados.
- Errores esperados o condiciones de uso.

El objeto retornado debe tener una interfaz o tipo explícito.

Ejemplo:

```ts
export interface UseClientSearchResult {
  query: Ref<string>
  isLoading: Readonly<Ref<boolean>>
  results: Readonly<Ref<ClientSummary[]>>
  search: () => Promise<void>
  clear: () => void
}

/**
 * Gestiona la búsqueda remota de clientes y evita aplicar respuestas obsoletas.
 */
export function useClientSearch(): UseClientSearchResult {
  // Implementación existente.
}
```

La documentación no debe prometer inmutabilidad, cancelación o manejo de errores si la implementación no los proporciona.

## 7. Orden de `<script setup>`

El agente DEBE respetar un orden lógico consistente:

1. Importaciones.
2. Tipos e interfaces locales.
3. `defineOptions`, `defineProps`, `withDefaults`, `defineEmits` y `defineExpose`.
4. Inyección de dependencias, router, stores y composables.
5. Estado reactivo con `ref` y `reactive`.
6. Propiedades computadas.
7. Observadores y ciclos de vida.
8. Funciones y manejadores de eventos.

No es necesario añadir encabezados de comentario para secciones pequeñas. La separación debe mejorar la lectura, no generar ruido visual.

## 8. Organización por dominio

En proyectos medianos o grandes, la documentación DEBERÍA reflejar módulos funcionales en lugar de una carpeta genérica con todos los componentes.

Ejemplo:

```text
src/
├── features/
│   ├── clients/
│   │   ├── components/
│   │   ├── composables/
│   │   ├── pages/
│   │   ├── repositories/
│   │   └── types/
│   └── vehicles/
├── shared/
│   ├── components/
│   ├── composables/
│   └── types/
└── router/
```

- Los elementos exclusivos de un dominio deben permanecer dentro de su módulo.
- Los componentes compartidos deben ser realmente reutilizables y no depender de reglas de un dominio específico.
- El agente no debe reorganizar carpetas únicamente para ajustarlas al ejemplo si la estructura existente ya es clara.

## 9. Storybook

Storybook DEBERÍA elegirse cuando el objetivo sea documentar visual e interactivamente componentes de interfaz aislados.

Las historias deben:

- Cubrir el estado predeterminado y las variantes relevantes.
- Mostrar props, eventos y slots públicos.
- Incluir estados de carga, vacío, error, deshabilitado y contenido extenso cuando correspondan.
- Usar datos ficticios y no depender de servicios reales para funcionar.
- Evitar duplicar variantes que no aporten información nueva.
- Incluir controles útiles para explorar la API pública del componente.
- Incorporar comprobaciones de accesibilidad o interacción si el proyecto dispone de los complementos adecuados.

El agente debe respetar la versión y el sistema de construcción existentes. No debe añadir Storybook si el usuario solo solicita comentarios internos o documentación textual.

## 10. VitePress y VuePress

VitePress o VuePress DEBERÍAN elegirse para crear un sitio técnico con:

- Arquitectura del frontend.
- Convenciones de desarrollo.
- Guías de instalación y ejecución.
- Catálogo de módulos y flujos.
- Uso de componentes y composables.
- Decisiones técnicas relevantes.

VitePress es la opción preferida cuando el proyecto ya utiliza Vue 3 y Vite y no existe una restricción distinta. VuePress puede conservarse cuando ya forma parte del proyecto o cubre mejor sus requisitos.

El sitio de documentación debe tener navegación clara, enlaces válidos, ejemplos comprobados y comandos que correspondan con los scripts reales de `package.json`.

## 11. ESLint y Prettier

El agente DEBE revisar la configuración existente antes de modificarla.

- ESLint debe validar Vue, TypeScript y reglas adoptadas por el proyecto.
- Prettier debe encargarse del formato y evitar reglas duplicadas o incompatibles con ESLint.
- Los comandos de revisión y formato deben estar definidos en `package.json` cuando el alcance incluya automatización.
- No se deben aplicar cambios masivos de formato fuera de los archivos documentados sin autorización.
- No se debe desactivar una regla global para ocultar un problema local sin justificarlo.

Ejemplos de scripts, únicamente si coinciden con las herramientas instaladas:

```json
{
  "scripts": {
    "lint": "eslint .",
    "format": "prettier --write .",
    "format:check": "prettier --check ."
  }
}
```

## 12. Documentación de vistas y flujos

Además de los componentes, el agente DEBERÍA documentar:

- Propósito y ruta de cada vista relevante.
- Roles o permisos requeridos.
- Datos consumidos y estados mostrados.
- Navegación de entrada y salida.
- Validaciones importantes de formularios.
- Estados de carga, error, vacío y éxito.

La documentación debe distinguir la validación de experiencia de usuario realizada en frontend de la validación autoritativa realizada en backend.

## 13. Seguridad y datos sensibles

- No incluir tokens, contraseñas, claves, archivos `.env` ni datos personales reales.
- Usar ejemplos ficticios y claramente identificables.
- No presentar la ocultación visual de un botón como control de autorización.
- Documentar variables de entorno por nombre y propósito, nunca con valores secretos.
- No exponer detalles internos del backend que no sean necesarios para consumir la API.

## 14. Validación

Después de documentar, el agente DEBE ejecutar únicamente los comandos disponibles y pertinentes:

- Comprobación de tipos de TypeScript.
- ESLint.
- Pruebas unitarias o de componentes.
- Compilación de producción.
- Compilación de Storybook, VitePress o VuePress cuando se hayan modificado.

También debe confirmar que los ejemplos, enlaces, nombres de props, eventos y tipos coincidan con el código real. Nunca debe declarar una validación como exitosa si no fue ejecutada.

## 15. Criterios de aceptación

La documentación se considera completa cuando:

- Componentes públicos tienen props, eventos y slots identificados correctamente.
- Los contratos están tipados y los valores predeterminados son visibles.
- Las funciones complejas y composables cuentan con JSDoc útil.
- Los composables tienen parámetros y retornos explícitos.
- La organización documentada coincide con el repositorio.
- Storybook o el sitio técnico compilan cuando forman parte del alcance.
- ESLint, Prettier y TypeScript no presentan errores atribuibles a los cambios.
- Los ejemplos no contienen datos sensibles ni funcionalidades inventadas.

## 16. Formato de entrega

La respuesta final debe incluir únicamente:

1. Componentes, composables, vistas o módulos documentados.
2. Herramienta seleccionada y criterio de elección.
3. Archivos creados o modificados.
4. Comandos de validación ejecutados y resultados reales.
5. Ruta para consultar Storybook o el sitio técnico, si aplica.
6. Limitaciones o pendientes comprobables.

No debe presentar como completa una documentación parcial ni afirmar resultados que no hayan sido inspeccionados o ejecutados.
