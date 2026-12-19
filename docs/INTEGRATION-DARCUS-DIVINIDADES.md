# Integración de AETHERIUM-DIVINIDADES (Darcus)

## Identidad del módulo

- Repositorio: https://github.com/darcus0esp435-sketch/AETHERIUM-DIVINIDADES-
- Módulo CORE: `aetherium:divinidades`
- Plataforma publicada: Paper 1.21.4
- Java: 21
- CORE API objetivo: `^0.4.0`
- Integración: opcional

## Contrato de integración

AETHERIUM-DIVINIDADES debe seguir funcionando aunque AETHERIUM-CORE no esté instalado. Cuando CORE esté presente y su API sea compatible, el plugin debe registrar un descriptor `aetherium:divinidades` mediante el mecanismo de módulos Paper de CORE, con ciclo de vida ligado al plugin Bukkit.

El registro no debe convertir a CORE en autoridad sobre las reglas de divinidades: la lógica de Caída Divina, recuperación, memoria, pactos, relaciones y permisos continúa siendo responsabilidad del plugin. CORE aporta descubrimiento, diagnóstico y coordinación entre módulos.

## Estado

El módulo queda incorporado al catálogo central del ecosistema. El conector dentro del repositorio de Darcus todavía requiere permiso de escritura del propietario para implementarse y validarse allí. No se declara completada la negociación runtime hasta que ese conector esté integrado y el CI de ese repositorio pase.
