# История изменений FapCraft CHM (NeoForge 1.21.1)

Формат версий: `A.B.C.D`
- `A` — стадия проекта (`0` — порт/разработка, `1` — релиз)
- `B` — крупное обновление
- `C` — обычное обновление с новым функционалом
- `D` — фикс багов и мелкие правки

---

## [0.1.6.88] — 2026-12-04
### [FIXED]
- **Подгонка компактного положения 3D-руки в правом нижнем углу ([GirlRenderer.java](src/main/java/com/chm/sexmod/client/GirlRenderer.java))**:
  - Уменьшен подъём вверх (`XP 92°` вместо `106°`) и поворот влево (`YP 10°`), позиция `(+0.80F, -0.56F, -0.48F)` — рука сидит компактнее и ближе к классической ванильной руке.

## [0.1.6.87] — 2026-12-04
### [FIXED]
- **Чистое позиционирование 3D-руки от первого лица в пространстве камеры ([GirlRenderer.java](src/main/java/com/chm/sexmod/client/GirlRenderer.java))**:
  - 3D-рука позиционируется напрямую в правом нижнем углу экрана (`+0.82F, -0.60F, -0.42F`, `YP 12°`, `XP 106°`, `YP 18°`) с анимацией взмаха и доставания, без цепочки трансформаций `PlayerModel` / `XP(180°)`.

## [0.1.6.86] — 2026-12-04
### [FIXED]
- **Возвращена точная ванильная позиция 3D-руки от первого лица в [GirlRenderer.java](src/main/java/com/chm/sexmod/client/GirlRenderer.java)**:
  - Восстановлена матрица `ItemInHandRenderer` с точным смещением плеча `PlayerRenderer` (`-0.293F, 0.117F, 0.0F` + `XP(180°)`), чтобы 3D-рука располагалась 1-в-1 с ванильной рукой игрока.
  - Сохранены равномерное масштабирование (`uniformScale`) для пропорций 3D-элементов (рукава, браслеты, когти) и сброс `restoreArmBoneFromSnapshot(armBone)` в `finally`.

## [0.1.6.85] — 2026-12-04
### [FIXED]
- **Улучшен и очищен 3D-рендер руки от первого лица в [GirlRenderer.java](src/main/java/com/chm/sexmod/client/GirlRenderer.java)**:
  - Убран ванильный разворот `XP(180°)` и смещения `PlayerModel` перед `render3dArmFromModel(...)` (который зеркалил ось `Z`); 3D-рука позиционируется напрямую с сохранением анимации взмаха/доставания.
  - Пропорциональное (равномерное) масштабирование по длине руки (`uniformScale`) вместо раздельного `normXZ`/`normY` — 3D-элементы руки (рукава, браслеты, когти, перчатки) больше не сплющиваются на широких или узких моделях.
  - Добавлен сброс `restoreArmBoneFromSnapshot(armBone)` в `finally`, чтобы рендер руки не оставлял изменённые кости на общей `BakedGeoModel`.
- **Удалён ошибочный скин `ext_1_0_pokeball` (`Pokeball`) у `Allie` из [skins_extra.json](src/main/resources/assets/sexmod/skins_extra.json)** (`370 -> 369` скинов — это был HUD-пак с текстурой `256×256` и `model: null`).

## [0.1.6.84] — 2026-12-04
### [CHANGED]
- **Чистка репозитория и оптимизация кэша анимаций**:
  - Удалена устаревшая папка `tools/` с одноразовыми скриптами и неиспользуемый класс `AgeGateScreen.java`.
  - В `AnimationIndex.java` кэш `CACHE` переведён на `ConcurrentHashMap` (убрана блокировка `synchronized` на каждом вызове `AnimationIndex.get(...)`).

## [0.1.6.83] — 2026-12-03
### [FIXED]
- **Учёт `GeoCube.pivot()` и `GeoCube.rotation()` при измерении 3D-руки от первого лица в [GirlRenderer.java](src/main/java/com/chm/sexmod/client/GirlRenderer.java)**:
  - В `collectTransformedArmVertices(...)` добавлено применение локальной матрицы куба (`cube.pivot() / 16`, `rotateZ/Y/X(cube.rotation())`), как в `RenderUtil.rotateMatrixAroundCube(...)` GeckoLib.
  - Устранено расхождение между измеренными и рендерящимися координатами у скинов с компенсирующим поворотом куба `lowerArmR` (`+140°` на кубе при `-140°` на кости — Дженни, Крипер-Дженни и др.), из-за которого рука вытягивалась и сужалась.

## [0.1.6.82] — 2026-12-03
### [FIXED]
- **Уточнён расчёт толщины и длины 3D-руки от первого лица в [GirlRenderer.java](src/main/java/com/chm/sexmod/client/GirlRenderer.java)**:
  - В `computeTransformedArmMetrics(...)` ширина и длина руки теперь измеряются по выровненному на `(0, -1, 0)` bounding-box (`((maxX - minX) + (maxZ - minZ)) * 0.5F` и `maxY - minY`) вместо радиуса диагонали `maxPerp * 1.414`, из-за которого рука занижалась по толщине до `0.55F` и выглядела слишком тонкой и вытянутой.

## [0.1.6.81] — 2026-12-03
### [FIXED]
- **Исправлено кривое положение и пропадание 3D-руки от первого лица при смене облика в [GirlRenderer.java](src/main/java/com/chm/sexmod/client/GirlRenderer.java)**:
  - Перенесена базовая ванильная трансформация руки от первого лица (`YP 45°`, `ZP 120°`, `XP 200°`, `YP -135°`) в `renderFirstPersonArm(...)` для 3D-руки и `FIRST_PERSON_HAND` (исправлен лишний сдвиг `1.0F + equipProgress` в fallback-ветке).
  - Добавлен расчёт реальных трансформированных вершин (`computeTransformedArmMetrics` с `Matrix4f` по иерархии `armR`/`lowerArmR` с учётом `InitialSnapshot`, исключением посторонних пропсов/оружия/брони) и выравнивание оси плечо→кисть на `(0, -1, 0)` через `Quaternionf.rotationTo(...)`, что устраняет уход предплечья за камеру и перекос у моделей с поворотами локтя (`-140°`/`167.5°`).
  - Расширен поиск кости руки в `findFirstPersonArmBone(...)` (`armR`, `NewArmR`, `RightArm` и др. с проверкой наличия видимых кубов `hasVisibleArmCubes`).

## [0.1.6.80] — 2026-12-03
### [FIXED]
- **Автонормализация размеров 3D-руки для всех моделей в [GirlRenderer.java](src/main/java/com/chm/sexmod/client/GirlRenderer.java)**:
  - По реальному bounding-box `armR` (`armW`, `armH`) рука каждого персонажа/скина автоматически приводится к единому размеру (`0.25 × 0.72`) и устанавливается в правый нижний угол экрана (`+0.58F, -0.49F, -0.28F`, `XP 86°`, `YP 10°`, `ZP 5°`).

## [0.1.6.79] — 2026-12-03
### [FIXED]
- **Средняя подстройка 3D-руки между `0.1.6.77` и `0.1.6.78` ([GirlRenderer.java](src/main/java/com/chm/sexmod/client/GirlRenderer.java))**:
  - Выставлены параметры `(+0.62F, -0.51F, -0.25F)`, `YP(10°)`, `ZP(5°)`, `XP(84°)`, `scale(1.22F, 0.82F, 1.22F)`, чтобы рука находилась ровно в правом нижнем углу экрана.

## [0.1.6.78] — 2026-12-03
### [FIXED]
- **Подгонка компактного положения 3D-руки в правом нижнем углу ([GirlRenderer.java](src/main/java/com/chm/sexmod/client/GirlRenderer.java))**:
  - Рука сдвинута правее и ближе к камере (`+0.68F, -0.58F, -0.16F`), уменьшен поворот влево (`YP 4°`, `ZP 4°`, `XP 82°`) и масштаб (`1.20F, 0.78F, 1.20F`), чтобы она совпадала по размеру и положению со вторым скриншотом.

## [0.1.6.77] — 2026-12-03
### [FIXED]
- **Тонкая подгонка угла и смещения 3D-руки от первого лица в [GirlRenderer.java](src/main/java/com/chm/sexmod/client/GirlRenderer.java)**:
  - Уменьшен поворот к центру (`YP 14°` вместо `34°`, `XP 80°` вместо `92°`) и смещение сдвинуто правее (`+0.58F, -0.50F, -0.30F`), масштаб `(1.25F, 0.85F, 1.25F)`, чтобы кисть оставалась в правом нижнем углу экрана и не заходила на хотбар.

## [0.1.6.76] — 2026-12-03
### [FIXED]
- **Финальная подстройка высоты и угла 3D-руки от первого лица в [GirlRenderer.java](src/main/java/com/chm/sexmod/client/GirlRenderer.java)**:
  - Поднята позиция по `Y` (`-0.44F`), скорректированы `Z` (`-0.36F`), `X` (`+0.54F`), углы (`YP 34°`, `ZP 10°`, `XP 92°`) и масштаб `(1.30F, 0.95F, 1.30F)`.

## [0.1.6.75] — 2026-12-03
### [FIXED]
- **Возвращена видимость 3D-руки в правом нижнем углу экрана ([GirlRenderer.java](src/main/java/com/chm/sexmod/client/GirlRenderer.java))**:
  - На базе рабочего положения из `0.1.6.73` выставлены углы `XP(86°)`, `YP(28°)`, `ZP(8°)`, смещение `(+0.52F, -0.56F, -0.18F)` и масштаб `(1.35F, 0.90F, 1.35F)`, чтобы рука не уходила ниже экрана (`0.1.6.74`), а её кисть и предплечье были компактно видны в правом нижнем углу.

## [0.1.6.74] — 2026-12-03
### [FIXED]
- **Подгонка положения, угла и пропорций 3D-руки от первого лица в [GirlRenderer.java](src/main/java/com/chm/sexmod/client/GirlRenderer.java)**:
  - Подогнаны смещение (`+0.54F, -0.66F, -0.42F`), углы (`YP 32°`, `ZP -14°`, `XP 62°`) и масштаб (`1.45F, 1.05F, 1.45F`), чтобы 3D-рука лежала в правом нижнем углу экрана максимально близко к ванильной руке игрока.

## [0.1.6.73] — 2026-12-03
### [FIXED]
- **Исправлен знак X-поворота (`+98°` вместо `-72°`) и сохранение `InitialSnapshot` у дочерних костей руки в [GirlRenderer.java](src/main/java/com/chm/sexmod/client/GirlRenderer.java)**:
  - Отрицательный поворот `XP(-72°)` направлял вектор руки (`-Y`) в `+Z` (назад за камеру), из-за чего 3D-рука уходила за экран и была видна только краем у правого нижнего угла. С `XP(+98°)` и `YP(+22°)` рука направлена строго вперёд-влево в кадр перед камерой.
  - В `prepareArmBoneForFirstPerson(bone, isRoot)` для дочерних костей (`lowerArmR`, рукавов) сохраняется их родной `InitialSnapshot` вместо принудительного `rot=0`, что исправляет модели с компенсирующим поворотом локтя (как у Дженни).

## [0.1.6.72] — 2026-12-03
### [FIXED]
- **Убран лишний сдвиг `+pivot` в `collectArmBounds(...)` в [GirlRenderer.java](src/main/java/com/chm/sexmod/client/GirlRenderer.java)**:
  - В GeckoLib 4 `GeoVertex.position()` уже хранит мировые координаты модели, а `renderRecursively` сам компенсирует пивот (`translateToPivotPoint` + `translateAwayFromPivotPoint`), поэтому прибавление `pivot / 16` уводило 3D-руку на `~1.4` блока ниже экрана.
  - После удаления `+pivot` и корректировки позиции `PoseStack` рука от первого лица отображается ровно в правом нижнем углу экрана для всех скинов.

## [0.1.6.71] — 2026-12-03
### [FIXED]
- **Исправлена позиция 3D-руки от первого лица в [GirlRenderer.java](src/main/java/com/chm/sexmod/client/GirlRenderer.java)**:
  - Удалён ванильный сдвиг `translate(side * 5.6F, 0, 0)` перед рендером `armR` GeckoLib (который уносил 3D-руку за правый край экрана).
  - Добавлен расчёт реального bounding-box кубов `armR` + дочерних костей (`collectArmBounds`) с центрированием плеча в `(0, 0, 0)` и постановкой руки в правый нижний угол экрана (`translate(0.54F, -0.52F, -0.72F)`, `XP(-78°)`, `YP(24°)`), так что рука корректно отображается у `Rize Kamishiro` и всех остальных скинов.

## [0.1.6.70] — 2026-12-03
### [FIXED]
- **Исправлено исчезновение 3D-руки от первого лица в `GirlRenderer.render3dArmFromModel(...)` ([GirlRenderer.java](src/main/java/com/chm/sexmod/client/GirlRenderer.java))**:
  - Установлены `this.animatable = proxy` и активные поля рендера (`activeBufferSource`, `activePackedLight`, `activePackedOverlay`) в блоке `try ... finally` перед `renderRecursively(...)`.
  - Скорректировано положение и масштаб `PoseStack` с компенсацией пивота `armR` (`-armBone.getPivot / 16.0F`), чтобы рука отображалась в правом нижнем углу экрана.

## [0.1.6.69] — 2026-12-03
### [FIXED]
- **3D-рендер руки от первого лица напрямую из костей `armR`/`lowerArmR` активной модели ([GirlRenderer.java](src/main/java/com/chm/sexmod/client/GirlRenderer.java))**:
  - `renderFirstPersonArm(...)` теперь рендерит настоящие 3D-кости правой руки (`armR` / `lowerArmR` и дочерние рукава/перчатки) из активной `BakedGeoModel` и основной текстуры скина (`RenderType.entityCutoutNoCull(texLoc)`), исключая `armor*`, `weapon`, `offhand`, `item`, `steve`, `alex`.
  - Устранены проблемы с пустой или блочной 2D-рукой (`hand.png`) на всех `370` кастомных и встроенных скинах (включая `Rize Kamishiro` и `Android 18`), с сохранением безопасного fallback на `FIRST_PERSON_HAND` при отсутствии кости `armR`; проверка ресурсов: `Models without armR: 0`.

