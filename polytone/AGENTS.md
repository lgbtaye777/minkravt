# AGENTS.md

<!-- tags: workspace-rules, polytone, resourcepack, visual-effects, mc-1.21.1 -->

Инструкции для работы с этой папкой Polytone/resourcepack. Область действия: весь каталог
`C:\Users\godbless\Desktop\dsds\polytone`, если более вложенный `AGENTS.md` не говорит иначе.

## Главная цель

Помогать собирать, править и проверять ресурспаки для Polytone. По умолчанию считать рабочим
ресурспаком папку `целевой мод`; исходники Polytone и wiki использовать как справочник, а не как
место для правок.

Пиши пользователю по-русски, если он сам не попросил другой язык.

## Карта папок

- `целевой мод/` - текущий целевой ресурспак. Править в первую очередь здесь.
- `сюда кладем что в итоге получилось/` - складывать финальные zip-архивы и готовые артефакты.
- `probe_*_build/` - временные или исследовательские пробники. Можно использовать как примеры,
  но не считать их финальным результатом.
- `_mc_1.21.1_shader_examples/` - ванильные примеры post/core shader-структуры для Minecraft 1.21.1.
- `VFX_PLUS_FABULOUS_CHECKLIST.md` - шпаргалка перед вычленением фич из Visual Effects Plus,
  особенно если split-pack должен работать в пресете графики Fabulous.
- `polytone-docs/` - локальный индекс и копия документации. Начинай с `polytone-docs/INDEX.md`.
- `polytone-wiki/` - локальное зеркало wiki Polytone.
- `polytone-1.21.1-current-inspect/` - снимок исходников и sample pack для 1.21.1.
- `polytone-1.21.10-current-inspect/` - снимок для 1.21.10.
- `polytone-1.21.11-current-inspect/` - самый свежий inspect-снимок в этой папке; там есть
  `Shaders.md`, `polytone_sample_pack/` и актуальные менеджеры Polytone.
- `polytone-1.21-3.8.1-neoforge/` - исходники релизного тега `1.21-3.8.1`.

## Как искать правду

1. Сначала открой `polytone-docs/INDEX.md`, затем нужную страницу из `polytone-docs/wiki/`.
2. Если документация неясна, смотри sample pack той версии Minecraft/Polytone, под которую делается
   ресурспак.
3. Если документация и sample pack расходятся, смотри код менеджера/codec в соответствующем
   `polytone-*-current-inspect/common/src/main/java/.../content/...`.
4. Для работы с исходниками самого мода внутри `polytone-*` учитывай вложенные инструкции
   `.junie/AGENTS.md`; они про Java, Mixin и IDE-навигацию. Для обычной правки ресурспаков они не
   обязательны.

## Polytone ресурспаки

- Не переименовывай namespace без явной причины. В текущем паке используется `sunbathing`.
- Перед вычленением фич из Visual Effects Plus открой `VFX_PLUS_FABULOUS_CHECKLIST.md`.
  Для Fabulous-safe частиц первым делом проверяй `render_type`, glow-слои, `lit`, `light_level`,
  условия спавна и звуки из несовпадающих версий Minecraft.
- В zip на верхнем уровне должны лежать `pack.mcmeta`, `pack.png` при наличии и `assets/`.
  Не заворачивай их в дополнительную папку.
- Для JSON сохраняй валидный синтаксис и не добавляй комментарии.
- Для `pack.mcmeta` учитывай `pack_format`, `min_format`, `max_format` под целевую версию Minecraft.
- Будь осторожен с кодировкой: в файлах могут быть русские строки и цветовые коды Minecraft.
  Сохраняй UTF-8 и не превращай текст в mojibake.
- Если создаешь финальный архив, клади его в `сюда кладем что в итоге получилось/` с понятным именем
  и версией/назначением.

## Post Shaders / Post Chains

Для custom post shader обычно нужны три части:

- Polytone activator: `assets/<namespace>/polytone/post_chains/*.json` в новых версиях.
- Vanilla post chain: `assets/<namespace>/post_effect/*.json`.
- GLSL shader: `assets/<namespace>/shaders/post/*.fsh` и при необходимости связанные shader-файлы.

Важный нюанс по версиям:

- В `polytone-1.21.1-current-inspect` и `polytone-1.21-3.8.1-neoforge` менеджер называется
  `PostShadersManager` и читает `polytone/post_shaders`.
- В `polytone-1.21.11-current-inspect` wiki предпочитает `polytone/post_chains`, а код
  `PostChainsManager` принимает и `post_chains`, и старый `post_shaders`.
- Поэтому не меняй `post_shaders` на `post_chains` механически. Сначала уточни целевую версию или
  проверь соответствующий inspect-снимок.

При проверке post shader:

- `post_chain` в Polytone activator должен совпадать с vanilla chain id.
- `fragment_shader` и `vertex_shader` в `post_effect/*.json` должны ссылаться на реальные shader ids.
- Имена sampler/uniform в JSON должны совпадать с GLSL (`InSampler`, `InDepthSampler`, UBO-блоки).
- Для `PolyGlobals` порядок полей важен: `PolyProjMat`, `PolyModelViewMat`, `PolySunAngle`,
  `PolyDayTime`. Можно объявлять только начальные поля, но нельзя менять порядок или пропускать
  поле посередине.
- `expression_uniforms` вычисляются каждый кадр; используй их только там, где реально нужна
  покадровая динамика.

## Проверки перед отдачей

- Убедись, что JSON-файлы парсятся.
- Проверь, что пути ресурсов совпадают с id в JSON.
- Если собирался zip, проверь, что в архиве нет лишней верхней папки.
- Если менялся shader, проверь хотя бы структуру chain/pass/sampler и наличие всех файлов.
- Не удаляй probe-сборки, исходники или готовые zip без прямой просьбы пользователя.

## Стиль работы

- Для поиска по локальным файлам используй `rg`, когда он доступен.
- Не правь исходники Polytone, wiki-снимки или probe-папки, если задача явно про `целевой мод`.
- Сравнивай разные версии Polytone, когда поведение зависит от 1.21.1/1.21.10/1.21.11.
- Предпочитай локальную документацию и локальные исходники интернету. В интернет ходи только если
  пользователь просит свежую информацию или локальных данных не хватает.
