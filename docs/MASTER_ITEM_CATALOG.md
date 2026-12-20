# AETHERIUM — Inventario maestro de materiales y objetos

**Documento:** Master Item Catalog 0.1.0  
**Estado:** inventario de diseño y auditoría; no representa por sí mismo contenido ya implementado en un JAR.  
**Compatibilidad objetivo:** Minecraft Java 1.21.4, Paper + Fabric, Java 21.

## 1. Propósito y reglas

Este documento es la fuente de planificación para identificar cada material, mineral, objeto, bloque decorativo e interactivo de AETHERIUM y su dueño técnico.

- Los objetos vanilla siguen siendo los objetos vanilla de Minecraft. No se duplican, renombran ni sustituyen.
- Los elementos personalizados deben usar IDs estables `aetherium:` y conservar su identidad entre servidor, cliente, pack y economía.
- Paper es la autoridad de inventario, recetas, drops, uso, durabilidad, permisos, comercio y persistencia.
- Fabric/Resource Pack aporta modelos, texturas, animaciones y presentación; nunca decide el resultado económico o de juego.
- Todo elemento debe indicar si es funcional, decorativo o ambas cosas.
- No se considera implementado por aparecer aquí. Solo pasa a **implementado-verificado** después de localizarlo en el repositorio propietario y comprobar compilación y comportamiento.
- Los IDs indicados como ejemplos/propuestos son propuestas de catálogo, no IDs ya registrados.

## 2. Estados de auditoría

| Estado | Significado |
|---|---|
| `implementado-verificado` | Código/asset localizado y validado en la versión indicada. |
| `implementado-sin-prueba` | Código o asset localizado, pero falta prueba funcional. |
| `parcial` | Existe una parte; faltan variantes, recetas, assets o integración. |
| `planificado` | Aprobado como alcance de diseño, aún no confirmado en código. |
| `pendiente-de-auditoria` | Debe buscarse en los repositorios antes de afirmar si existe. |
| `descartado` | No se implementará; se conserva el registro para evitar recrearlo. |

La auditoría inicial de este documento no marca elementos personalizados como implementados: los repositorios y sus ramas deben revisarse por separado.

## 3. Catálogo vanilla

Se conserva el catálogo completo de Minecraft 1.21.4: bloques, minerales vanilla, materias primas, herramientas, armas, armaduras, alimentos, pociones, mecanismos, estaciones de trabajo, transporte, decoración y objetos interactivos vanilla.

La tienda puede ofrecer artículos vanilla mediante categorías y paginación, pero la tienda no es el registro maestro de contenido. Cada artículo vanilla debe referenciar su ID nativo (por ejemplo `minecraft:iron_ingot`) y no crear una copia AETHERIUM.

**Regla:** no alterar las recetas, drops, texturas ni comportamiento de tierra, piedra, troncos, hojas y demás bloques vanilla.

## 4. Familias del catálogo AETHERIUM

Todos los grupos siguientes quedan registrados como alcance de inventario. Cada fila está **planificada / pendiente de auditoría**, no confirmada como implementada.

### 4.1 Materiales básicos y de fabricación

- Fibras, telas, cuerdas, cuero, pieles, huesos, plumas y caparazones.
- Maderas y derivados propios de cada mundo: troncos, madera, tablones, astillas, raíces y resinas.
- Piedras y derivados: roca, piedra tallada, ladrillos, losas, pilares y variantes arquitectónicas.
- Polvos, esencias, fragmentos, núcleos, cristales y componentes alquímicos.
- Materiales de monstruos, plantas, pesca, recolección y minería.
- Componentes de reparación, mejora, refinado y fabricación avanzada.

### 4.2 Minerales y metales

- Minerales comunes y sus formas: mena, mena profunda si corresponde, fragmento, bruto, lingote, bloque y pepita.
- Metales raros y aleaciones.
- Gemas y cristales de calidad común, rara, épica, legendaria y mítica.
- Materiales celestiales: minerales luminosos, cristales de energía, minerales de sanación y componentes de altares.
- Materiales dracónicos: minerales volcánicos, escamas mineralizadas, cristales ígneos y aleaciones resistentes al calor.
- Materiales de Grietas: fragmentos inestables, núcleos y recompensas de mazmorra.

Cada mineral deberá definir: dimensión/mundo, altura o fuente, herramienta mínima, nivel de rareza, drop, experiencia, fundición, receta, usos y compatibilidad con fortuna/silk touch cuando aplique.