## [0.1.6.68] — 2026-12-03
### [FIXED]
- **Исправлены прозрачные/пустые руки от первого лица (`hand.png`) при морфе у всех `370` кастомных и встроенных скинов**:
  - Из `Sourse` восстановлено **18** оригинальных `hand.png`, а **72** повреждённых/пустых `hand.png` перегенерированы в развёртке `FIRST_PERSON_HAND` (`64×64`, `[0..32, 0..32]`, `100%` непрозрачных пикселей `alpha == 255` во всех 6 гранях) из UV костей правой руки (`lowerArmR`/`armR`/и т.д.) или тонированного базового `hand.png`. Финальная проверка: `Empty hands: 0`.
  - В [GirlRenderer.java](src/main/java/com/chm/sexmod/client/GirlRenderer.java) добавлена дополнительная страховка fallback на `type.handTexture` при `handTex == null`.

## [0.1.6.67] — 2026-12-03
### [ADDED]
- **Поиск по скинам в меню NPC ([ActionScreen.java](src/main/java/com/chm/sexmod/client/ActionScreen.java))**:
  - Над селектором скина добавлено поле `EditBox` («Поиск скина...») с мгновенной фильтрацией по `displayName` и `id`, автоматическим обновлением 3D-превью и синхронизацией индекса скина на сервер по полному списку `allSkins`.

### [FIXED]
- **Устранена деформация и пропажа частей тела при переключении скинов в 3D-превью ([GirlEntity.java](src/main/java/com/chm/sexmod/entity/GirlEntity.java), [GirlModel.java](src/main/java/com/chm/sexmod/client/GirlModel.java))**:
  - В `GirlEntity.setSkinId(...)` при смене скина добавлен сброс контроллеров анимации (`forceAnimationReset()`).
  - В `GirlModel.setCustomAnimations(...)` добавлено отслеживание `lastModelPerInstance` и полный сброс всех зарегистрированных костей к `InitialSnapshot` (`pos`, `rot`, `scale=1`, `hidden=false`) при смене `BakedGeoModel` на сущности.
- **Скины и заглушки (`N time (Alt)`, `Slime Jenny`, `Jenny x Bia`)**:
  - Для `ext_n_time_alt` (`N time (Alt)`) восстановлена согласованная пара `dressed.geo.json` + `nude.geo.json` из `N-time.zip` (по совпадению `texture.png`).
  - Проверены сцены `Jenny x Bia` (`ext_jenny_doggy_jenny_x_bia_v2__doggy_1`) в [actions_extra.json](src/main/resources/assets/sexmod/actions_extra.json); удалены `2` фейковые заглушки с базовой текстурой (`ext_jenny_x_bia_v2`, `ext_slime_sex_anim_for_jenny_691_1_1735448605`; `372 -> 370`, `Missing files: 0`).

## [0.1.6.66] — 2026-12-03
### [FIXED]
- **Глобальное восстановление `.geo.json`, встроенных скинов [GirlSkins.java](src/main/java/com/chm/sexmod/GirlSkins.java), текстур и `hand.png`**:
  - Восстановлены родные `.geo.json` (с нормализацией `size < 0` и микротолщиной `0.015` для `size == 0` под Iris) для **37** записей в [skins_extra.json](src/main/resources/assets/sexmod/skins_extra.json), включая `ext_2b_flight_module` (`2B` у Галат), `ext_haloweenie_3`, `ext_haloweenie`, `ext_3_4_hexmaniac`, `ext_android_18_a`, `ext_n_time_alt`, `ext_alex_i_m_stuck_version`, `ext_dorothy_jenny_mod_model_1`, `ext_fk_halloween_jenny_mod_model`, `ext_ganyu_jenny_mod_model`, `ext_mona_jenny_mod_model`, `ext_mori_fapcraft`, `ext_tohru`, `ext_tsunade_naruto`, `ext_lopunny`, `ext_pomni_full_a`, `ext_bia_noelle`, `ext_tara_allie`, `ext_deathclawkobold`, `ext_puppetgoblin`, `ext_sakadoyamamura`, `ext_pikachu_goblin`, `ext_goblin` и др. (убраны `model: null` там, где в архиве есть только `nude.geo.json` или кастомная модель).
  - Восстановлены родные `dressed.geo.json` и `nude.geo.json` из `Sourse` для встроенных скинов `jenny/halloween` (`Halloween-Jenny-Mod-Model.zip`), `jenny/mita` (`Asa-Mitaka-Jenny-Mod-Model.zip`) и `jenny/yixi` (`Butcher_Vanity_Jenny.zip`).
  - Перегенерированы/восстановлены **264** `hand.png`, имевшие менее `12` уникальных RGB-цветов (по UV правой руки или из базовых/архивных `hand.png`).
  - Точечно заполнены замкнутые дыры и прозрачные полосы внутри UV базовых костей тела в **32** текстурах; сквозная проверка: `skins=372, missing=0`.

## [0.1.6.65] — 2026-12-03
### [FIXED]
- **Аудит `.animation.json`, удаление базовых заглушек и нормализация меток**:
  - Просканированы `103` нестандартных архива `D:\Programming\FapCraftPort\Sourse` (найдено `54` валидных `.animation.json`).
  - Из [skins_extra.json](src/main/resources/assets/sexmod/skins_extra.json) удалены **2** технические заглушки с текстурами, полностью идентичными базовым системным ресурсам (`ext_depresso`, `ext_robot`; `374 -> 372`).
  - Нормализованы **12** текстовых меток (`label`) — удалены числовые ID и лишние технические приставки; валидация: `skins=372, actions=341, missing=0`.

## [0.1.6.64] — 2026-12-03
### [ADDED]
- **Потоковое сканирование нестандартных и повреждённых архивов `D:\Programming\FapCraftPort\Sourse` (`PK\x03\x04` + `zlib` raw deflate + `7z`)**:
  - Прочитаны все **103/103** архива, не открывавшихся стандартным `zipfile.ZipFile` (обрезанный central directory, data descriptor `flag & 8`, нестандартная версия сжатия `25.5`, `.rar`).
  - Добавлено **28** уникальных потерянных скинов в [skins_extra.json](src/main/resources/assets/sexmod/skins_extra.json) (`346 -> 374`, в том числе `Ganyu`, `Mona`, `Tohru`, `Rebecca`, `Tsunade`, `Gawr Gura`, `Fern Jenny`, `Pomni Full A`, `Noobia`, `ToyChica`, `Lopunny`, `Yuudachi`, `Noelle` и др.) с микротолщиной `0.015` на плоских кубах `size == 0`, нормализацией `size < 0` и `64×64` `hand.png`; сквозная проверка: `Missing files: 0`.

## [0.1.6.63] — 2026-12-03
### [FIXED]
- **Восстановлена родная модель и текстуры встроенного скина `jenny/pomni` ([GirlSkins.java](src/main/java/com/chm/sexmod/GirlSkins.java))**:
  - Из `ResourcePackOld\OldOld\Pomni-free.zip` (через потоковое чтение ZIP-заголовков) извлечены родные `dressed.geo.json`, `nude.geo.json` (с микротолщиной `0.015` на плоских кубах под Iris) и `texture.png` в `geo/skins/jenny/pomni/` и `skins/jenny/pomni/`, а также перегенерирована `64×64` `skins/jenny/pomni/hand.png`.
  - Подтверждено соответствие текстур и `.geo.json` у остальных `5` встроенных скинов из `0.1.6.59` (`jenny/jane_doe`, `jenny/yixi`, `ellie/ellie6`, `bee/poison_queen`, `allie/halloween`), `Missing files: 0`.

## [0.1.6.62] — 2026-12-03
### [FIXED]
- **Восстановлены `.geo.json` из бэкапа `BACKUP_GEO_01646` для скинов, затронутых в `0.1.6.61`**:
  - Возвращены оригинальные модели для **21** скина (включая `ext_golden_fredina`, `ext_marionette_dressed`, `ext_tara_allie`, `ext_depresso`, `ext_robot`, `ext_haloweenie_3`, `ext_moon`, `ext_sun`, `ext_fidget`, `ext_2b_flight_module` и др.), при этом рабочий фикс `Ningguang` (`ext_ellie`) полностью сохранён.
- **Скрытие проп-костей у `Hexmother` / `Hexmother (Alt)` вне сцен**:
  - В [GirlModel.java](src/main/java/com/chm/sexmod/client/GirlModel.java) в `HIDDEN_UNLESS_SCENE` добавлены `"portal"`, `"portal2"`, `"bed"`, чтобы кровать и порталы не отображались вне сцен.

## [0.1.6.61] — 2026-12-03
### [FIXED]
- **Исправлена геометрия скинов в одетом и раздетом состояниях (на примере `Ningguang` / `ext_ellie` и др.)**:
  - У `Ningguang` (`ext_ellie`) при `"nude": null` в режиме «Без одежды» подставлялся базовый `geo/ellie/nude.geo.json`, чьи UV-координаты `legL`/`legR`/`shinL`/`shinR` и `head` не совпадали с кастомной текстурой и разметкой `dressed.geo.json` (из-за чего ноги превращались в 4 плоские полосы и съезжало лицо). Создан собственный `geo/skins/ellie/ext_ellie/nude.geo.json` с корректной UV-разметкой.
  - По итогам сквозного аудита `346` скинов против `D:\Programming\FapCraftPort\Sourse` восстановлены родные `.geo.json` для **33** одетых моделей и **14** раздетых моделей (включая `ext_colette`, `ext_sifmelodie`, `ext_lucy_cyberpunk`, `ext_nier_automata_2`, `ext_bridget_boy`, `ext_forager`, `ext_horror_pyramid`, `ext_kakania`, `ext_ori_for_bia`, `ext_ellie_odisey`, `ext_ellie_var_6`, `ext_ellie_var_14`, `ext_haloweenie` и др.).
- **Исправление сквозных дыр в груди/торсе и вывернутых нормалей (`size < 0`)**:
  - Нормализованы кубы с отрицательным `size` (`origin += size`, `abs(size)`) в **202** `.geo.json` файлах (**3120** осей/кубов), устранив вывернутые наизнанку грани (backface culling в Iris/Sodium) в груди, торсе и конечностях; также применена микротолщина `0.015` к плоским кубам.
  - Точечно заполнены замкнутые внутренние прозрачные дыры (`alpha < 128`) в UV-областях базовых костей тела в **3** текстурах (`Malenia`, `Ningguang`, `Toriel`) методом ближайшего цвета кожи без изменения одежды, волос и прозрачных краёв (`Missing files: 0`).

## [0.1.6.60] — 2026-12-03
### [FIXED]
- **Полный откат lossless-перепаковки и зануления `Alpha == 0` у `.png` текстур из `0.1.6.57`**:
  - Из исходников `D:\Programming\FapCraftPort\Sourse` восстановлены **397** оригинальных нетронутых `.png` файлов (всего **456** совпавших/оригинальных текстур в `skins/` и `textures/`) с сохранением исходных RGB-значений в прозрачных областях (`A == 0`) и без перепаковки через Pillow.
  - Все исправления `.geo.json`, [skins_extra.json](src/main/resources/assets/sexmod/skins_extra.json), встроенных скинов [GirlSkins.java](src/main/java/com/chm/sexmod/GirlSkins.java) и `hand.png` из `0.1.6.58–0.1.6.59` сохранены; сквозная проверка: `Missing files: 0`.

## [0.1.6.59] — 2026-12-03
### [FIXED]
- **Восстановлены встроенные скины [GirlSkins.java](src/main/java/com/chm/sexmod/GirlSkins.java) из `Sourse`**:
  - Восстановлены оригинальные текстуры и `64×64` `hand.png` вместо базовых заглушек для `jenny/pomni`, `jenny/jane_doe`, `jenny/yixi` (`Butcher_Vanity_Jenny.zip`), `ellie/ellie6`, `bee/poison_queen` и `allie/halloween` (исправлена подмена на `lamp.png`/`allie.png` из `haloweenie (3).zip`, также обновлён `ext_haloweenie`).
- **Сквозной геометрический и текстурный аудит `346` скинов [skins_extra.json](src/main/resources/assets/sexmod/skins_extra.json)**:
  - **Проверка 1 (тип/`girlType`):** несоответствий скелета/UV не выявлено (`0`).
  - **Проверка 2 (пустые/огрызочные `.geo.json`):** исправлен `ext_makima_ellie` — вместо 2-кубового оверлея `cross.geo.json` извлечена полная модель `ellie/dressed.geo.json` из `Makima Ellie.zip` (с микротолщиной `0.015` под Iris).
  - **Проверка 3 (раздетое состояние `nude`):** для `ext_jenny_puro_v2` и `ext_kit_gameoverse_bia` раздельные `nude.geo.json` восстановлены из исходных архивов (`nude == model: 0`).
  - **Проверка 4 (прозрачные дыры в коже под Iris):** проверены UV-зоны базового тела всех `346` скинов на полупрозрачность (`0 < alpha < 255`) — повреждённых пикселей не обнаружено (`0`).

## [0.1.6.58] — 2026-12-02
### [FIXED]
- **Исправлен краш `Unable to find model: sexmod:geo/skins/bia/halloween/dressed.geo.json`**:
  - Восстановлены все **83** `.geo.json` модели (из `BACKUP_GEO_01646` с микротолщиной `0.015` под Iris) и **50** пар `texture.png` + `hand.png` для встроенных кастомных скинов из [GirlSkins.java](src/main/java/com/chm/sexmod/GirlSkins.java), удалённых при очистке в `0.1.6.57`.
  - Пройдена сквозная проверка по всем `.java`, [skins_extra.json](src/main/resources/assets/sexmod/skins_extra.json) и [actions_extra.json](src/main/resources/assets/sexmod/actions_extra.json): `0` отсутствующих файлов.

## [0.1.6.57] — 2026-12-02
### [CHANGED]
- **Lossless-оптимизация размера `.jar` (4K текстуры сохранены без потери качества)**:
  - Удалены **542** осиротевших/неиспользуемых файла (`.png` и `.geo.json` в `skins/`, `textures/skins/`, `geo/skins/`), на которые не ссылается [skins_extra.json](src/main/resources/assets/sexmod/skins_extra.json) (`-130.86 МБ`).
  - Для всех **789** `.png` в `skins/` и `textures/` обнулены скрытые RGB-каналы при `Alpha == 0` и выполнена перепаковка с максимальным сжатием (`optimize=True, compress_level=9`) без изменения разрешения (`-19.25 МБ`).
