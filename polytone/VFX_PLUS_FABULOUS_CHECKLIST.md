# VFX+ Fabulous checklist

<!-- tags: checklist, polytone, resourcepack, vfx, fabulous, particles, shaders, visual-effects -->

Шпаргалка перед тем, как вычленять отдельную фичу из Visual Effects Plus в отдельный Polytone-ресурспак.

## Главная идея

В `Fancy` многие Polytone-частицы прощают нестандартные render type'ы. В `Fabulous` часть прозрачных слоев Minecraft рендерится в отдельные target'ы, поэтому custom particles, glow-слои и additive-прозрачность могут исчезать или попадать в post shader'ы вроде White Outline Shader.

## Перед сборкой отдельной фичи

1. Найди все `custom_particles`, `particle_emitters`, `environment`, `biome_modifiers`, `colormaps`, `lightmaps`, sounds и textures, которые реально нужны фиче.
2. Проверь все `render_type` у видимых частиц.
3. Для Fabulous-safe варианта предпочитай `translucent`.
4. С подозрением относись к `additive_translucent`: в Fabulous он может не отображаться или попадать не в тот слой.
5. Если у фичи есть отдельный glow/ambient-слой, сначала пробуй сделать glow тоже `translucent`, уменьшить размер и поднять alpha вместо additive-свечения.
6. Проверь `lit` и `light_level`: если частица все еще пропадает в Fabulous, сделай тестовую версию без искусственного света.
7. Проверь `sound_emitters`: не оставляй звуки из другой версии Minecraft, например 1.21.5+ ID в паке для 1.21.1.
8. Проверь `chance`, `biomes`, `weather`, `day_time`, `height`, `dimension` и block predicates, чтобы не принять плохие условия спавна за поломку рендера.
9. Для модовых биомов добавляй namespace явно, если фича должна работать не только в ванильных биомах.
10. Если эффект должен быть совместим с White Outline Shader, не делай больших полупрозрачных glow-плашек: outline shader может увидеть их как объект с краем.

## Быстрый тест после сборки

1. Включи только нужный split-pack и минимальный набор зависимостей.
2. Проверь в `Fancy`.
3. Проверь в `Fabulous`.
4. Проверь с White Outline Shader.
5. Проверь ночь/день, дождь/без дождя и 2-3 подходящих биома.
6. Если в `Fancy` работает, а в `Fabulous` нет, первым делом меняй `additive_translucent` на `translucent`.

## Что считать хорошим компромиссом

- Лучше чуть менее неоновый эффект, который стабильно работает в `Fabulous`, чем красивый additive glow, который полностью исчезает.
- Для split-pack'ов держи фичу маленькой: меньше файлов, меньше пересечений, проще отключать.
- Если правка требует custom framebuffer/post chain через Polytone 1.21.1 и начинает давать черный экран, это уже почти mod-side проблема, а не обычная ресурспаковая настройка.

## Проверенный пример

Светлячки VFX+ заработали в `Fabulous`, когда:

- `firefly.json` и `firefly_glow.json` были переведены с `additive_translucent` на `translucent`;
- alpha/size были слегка усилены;
- звук `minecraft:block.firefly_bush.idle` был убран для совместимости с 1.21.1.