### 4.3 Equipo y objetos de aventura

- Espadas, hachas de combate, dagas, lanzas, arcos, ballestas y catalizadores.
- Armaduras completas, escudos, accesorios, anillos, amuletos y reliquias.
- Herramientas de minería, tala, excavación, recolección y pesca.
- Equipamiento por rareza y progresión, sin confundir rareza de objeto con rango de aventurero.
- Reparación, durabilidad, atributos, requisitos, encantamientos o habilidades especiales.
- Monturas, arreos y objetos de transporte cuando el sistema correspondiente esté conectado.

### 4.4 Consumibles y objetos utilizables

- Comida, ingredientes, bebidas no alcohólicas y raciones.
- Pociones, tónicos, antídotos, curación, resistencia y consumibles de exploración.
- Pergaminos, libros, mapas, llaves, sellos, talismanes y objetos de misión.
- Materiales de invocación y activación.
- Consumibles temporales de eventos y Grietas.
- Objetos de recuperación y mejora, con límites y reglas antiabuso.

### 4.5 Decoración y construcción

- Muebles: sillas, bancos, mesas, estanterías, armarios, camas decorativas y mostradores.
- Iluminación: lámparas de pie, colgantes, faroles, candelabros, luces mágicas y luminarias dracónicas.
- Arquitectura: columnas, arcos, barandas, marcos, molduras, tejados, ventanas y puertas temáticas.
- Decoración natural: plantas, flores, macetas, árboles ornamentales, rocas y cristales.
- Decoración monumental: estatuas, tótems, fuentes, obeliscos, altares y monumentos.
- Decoración interior: alfombras, cortinas, cuadros, tapices, vajilla y adornos.
- Variantes visuales por culturas/estilos del mundo sin convertirlas en simples recolores sin identidad.

Los bloques decorativos deben tener colisión, orientación, colocación, rotura y drops definidos. Los elementos puramente visuales deben declararse como tales.

### 4.6 Bloques y objetos interactivos

- Forjas, yunques especializados, hornos y fundiciones.
- Mesas de fabricación, mesas de runas, alquimia, encantamiento y refinado.
- Cofres, almacenes, vitrinas, cajas fuertes y contenedores especiales.
- Altares, santuarios, obeliscos y puntos de pacto.
- Portales permanentes entre mundos y dispositivos de acceso.
- Dispositivos de Grietas temporales; cada Grieta tiene disponibilidad de una hora según el diseño del sistema.
- Estaciones de comercio, tablones de encargos y terminales de mercado.
- Mecanismos, trampas, interruptores, sensores, puertas y dispositivos de redstone compatibles.
- Objetos de transporte, navegación, monturas y puntos de viaje.

Cada interactivo debe documentar dueño de estado, permisos, inventario interno, persistencia, protección contra duplicación, interacción multijugador y comportamiento al romperse.

### 4.7 Elementos de mundos y entidades

- Mundo Celestial: recursos, flora, decoración, materiales y objetos asociados a sus aguas de colores y propiedades curativas.
- Mundo Dracónico: recursos volcánicos, materiales resistentes al calor, decoración y objetos asociados a lava.
- Grietas: materiales y recompensas específicos por nivel/categoría.
- Entidades: drops, materiales, trofeos y objetos vinculados a criaturas; no registrar deidades como mobs si el diseño las reserva para lore/pactos.
- Facciones, culturas y civilizaciones: objetos temáticos y mercancías propias, sin duplicar IDs por cada tienda.

## 5. Propiedad técnica por repositorio

| Dominio | Repositorio propietario previsto | Responsabilidad |
|---|---|---|
| Contratos, IDs, esquema y manifiesto | AETHERIUM-CORE | Convenciones comunes y compatibilidad. |
| Registro de bloques/materiales personalizados | Aetherium-Earthbound (nombre/repositorio debe verificarse) | Bloques, recursos, drops y recetas de materiales. |
| Mundos y recursos por dimensión | AETHERIUM-WORLDS | Generación, distribución, mundos y reglas ambientales. |
| Economía y tienda | AETHERIUM-ECONOMY-AC | Precios, compras, stock, venta y transacciones; no define la existencia del objeto. |
| Interfaz, iconos y presentación | AETHERIUM-VISUALS | Menús, iconos, modelos de UI y presentación de catálogo. |
| Modelos 3D y animaciones | Aetherium-3D | Modelos y animaciones de entidades/equipo cuando corresponda. |
| Entidades y drops | Aetherium-entidades | Criaturas, comportamiento y drops vinculados. |
| Personajes y progresión | AETHERIUM-CHARACTERS | Requisitos y progresión de equipo/habilidades si aplica. |