- **Полировка названий скинов и сцен** в [skins_extra.json](src/main/resources/assets/sexmod/skins_extra.json) и [actions_extra.json](src/main/resources/assets/sexmod/actions_extra.json):
  - Удалены префиксы версий в скобках, технические суффиксы (`model`, `Toast`, `Final`), исправлены опечатки (`Memcho Jennny → Memcho Jenny`, `blaze galaht → Blaze Galath`, `Outifit → Outfit`, `glQueen rfof 2lPoisonous → Queen Poisonous`, `made by shift_jm → Allie (Shift JM)`, `I took it out of my head → Jenny (Custom)` и др.).

## [0.1.6.56] — 2026-12-02
### [ADDED]
- **Массовый импорт уникальных скинов и сцен из `ResourcePackDS\downloads`**:
  - Проверено `191` архивов (`.zip`, `.rar`), отсеяны `72` дубликата (по RGBA-хешу текстур и сигнатурам анимаций) и `12` повреждённых архивов.
  - Добавлено **107** новых уникальных скинов (`allie: 6`, `bee: 3`, `bia: 21`, `ellie: 29`, `galath: 5`, `jenny: 36`, `luna: 5`, `slime: 2`) в [skins_extra.json](src/main/resources/assets/sexmod/skins_extra.json) с микротолщиной `0.015` для плоских кубов под Iris и индивидуальными `64×64` `hand.png` по UV правой руки.
  - Добавлены **83** новые полные сцены (со стадиями `start`..`cum`) в [actions_extra.json](src/main/resources/assets/sexmod/actions_extra.json) и соответствующие `animations/<type>/<type>.animation.json`.
  - Итоговые счётчики мода: **346** кастомных скинов, **341** кастомная сцена (`Missing files: 0`).

## [0.1.6.55] — 2026-12-02
### [ADDED]
- **Дозагружены 3 пропущенных валидных скина из `Sourse`** в [skins_extra.json](src/main/resources/assets/sexmod/skins_extra.json) (`ext_dooon` для `jenny`, `ext_sopherina` для `luna`, `ext_wolffy` для `jenny`):
  - Извлечены оригинальные текстуры, кастомные `.geo.json` (с микротолщиной `0.015` для плоских кубов под Iris) и сгенерированы `64×64` `hand.png` по UV правой руки.
### [FIXED]
- **Склейка разорванных сцен и очистка неполных фрагментов в [actions_extra.json](src/main/resources/assets/sexmod/actions_extra.json)**:
  - Склеены 3 разорванных `doggy`/`doggyfast` сцены в полноценные 5-стадийные (`ext_jenny_christima_ballora_doggy_1`, `ext_jenny_creeper_girl_jenny_doggy_1`, `ext_jenny_doggy_solar_flare_for_j__doggy_1`).
  - Удалены **22** битых фрагмента сцен без стадии `cum` или дублирующих `doggyfast`-огрызков (`280 → 258` сцен).
- **Удалены 19 полных дубликатов скинов в [skins_extra.json](src/main/resources/assets/sexmod/skins_extra.json)**:
  - Очищены `ext_*_var_*`, `ext_allie` и `ext_bia` с 100% попиксельно идентичными текстурами и одинаковыми `.geo.json` (`255 → 236 → 239` с учётом 3 новых скинов; `Missing files: 0`).

## [0.1.6.54] — 2026-12-02
### [FIXED]
- **Исправлен скин `Jenny Belle` (`ext_jenny_belle`, 69/105)**:
  - Из исходного архива `=_UTF-8_Q_Jenny_Belle.zip` извлечены оригинальные `.geo.json` (`geo/skins/jenny/ext_jenny_belle/dressed.geo.json`, `nude.geo.json`, с микротолщиной `0.015` для плоских кубов под Iris) вместо ошибочно привязанных базовых моделей `geo/jenny/jennydressed.geo.json` / `jennynude.geo.json`, из-за которых съезжали глаза и лицо.
  - Пути `model` и `nude` для `ext_jenny_belle` обновлены в [skins_extra.json](src/main/resources/assets/sexmod/skins_extra.json).
- **Исправлен скин `Jenny x Bia` (`ext_jenny_x_bia_v2`, 68/105) и сцена `Doggy — Jenny x Bia`**:
  - В [GirlModel.java](src/main/java/com/chm/sexmod/client/GirlModel.java) добавлено скрытие кости `BIA` (и `girlCam2` в `HIDDEN_UNLESS_SCENE`) вне сцен `p232_*` / `p243_*`, чтобы второй персонаж не отображался при обычной ходьбе/стоянии и в других сценах.
  - В [actions_extra.json](src/main/resources/assets/sexmod/actions_extra.json) объединена сцена `ext_jenny_doggy_jenny_x_bia_v2__doggy_1` (`Doggy — Jenny x Bia`, 5 стадий: `p232_doggystart`, `p232_doggyslow`, `p243_doggyfast_soft`, `p243_doggyfast_hard`, `p232_doggycum`) и удалён битый 2-стадийный фрагмент `ext_jenny_doggyfast_jenny_x_bia_v__doggy_1` без `start`/`slow`/`cum`.

## [0.1.6.53] — 2026-12-02
### [FIXED]
- **Восстановлены все 255 кастомных скинов в [skins_extra.json](src/main/resources/assets/sexmod/skins_extra.json)**:
  - Устранён двойной префикс `sexmod:sexmod:...` в полях `"hand"` (удалён лишний префикс `"sexmod:"`, так как `GirlSkins.loc(...)` добавляет пространство имён автоматически), из-за которого при загрузке возникал `ResourceLocationException` и отфильтровывались скины.
  - Проверены все `255/255` записей (`jenny: 90`, `bia: 66`, `ellie: 59`, `allie: 10`, `bee: 8`, `luna: 8`, `galath: 7`, `goblin: 3`, `slime: 3`, `kobold: 1`): `Missing files: 0`.

## [0.1.6.52] — 2026-12-02
### [FIXED]
- **Генерация точных `64×64` текстур рук от первого лица (`hand.png`) по реальной UV-развёртке `.geo.json` для всех 255 скинов**:
  - Для каждого скина из [skins_extra.json](src/main/resources/assets/sexmod/skins_extra.json) извлечены 6 граней правой руки (`armR`/`rightArm`, `lowerArmR`/`handR`/`foreArmR` и дочерних/оверлейных кубов с `inflate > 0` через `Image.alpha_composite`, с поддержкой box-UV и per-face UV и масштабированием под разрешение `skin.png`).
  - Сгенерированы и провалидированы все `255/255` индивидуальных `textures/skins/<girlType>/<skin_id>/hand.png` (`64×64` RGBA, без пустых текстур), пути `"hand"` обновлены в [skins_extra.json](src/main/resources/assets/sexmod/skins_extra.json).

## [0.1.6.51] — 2026-12-02
### [VERIFIED]
- **Аудит 25 сцен из `REAL_SIDE_FLIPS.md` (`ext_bee_*`, `ext_bia_*`, `ext_ellie_*`, `ext_galath_*`, `ext_jenny_*`, `ext_slime_*`)**:
  - Проверены все стадии (`body` и `steve` по оси Z) в соответствующих `.animation.json`: все 25 сцен оказались штатными (плавный подход в `intro`/`start`/`prepare` из исходной позы в рабочую позицию и/или возврат/отвод в `cum`), явных багов инверсии знака Z не обнаружено, `.animation.json` оставлены без изменений.
  - Проведена полная валидация `skins_extra.json`, `actions_extra.json` и всех `.animation.json` файлов.

## [0.1.6.50] — 2026-12-02
### [CHANGED]
- **Откат `VertexNormalSmoother` из `0.1.6.49`**:
  - Удалён `VertexNormalSmoother.java`, из [GirlRenderer.java](src/main/java/com/chm/sexmod/client/GirlRenderer.java) убраны `renderSmoothedBoneCubes` и кэш нормалей в `CachedModelBones`.
  - Возвращён стандартный рендер `super.renderCubesOfBone(...)` из GeckoLib 4.

## [0.1.6.49] — 2026-12-02
### [ADDED]
- **Сглаживание вершинных нормалей (`VertexNormalSmoother`) для скруглённых костей тела под Vanilla и Iris**:
  - Добавлен [VertexNormalSmoother.java](src/main/java/com/chm/sexmod/client/VertexNormalSmoother.java) с однократным предрасчётом при загрузке `BakedGeoModel` (кэшируется в `GirlRenderer.MODEL_BONE_CACHE`, `WeakHashMap`, без аллокаций в рендер-цикле).
  - Для костей тела (`boob*`, `butt*`, `booty*`, `cheek*`, `pelvis`, `hip*`, `thigh*`, `torso`, `upperBody*`, `chest`, `belly`, `leg*`, `shin*`, `arm*`, `slime` и др.) вершины в пределах `epsilon = 0.0015F` и с углом между гранями `< 60°` (`dot > 0.5F`) получают усреднённую нормализованную нормаль в локальном пространстве куба.
  - Острые рёбра (`>= 60°`), а также кости одежды, волос, головы, аксессуаров и брони (`armor*`) сохраняют исходные плоские нормали.
  - [GirlRenderer.java](src/main/java/com/chm/sexmod/client/GirlRenderer.java) передаёт сглаженные нормали в `VertexConsumer.addVertex(...)` (полная совместимость с `RenderType.entityCutoutNoCull` и Iris).

## [0.1.6.48] — 2026-12-01
### [FIXED]
- **Исправлена анимация внешней оболочки/одежды Слизня (`GirlType.SLIME`) в [GirlModel.java](src/main/java/com/chm/sexmod/client/GirlModel.java)**:
  - Изолированы кости `dress` и `boobsSlime` от принудительного сброса `scale` в `InitialSnapshot` при `!entity.inScene()` (оставлен только безопасный сброс `scale` на `1.0F` через `resetCollapsedScale`, если кость была свёрнута чужой сценой в `<= 0.001F`).
  - Синхронизация внешней оболочки (`figure`/`dress`/`hat`/`boobsSlime`) через `copyBoneDelta` перенесена до раннего выхода `IrisCompat.isRenderingShadowPass()`, чтобы тень оболочки Слизня под Iris не застывала на месте при ходьбе.

## [0.1.6.47] — 2026-12-01
### [FIXED]
- **Откат агрессивного `inflate` из `0.1.6.46` и точечный фикс плоских кубов нулевой толщины (`assets/sexmod/geo/skins/**`)**:
  - Все `520` кастомных `.geo.json` полностью восстановлены из `BACKUP_GEO_01646` (исправлены искажения лиц, глаз и стыков тела).
  - Устранена реальная причина Z-fighting под Iris при `entityCutoutNoCull` — плоские кубы с нулевой толщиной (`abs(size[i]) < 0.005`, лямки купальников, кружева, накладки на грудь), у которых передняя и задняя грани лежали в одной плоскости.
  - Без затрагивания объёмных 3D-кубов для **`355 031` плоского куба** (`357 283` осей в `520/520` файлах) задана микротолщина `size[i] = 0.015` со сдвигом `origin[i] -= 0.0075` (сохраняя центровку детали).

## [0.1.6.46] — 2026-12-01
### [FIXED]
- **Глобальное устранение Z-fighting во всех кастомных `.geo.json` (`assets/sexmod/geo/skins/**`)**:
  - Проведён полный геометрический анализ всех `520` кастомных моделей без фильтра по имени кости (с бэкапом в `BACKUP_GEO_01646`), включая купальники, боди, топы и нестандартные кости.
  - Для каждой пары кубов в общей группе поворота с совпадающей гранью (`|coord1 - coord2| < 0.025`) и пересекающимися прямоугольниками по двум другим осям внешнему кубу добавлен `inflate += 0.035` с последующим ступенчатым разведением многослойных наложений (`+0.010` на шаг до зазора `>= 0.020`) — всего разведено **`95 627` кубов** в **`520/520` файлах**.
  - Подтверждено, что [GirlModel.java](src/main/java/com/chm/sexmod/client/GirlModel.java) и [GirlRenderer.java](src/main/java/com/chm/sexmod/client/GirlRenderer.java) не сбрасывают `inflate` (запечённый в вершинах `GeoCube`) и не вдавливают одежду в тело ни в обычном режиме (`!entity.inScene()`), ни в сценах (`inScene()`).

## [0.1.6.45] — 2026-12-01
### [FIXED]
- **Окончательное устранение Z-fighting на груди и топе у кастомных скинов под Iris (`assets/sexmod/geo/skins/**`)**:
  - Просканированы все `520` кастомных `.geo.json` (с бэкапом в `BACKUP_GEO_01645`); в `459` моделях разведены перекрывающиеся/совпадающие по граням кубы грудной области (`boob*`, `chest*`, `dress*`, `cloth*`, `outfit*`, `top*`, `shirt*`, `bra*`, `upperBody*`).
  - Одежным кубам в грудной зоне, наложенным на геометрию тела/груди, добавлен микро-`inflate` (`+0.035`, `12505` кубов), а пересекающимся соседним сегментам внутри грудных групп — ступенчатый микро-`inflate` (`+0.005` на шаг, `10095` кубов), чтобы в буфере глубины Iris не было копланарных полигонов ни в обычном режиме, ни в сценах.
  - Проверена логика `detachedChestOutfit` и сброса `scale`/`posZ` в [GirlModel.java](src/main/java/com/chm/sexmod/client/GirlModel.java): позы и дельты от `InitialSnapshot` сохраняются корректно без затирания.

