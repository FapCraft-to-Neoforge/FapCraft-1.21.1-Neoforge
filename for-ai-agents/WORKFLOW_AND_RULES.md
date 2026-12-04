# Правила работы с репозиторием (для ИИ-агентов и разработчиков)

## 1. Экономия токенов и квоты
- **ЗАПРЕЩЕНО** читать целиком через `read_file` большие файлы:
  - `src/main/resources/assets/sexmod/skins_extra.json`
  - `src/main/resources/assets/sexmod/actions_extra.json`
  - `*.animation.json`, `*.geo.json`
  - Логи (`latest.log`), краш-репорты и отчёты профайлера `spark`
- Для их анализа и редактирования **всегда** используйте короткие Python-скрипты (временные `.py` скрипты удаляйте после завершения задачи).
- При анализе логов фильтруйте строки по `ERROR`, `FATAL`, `Exception`, `com.chm.sexmod`.

## 2. Версионирование, коммиты и сборка
- Перед релизом:
  1. Поднять `mod_version` в `gradle.properties` (формат `0.1.6.X`).
  2. Добавить запись об изменениях в `CHANGELOG.md`.
- Сборка JAR (без запуска клиента/сервера):
  ```bash
  ./gradlew jar --no-daemon --console-plain
  ```
  (На Windows: `.\gradlew.bat jar --no-daemon --console-plain`).
- Коммиты:
  - Не коммитить `build/`, `.gradle/`, `run/`, `logs/`, `*.log`, `*.bak` (проверяйте `.gitignore`).
  - Использовать понятные сообщения коммитов в едином стиле (например: `fix(render): ...`, `feat(skins): ...`, `chore: bump version to 0.1.6.X`).

## 3. Импорт скинов и анимаций из ресурспаков
- Исходные отсортированные ресурспаки находятся в отдельном репозитории:
  **https://github.com/FapCraft-to-Neoforge/SourceResourcepacks**
- **При добавлении скинов (`skins_extra.json`):**
  - Проверять наличие `dressed` / `nude` `.geo.json` и `4096×4096` текстуры (не сжимать!).
  - У каждого скина должна быть своя `64×64` текстура руки `hand.png` (если её нет — генерировать из UV правой руки).
  - Не добавлять дубликаты и фейковые скины (readme/пустышки).
- **При добавлении анимаций (`actions_extra.json`):**
  - Клипы импортируются с префиксом `p<N>_` в `assets/sexmod/animations/<char>/<char>.animation.json` (для Luna — `cat`).
  - Проверять наличие всех стадий сцены, звуковых кейфреймов (`sound_effects`: `becomeNude`/`dress`/`undress`) и совместимость костей с моделью персонажа.
  - Устаревшие JSON эпохи 1.12.2 / GeckoLib 3 автоматически чинятся через `GeoRepair` и `AnimationRepair` (`FileLoaderMixin`).
