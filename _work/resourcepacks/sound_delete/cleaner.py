import json
import os

# Пути к файлам внутри ресурспака
SOUNDS_JSON_PATH = os.path.join("assets", "minecraft", "sounds.json")
SOUNDS_DIR = os.path.join("assets", "minecraft", "sounds")

def clean_sounds_json():
    if not os.path.exists(SOUNDS_JSON_PATH):
        print(f"Ошибка: Файл {SOUNDS_JSON_PATH} не найден!")
        return

    # Загружаем текущий sounds.json
    with open(SOUNDS_JSON_PATH, 'r', encoding='utf-8') as f:
        try:
            data = json.load(f)
        except json.JSONDecodeError:
            print("Ошибка: sounds.json сломан (ошибка синтаксиса).")
            return

    events_to_delete = []
    removed_sounds_count = 0

    # Проходимся по всем звуковым событиям
    for event_name, event_data in data.items():
        if "sounds" in event_data:
            valid_sounds = []
            
            # Проверяем каждый звук в событии
            for sound in event_data["sounds"]:
                # Звук может быть записан просто строкой или объектом (словарем)
                if isinstance(sound, str):
                    sound_path = sound
                else:
                    sound_path = sound.get("name", "")
                
                # Формируем полный путь к .ogg файлу
                full_path = os.path.join(SOUNDS_DIR, f"{sound_path}.ogg")
                
                # Если файл реально существует, оставляем его
                if os.path.exists(full_path):
                    valid_sounds.append(sound)
                else:
                    print(f"[-] Удалена ссылка на отсутствующий файл: {sound_path}.ogg (из {event_name})")
                    removed_sounds_count += 1
            
            # Обновляем список звуков для события
            event_data["sounds"] = valid_sounds
            
            # Если рабочих звуков в событии не осталось вообще — помечаем блок на полное удаление
            if not valid_sounds:
                events_to_delete.append(event_name)

    # Удаляем пустые блоки, чтобы вернулся ванильный звук
    for event in events_to_delete:
        print(f"[!] Удален весь пустой блок ивента: {event}")
        del data[event]

    # Сохраняем почищенный файл обратно
    with open(SOUNDS_JSON_PATH, 'w', encoding='utf-8') as f:
        json.dump(data, f, indent=2, ensure_ascii=False)

    print("\n" + "="*40)
    print(f"Готово! Удалено мертвых ссылок: {removed_sounds_count}")
    print(f"Полностью очищено блоков событий: {len(events_to_delete)}")
    print("="*40)

if __name__ == "__main__":
    clean_sounds_json()