## [0.1.6.44] — 2026-12-01
### [FIXED]
- **Мерцание (Z-fighting) одежды и груди на кастомных скинах ([GirlModel.java](src/main/java/com/chm/sexmod/client/GirlModel.java))**:
  - Расширен список отделённых костей одежды груди (`detachedChestOutfit`) и добавлена группа `chestOutfitOffset` (`bra`, `bra2`, `bra3`, `braL`, `braR`, `braLside*`, `braRside*`, `braNatal`, `whitebra`, `jenny_bluebra`, `boobs2..4`, `clothes`, `cloth`, `shirtTop`, `shirtBottom`, `dress`, а также `top` при родителе `torso`/`upperBody`/`boobs`; без дублирования на вложенных костях и без затрагивания `dress` у `SLIME` и костей `armor*`).
  - В основном проходе рендера (вне сцен) слою одежды груди задаётся гарантированный микровынос наружу от грудной клетки (`scale = 1.015F`, `posZ = -0.02F`) с восстановлением исходного `posZ` до `super.setCustomAnimations` во избежание накопления сдвига — устраняет Z-fighting между одеждой и геометрией груди под шейдерами Iris.

## [0.1.6.43] — 2026-12-01
### [FIXED]
- **Посадка шлема и брони ([GirlArmorHelper.java](src/main/java/com/chm/sexmod/client/GirlArmorHelper.java))**:
  - Уменьшен избыточный `inflate` в `renderCubesProjected` (`0.045F → 0.010F` для шлема, `0.025F–0.035F → 0.012F` для остальной брони, ограничение коэффициента до `1.08F`), т.к. в `.geo.json` моделях (`jenny`, `ellie`, `bia` и др.) уже заложен собственный `inflate: 0.9–1.1` на костях `armorHelmet` — теперь шлем не выглядит огромным и сохраняет минимальный зазор от Z-fighting.
### [ADDED]
- **Переключатели «Скрыть / Показать» для каждого слота брони ([GirlInventoryScreen.java](src/main/java/com/chm/sexmod/client/GirlInventoryScreen.java), [GirlEntity.java](src/main/java/com/chm/sexmod/entity/GirlEntity.java), [ModPayloads.java](src/main/java/com/chm/sexmod/network/ModPayloads.java), [GirlRenderer.java](src/main/java/com/chm/sexmod/client/GirlRenderer.java), [GirlModel.java](src/main/java/com/chm/sexmod/client/GirlModel.java))**:
  - В правом верхнем углу каждого заполненного слота брони (`HEAD`, `CHEST`, `LEGS`, `FEET`) добавлена кнопка `8×8` px с тултипом («Скрыть броню» / «Показать броню»).
  - Клик скрывает только 3D-рендер соответствующей брони на модели (характеристики и защита остаются активны), сохраняется в NBT (`ArmorHideMask`), синхронизируется по сети (`SynchedEntityData` + `CompanionCommandPayload`) и сразу обновляет 3D-превью в инвентаре.

## [0.1.6.42] — 2026-12-01
### [FIX]
- **Отображение брони и устранение Z-fighting ([GirlRenderer.java](src/main/java/com/chm/sexmod/client/GirlRenderer.java), [GirlArmorHelper.java](src/main/java/com/chm/sexmod/client/GirlArmorHelper.java))**:
  - В `GirlRenderer.preRender` при непустом слоте брони (`!entity.getItemBySlot(entry.slot).isEmpty()`) добавлен рекурсивный сброс скрытия `showRecursively(entry.bone)`, чтобы `armor*`-кости и их дочерние кости на общей `BakedGeoModel` гарантированно включались после рендера других NPC без брони.
  - В `GirlArmorHelper.renderCubesProjected` добавлено лёгкое масштабирование вершин брони наружу от центра `Bounds` кости (`+0.045F` для шлема, `+0.025F` для поножей, `+0.035F` для нагрудника и ботинок с ограничением `1.25F` и сохранением исходных UV-координат), чтобы броня не утопала в голове/волосах/одежде и не давала Z-fighting.

## [0.1.6.41] — 2026-12-01
### [PERFORMANCE]
- **Оптимизация клиентского рендеринга, кэширование костей и совместимость с Iris shadow pass**:
  - **[IrisCompat.java](src/main/java/com/chm/sexmod/client/IrisCompat.java)**: добавлена опциональная проверка `IrisApi.getInstance().isRenderingShadowPass()` через `MethodHandles` без compile-time зависимости от Iris.
  - **[GirlRenderer.java](src/main/java/com/chm/sexmod/client/GirlRenderer.java)**:
    - Введён плоский кэш `MODEL_BONE_CACHE` (`WeakHashMap<BakedGeoModel, CachedModelBones>`) с предвычисленными массивами костей (`steveBones`, `alwaysHiddenGenitals`, `sceneProps`, `armorBones`) и флагами `hasWeaponBone`/`hasOffhandBone`, что убирает два полных рекурсивных обхода ~2000 костей на каждый кадр в `preRender`.
    - В `BlockAndItemGeoLayer.getStackForBone` добавлен ранний выход при пустых обеих руках сущности.
    - В `preRender`/`postRender` отключены трекинг и запись матриц `CAMERA_BONES` во время теневого прохода Iris (`activeShadowPass`).
  - **[PartnerSkinLayer.java](src/main/java/com/chm/sexmod/client/PartnerSkinLayer.java)**: отключена отрисовка `steve`-рига и `partner_parts.png` в теневом проходе Iris, а также проход деталей `partner_parts.png` на дистанции > 32 блоков (`distanceToSqr > 1024.0D`).
  - **[GirlModel.java](src/main/java/com/chm/sexmod/client/GirlModel.java)**: в `setCustomAnimations` во время теневого прохода Iris пропускается физическая подстройка/синхронизация костей груди и одежды.

## [0.1.6.40] — 2026-12-01
### [FIX]
- **Перегенерация заглушек `hand.png` для кастомных скинов (`assets/sexmod/skins/`, [skins_extra.json](src/main/resources/assets/sexmod/skins_extra.json))**:
  - Проведена попиксельная проверка всех `305` кастомных скинов (`50` в `GirlSkins.java` + `255` в `skins_extra.json`) на совпадение области `[0..w/2, 0..h/2]` с базовыми `hand.png`/`hand_nude.png` и цветом правой руки (`lowerArmR`/`armR`).
  - Найдено и перегенерировано **38** заглушек `hand.png` (`14` из `GirlSkins.java`, включая `creeper`, `mita`, `ellen_joe`, `zhu_yuan`, `wolffy`, `nurse`, `alex_bunny`, `specter`, `sparkle`, `tomimi`, `temmie`, `sakado`, `vanilla`, `albedo`, и `24` из `skins_extra.json`, включая `ext_charizard`, `ext_deathclawkobold`, `ext_chi_chi`, `ext_nier_automata_2`, `ext_elegg_nikke`, `ext_nicole`, `ext_fionna_jenny` и др.) — вырезаны пиксели правой руки из их собственных `texture.png` по UV-координатам `.geo.json` в `64×64`.

## [0.1.6.39] — 2026-12-01
### [FIX]
- **Текстуры руки от первого лица для кастомных скинов ([skins_extra.json](src/main/resources/assets/sexmod/skins_extra.json))**:
  - Для 3 кастомных скинов гоблина (`ext_puppetgoblin`, `ext_pikachu_goblin`, `ext_goblin`), у которых `"hand"` был `null` (из-за чего `GirlSkins.loadExtraSkins` откатывался на базовую руку `goblin`), сгенерированы `64×64` `hand.png` из UV-координат `lowerArmR` их `texture.png` по формату `FIRST_PERSON_HAND` и прописаны в `skins_extra.json` (теперь все `255/255` скинов имеют собственную текстуру руки).

## [0.1.6.38] — 2026-12-01
### [PERFORMANCE]
- **Дедупликация скинов и текстур ([skins_extra.json](src/main/resources/assets/sexmod/skins_extra.json), `assets/sexmod/skins/`)**:
  - Удалены 34 полных дубликата скинов (33 дубликата стоковых кастомных скинов из `GirlSkins.java` и 1 дубликат внутри `skins_extra.json`, всего `289 → 255` записей) вместе с их неиспользуемыми папками текстур (`33.45 MB` на диске, без сжатия/изменения уникальных 4K-текстур).
- **Оптимизация рендера ([GirlRenderer.java](src/main/java/com/chm/sexmod/client/GirlRenderer.java), [GirlModel.java](src/main/java/com/chm/sexmod/client/GirlModel.java))**:
  - В `GirlRenderer` кэшируются флаги наличия костей `weapon`/`offhand` на кадр в `preRender`, убран `Stream` в `BlockAndItemGeoLayer.getStackForBone` и избыточные вызовы `hideBoneTree` для `steve`/`alex`/`steve2`.
  - В `GirlModel.setCustomAnimations` вызов `getAnimation().toLowerCase(Locale.ROOT)` перенесён внутрь ветки `entity.inScene()`, чтобы избежать лишних аллокаций вне сцен.

### [FIX]
- **Устранён спам GeckoLib в логах ([GirlEntity.java](src/main/java/com/chm/sexmod/entity/GirlEntity.java))**:
  - Добавлен `setSoundKeyframeHandler` для контроллера `combat`, устраняющий повторяющиеся предупреждения `Sound Keyframe found for GirlEntity -> combat, but no keyframe handler registered`.

## [0.1.6.37] — 2026-12-01
### [IMPROVEMENT]
- **Нормализация названий скинов и сцен ([skins_extra.json](src/main/resources/assets/sexmod/skins_extra.json), [actions_extra.json](src/main/resources/assets/sexmod/actions_extra.json))**:
  - Все 289 кастомных скинов приведены к чистым именам персонажей на английском без технического мусора (`rework`, `fix`, `var`, дублей модели в скобках и обрывков описаний).
  - Все 281 кастомная сцена переименованы по единому шаблону `<Действие> — <Персонаж/Вариант>` на основе реальных стадий (`stages`) и очищенного имени скина, дубликаты `label` внутри одного `type` разведены нумерацией `(2)`, `(3)`.

## [0.1.6.36] — 2026-12-01
### [IMPROVEMENT]
- **Совместимость сцен между скинами и сброс одежды ([ActionScreen.java](src/main/java/com/chm/sexmod/client/ActionScreen.java), [GirlSkins.java](src/main/java/com/chm/sexmod/GirlSkins.java), [AnimationIndex.java](src/main/java/com/chm/sexmod/AnimationIndex.java), [GirlModel.java](src/main/java/com/chm/sexmod/client/GirlModel.java))**:
  - В меню действий снята жёсткая блокировка сцен по имени чужого скина: теперь проверяется совместимость скелета (ключевые кости тела/груди/таза и ≥60% костей сцены в `.geo.json` текущего скина). Родные сцены скина поднимаются наверх с меткой `★ `.
  - В `GirlModel` при выходе из сцены (`!entity.inScene()`) добавлен принудительный сброс `scaleX/Y/Z` и видимости костей груди/одежды (`boobs`, `boobsSlime`, `upperBody`, `dress`, `lunaOutfit`, `detachedChestOutfit`), чтобы анимации чужих скинов не оставляли одежду свёрнутой в `[0, 0, 0]`.

## [0.1.6.35] — 2026-12-01
### [FIX]
- **Фильтрация сцен по скину и очистка `actions_extra.json` ([ActionScreen.java](src/main/java/com/chm/sexmod/client/ActionScreen.java), [actions_extra.json](src/main/resources/assets/sexmod/actions_extra.json))**:
  - В меню выбора действий добавлен приоритет текущего скина: сцены выбранного скина поднимаются в самый верх, общие идут следом, а именные сцены чужих скинов скрываются. Список обновляется сразу при переключении скина.
  - Удалена сломанная сцена `ext_kobold_mating_press_kobold_dra__mating_press_1` с отсутствующими костями (`282 → 281`) и исправлен дубликат Action ID `ext_allie_reverse_cowgirl_allie_a__reverse_cowgirl_2`.

## [0.1.6.34] — 2026-11-29
### [FIX]
- **Чистая `2B` для Галат и удаление сломанных скинов ([skins_extra.json](src/main/resources/assets/sexmod/skins_extra.json), `geo/skins/shared/026e68926e7b.geo.json`)**:
  - Из `geo/skins/shared/026e68926e7b.geo.json` удалены **115** костей экзо-модуля (`bone43` и все `FlightModule`/`Turbine`/`Guards`/`Pod153`), дубликат `2B with a Flight Module` удалён, а `2b flight module` переименован в чистую `2B`.
  - Удалены **4** полумёртвых/дублирующих скина (`Jenny (Var 5)` / `DOOOON`, `Leaf`, `HelloKitty globlin v1.3`, `2B with a Flight Module`: `293 → 289`).
- **Аудит и починка кастомных анимаций ([actions_extra.json](src/main/resources/assets/sexmod/actions_extra.json))**:
  - Исправлены **69** сцен со смешанными префиксами `p<N>_` (оставлен доминирующий префикс без дублей стадий), удалены ванильные фолбэк-клипы внутри кастомных сцен и **185** неполных 1-стадийных сцен (`467 → 282`).

---

## [0.1.6.33] — 2026-11-29
### [FIX]
- **Устранение `Out of memory` и фиолетово-чёрных текстур ([SkinPrefetcher.java](src/main/java/com/chm/sexmod/client/SkinPrefetcher.java), [GirlRenderer.java](src/main/java/com/chm/sexmod/client/GirlRenderer.java))**:
  - В [SkinPrefetcher.java](src/main/java/com/chm/sexmod/client/SkinPrefetcher.java) добавлен LRU-кэш на максимум **16** кастомных текстур `skins/**` с вызовом `TextureManager.release(...)` при вытеснении, чтобы `DynamicTexture` для `4096×4096` скинов не забивали нативную память (`NativeImage.read: Out of memory`) при пролистывании меню; предзагрузка сокращена с `±2` до `±1`.
  - [GirlRenderer.java](src/main/java/com/chm/sexmod/client/GirlRenderer.java) обновляет LRU при рендере активных скинов (`SkinPrefetcher.touchTexture`).
  - Единственная `8192×8192` текстура (`skins/jenny/ext_jenny_x_bia_v2/texture.png`) приведена к `4096×4096` (`NEAREST`).

---

## [0.1.6.32] — 2026-11-29
### [FIX]
- **Восстановление исходных `4096×4096` HD-текстур для оставшихся `ext_*` скинов (`skins/**/texture.png`)**:
  - Из исходных архивов (`ResourcePackDS`, `ResourcePackWeb`, `ResourcePackOld`, `Jenny-Mod-Custom-Models-Archive`) найдены и восстановлены в исходном несжатом HD-качестве (`4096×4096` / `3096×3096`) ещё **85** из **106** `ext_*` скинов, ранее сжатых до `1024×1024` при импорте в `0.1.6.17`.

