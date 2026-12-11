# Contrato de datos de mundos AETHERIUM

## Identificadores
Todos los IDs usan `aetherium:<snake_case_id>`. Son estables y no deben renombrarse después de generar mundos sin una migración.

## Bioma virtual
Campos obligatorios: `display-name`, `carrier-biome`, `temperature`, `downfall`, `surface-block`, `subsurface-block`, `ambient-profile`, `generation.terrain-profile`.

## Bloque virtual
Campos obligatorios: `display-name`, `carrier`, `palette-index`, `hardness`, `preferred-tool`, `drop`, `drops-self`, `tags`.
`palette-index` debe ser único y estable. El drop debe apuntar a un item declarado. El índice no se puede reciclar en mundos existentes.

## Objeto/ítem
Campos: `display-name`, `max-stack-size`, `model`. Los metadatos de identidad serán namespaced y validados por el servidor; el nombre visible nunca se usa como identidad.

## Interacción
Campos: `display-name`, `trigger`, `permission`, `action`, `cooldown-ticks`. El servidor valida alcance, permiso, cooldown, estado del bloque y condiciones de la acción antes de ejecutarla.

## Reglas de loot
Los drops custom son declarativos. Nunca se infiere un drop por el material carrier. Los modificadores de Fortune y Silk Touch deben declararse por bloque y probarse; por defecto, no se hereda comportamiento vanilla.