La lista de repositorios accesibles en la auditoría no mostró un repositorio llamado `Aetherium-Earthbound`. Confirmar su nombre, propietario o acceso antes de asignarle cambios. No escribir en un repositorio distinto por aproximación.

## 6. Campos obligatorios por elemento

Cada registro del catálogo final debe incluir:

- `id`: identificador estable y único.
- `name_es` y `description_es`.
- `type`: material, ore, block, item, equipment, consumable, decorative, interactive, quest o currency-token.
- `status`: uno de los estados definidos arriba.
- `owner_module`: repositorio/módulo responsable.
- `worlds`: mundo(s) donde se obtiene o utiliza.
- `rarity`: común, poco-común, rara, épica, legendaria, mítica o ninguna.
- `functional` y `decorative`.
- `stack_size`, durabilidad y comportamiento de apilado cuando corresponda.
- `acquisition`: minería, drop, receta, comercio, misión, evento u otro.
- `recipe`, `drops`, `tool_requirement` y `smelting` cuando correspondan.
- `economy`: comerciable, precio base, límites y restricciones; nunca inventar precio hasta balancearlo.
- `assets`: textura, modelo, icono y animación.
- `integration`: versiones del plugin/mod/pack que lo registran.
- `tests`: prueba de registro, colocación, uso, receta, drop, persistencia y multijugador según el tipo.

## 7. Reglas de calidad y compatibilidad

1. No reutilizar un ID para otro objeto ni cambiarlo después de publicarlo sin migración.
2. Los IDs personalizados usan minúsculas, números y guiones bajos; namespace `aetherium`.
3. Cada bloque colocado debe guardar su estado correctamente y sobrevivir reinicios.
4. Las recetas deben ser consistentes con las estaciones y herramientas requeridas.
5. Las menas requieren la herramienta mínima definida; los metales y lingotes se refinan mediante horno/alto horno cuando corresponda.
6. La economía valida del lado servidor saldo, precio, cantidad, stock y entrega. El cliente nunca decide el resultado de una compra.
7. El catálogo de la interfaz se genera desde datos del servidor; no mantener listas manuales divergentes en Fabric.
8. Los elementos no comerciables, de misión, únicos o ligados al jugador deben declararse expresamente.
9. Las decoraciones deben ser utilizables y legibles sin sobrecargar el rendimiento del cliente o servidor.
10. Cada versión del catálogo debe incluir cambios, migraciones y pruebas.

## 8. Próxima secuencia de auditoría

- **A1 — Repositorios:** localizar todos los repositorios propietarios y sus ramas activas; resolver el repositorio de Earthbound.
- **A2 — Código:** extraer IDs registrados, recetas, bloques, objetos, loot tables, modelos y texturas existentes.
- **A3 — Conciliación:** comparar lo encontrado con las familias de este documento y asignar estado real a cada registro.
- **A4 — Integración:** comprobar que Economía consume el catálogo de servidor y que VISUALS presenta los mismos IDs.
- **A5 — Pruebas:** compilar y probar registro, crafting, drops, colocación, interacción, persistencia y compras en Paper/Fabric 1.21.4.
- **A6 — Publicación:** actualizar versiones y generar JAR/pack solo después de CI y pruebas verificadas.

## 9. Registro de auditoría inicial

| Componente | Resultado inicial |
|---|---|
| CORE | README y manifiesto de módulos revisados; adecuado para alojar contratos y este inventario. |
| VISUALS 0.40.0 | Existe trabajo de tienda/categorías en una rama de desarrollo; no prueba que todos los objetos estén registrados. |
| ECONOMY 0.10.0 | Hay catálogo de tienda vanilla en desarrollo; no equivale a catálogo completo de contenido. |
| WORLDS | Repositorio identificado; pendiente extracción de bloques, recursos y loot reales. |
| Earthbound | Repositorio no localizado entre los repositorios visibles de la cuenta auditada; requiere confirmar acceso/nombre. |
| Otros módulos | Pendiente inspección de registros, assets y recetas. |

**Conclusión:** este documento establece el inventario y las reglas. El catálogo de elementos realmente existentes seguirá incompleto hasta completar A1–A5. No se declara ningún objeto personalizado como terminado sin evidencia del repositorio y pruebas.