---

## [0.1.6.31] — 2026-11-29
### [FIX]
- **Возврат оригинальных несжатых HD-текстур (`skins/**/*.png`)**:
  - Все **356** кастомных PNG из `0.1.6.9.jar` (`4096×4096`) и **366** `ext_*` PNG из `0.1.6.17.jar` восстановлены без сжатия и без постобработки краёв — устранены белые швы и прозрачные дыры на груди/ягодицах, появившиеся после сжатия текстур в `0.1.6.10+`.
- **Удаление фейковых скинов из паков/анимаций ([skins_extra.json](src/main/resources/assets/sexmod/skins_extra.json))**:
  - Из [skins_extra.json](src/main/resources/assets/sexmod/skins_extra.json) (`310 → 293`) удалены **17** ошибочно попавших записей от анимаций/превью/readme (`Ellie missionary replacement`, `pack`, `readme`, неквадратные превью-картинки).
- **Раздевание кастомных скинов ([GirlModel.java](src/main/java/com/chm/sexmod/client/GirlModel.java))**:
  - Скрытие костей одежды (`bra`, `brar`, `bral`, `cloth`, `clothes`, `panties`, `underwear`, `bikini`, `skirt`, `shirt`, `apron`, `jacket`, `coat`, `hoodie`, `dress` кроме `Slime`) теперь применяется при `!isDressed()` для всех скинов без отдельной `nude`-модели.

---

## [0.1.6.30] — 2026-11-29
### [FIX]
- **Устранение белых швов на кастомных скинах (`skins/**/*.png`, `geo/skins/**`)**:
  - Все **722** кастомные текстуры в `skins/**` восстановлены из `0.1.6.24` (до поломки полупрозрачных границ до чисто белого `(255,255,255,255)` в `0.1.6.25–26`) и обработаны мягкой C-уровневой RGB-дилатацией краёв без изменения цвета непрозрачных пикселей.
  - Восстановлены чистые `.geo.json` из `0.1.6.26` (без `inflate` из `0.1.6.29`).
- **Центровка смещённых моделей и прозрачность граней ([GirlRenderer.java](src/main/java/com/chm/sexmod/client/GirlRenderer.java), `geo/skins/**`)**:
  - Отцентрованы модели с ненулевым X-смещением относительно хитбокса (`ellie/rize/nude.geo.json` и др.).
  - `GirlRenderer.getRenderType` возвращён на `RenderType.entityCutoutNoCull(texture)`, чтобы тонкие грани с инвертированными нормалями не отсекались в прозрачные полосы.

---

## [0.1.6.29] — 2026-11-29
### [FIX]
- **Откат сломанной пересадки `0.1.6.28` и закрытие геометрических щелей веерных кубов (`geo/skins/**`, [skins_extra.json](src/main/resources/assets/sexmod/skins_extra.json))**:
  - Восстановлены все **520** оригинальных кастомных `.geo.json` (`dressed`/`nude`/`shared`) и [skins_extra.json](src/main/resources/assets/sexmod/skins_extra.json) из `0.1.6.26` — возвращены родные волосы, аксессуары и корректное раздевание скинов без наложения на модель Дженни.
  - Для **360 527** повёрнутых и нулевой толщины веерных кубов груди и ягодиц (`boob*`, `cheek*`, `butt*`, `nipple*`, `flesh*`, `midSection`, `rside*`, `lside*`) применён точечный микро-`inflate` (`+0.018` без искажения UV), закрывающий субпиксельные T-junction щели под Iris Shaders.

---

## [0.1.6.28] — 2026-11-29
### [FIX]
- **Пересадка кастомных аксессуаров на чистую монолитную базу `Mine335` (`geo/skins/**`, [skins_extra.json](src/main/resources/assets/sexmod/skins_extra.json))**:
  - Для **472** кастомных `.geo.json` за основу взята чистая базовая модель `Mine335` (с масштабированием UV под разрешение скина и без искусственного UV Inset / сдвигов), а из кастомных файлов перенесены только уникальные кости волос, ушей, хвостов и аксессуаров (веерные пересекающиеся кубы `JennySP` полностью удалены).
  - **25** скинов без уникальных костей переключены напрямую на базовую модель `Mine335` (`model: null`), удалено **43** неиспользуемых `.geo.json` из `geo/skins/shared/`.

---

## [0.1.6.27] — 2026-11-29
### [FIX]
- **UV Inset для сглаженных граней кастомных скинов (`geo/skins/**`)**:
  - На `271 736` грани веерных сегментов груди/ягодиц в `514` кастомных `.geo.json` применён UV Inset (`0.2` UV-единицы с масштабом к разрешению, но не более `15%` от ширины/высоты грани), чтобы полигоны не цепляли белую обводку UV-развёртки в Iris Shaders.
- **Физика груди Слизня ([GirlModel.java](src/main/java/com/chm/sexmod/client/GirlModel.java))**:
  - `GirlType.SLIME` изолирован от `detachedChestOutfit` (в т.ч. `bra` под `boobsSlime`), а синхронизация `figure`/`dress`/`hat`/`boobsSlime` переведена на `copyBoneDelta` 1-в-1 от исходного снапшота без двойного умножения углов.
- **Очистка неполных и несовместимых кастомных сцен ([actions_extra.json](src/main/resources/assets/sexmod/actions_extra.json))**:
  - Из `actions_extra.json` (`516 → 467` сцен) удалены `21` сцена без кастомных `p<N>_*` клипов в циклах `slow`/`fast` и `28` сцен, анимирующих отсутствующие у персонажа кости; вычищено `146` осиротевших клипов.

---

## [0.1.6.26] — 2026-11-29
### [FIX]
- **Единый `RenderType.entityCutout` и полный Voronoi Edge Padding ([GirlRenderer.java](src/main/java/com/chm/sexmod/client/GirlRenderer.java), `skins/**`)**:
  - `GirlRenderer.getRenderType` переведён на `RenderType.entityCutout(texture)` (с backface culling) для устранения стыковых артефактов на кастомных моделях под Iris Shaders.
  - Ко всем **709** кастомным `.png` в `skins/**` применён полный Voronoi Edge Padding по всей площади пустого фона (распространение RGB ближайших пикселей без изменения `alpha=0` и с жёсткой альфой `>= 32 → 255`).
- **Починка цикла кастомных сцен и кросс-фильтрация ([GirlEntity.java](src/main/java/com/chm/sexmod/entity/GirlEntity.java), [actions_extra.json](src/main/resources/assets/sexmod/actions_extra.json))**:
  - Добавлен синхронизируемый флаг `STAGE_LOOP` в `GirlEntity` — кастомные клипы, стоящие в основном цикле, корректно зацикливаются вне зависимости от суффикса имени.
  - В `actions_extra.json` (`518 → 516` сцен) для `45` сцен в `slowClip` подставлен кастомный клип `p<N>_*` вместо стокового, удалены `15` осиротевших клипов и `2` некорректных кросс-сцены `Slime Sex` на Дженни с костями `slime`.

---

## [0.1.6.25] — 2026-11-29
### [FIX]
- **Срочный фикс разлёта кубов на кастомных скинах ([GirlRenderer.java](src/main/java/com/chm/sexmod/client/GirlRenderer.java))**:
  - Полностью удалены `computeCubeBounds`, `renderScaledAroundCenter` и `renderMicroScaledCube` (`1.004F`), возвращён штатный вызов `super.renderCubesOfBone` (сохранён отступ рукава в `renderOffsetCube`).
  - Добавлено кеширование классификации костей `BONE_HIDE_CLASS`, убравшее аллокации `toLowerCase()` на каждом кадре.
- **Текстуры кастомных скинов и валидация под сервер (`skins/**`, [skins_extra.json](src/main/resources/assets/sexmod/skins_extra.json), [actions_extra.json](src/main/resources/assets/sexmod/actions_extra.json))**:
  - Проверен порог альфы краёв (`>= 32 → 255`) и обновлён 3px UV Edge Bleed для `709` кастомных PNG в `skins/**` (без изменения `.geo.json`).
  - Подтверждено `0` битых ссылок по `310` скинам и `518` сценам и отсутствие клиентских зависимостей в серверной логике.

---

## [0.1.6.24] — 2026-11-29
### [FIX]
- **Микро-масштабирование кубов кастомных скинов и защита от вывернутых граней ([GirlRenderer.java](src/main/java/com/chm/sexmod/client/GirlRenderer.java), `geo/skins/**`)**:
  - В `GirlRenderer.renderCubesOfBone` для кубов кастомных скинов (`!skinId.isEmpty()`) добавлено масштабирование на `1.004F` вокруг геометрического центра куба (без искажения UV), закрывающее субпиксельные щели под Iris Shaders.
  - В `494` кастомных `.geo.json` нормализованы `5 771` куб с отрицательным `size` (`origin += size`, `size = -size`) для корректных нормалей без чёрных граней, а кости `LegL`/`LegR` приведены к единому стандарту `legL`/`legR`.
- **Безопасный fallback камеры сцен ([SceneCamera.java](src/main/java/com/chm/sexmod/client/SceneCamera.java), [GirlRenderer.java](src/main/java/com/chm/sexmod/client/GirlRenderer.java))**:
  - Добавлено отслеживание кости `head` и проверка `isSanePos` (высота над землёй и дистанция до `4` блоков) с автоматическим fallback на `head`/риг персонажа, если `boyCam`/`girlCam`/`Head2` отсутствуют или выходят за пределы.

---

## [0.1.6.23] — 2026-11-29
### [FIX]
- **Откат к `Mine335` и 3px UV Edge Padding для устранения белых швов (`geo/**`, `textures/entity/**`, `skins/**`)**:
  - Восстановлены оригинальные `26` базовых `.geo.json` и `62` `.png` текстуры из `Mine335` без ресайза LANCZOS, а также `508` оригинальных кастомных `.geo.json` из исходных архивов.
  - Ко всем **709** кастомным `.png` текстурам в `skins/**` применён 3-пиксельный UV Edge Bleed (заполнение RGB прозрачных пикселей вокруг UV-островов при сохранении `alpha=0`).
- **Склейка `slow`/`fast` стадий, чистые названия и воспроизведение сцен ([actions_extra.json](src/main/resources/assets/sexmod/actions_extra.json), [GirlEntity.java](src/main/java/com/chm/sexmod/entity/GirlEntity.java))**:
  - Кнопки в `actions_extra.json` пересобраны в единые 4-стадийные цепочки (`start` → `slow` ↔ `fast` → `cum`, `771 → 518` сцен, удалены `87` технических обрывков и `87` осиротевших клипов), убраны дублирующие кнопки `Fast` и приписки заменяемого стокового действия.
  - В `GirlEntity.toggleSpeedByPlayer` добавлен поиск `findFastStageIndex` для точного переключения `slow` ↔ `fast` (клавиша `I`) в многоступенчатых кастомных сценах.

---

## [0.1.6.22] — 2026-11-29
### [FIX]
- **Глобальная нормализация груди/ягодиц во всех кастомных скинах и оптимизация веса (`geo/skins/**`, `assets/**`)**:
  - Во всех **505** кастомных `.geo.json` (независимо от `texture_width`/`texture_height`) веерные поддеревья `boobs`/`booty`/`cheekL`/`cheekR` (`>8` кубов) заменены на эталонные из `Mine335` с пропорциональным масштабированием UV под разрешение каждой модели.
  - Сжаты `16` PNG-текстур `>1024px` (`LANCZOS` + жёсткая альфа-граница `128`), минифицированы `42` базовых `.geo.json`/`.animation.json` без округления float и дедуплицированы `11` одинаковых `geo/skins/shared/*.geo.json`.

---

## [0.1.6.21] — 2026-11-29
### [FIX]
- **Унификация кастомных скинов и морфа игрока под чистую геометрию `Mine335` (`geo/skins/**`)**:
  - В `70` кастомных моделях с `64x64` UV и раздутой веерной геометрией (`>700` кубов `JennySP`) поддеревья костей `boobs` и `booty` заменены на чистые эталонные из `Mine335` (с сохранением всех кастомных волос, ушей, хвостов и одежды).
  - Дочищены оставшиеся `24` куба с паразитным `±0.004` `inflate`, убирая заплатки на кастомных скинах и при перевоплощении игрока.

---

## [0.1.6.20] — 2026-11-29
### [FIX]
- **Откат базовых моделей и текстур к оригиналу `Mine335` (`geo/**`, `textures/entity/**`)**:
  - Из `549` `.geo.json` удалено экспериментальное микро-расширение `inflate: 0.005` (`280 956` кубов), вызывавшее «заплатки» на стыках под Iris Shaders.
  - Восстановлены все `26` базовых `.geo.json` и `62` базовых `.png` текстуры из `Mine335` (`jennydressed`, `jennynude`, `jenny.png`, `biadressed`, `bianude`, `bia.png`, `allie`, `cat`, `slime` и др.).
- **Фикс Z-fighting на руке партнёра ([GirlRenderer.java](src/main/java/com/chm/sexmod/client/GirlRenderer.java))**:
  - В `GirlRenderer.renderOffsetCube` для внешнего слоя рукава (`leftSleeve`/`rightSleeve` и `cubes[7]`/`cubes[0]` рига `steve`) задан стандартный ванильный отступ `+0.25F` в единицах модели от центра куба.

---

## [0.1.6.19] — 2026-11-29
### [FIX]
- **Устранение субпиксельных швов на скруглённой груди и ягодицах (`geo/**`)**:
  - В `549` моделях `.geo.json` к `280 591` повёрнутому кубу сегментов груди и ягодиц (`boob*`, `booty`, `cheek*`, `flesh*`, `butt*`, кроме `nipple*` и `armor*`) добавлено микро-расширение `inflate: 0.005`, убирающее тёмные пунктирные щели под Iris Shaders.
- **Скрытие проп-костей у Maffet и других кастомных скинов ([GirlModel.java](src/main/java/com/chm/sexmod/client/GirlModel.java), [GirlRenderer.java](src/main/java/com/chm/sexmod/client/GirlRenderer.java))**:
  - Кости пропов (`spider_web`, `spider_web_3`, `cobweb`, `web`, `donut`, `bakchair`, `sofa`) добавлены в `HIDDEN_UNLESS_SCENE` и принудительно скрываются вне сцен (включая паутину у скина `Maffet`).
