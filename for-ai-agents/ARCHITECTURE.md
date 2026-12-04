# Архитектура и критические инварианты (`FapCraft 1.21.1 NeoForge`)

- **Mod ID:** `sexmod` (пакет `com.chm.sexmod`) — **не менять**, иначе старые ресурспаки не смогут подменять модели и текстуры.
- **Стек:** Minecraft `1.21.1` | NeoForge `21.1.267` | GeckoLib `4.9.3` | Java `21` | Iris / Sodium.

## Критические правила (не ломать!)

1. **Текстуры `4096×4096`:**
   - Кастомные скины используют несжатые HD-текстуры `4096×4096` (`assets/sexmod/skins/**`).
   - **НИКОГДА не сжимать** `4096×4096` текстуры через `BILINEAR`/`LANCZOS` — это размывает альфа-границы и вызывает белые швы и прозрачные дыры под Iris.
   - Каждый кастомный скин в `skins_extra.json` обязан иметь собственную `64×64` текстуру руки от первого лица (`hand.png`).
2. **Рендер под Iris / Sodium (`GirlRenderer`, `PartnerSkinLayer`, `AlliesLampRenderer`):**
   - Использовать `RenderType.entityCutoutNoCull(texture)`.
   - Сохранять `MODEL_BONE_CACHE` и `showRecursively(entry.bone)` в `GirlRenderer.java`, а также пропуск тяжёлых проходов при `IrisCompat.isRenderingShadowPass()`.
3. **Память (`SkinPrefetcher.java`):**
   - Сохранять 16-слотовый LRU-кэш (`LRU_SKINS`) с явным `TextureManager.release(...)` при вытеснении и предзагрузку только `±1` соседа (защита от `NativeImage.read: Out of memory`).
4. **Броня (`GirlArmorHelper.java`, `GirlInventoryScreen.java`):**
   - Не увеличивать `inflate` сверх минимального (`0.010F` для `HEAD`, `0.012F` для остальных слотов, cap `1.08F`).
   - Сохранять `ArmorHideMask` (`SynchedEntityData` + NBT) и кнопки `8×8` px скрытия 3D-рендера брони.
5. **Одежда (`GirlModel.java`):**
   - При `!entity.inScene()` обязательно вызывать `resetBoneScaleAndVisibility(...)` для `boobs`, `boobsSlime`, `upperBody`, `dress`, `lunaOutfit`, `detachedChestOutfit`.
6. **Сцены и анимации (`ActionScreen.java`, `AnimationIndex.java`):**
   - Фильтр сцен по совместимости скелета (`>= 60%` анимируемых костей + ключевые кости тела), родные сцены скина поднимаются вверх с меткой `★ `.
   - Для **Luna** используется папка `animations/cat/cat.animation.json`.
7. **Выделенный сервер:**
   - Клиентские классы должны лежать **только** в `client/` и `mixin/`.
   - В общих/серверных классах (`GirlEntity`, `ModPayloads`, `GirlSkins`, `GirlActions` и др.) **запрещены** импорты `net.minecraft.client`, `com.mojang.blaze3d`, `com.chm.sexmod.client`.
