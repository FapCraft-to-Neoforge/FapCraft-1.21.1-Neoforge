# FapCraft CHM (`sexmod`) — Порт на Minecraft 1.21.1 NeoForge

Полноценный порт мода **FapCraft / Jenny Mod** (`mod_id = sexmod`, пакет `com.chm.sexmod`) на **Minecraft 1.21.1 + NeoForge 21.1.267 + GeckoLib 4.9.3**, оптимизированный под тяжёлый выделенный сервер (450+ модов) и клиентский рендер с **Iris + Sodium**.

---

## Основные возможности

- **11 персонажей** с оригинальными и кастомными моделями, текстурами, звуками и анимациями:
  `Jenny`, `Ellie`, `Bia`, `Bee`, `Allie`, `Luna` (`cat`), `Slime`, `Galath`, `Manglelie`, `Kobold`, `Goblin`.
- **255 кастомных скинов** (`skins_extra.json`) + **50 стоковых** (`GirlSkins.java`), все `255/255` имеют собственную `64×64` текстуру руки от первого лица (`hand.png`).
- **281 кастомная сцена** (`actions_extra.json`) с фильтрацией и сортировкой по совместимости скелета (`ActionScreen.java`): родные сцены скина поднимаются наверх с меткой `★ `.
- **Поддержка ресурспаков 1.12.2 / 1.21.1** (`GeoRepair`, `AnimationRepair`, `FileLoaderMixin`) — автоматический ремонт устаревших `.geo.json` и `.animation.json` при загрузке ресурсов, чтобы сглаженные модели не выглядели «квадратными» в GeckoLib 4.
- **Совместимость с Iris / Sodium**:
  - `RenderType.entityCutoutNoCull` во всех рендерерах (устранение белых швов и прозрачных дыр на `4096×4096` текстурах).
  - `IrisCompat` (определение shadow pass без compile-time зависимости от Iris) — пропуск тяжёлых проходов в shadow pass.
  - 16-слотовый LRU-кэш текстур (`SkinPrefetcher`) с явным освобождением нативной памяти и плоский кэш костей (`MODEL_BONE_CACHE`).
- **Броня и инвентарь**: проекция ванильной и модовой брони (`GirlArmorHelper`) и per-slot кнопки `8×8` px в `GirlInventoryScreen` для скрытия/показа 3D-рендера брони.
- **Совместимость с выделенным сервером**: строгое разделение клиентских (`client/`, `mixin/`) и серверных/общих классов, компактные сетевые пакеты (`ModPayloads`), безопасная генерация структур (`SafeJigsawStructure`).

---

## Стек и сборка

- **Minecraft:** `1.21.1`
- **NeoForge:** `21.1.267`
- **GeckoLib:** `4.9.3`
- **Java:** `21`

Сборка JAR:

```powershell
.\gradlew.bat jar --no-daemon --console=plain
```

Готовый файл появится в `build/libs/sexmod-chm-<version>.jar`.

---

## Исходные ресурспаки

Отсортированные исходные ресурспаки скинов и анимаций вынесены в отдельный репозиторий:
[FapCraft-to-Neoforge/SourceResourcepacks](https://github.com/FapCraft-to-Neoforge/SourceResourcepacks)