- **Z-fighting на руках во время анимаций ([GirlRenderer.java](src/main/java/com/chm/sexmod/client/GirlRenderer.java), `geo/**`)**:
  - В `GirlRenderer.renderOffsetCube` масштабирование внешнего рукава (`1.012F`) перенесено в центр куба вместо начала координат кости, а к `31` перекрывающемуся кубу рукавов NPC добавлен `inflate: 0.005`.

---

## [0.1.6.18] — 2026-11-29
### [FIX]
- **Полная валидация сцен, геометрии скинов и логов ([actions_extra.json](src/main/resources/assets/sexmod/actions_extra.json), [skins_extra.json](src/main/resources/assets/sexmod/skins_extra.json))**:
  - Проверены все **771** сцен в `actions_extra.json`: все клипы существуют в `.animation.json` и содержат ключевые кадры движения (`0` мёртвых сцен).
  - Проверены все **311** скинов в `skins_extra.json`: `30` скинов с неполной/сломанной иерархией костей переведены на базовую геометрию персонажа, `1` несовместимый скин (`goblin/ext_goblin_teddies` без `legL`/`legR`) удалён (итого **310** валидных скинов).
  - Проверен `latest.log`: ошибок от `sexmod`, `Unable to find animation`, `Bone not found` и `JsonParseException` не обнаружено.

---

## [0.1.6.17] — 2026-11-29
### [NEW]
- **Интеграция паков из `ResourcePackDS\New` ([skins_extra.json](src/main/resources/assets/sexmod/skins_extra.json), [actions_extra.json](src/main/resources/assets/sexmod/actions_extra.json))**:
  - Распаковано **103** уникальных архива (пропущено **4** устаревших дубля по приоритету `fix`/`v2`/`rework`/`final`/дате).
  - Добавлено **110** новых уникальных скинов (итого в `skins_extra.json`: **311**) с дедупликацией по SHA-256 пары `geo + texture` (`11` дублей отсеяно), ресайзом `>1024px` PNG (`LANCZOS`) и жёсткой зачисткой альфы краёв (`alpha < 128 → 0`, `>= 128 → 255`), точными координатами `.geo.json` (нормализация GeckoLib 4 без `round(3)` и сдвигов `±0.004`) и автогенерацией персональных `hand.png`.
  - Добавлено **533** новых законченных сцен (итого в `actions_extra.json`: **771**) с математической дедупликацией траекторий кейфреймов (`>= 97%`, отсеяно `811` дублей) и фильтрацией одиночных технических обрывков (`_start`, `_intro`, `_cum`, `_loop`, `_fast`, `_slow` и т.п.).

---

## [0.1.6.16] — 2026-11-29
### [FIX]
- **Геометрия Луны, Биа, Слизня и полупрозрачные швы скинов (`geo/**`, [bia.png](src/main/resources/assets/sexmod/textures/entity/bia/bia.png))**:
  - Восстановлены чистые оригинальные `.geo.json` без костыльных сдвигов `±0.004` и удалений дублей (26 базовых из `Mine335`, `ellie/dressed.geo.json` из `JennySP`, 398 кастомных из исходных ресурспаков + зачищены оставшиеся 37 сдвинутых кубов).
  - Убраны полупрозрачные края LANCZOS-фильтрации на 251 непрозрачной текстуре (восстановление RGB + чёткая альфа `>= 64 → 255`), что убрало прозрачные щели и швы на груди, поясе и руках скинов; на `bia.png` закрашена пустая нижняя грань торса (`[46..51, 33..36]`).
- **Запрет фута-костей и поиск в ActionScreen ([GirlModel.java](src/main/java/com/chm/sexmod/client/GirlModel.java), [GirlRenderer.java](src/main/java/com/chm/sexmod/client/GirlRenderer.java), [ActionScreen.java](src/main/java/com/chm/sexmod/client/ActionScreen.java))**:
  - Откачен сломанный `slime/nude.geo.json` с лишними костями `cock2`/`ballL2`; добавлено принудительное рекурсивное скрытие всех `futa*`/`cock*`/`penis*`/`nut*`/`ballL*`/`ballR*` костей вне рига `steve` в `GirlModel` и `GirlRenderer`.
  - Поле «Поиск сцен...» в `ActionScreen` перенесено с левой панели компаньона на правую панель сцен над списком анимаций.
- **Рука от 1-го лица и плавная голова на F5 в морфе ([SexModClient.java](src/main/java/com/chm/sexmod/client/SexModClient.java), [GirlSkins.java](src/main/java/com/chm/sexmod/GirlSkins.java), [skins_extra.json](src/main/resources/assets/sexmod/skins_extra.json))**:
  - Сгенерированы персональные `hand.png` из UV `lowerArmR`/`armR` для 123 скинов `skins_extra` и 32 вшитых скинов в `GirlSkins.java` (включая `goblin/hellokitty`), заменив общие/отсутствующие руки-заглушки.
  - В `renderPlayerOverride` добавлена полная интерполяция `Mth.rotLerp(pt, ...)` для `yBodyRot`, `yHeadRot`, `yRot` и `xRot`, устраняющая частое дёрганье модели при вращении головы в F5.
- **Генерация особняка Элли без котлована ([SafeJigsawStructure.java](src/main/java/com/chm/sexmod/worldgen/SafeJigsawStructure.java), [ellie.json](src/main/resources/data/sexmod/worldgen/structure/ellie.json))**:
  - `SafeJigsawStructure` сканирует сетку 5×5 и для структур с цоколем (`start_height < 0`) ориентируется от `maxSurface`, а в `ellie.json` выставлены `max_slope: 3` и `check_radius: 16`, чтобы первый этаж (`y=3`) не проваливался в яму на склонах.

---

## [0.1.6.15] — 2026-11-29
### [FIX]
- **Z-fighting и прозрачность Биа ([biadressed.geo.json](src/main/resources/assets/sexmod/geo/bia/biadressed.geo.json), [bia.png](src/main/resources/assets/sexmod/textures/entity/bia/bia.png))**:
  - Восстановлены `biadressed.geo.json`, `bianude.geo.json` и `bia.png` из `Mine335` (сжатие `1024px` с сохранением жёсткой альфы без полупрозрачных дыр в одежде).
  - По всем `.geo.json` удалено **4 733** дублирующих куба и разведены **303** компланарных наложенных куба (`+0.004`), что убирает полосы Z-fighting на волосах Луны, груди Слизня и кастомных скинах.
- **Строгое скрытие `armor*` и Z-fighting на руке партнёра ([GirlModel.java](src/main/java/com/chm/sexmod/client/GirlModel.java), [GirlRenderer.java](src/main/java/com/chm/sexmod/client/GirlRenderer.java), [PartnerSkinLayer.java](src/main/java/com/chm/sexmod/client/PartnerSkinLayer.java))**:
  - Возвращено строгое скрытие всех костей `armor*` (включая `armorBoobs` у Луны и принудительный сброс в `preRender` до первого кадра в `TransformScreen`).
  - Риг игрока в `PartnerSkinLayer` переведён на `entityCutout` + микро-масштаб `1.006F` для второго слоя рукава (`cubes[7]` / нижний рукав), устраняющий полосатый Z-fighting на руке.
- **Генерация Элли и рамка в структуре Слизня ([ellie.json](src/main/resources/data/sexmod/worldgen/structure/ellie.json), `ellie.nbt`, `ssa.nbt`)**:
  - Особняк Элли выставлен на `start_height: -3` с `terrain_adaptation: "none"` и восстановленным надземным воздухом (`y=3..7`), чтобы первый этаж стоял на земле без котлована.
  - В `ssa.nbt` (структура Слизня) исправлено направление рамки (`Facing: 5` к блоку) и предмет заменён на чистую `minecraft:map`.
### [NEW]
- **Дедупликация сцен и поиск/скролл в меню ([actions_extra.json](src/main/resources/assets/sexmod/actions_extra.json), [ActionScreen.java](src/main/java/com/chm/sexmod/client/ActionScreen.java), [TransformScreen.java](src/main/java/com/chm/sexmod/client/TransformScreen.java))**:
  - Выполнена математическая дедупликация сцен по кейфреймам (>= 97% совпадения): `264 → 238` сцен, удалено `96` неиспользуемых клипов, одинаковые названия с разными анимациями помечены `(Var 2)`, `(Var 3)`.
  - Добавлены поля поиска (`EditBox`) и скролл колесиком мыши (`mouseScrolled`) в `ActionScreen` и `TransformScreen`.

---

## [0.1.6.14] — 2026-11-29
### [FIX]
- **Физика одежды на груди и баг у Луны ([GirlModel.java](src/main/java/com/chm/sexmod/client/GirlModel.java))**:
  - Добавлена синхронизация дельты вращения/смещения от `boobs` на отделённые кости одежды груди (`detachedChestOutfit`, прикреплённые к торсу у кастомных скинов), чтобы при ходьбе/беге наряд двигался вместе с грудью.
  - Для Луны дочерние детали лифа (`braLside2`, `braRside2`, `midsection13` под `armorBoobs`) отделены от скрытия нагрудника и переключаются по `isDressed()`, а уход `boobs` внутрь торса в анимации бега ограничен.
- **Сверка базовых анимаций и восстановление кастомных `.geo.json`**:
  - Проверены все 11 базовых `.animation.json` против `Mine335` (`0` потерянных базовых клипов); из исходных паков восстановлены точные не округлённые float-координаты/UV для **399** кастомных `.geo.json` (из 403).
- **Точное скрытие брони и фикс левой руки в сценах ([GirlArmorHelper.java](src/main/java/com/chm/sexmod/client/GirlArmorHelper.java), [GirlRenderer.java](src/main/java/com/chm/sexmod/client/GirlRenderer.java), [PartnerSkinLayer.java](src/main/java/com/chm/sexmod/client/PartnerSkinLayer.java))**:
  - Скрытие `armor*` ограничено строго стандартными слотами из `GirlArmorHelper.isMappedArmorBone`, чтобы не пропадали декоративные элементы наряда на кастомных скинах.
  - При рендере рук партнёра в сценах (`leftArmSteve`/`rightArmSteve`/`*Alex`) отфильтрованы 24 выпирающих зубца локтевого колеса — рендерятся только чистые кубы руки и второго слоя (`cubes[0]` и `cubes[7]`).

---

## [0.1.6.13] — 2026-11-29
### [FIX]
- **Устранение просветов на руках/волосах/одежде ([GirlRenderer.java](src/main/java/com/chm/sexmod/client/GirlRenderer.java), [PartnerSkinLayer.java](src/main/java/com/chm/sexmod/client/PartnerSkinLayer.java))**:
  - `RenderType` возвращён на `entityCutoutNoCull(texture)`, чтобы односторонние и вывернутые грани моделей (руки/волосы Луны, одежда скинов) не отсекались culling'ом и не просвечивали.
- **Поза предпросмотра и одежда Луны ([TransformScreen.java](src/main/java/com/chm/sexmod/client/TransformScreen.java), [GirlModel.java](src/main/java/com/chm/sexmod/client/GirlModel.java))**:
  - В `TransformScreen` превью-сущности передаётся актуальный `tickCount` для проигрывания `idle`-анимации (руки лежат естественно вместо rest-позы).
  - У Луны `LUNA_OUTFIT_BONES` очищен от дочерних костей `armorBoobs`, чтобы не конфликтовать с логикой скрытия брони.
- **Звуки сцен Слизня и кастомных сцен ([CueSounds.java](src/main/java/com/chm/sexmod/client/CueSounds.java))**:
  - Добавлен fallback на общие звуковые события `jenny|*` и ключевые слова (`cum`, `pound`, `thrust`, `insert`, `touch`), чтобы сцены вроде `blowjob` у Слизня и новые сцены из паков не теряли озвучку.

---

## [0.1.6.12] — 2026-11-29
### [FIX]
- **Фейковая алмазная броня в выборе облика ([GirlRenderer.java](src/main/java/com/chm/sexmod/client/GirlRenderer.java))**:
  - В `renderCubesOfBone` для любых костей `armor*` запрещён откат в `super.renderCubesOfBone` — если на сущности или в превью нет реальной брони, сырые кубы брони из `.geo.json` никогда не рисуются (убирает фейковую алмазную броню и перекрытие груди на скинах вроде `Хэллоуин`).
- **Восстановление точной геометрии (убрано округление `round(3)` у базовых `.geo.json`)**:
  - Возвращены оригинальные точные координаты и UV для **31** базового `.geo.json` (из `Mine335` и `JennySP`), чтобы устранить мерцание румянца на лице, зазубренность швов и разрыв скруглённых сгибов рук.

---

## [0.1.6.11] — 2026-11-29
### [FIX]
- **Баг со Стивом в превью кастомных скинов ([GirlRenderer.java](src/main/java/com/chm/sexmod/client/GirlRenderer.java))**:
  - В `GirlRenderer.preRender` добавлено принудительное рекурсивное скрытие костей `steve`, `alex` и `steve2` на активной `BakedGeoModel` вне сцен, что полностью убирает появление лишнего Стива на превью кастомных скинов (`Zhu Yuan`, `Ankha Goth` и др.).
- **Просвечивание стыков и артефакт на левой руке в Iris ([GirlRenderer.java](src/main/java/com/chm/sexmod/client/GirlRenderer.java), [PartnerSkinLayer.java](src/main/java/com/chm/sexmod/client/PartnerSkinLayer.java))**:
  - `RenderType` переключён с `entityTranslucentCull` / `entityCutoutNoCull` на `RenderType.entityCutout(texture)`: сохранён backface culling против Z-fighting (в том числе на скруглённой левой руке партнёра), но убрано полупрозрачное смешивание Iris, из-за которого просвечивали швы и фон сквозь грудь и конечности.

---

## [0.1.6.10] — 2026-11-29
### [PERF]
- **Оптимизация VRAM и размера мода**:
  - Все **266** HD-текстур (>1024px) пропорционально уменьшены до максимума **1024px** (`LANCZOS`, `optimize=True`) — сэкономлено **137.67 МБ** на текстурах и до 16× меньше VRAM на каждый скин.
  - В **445** `.geo.json` и `.animation.json` числа с плавающей точкой округлены до 3 знаков после запятой (сэкономлено **30.85 МБ** JSON).

