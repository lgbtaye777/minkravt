# AtmosphericA 1.0.0: индекс документации

<!-- tags: notes, mod:atmospherics, atmospherics, config, fog, weather, sky, client, neoforge, mc-1.21.1 -->

Эта документация собрана по декомпилированному `atmospherica-1.0.0.jar`, потому что публичного репозитория или вики у мода нет.

## Что лежит в проекте

- `../_analysis/decompiled/` - читаемый Java-код, полученный из `.jar` через CFR 0.152.
- `../_analysis/jar/` - распакованные ресурсы и метаданные `.jar`.
- `SPECIFICATION_RU.md` - техническая спецификация поведения мода.
- `WIKI_RU.md` - пользовательская вики: установка, меню, настройки, советы.
- `CONFIG_SCHEMA_RU.md` - формат `config/atmospherica.json`, поля, диапазоны, пример.
- `REVERSE_ENGINEERING_NOTES_RU.md` - заметки по декомпиляции, mixin-точкам и рискам совместимости.
- `TROUBLESHOOTING_RU.md` - известные проблемы, включая skybox/солнце/луну/звёзды в пещерах.

## Краткое резюме

AtmosphericA - клиентский NeoForge-мод для Minecraft 1.21.1. Он добавляет меню по клавише `B`, где игрок настраивает туман, цвет неба, ночной профиль, погодные профили и звёзды. Настройки сохраняются локально в `config/atmospherica.json` и применяются на клиенте, без серверной логики.

Подтверждённые зависимости из `.jar`:

- Minecraft: `1.21.1`
- NeoForge: `21.1.202+`
- Java: `21`
- Mod ID: `atmospherica`
- Display name: `AtmosphericA`
- Автор: `Beash`
