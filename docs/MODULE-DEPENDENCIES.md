# Dependencias y distribución de módulos

## Regla de independencia
Los módulos pueden residir en repositorios y cuentas GitHub independientes. La integración de runtime con CORE es opcional; la ausencia de CORE no debe impedir el arranque ni las funciones esenciales.

## Coordenadas de API
Coordenadas previstas para consumo directo cuando se publique un artefacto Maven estable:
- `io.aetherium:aetherium-api:<version>`
- `io.aetherium:aetherium-protocol:<version>`

La publicación Maven pública sigue pendiente. Los adaptadores actuales evitan depender de esas coordenadas: usan reflexión contra el classloader del CORE instalado y la interfaz `ModuleRegistry` expuesta mediante Bukkit ServicesManager o el entrypoint Fabric. No deben copiar ni sombrear clases API.

## Dependencias de plataforma

### Paper
- Paper API para Minecraft 1.21.4, proporcionada por el servidor.
- Java 21.
- `softdepend: [AetheriumCore]` para carga ordenada sin dependencia obligatoria.
- Si CORE está presente, obtener el servicio `ModuleRegistry`, registrar el módulo y desregistrarlo en `onDisable`.
- Si falta CORE, omitir el registro y continuar en modo independiente.

### Fabric
- Fabric Loader compatible con Minecraft 1.21.4.
- Fabric API compatible con Minecraft 1.21.4.
- Java 21.
- `recommends: { aetherium: ">=0.4.0" }`, no `depends`, para preservar la ejecución independiente.
- Si CORE está presente, registrar el módulo desde el entrypoint cliente y desregistrarlo al cerrar el cliente.

## Resource packs
Los packs no dependen de CORE en runtime. Publican metadatos, versiones y hashes; no contienen código ejecutable ni módulos.

## Empaquetado
- Paper API, Minecraft, Fabric Loader y Fabric API no se duplican dentro de los artefactos AETHERIUM.
- No incluir copias privadas de las clases de CORE API en los plugins o mods conectados.
- Las futuras distribuciones deben verificar el classloader y la compatibilidad en CI.

## Versionado
SemVer estricto:
- MAJOR: cambios incompatibles en contratos o protocolo.
- MINOR: capacidades compatibles nuevas.
- PATCH: correcciones compatibles.

CORE 0.4.0 expone API de módulos 0.4.x y conserva protocolo Paper–Fabric 1.x. Los módulos declaran el rango compatible en su descriptor.

## Registro y ciclo de vida
`ModuleRegistry` permite:
- registrar módulos por ID único;
- consultar descriptores inmutables y estados;
- validar plataforma, Core API, dependencias y ciclos;
- habilitar en orden topológico y apagar en orden inverso;
- revertir módulos activados si falla una operación;
- desregistrar módulos activos de forma segura.

No se escanean carpetas ni se cargan JAR externos dinámicamente. El registro es explícito desde los adaptadores de cada proyecto.