---

## [0.1.6.9] — 2026-11-29
### [FIX]
- **Глубокая чистка кнопок сцен и неиспользуемых клипов ([actions_extra.json](src/main/resources/assets/sexmod/actions_extra.json))**:
  - Из меню `ActionScreen` убраны все обрывочные/переходные/технические клипы (`_start`, `_intro`, `_end`, `_outro`, `_cum`, `_loop`, `_fast`, `_slow`, `_part`, `_transition` и т.п.) и дубликаты: оставлено **264** законченных многоэтапных сцен (по 1 кнопке на сцену).
  - Из `.animation.json` удалено **1 181** неиспользуемых лишних клипов (оставлены базовые клипы и **1 130** используемых в законченных сценах).

---

## [0.1.6.8] — 2026-11-29
### [FIX]
- **Углубление вокруг особняка Элли ([ellie.json](src/main/resources/data/sexmod/worldgen/structure/ellie.json))**:
  - Для `ellie` отключён `Beardifier` (`"terrain_adaptation": "none"`, `"start_height": -8`), чтобы подвал `y=0..7` врезался в грунт без выкапывания глубокой ямы вокруг дома.
- **Фильтрация сцен и счётчик страниц ([actions_extra.json](src/main/resources/assets/sexmod/actions_extra.json), [ActionScreen.java](src/main/java/com/chm/sexmod/client/ActionScreen.java))**:
  - Из `actions_extra.json` удалены все одиночные/промежуточные/технические клипы (`payment`, `throwpearl`, `wave`, одиночные `fast`/`cum` и др.) — оставлены только **280** полноценных многоэтапных сцен.
  - В `ActionScreen` добавлен счётчик страниц (`Стр. X/Y`).
- **Устранение фризов при переключении скинов ([SkinPrefetcher.java](src/main/java/com/chm/sexmod/client/SkinPrefetcher.java))**:
  - Добавлена асинхронная предзагрузка соседних (±2) текстур в `Util.ioPool()`, выносящая тяжёлое декодирование PNG (до 4096×4096) с Render Thread.

---

## [0.1.6.7] — 2026-11-29
### [NEW]
- **Генерация структур и совместимость с Tectonic v2 / Lootr ([SafeJigsawStructure.java](src/main/java/com/chm/sexmod/worldgen/SafeJigsawStructure.java), [ModStructures.java](src/main/java/com/chm/sexmod/registry/ModStructures.java))**:
  - Добавлен `sexmod:safe_jigsaw` с проверкой 5 точек (`WORLD_SURFACE_WG` / `OCEAN_FLOOR_WG`): дома больше не спавнятся в воде или на крутых обрывах Tectonic v2, а корабль Луны (`luna`) генерируется только в глубоком океане.
  - Устранена канава вокруг домов `jenny`, `bia`, `ellie` (`start_height`, очистка внешнего подземного воздуха и `DataVersion: 3955` + `waterlogged` + `*_wall` в `.nbt`), исправлены двери Элли и стёкла Дженни; сундуки с `LootTable` полностью совместимы с Lootr.
- **Мега-пак уникальных скинов и сцен (`+201` скин, `+2 311` клипов, `+1 350` действий)**:
  - Из `ResourcePackOld`, `ResourcePackWeb` и `ResourcePackDS` перенесены все уникальные скины (`skins_extra.json`) и сцены (`actions_extra.json`) с дедупликацией `.geo.json`/`hand.png` по SHA-256, минификацией JSON и lossless-сжатием PNG.
  - В `TransformScreen` добавлены 2 меню друг над другом (выбор NPC сверху + выбор скина снизу со счётчиком `X/Y`) и сброс `GL_DEPTH_BUFFER_BIT` на превью; для Луны включена кнопка «Раздеться / Одеться» (`bra`/`cloth`).
### [FIX]
- **Сетевая безопасность и оптимизация (1 350 сцен / 263 скина)**:
  - `ActionPayload`, `SelectSkinPayload` и `SelectGirlFormPayload` переведены на компактные `VarInt` индексы с жёсткой проверкой границ и дистанции на сервере (`registrar("6")`), ограничена длина строк в S2C-пакетах.
  - В `GirlActions` добавлен O(1) кэш `RESOLVED_CACHE`, в `GirlRenderer` — `getRenderBoundingBoxForCulling` для Sodium, в `GirlSkins` прогрев при старте ограничен 11 базовыми текстурами (остальные 252 грузятся лениво).

---

## [0.1.6.6] — 2026-11-29
### [FIX]
- **Краш при нажатии F5 / рендере предметов в руках ([GirlRenderer.java](src/main/java/com/chm/sexmod/client/GirlRenderer.java))**:
  - В `translateToHandAnchor` добавлены проверки на `null` для `cube`, `quad` и `vertex`, чтобы плоские/безгранные кубы в `.geo.json` не вызывали `NullPointerException` на `GeoQuad.vertices()`.
- **Восстановление базового скина Allie и совместимости геометрий**:
  - Возвращены оригинальные `allie/allie.geo.json`, `allie/allie.png`, `bee/armored.geo.json` и `kobold/kobold.geo.json` из базового порта, чтобы хвост джинна и текстуры Allie не ломались от переразвёрнутой модели `JennySP`.
- **Фикс быстрого автоповтора клавиши `I` при зажатии ([SexModClient.java](src/main/java/com/chm/sexmod/client/SexModClient.java))**:
  - Переход этапа сцены по `ADVANCE` (`I`) теперь срабатывает ровно один раз на фронт нажатия (`advanceDown && !wasAdvanceDown`), игнорируя системный key-repeat при удержании клавиши.

---

## [0.1.6.5] — 2026-11-29
### [FIX]
- **Устранение мерцания моделей (Z-fighting) и зазоров на шее/бедрах ([GirlRenderer.java](src/main/java/com/chm/sexmod/client/GirlRenderer.java))**:
  - Тип рендеринга переключён с `RenderType.entityCutoutNoCull` на `RenderType.entityTranslucentCull`: включён backface culling, благодаря чему смежные грани моделей и Iris-шейдеры больше не мерцают (нет Z-fighting), а полупрозрачные слои и контуры сглажены.
  - Из `JennySP-forge-1.20.1-2.7.4.jar` перенесены сглаженные базовые геометрии (`jennydressed`, `jennynude`, `biadressed`, `bianude`, `slime/nude`, `kobold`, `allie`, `bee/armored`) и обновлённые базовые текстуры (`jenny`, `bia`, `allie`), устраняющие зазор у шеи и угловатые квадраты снизу.
- **Выравнивание оружия/предметов в руках ([GirlRenderer.java](src/main/java/com/chm/sexmod/client/GirlRenderer.java))**:
  - Привязка `MAINHAND` и `OFFHAND` теперь динамически определяется по наличию костей `weapon`/`offhand` в конкретной модели, с автоматическим откатом на `lowerArmR`/`lowerArmL` и расчётом точной точки кисти по габаритам кубов руки (до снятия rest-вращения).
  - Угол оружия в руке скорректирован по схеме `JennySP` (`XP(90)` -> смещение в кисти -> `XP(180)` + `YP(-20)` / `YP(200)` для второй руки), так что мечи/инструменты лежат ровно вдоль тела в ладони и не заваливаются внутрь.
- **Боевые и двигательные анимации NPC и перевоплощения ([GirlEntity.java](src/main/java/com/chm/sexmod/entity/GirlEntity.java), [SexModClient.java](src/main/java/com/chm/sexmod/client/SexModClient.java))**:
  - В контроллер анимаций `GirlEntity` добавлена поддержка боевых/боевых-защитных состояний для всех NPC и прокси-игрока: чередующиеся удары (`attack0` / `attack1` / `attack2`), бег в погоне/спринте (`run` / `fastwalk`), присед (`crouch_idle` / `crouch_walk`), плавание (`swim`), натяжение лука/арбалета (`bowcharge` / `crossbowcharge`) и блок щитом (`shieldup` / `shield`).
  - Недостающие клипы (`crossbowcharge`, `shield*`, `shieldup*`, `swim`, `sleep`, `trident*`, а также `crouch_*` / `fly` для Galath) вшиты из `JennySP` в базовые `.animation.json`.
  - В `SexModClient` для прокси-перевоплощения синхронизируются слоты брони (`HEAD/CHEST/LEGS/FEET`), спринт, плавание и использование лука/арбалета/щита.

---

## [0.1.6.4] — 2026-11-29
### [NEW]
- **Механика компаньона и левая панель меню (`ActionScreen`)**:
  - Слева в меню взаимодействия с NPC добавлена панель управления с иконками предметов: **Инвентарь**, **Следовать / Стоп**, **Задать дом**, **Идти домой**, **Охрана (ВКЛ / ВЫКЛ)**.
  - Добавлен полноценный экран экипировки и рюкзака (`GirlInventoryMenu` / `GirlInventoryScreen` + 3D-превью спутницы): 4 слота брони (`HEAD`, `CHEST`, `LEGS`, `FEET`), слот оружия/инструмента (`MAINHAND`), слот щита/предмета (`OFFHAND`) и 8 слотов хранения с сохранением в NBT и дропом при смерти.
  - Реализованы лёгкие серверные AI-цели в [GirlEntity.java](src/main/java/com/chm/sexmod/entity/GirlEntity.java): следование за владельцем с безопасным телепортом на дистанции, возврат в заданную точку дома (`HOME_POS`), ограниченный прогулочный радиус возле дома и защита владельца с оружием без тяжёлого сканирования сущностей на каждом тике.
- **Отображение надетой брони ([GirlArmorHelper.java](src/main/java/com/chm/sexmod/client/GirlArmorHelper.java), [GirlModel.java](src/main/java/com/chm/sexmod/client/GirlModel.java))**:
  - Надетые шлем, кираса, поножи и ботинки теперь отображаются на `armor*`-костях модели с ванильными/модовыми текстурами (`ArmorMaterial.Layer`), покраской кожаной брони и эффектом зачарования.
- **Вшитые скины и анимации из `jennysp.biz` и `JennySP-forge-1.20.1-2.7.4.jar`**:
  - В [GirlSkins.java](src/main/java/com/chm/sexmod/GirlSkins.java) вшиты **24 новых уникальных скина** (Ellen Joe, Zhu Yuan, Mita, Marin Kitagawa, Astolfo, Creeper Girl, Медсестра, Jane Doe, Yi Xi, Alex Bunny, Furina, Frieren, Arlecchino, Sparkle, Tomimi, Офис-леди, Specter, Rize Kamishiro, Celeste, Poison Queen, Sopherina, Hello Kitty, Vanilla Slime, Albedo) с минифицированными `.geo.json`.
  - Вшиты анимации приседания `crouch_idle` / `crouch_walk` из `JennySP` для Allie, Bee, Bia, Cat/Luna, Goblin, Jenny и Slime, а также **5 новых альт-сцен** (`missionary_alt`, `blowjob_alt`, `missionary_bed`, `vaginal_close`, `reverse_cowgirl`) в [GirlActions.java](src/main/java/com/chm/sexmod/GirlActions.java).

### [FIX]
- **Окончательный фикс ориентации предметов/оружия от 3-го лица ([GirlRenderer.java](src/main/java/com/chm/sexmod/client/GirlRenderer.java))**:
  - В `BlockAndItemGeoLayer` перед поворотом предмета добавлено снятие строительного rest-наклона по всей цепочке предков (`cancelAncestorRestRotations`), что убирает встроенные `-140°` на `lowerArmR` и `20°` на `armR`, оставляя только живую анимацию; клинки смотрят ровно вперёд-вверх в кулаке на всех персонажах, а щиты корректно ориентированы на руке.
- **Серверная совместимость (Dedicated Server)**:
  - Из общего предмета [AlliesLampItem.java](src/main/java/com/chm/sexmod/item/AlliesLampItem.java) удалены все клиентские импорты и прямые ссылки на `BlockEntityWithoutLevelRenderer` (вынесено в `SexModClient`), исключён риск `NoClassDefFoundError` на сервере.

## [0.1.6.3] — 2026-11-29
### [FIX]
- Исправлен поворот предметов/оружия в руках от 3-го лица для всех персонажей и скинов ([GirlRenderer.java](src/main/java/com/chm/sexmod/client/GirlRenderer.java)): переопределён `renderForBone`, чтобы `BlockAndItemGeoLayer` не применял поворот кости `weapon` повторно (дважды); локальный наклон пустых костей `weapon`/`offhand` снимается перед единым ванильным углом (`-80°` по X в системе предплечья), убран двойной рендер меча у Слизня в обнажённом виде и поправлена длина руки гоблина (`-0.14F`).
- Исправлена гонка смены модели в [GirlModel.java](src/main/java/com/chm/sexmod/client/GirlModel.java): сброс `head` до анимации берётся напрямую из активного процессора костей, а `layoutCache` ограничен от удержания старых моделей при перезагрузке ресурспаков.
- Исправлен бросок взрывного/туманного зелья и использование лампы прямо при наведении на NPC ([GirlEntity.java](src/main/java/com/chm/sexmod/entity/GirlEntity.java)): `mobInteract` пропускает эти предметы вместо перехвата в меню.

### [UPDATE]
- Оптимизация памяти и FPS (по итогам разбора heapdump `hprof` и логов):
  - В [GeoRepair.java](src/main/java/com/chm/sexmod/GeoRepair.java) убрано принудительное дробление каждого повёрнутого куба в отдельную дочернюю кость `_cr` (GeckoLib 4.9.3 нативно крутит `GeoCube` через `RenderUtil.rotateMatrixAroundCube`): число костей в загруженных моделях снижается примерно в 7–9 раз (`~136.5 тыс. -> ~17.8 тыс.`), экономя десятки мегабайт ОЗУ и матрицы трансформации на каждом кадре.
  - В [TransformScreen.java](src/main/java/com/chm/sexmod/client/TransformScreen.java) ленивое создание превью-сущностей (1 на тип NPC вместо 37 сразу) с очисткой при закрытии; в [SexModClient.java](src/main/java/com/chm/sexmod/client/SexModClient.java) убран лишний вызов `setItemSlot` на каждом кадре без смены предмета.

