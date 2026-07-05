# Modrinth helper

<!-- tags: tools, modrinth, api, mods, versions, collections, mc-1.21.1, neoforge -->

Локальный помощник для read-only работы с Modrinth API из мастерской `dsds`.

Токен не хранится в этой папке. Скрипт читает `MODRINTH_TOKEN` из переменных окружения процесса или пользователя.

Примеры:

```powershell
.\_work\tools\modrinth\modrinth_api.ps1 -Action me
.\_work\tools\modrinth\modrinth_api.ps1 -Action search -Query sodium -Limit 5
.\_work\tools\modrinth\modrinth_api.ps1 -Action project -Project sodium
.\_work\tools\modrinth\modrinth_api.ps1 -Action versions -Project sodium -GameVersions 1.21.1 -Loaders neoforge
.\_work\tools\modrinth\modrinth_api.ps1 -Action dependencies -Project sodium
.\_work\tools\modrinth\modrinth_api.ps1 -Action user-projects
.\_work\tools\modrinth\modrinth_api.ps1 -Action followed
```

Для установки модов в текущий инстанс сначала сверяй:

- Minecraft `1.21.1`;
- loader `neoforge`;
- `client_side` / `server_side`;
- зависимости проекта и конкретной версии;
- `date_modified`, `date_published`, `version_type` и имя файла;
- дубликаты и уже отключённые `.disabled` jar в `minecraft\mods`.

## Version sort bridge

Для пересборки локальных папок-каталогов и Modrinth collections по всем `Followed projects` аккаунта:

```powershell
$env:MODRINTH_TOKEN = [Environment]::GetEnvironmentVariable('MODRINTH_TOKEN','User')
python C:\Users\godbless\Desktop\dsds\_work\tools\modrinth\sort_followed_projects.py
```

Результат:

```text
C:\Users\godbless\Desktop\dsds\_work\mods\modrinth_followed_version_sort
```

Главный список followed projects для `1.21.1`:

```text
C:\Users\godbless\Desktop\dsds\_work\mods\modrinth_followed_version_sort\MODS_1.21.1.md
```

Для пересборки локальных папок-каталогов и Modrinth collections по активным jar текущего инстанса:

```powershell
$env:MODRINTH_TOKEN = [Environment]::GetEnvironmentVariable('MODRINTH_TOKEN','User')
python C:\Users\godbless\Desktop\dsds\_work\tools\modrinth\sort_instance_mods.py
```

Результат:

```text
C:\Users\godbless\Desktop\dsds\_work\mods\modrinth_version_sort
```

Главный список для `1.21.1`:

```text
C:\Users\godbless\Desktop\dsds\_work\mods\modrinth_version_sort\MODS_1.21.1.md
```
