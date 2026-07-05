#!/usr/bin/env python3
"""
Modrinth — создание коллекции "1.21.1 и выше"
из отслеживаемых проектов.
"""

import sys
import time
import requests
import urllib3
from packaging.version import Version

urllib3.disable_warnings(urllib3.exceptions.InsecureRequestWarning)

BASE_URL        = "https://api.modrinth.com/v2"
MIN_VERSION_STR = "1.21.1"
COLLECTION_NAME = "1.21.1 и выше"
COLLECTION_DESC = "Моды, поддерживающие Minecraft 1.21.1 и выше"
MIN_VERSION     = Version(MIN_VERSION_STR)


def make_headers(token: str) -> dict:
    return {
        "Authorization": token,
        "User-Agent":    "modrinth-filter-script/1.0 (personal use)",
    }


def get_current_user(headers: dict) -> dict:
    r = requests.get(f"{BASE_URL}/user", headers=headers, verify=False)
    r.raise_for_status()
    return r.json()


def get_followed_projects(username: str, headers: dict) -> list:
    r = requests.get(f"{BASE_URL}/user/{username}/follows", headers=headers, verify=False)
    r.raise_for_status()
    return r.json()


def project_supports_min_version(project_id: str, headers: dict) -> bool:
    r = requests.get(
        f"{BASE_URL}/project/{project_id}/version",
        headers=headers,
        verify=False,
    )
    if r.status_code != 200:
        return False

    for ver_obj in r.json():
        for gv in ver_obj.get("game_versions", []):
            try:
                if Version(gv) >= MIN_VERSION:
                    return True
            except Exception:
                continue
    return False


def create_collection(name: str, description: str, project_ids: list, headers: dict) -> dict:
    payload = {
        "name":        name,
        "description": description,
        "projects":    project_ids,
    }
    # Коллекции доступны только в v3 API
    r = requests.post("https://api.modrinth.com/v3/collection", headers=headers, json=payload, verify=False)
    r.raise_for_status()
    return r.json()


def main():
    # 1. Ввод токена
    print("=" * 55)
    print("  Modrinth -> коллекция «1.21.1 и выше»")
    print("=" * 55)
    print("Где взять токен: modrinth.com -> Settings -> Account -> API tokens")
    print()
    token = input("Введи API токен: ").strip()

    if not token:
        print("❌  Токен не введён. Выход.")
        sys.exit(1)

    headers = make_headers(token)

    # 2. Авторизация
    print("\n🔑  Проверяем токен...")
    try:
        user = get_current_user(headers)
    except requests.HTTPError as e:
        print(f"❌  Ошибка авторизации ({e.response.status_code})")
        print(f"    Ответ сервера: {e.response.text}")
        sys.exit(1)

    username = user["username"]
    print(f"✅  Авторизован как: {username}\n")

    # 3. Отслеживаемые проекты
    print("📦  Загружаем отслеживаемые проекты...")
    followed = get_followed_projects(username, headers)
    total = len(followed)
    print(f"    Найдено: {total} проектов\n")

    if total == 0:
        print("⚠️  Нет отслеживаемых проектов. Выход.")
        sys.exit(0)

    # 4. Фильтрация
    print(f"🔍  Проверяем поддержку {MIN_VERSION_STR}+...\n")
    compatible_ids = []
    incompatible   = []

    for i, project in enumerate(followed, 1):
        pid   = project["id"]
        title = project.get("title", pid)

        print(f"  [{i:>3}/{total}] {title}", end=" ... ", flush=True)

        if project_supports_min_version(pid, headers):
            compatible_ids.append(pid)
            print("✅")
        else:
            incompatible.append(title)
            print("⛔")

        time.sleep(0.3)

    # 5. Итог
    print(f"\n📊  Совместимо с {MIN_VERSION_STR}+: {len(compatible_ids)} / {total}")

    if not compatible_ids:
        print("⚠️  Ни один мод не подошёл. Коллекция не создана.")
        sys.exit(0)

    # 6. Создаём коллекцию
    print(f"\n🗂️  Создаём коллекцию «{COLLECTION_NAME}»...")
    try:
        collection = create_collection(COLLECTION_NAME, COLLECTION_DESC, compatible_ids, headers)
    except requests.HTTPError as e:
        print(f"❌  Не удалось создать коллекцию ({e.response.status_code})")
        print(f"    Ответ сервера: {e.response.text}")
        if e.response.status_code in (401, 403):
            print("    ⚠️  Убедись, что у токена есть скоуп 'Write collections' (CREATE_COLLECTIONS)")
        sys.exit(1)

    cid = collection.get("id", "???")
    print(f"✅  Коллекция создана!")
    print(f"    URL: https://modrinth.com/collection/{cid}")
    print(f"    Модов в коллекции: {len(compatible_ids)}")

    if incompatible:
        print(f"\n⛔  Не попали в коллекцию ({len(incompatible)} шт.):")
        for name in incompatible:
            print(f"    - {name}")


if __name__ == "__main__":
    main()
