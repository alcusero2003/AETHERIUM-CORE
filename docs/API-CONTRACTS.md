# Contratos de API

Estado: primera implementación interna en revisión; todavía no se ha congelado una API pública 0.1.

## 1. Identificadores

Los IDs aceptan minúsculas, números y separadores `.`, `_`, `-`, con namespace opcional: `aetherium:economy`, `aetherium:race`. El namespace identifica el ecosistema del módulo; no debe usarse el nombre del repositorio como identidad técnica.

## 2. Descriptor implementado

Cada módulo declara en `ModuleDescriptor`:
- `id`: identificador único.
- `version`: SemVer estricto `MAJOR.MINOR.PATCH`.
- `platform`: PAPER, FABRIC o SHARED.
- `requiredCoreApi`: rango compatible de API.
- `dependencies`: lista de `ModuleDependency` con ID, rango de versión y marca opcional.

El gestor evalúa los rangos de versión antes de habilitar. Una dependencia obligatoria ausente o una dependencia presente con versión incompatible impide la validación.

## 3. Rangos de versión

Se admiten:
- `*`: cualquier versión.
- `1.2.3`: versión exacta.
- `>=1.2.0 <2.0.0`: intersección de comparadores.
- `^1.2.3`: compatible dentro de la versión mayor.
- `~1.2.3`: compatible dentro de la versión menor.

En esta primera implementación no se admiten prereleases, metadatos de build, versiones parciales ni expresiones OR.

## 4. Servicios y contratos

- `ModuleRegistry` está implementado para registrar/desregistrar módulos, validar dependencias, activar/desactivar y consultar estados.
- EventBus: publicar y suscribirse a eventos tipados.
- PlayerService: consultar identidad y snapshots autorizados.
- NetworkService: registrar handlers y enviar mensajes permitidos.
- ConfigService: leer configuración tipada y validada.
- DiagnosticsService: registrar estado, advertencias y errores.

`EventBus`, `PlayerService`, `NetworkService`, `ConfigService` y `DiagnosticsService` siguen siendo propuestas; no están implementados todavía. No exponer objetos Bukkit, Paper, Fabric o Minecraft en firmas neutrales de API.

## 5. Jugador

La identidad estable es UUID. Los datos opcionales (raza, clase, clan, divinidad) pueden no existir.

El API común no debe asumir que todo jugador tiene nivel, raza o clase. Los módulos propietarios de esos datos serán responsables de sus servicios y eventos.

## 6. Eventos

Eventos iniciales previstos:
- PlayerConnectedEvent
- PlayerDisconnectedEvent
- ModuleEnabledEvent
- ModuleDisabledEvent
- PlayerSnapshotUpdatedEvent

Los eventos de economía, raza, clase y progreso serán definidos por sus respectivos módulos, no por el Core.

## 7. Seguridad

- Las operaciones que cambian estado se ejecutan en el servidor.
- Los consumidores no reciben referencias mutables a datos internos.
- Los eventos de cambio reflejan operaciones ya validadas.
- No confiar en valores enviados por el cliente para dinero, permisos, recompensas o progreso.
