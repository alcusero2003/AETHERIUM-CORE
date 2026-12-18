# Contratos de integración de módulos AETHERIUM

Estado: contrato de arquitectura 0.3.0. Los nombres de eventos de este documento son el contrato objetivo; cada adaptador debe publicarlos solo cuando la API neutral esté implementada y probada.

## Autoridad y límites
- Paper 1.21.4 es la autoridad de dinero, inventarios, daño, combate, progresión, permisos, diplomacia, NPC y persistencia.
- Fabric 1.21.4 presenta UI, modelos, animaciones, partículas y efectos; nunca decide recompensas, saldos, daño o resultados.
- Los módulos no se llaman por clases internas de otros plugins. Integración mediante contratos versionados, eventos y adaptadores opcionales.
- AETHERIUM-AI aporta análisis y planificación; no recibe autoridad implícita para ejecutar cambios. Las acciones del mundo siguen requiriendo validación y autorización en Paper.
- Los resource packs son datos pasivos: CORE y AI solo validan sus manifiestos y nunca ejecutan código contenido en ellos.
- Si un módulo no está instalado, los demás deben seguir habilitando con funciones degradadas explícitas.
- UUID identifica jugadores; IDs namespaced identifican entidades, civilizaciones, portales y Grietas.

## Módulos propietarios
| Dominio | Repositorio propietario |
|---|---|
| Cuentas AC, transacciones, bancos y mercado | AETHERIUM-ECONOMY-AC |
| Portales permanentes y ciclo de vida de conexiones | AETHERIUM-PORTALES-DEL-MUNDO- |
| Grietas, tiempo, encuentros, puntuación y botín | AETHERIUM-GRIETAS |
| Entidades divinas, Caída Divina, memoria y pactos | AETHERIUM-DIVINIDADES- |
| Población, asentamientos, diplomacia y guerras | AETHERIUM-CIVILIZATIONS |
| Entidades NPC materializadas, combate y formaciones | Aetherium-NPC-LIFE |
| Razas, clases, habilidades y perfiles | AETHERIUM-CHARACTERS |
| UI, chat, HUD, notificaciones y efectos de mundo | AETHERIUM-VISUALS |
| Motor de IA, planificación, memoria, proveedores y seguridad de IA | AETHERIUM-AI |
| Modelos 3D, animación y FX avanzados | Aetherium-3D |

## Contratos de eventos objetivo
- `aetherium:economy/balance_changed`: UUID, saldo anterior/nuevo y motivo auditado; nunca aceptar saldo propuesto por cliente.
- `aetherium:portal/created`, `portal/expired`, `portal/traversed`: ID, origen, destino, lifecycle y timestamp.
- `aetherium:rift/opened`, `rift/score_changed`, `rift/completed`, `rift/expired`: ID de Grieta y estado de encuentro.
- `aetherium:divinity/observed`, `divinity/fallen`, `divinity/recovery_updated`, `divinity/restored`: ID de entidad y estado. No existe evento `divinity/permadeath`.
- `aetherium:divinity/private_invitation` y `private_invitation_accepted`: la pestaña privada solo se habilita tras aceptación del jugador.
- `aetherium:civilization/snapshot`, `civilization/migration`, `civilization/diplomacy_changed`, `civilization/war_changed`, `civilization/territory_changed`: snapshots autorizados, no objetos mutables.
- `aetherium:npc/state_changed`: identidad, profesión, ubicación lógica y disponibilidad de entidad cargada.

## Reglas de seguridad
- El cliente Fabric nunca puede enviar comandos para fijar dinero, población, favor divino, puntos de Grieta, autoridad o resultado de guerra.
- El servidor valida permisos y pertenencia a cada conversación.
- Chat universal de divinidades: solo entidades pueden publicar; jugadores reciben únicamente mensajes públicos autorizados.
- Chat privado de entidad: exige invitación y aceptación explícita; observación no concede acceso.
- Los cambios económicos y ofrendas deben ser transaccionales; un objeto se consume una sola vez.
- La caída divina preserva identidad y memoria; el estado solo puede ser activo, caída o recuperación.
- Los ciclos de civilizaciones y NPC lejanos son agregados/event-driven; no ejecutar una IA completa por NPC cada tick.

## Versionado
- API neutral: SemVer independiente de los plugins.
- Payloads de red: incluir versión de protocolo y rechazar payloads incompatibles.
- Cambios incompatibles requieren versión mayor y adaptador temporal cuando sea posible.