## [0.1.6.2] — 2026-11-28
### [NEW]
- Из `ResoucePackOld\animations` вшиты полноценные переделанные сцены от старта до финала: Биа — **«Наездница»** (`Bia CowGirl`), Би — **«Анал»** (`Bee Anal`), Дженни — **«Миссионерская»** (`JennyMissionary`); убрана обрезанная «альт.»-кнопка Биа, а «Анал» Элли-джинна переименован без лишних пометок.

### [FIX]
- Исправлено размытие коробки выбора скина в [ActionScreen.java](src/main/java/com/chm/sexmod/client/ActionScreen.java) и [TransformScreen.java](src/main/java/com/chm/sexmod/client/TransformScreen.java): фон карточек рисуется в `renderBackground` после блюра и до виджетов, а превью и текст — после `super.render`.
- Исправлен угол меча/инструмента в руке от 3-го лица ([GirlRenderer.java](src/main/java/com/chm/sexmod/client/GirlRenderer.java)): остриё развёрнуто вверх-вперёд (`+75°` по X для `weapon`, `+35°` для плоских костей) вместо направления в землю.

## [0.1.6.1] — 2026-11-28
### [FIX]
- Исправлен краш GeckoLib 4 `Invalid model resource path provided` при выборе скина у NPC: все `.geo.json` модели скинов перенесены в `assets/sexmod/geo/skins/...` ([GirlSkins.java](src/main/java/com/chm/sexmod/GirlSkins.java)).
- В [TransformScreen.java](src/main/java/com/chm/sexmod/client/TransformScreen.java) и [SexModClient.java](src/main/java/com/chm/sexmod/client/SexModClient.java) добавлен флаг `renderingHumanPreview`, чтобы пункт «Человек (обычный скин)» всегда показывал настоящий скин игрока, даже если игрок уже превращён в NPC.
- Выровнен поворот предметов в руках от 3-го лица (`BlockAndItemGeoLayer` в [GirlRenderer.java](src/main/java/com/chm/sexmod/client/GirlRenderer.java)): учтён встроенный наклон кости `weapon` `[-79.65, 14.77, -87.34]` и добавлен правильный наклон вперёд-вверх.

## [0.1.6.0] — 2026-11-28
### [NEW]
- В меню ПКМ (`ActionScreen`) сверху над плашкой имени добавлен **селектор скинов** (стрелки `<` / `>` + живое мини-превью модели), вшиты **25 уникальных скинов** из ресурспаков для Дженни, Элли, Биа, Луны, Элли-джинна, Би и Галат (загружаются лениво только при выборе, без расхода ОЗУ на старте), а также выбор скина добавлен в `TransformScreen`.
- Вшиты **кастомные анимации из ресурспаков** отдельными кнопками без перезаписи стока: Элли — *«Миссионерская (присед)»*, Биа — *«Лёжа сзади (альт.)»*, Луна — *«Миссионерская»*, Элли-джинн — *«Анал (кастом)»*.
- В меню ПКМ добавлен визуальный отступ-разделитель перед действиями *«Помахать»*, *«Сделай меня богатым»* и *«Одеться / Раздеться»*.
- В `FileLoaderMixin` добавлен авто-мерж одно-клиповых внешних ресурспаков со стоковыми анимациями и нормализация массивов `[x,y,z]` в `AnimationRepair`, чтобы сторонние паки не ломали `idle`/`walk`/`strip`.

### [FIX]
- Убрана лишняя левая рука в 1-м лице при превращении в NPC (`RenderHandEvent` теперь рендерит только `MAIN_HAND`).
- Исправлена модель игрока в инвентаре (`InventoryScreen`): при открытии инвентаря от 1-го лица теперь отображается выбранный NPC вместо Стива.
- Исправлено выворачивание рук, плеч и застревание меча в спине от 3-го лица: в `GirlModel` убрано зануление `lowerArmR`/`armR`/`upperBody`, сбрасывается только `InitialSnapshot` головы; удары/приседание прокси используют родные анимации `attack0` и `crouchwalk`/`crouchidle`.
- Исправлена команда «Одеться / Раздеться» (`GirlEntity.tick`): убран преждевременный `endScene()` на тике смены одежды, анимация разворота теперь проигрывается полностью.

## [0.1.5.1] — 2026-11-28
### [FIX]
- Исправлена деформация/провал головы при движении в облике NPC (`GirlModel`): убран эффект накопления поворота `head`/`upperBody`/`armR` в клипах без ключевых кадров на эти кости и добавлен корректный поворот головы по `yHeadRot - yBodyRot`.
- Рука от 1-го лица при превращении переведена на точную ванильную модель руки `2×6×2` с оригинальными текстурами `textures/entity/<char>/hand.png` для всех 11 NPC (добавлены `goblin/hand.png` и `manglelie/hand.png`).
- Исправлено положение предметов в руках (`BlockAndItemGeoLayer`): привязано к костям `weapon` и `offhand` с оригинальными углами `+90°` / `+200°` и масштабом `0.75F` (предметы больше не торчат из спины/таза).
- Убраны дублирующиеся реплики в `NpcChatOverlay` (`summonMSG4/5`, `summon_normalMSG2..5`) и расширен антиспам одинаковых фраз до `3.5` сек.

## [0.1.5.0] — 2026-11-28
### [UPDATE]
- Объединено в одно ванильное зелье (`sexmod:horny_potion`, обычное/взрывное/туманное):
  - **Выпить самому** — открывает выбор превращения в любого NPC (или остаться человеком), без тошноты.
  - **Бросить в NPC** — накладывает эффект на персонажа (с сердечками), и все его услуги становятся бесплатными.
- В превью превращённого игрока (`TransformScreen`) сохраняются/восстанавливаются углы локального игрока — камера мира больше не вращается при открытии окна на пункте «Человек».
- При выбранном облике NPC добавлена **женская Geo-рука выбранного персонажа от 1-го лица** (`RenderHandEvent`) со взмахом при копании/ударе, а в 3-м лице отображаются предметы в обеих руках (`BlockAndItemGeoLayer`), наклон головы по вертикали, приседание и анимация взмаха рукой.
- Исправлен перевод `boobjob` / `paizuri` на понятное «Между грудей».

### [FIX]
- Исправлен баг рендера **Лампы Элли** (`AlliesLampRenderer`): скрыты встроенные в `lamp.geo.json` кости гигантских рук Стива (`rightArm`/`leftArm`), торчавшие в слоте инвентаря, в 1-м и 3-м лице; добавлен ровный вид в GUI.
- Убрана ложная пометка `0× / Бесплатно` в меню ПКМ в креативе без зелья (`ActionScreen` теперь ориентируется только на реальный эффект зелья на NPC `isHornyFree`).
- Добавлена текстура иконки эффекта `Возбуждение` ([horny_potion.png](src/main/resources/assets/sexmod/textures/mob_effect/horny_potion.png)) — убрана чёрно-фиолетовая шашка.

## [0.1.4.1] — 2026-11-28
### [FIX]
- Исправлен краш при запуске в NeoForge 1.21.1: `RegisterBrewingRecipesEvent` перенесён с `modBus` на игровую шину `NeoForge.EVENT_BUS`.

## [0.1.4.0] — 2026-11-28
### [NEW]
- Переделано меню ПКМ (`ActionScreen`) в стиле классического Jenny Mod: плавное появление справа, плашка статуса и фиолетовые значки стоимости с реальными **иконками предметов** и подсказками при наведении.
- Добавлено **Зелье возбуждения** (`sexmod:horny_potion`, варится из мутного зелья и красных цветов) — пока действует эффект, все услуги NPC становятся **бесплатными** (с индикацией в меню ПКМ и без списания предметов на сервере).
- Добавлено **Зелье превращения** (`sexmod:transform_potion`, крафт и вкладка `FapCraft`) и экран `TransformScreen` (`<`, `>`, 3D-превью, `Выбрать облик`), позволяющий превращаться в любого из 11 NPC или возвращаться к обычному скину с синхронизацией на сервере.
- Реализована **Лампа Элли** (`sexmod:allies_lamp`, 3D Geo-модель и крафт): 3 желания, анимация потирания `animation.lamp.rub`, нарастающие магические частицы, звук колокольчика и спавн Элли-джинна с её анимацией призыва (`summon` / `summon_normal` / `summon_sand`), репликами и исполнением желания «Сделай меня богатым».

### [UPDATE]
- Оптимизирован рендеринг для устранения фризов и просадок FPS: предсозданные `RawAnimation` в `AnimationIndex.Clip`, кэширование целевых костей в `GirlModel` (без перебора ~2000 `_cr` костей каждый кадр), а в `PartnerSkinLayer` изоляция только корневых костей и ветки `steve` (~30 костей вместо ~2000).
- Переработана смена скорости анимаций: удалён `setAnimationSpeedHandler`, вызывавший скачки времени GeckoLib `adjustTick`, включена плавная 4-тиковая интерполяция `AnimationController` и убран сброс кадра при переключении `slow ↔ fast`.
- Шкала возбуждения (`HornyMeterOverlay`) возвращена к полноразмерному масштабу `1.0F`.

### [FIX]
- Исправлены оставшиеся 5 ошибок парсинга анимаций Кобольда (`blowjobStart`, `blowjobSlowL/R`, `blowjobSlowLSwitch/RSwitch`): обработка одиночных точек `"."` в ключах `tounge17/18` и встроенный расчёт `math.pow/abs/sqrt/sin/cos/min/max` в `AnimationRepair`.

## [0.1.3.1] — 2026-11-28
### [FIX]
- Исправлен критический баг с головами NPC при ходьбе (убрано накопление `head.getRotX() + ...` каждый кадр в `GirlModel`, из-за которого голова проваливалась в грудь).
- Увеличен размер шкалы возбуждения (`HornyMeterOverlay`: `0.90F`) и подписи переведены в нормальный читаемый масштаб `1.0x`.
- Исправлена скорость анимаций при нажатии/удержании `Пробел` и переключении `I`: добавлен `AnimationController.setAnimationSpeedHandler` (`1.35x–1.85x` при ускорении) и защита от случайного прыжка на финал без свежего нажатия `Пробел`.
- Убрана дёрганая тряска камеры и повторный `SceneCamera.aim()` при смене скорости.
- Исправлены оставшиеся 6 ошибок парсинга анимаций Кобольда (`paymentBackpack`, `blowjob*`) за счёт полноценного разбора константной арифметики и удаления обратных кавычек `` ` `` в `AnimationRepair`.

## [0.1.3.0] — 2026-11-28
### [NEW]
- Добавлена шкала возбуждения (`HornyMeterOverlay`) на базе оригинального `hornymeter.png` с отображением процента, темпа (`Обычная` / `Быстрая`) и индикацией финала.
- Добавлено управление стадиями и скоростью: `Пробел` ускоряет заполнение шкалы и запускает финал при 100%, `I` переключает скорость (`Обычная ↔ Быстрая`) или пропускает интро, `Shift` — выход из сцены.
- Добавлен фейковый чат NPC слева сверху ниже счётчика FPS (`NpcChatOverlay`) на русском языке для реплик персонажей, не засоряющий игровой чат.
- Добавлена отдача камеры от 1-го лица при ритмичном нажатии `Пробел` и подавление случайного движения `WASD` в сцене.
- Создан `CHANGELOG.md`.

### [UPDATE]
- В `GirlModel` добавлен поворот головы NPC за игроком (`LookAtPlayerGoal` / `EntityModelData`) вне сцен, а для Слизня — синхронизация костей `figure`, `dress`, `hat` (волосы) и `boobsSlime` с телом.
- Улучшена логика стадий в `GirlEntity`: принудительное зацикливание `slow`/`fast` и однократное проигрывание `cum` независимо от сломанного флага `loop` в оригинальных JSON.

### [FIX]
- Исправлены 17 ошибок парсинга анимаций Кобольда в GeckoLib 4.9.5 (`size`, `SIZE`, `scale`, `-(linear)` в `AnimationRepair`).
- В `PartnerSkinLayer` добавлено полное сохранение/восстановление видимости всех костей до и после рендера рига игрока (безопасность для теневых проходов Iris).
- В `GirlEntity.charge` добавлено обновление инвентаря (`setChanged` + `broadcastChanges`) при оплате сцен.
- В `ActionScreen` добавлено автозакрытие окна при гибели NPC или старте сцены, а `mobInteract` игнорирует наблюдателей (`Spectator`).

---

## [0.1.2] — 2026-11-28
### [NEW]
- Перенесены 2D-текстуры яиц призыва из порта 26.3 для 9 персонажей и сгенерированы текстуры в том же стиле для Кобольда и Гоблина.
- Вынесен рендер рига игрока и гениталий в отдельный слой `PartnerSkinLayer` с текстурой `partner_parts.png` (совместимо с Iris/Sodium).

### [FIX]
- Восстановлены все 16 оригинальных `.animation.json` из `Fapcraft 1.12.2 v1.1.jar`, а `AnimationRepair` ограничен веткой `bones` (вернулись кейфреймы `becomeNude`, `stripDone` и все звуковые эффекты).
- Устранена 2-секундная задержка смены одежды после анимации раздевания/одевания (переключение на `becomeNude`).
- Исправлена анимация левой ягодицы `cheekL` при ходьбе за счёт вычисления простых выражений (`"12.5-9"` → `3.5`).
- Исправлена улетающая под мир камера от 1-го лица (`bone.getWorldPosition()` вместо локальной матрицы `PoseStack`), добавлены raycast-коллизии камеры, автогенерация `boyCam` в `GeoRepair` и центрирование 3-го лица.
- Снята блокировка урона по NPC от игрока; получение урона корректно прерывает сцену.
- Исправлено зависание волос и внешней оболочки девушки-слизня (синхронизация `figure`/`dress`/`hat`/`boobsSlime`) и скрытие `bedSlime` вне догги-сцен.

---

## [0.1.1] — Базовый порт CHM
### [NEW]
- Портированы 11 персонажей, их модели, текстуры, звуки, меню действий и исправление кубических моделей (`GeoRepair`) под Minecraft 1.21.1 + NeoForge 21.1.267 + GeckoLib 4.9.3.
