<!--
SPDX-FileCopyrightText: 2026 UltimateNotes contributors
SPDX-License-Identifier: GPL-3.0-or-later
-->

# 0014 — Estilos Material 3 Expressive

Decisión del mantenedor (2026-12-24): tres estilos (Segmentado, Mosaico y Cartel) elegibles en
Ajustes. Se publican juntos en la 0.1.0-rc.4; Segmentado es el predeterminado.

- **Material 3 1.5.0**, por el BOM de Compose 2026.12.00 (la 1.4.0 no tiene las filas segmentadas ni
  la barra flotante). Ese Compose exige compilar contra Android 37.1: sube `compileSdk`;
  `targetSdk` y `minSdk` no cambian.
- `MaterialShapes` sigue marcada como experimental en la 1.5.0: solo se usa en `FolderBadge.kt`, con
  `@OptIn` local. El resto de la API usada es estable.
- **Insignia de carpeta** (`FolderLook`): forma y color salen de un hash del nombre de la carpeta raíz.
  Igual en todos los dispositivos y sin guardar nada, porque la API no tiene dónde. La fórmula está
  fijada por un test: cambiarla repintaría las carpetas de todo el mundo.
- **Paleta sin colores del fondo**: se definen todos los roles. Antes solo tres, y el resto caía en el
  morado de Material.
- Fuente del sistema: no se añade ninguna al APK.
- El estilo se guarda también en el backup cifrado; las copias anteriores se restauran como Segmentado.
- Mosaico y las tarjetas fijadas de Cartel no tienen gestos de deslizar: favorito y borrar están en la
  barra de selección y en las acciones de accesibilidad.
- **Kotlin 2.5 con lenguaje 2.4**: Lint exige el compilador nuevo, pero con el lenguaje 2.5 Kover 0.9.11
  cuenta como no cubierta la rama inalcanzable de cada `when` exhaustivo (Kotlin/kotlinx-kover#845) y
  Hilt 2.61 no lee sus metadatos. Se quita `languageVersion` cuando ambos lo soporten.
