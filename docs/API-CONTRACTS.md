# Contratos de API

Estado: propuesta inicial para revisión antes de congelar la API 0.1.

## 1. Identificadores

Los IDs usan minúsculas, namespace y guiones: `aetherium:economy`, `aetherium:race`. No usar nombres de repositorios como identidad de módulo.

## 2. Descriptor de módulo

Cada módulo declara:
- `id`: identificador único.
- `version`: versión SemVer.
- `platform`: PAPER, FABRIC o COMMON.
- `coreApi`: rango compatible de API.
- `minecraft`: rango o versión compatible.
- `dependencies.required`: módulos obligatorios y rangos.
- `dependencies.optional`: integraciones opcionales y rangos.

Un módulo con dependencia obligatoria ausente o incompatible no se habilita.

## 3. Servicios públicos propuestos

- ModuleRegistry: consultar módulos y su estado.
- EventBus: publicar y suscribirse a eventos tipados.
- PlayerService: consultar identidad y snapshots autorizados.
- NetworkService: registrar handlers y enviar mensajes permitidos.
- ConfigService: leer configuración tipada y validada.
- DiagnosticsService: registrar estado, advertencias y errores.

Los contratos concretos se implementarán en `aetherium-api`. No exponer objetos Bukkit, Paper, Fabric o Minecraft en sus firmas.

## 4. Jugador

La identidad estable es UUID. Los datos opcionales (raza, clase, clan, divinidad) pueden no existir.

El API común no debe asumir que todo jugador tiene nivel, raza o clase. Los módulos propietarios de esos datos serán responsables de sus servicios y eventos.

## 5. Eventos

Eventos iniciales previstos:
- PlayerConnectedEvent
- PlayerDisconnectedEvent
- ModuleEnabledEvent
- ModuleDisabledEvent
- PlayerSnapshotUpdatedEvent

Los eventos de economía, raza, clase y progreso serán definidos por sus respectivos módulos, no por el Core.

## 6. Seguridad

- Las operaciones que cambian estado se ejecutan en el servidor.
- Los consumidores no reciben referencias mutables a datos internos.
- Los eventos de cambio reflejan operaciones ya validadas.
- No confiar en valores enviados por el cliente para dinero, permisos, recompensas o progreso.
