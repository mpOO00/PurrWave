# PurrWave — большая дорожная карта и бриф для передачи (v3.0.0 → v4.0)

**PurrWave** — форк музыкального плеера KittyTune Desktop (GPL-3.0) на Kotlin + Compose Desktop.
Репозиторий: https://github.com/mpOO00/PurrWave · Ветка: `main`
Последние коммиты: `d963c97f` (дизайн-проход), `cbaf96a3` (редактор горячих клавиш, плотность, стиль мини-плеера), `679ac9d8` (новый логотип), `832cdabf` («Что нового» + пресеты эффектов), `1d7c529e`, `4ad8c44f`.

Документ устроен так:

- **Шпаргалка для нового чата** — короткий текст, который можно скопировать в ChatGPT вместе с этим файлом.
- **Как работать с проектом** — сборка, тесты, конвенции, куда класть картинки.
- **Часть I** — исходные 40 пунктов со статусами (`[x]` сделано, `[ ]` осталось).
- **Часть II** — большая «Волна 2»: пункты **41–160** (функции, дизайн, интеграции, арт/генерация изображений, инженерия).
- **Генерация изображений** — папки, формат, единый стиль и **готовые промпты** для генератора картинок.
- **Приоритеты**, **DoD** и **известные мелочи**.

---

## Шпаргалка: скопировать в новый чат

```text
Проект: PurrWave — форк музыкального плеера KittyTune Desktop (Kotlin, Compose Desktop, Gradle; Windows/macOS/Linux).
Репозиторий: https://github.com/mpOO00/PurrWave (ветка main). Локальная копия: папка purrwave/.
Прочитай ROADMAP.md целиком. Работай по пунктам «Часть II» (41–160), начиная с блока «Приоритеты»: сначала Волна A, потом B, потом C.
Ты умеешь генерировать изображения — используй это: промпты и правила лежат в разделе «Генерация изображений».
Правила:
1. Ничего не ломать: после правок запускай compileKotlin compileTestKotlin и тесты (команды в ROADMAP.md), а после кода — пересобирай exe/ZIP и делай смоук-запуск.
2. Каждую новую строку интерфейса добавляй на все 8 языков (strings-en/ru/de/fr/hu/pt-BR/tr/vi.xml) и при необходимости константу в R.kt.
3. Картинки клади в src/main/resources/drawable/ (PNG/SVG), иконки — в src/main/resources/icons/; в коде используй appPainterResource("drawable/имя.png").
4. Стиль приложения: фиолетово-лавандовая палитра PurrWave, скругления 14/16/20/24/32 dp, Material 3 Expressive, русский UI (остальные языки — переводы).
5. После выполнения пункта отмечай его в ROADMAP.md как [x] с коротким описанием, коммить с автором mp0_0 <310716983+mpOO00@users.noreply.github.com> и пушь в origin main (если у тебя есть доступ к репозиторию).
6. Не удаляй копирайты GPL-3.0 и кредиты апстриму (alananasss / KittyTune Desktop).
```

---

## Как работать с проектом

### Сборка (Windows, PowerShell 5.1)

```powershell
$env:JAVA_HOME="C:\Users\User\.jdks\ms-jdk21\jdk-21.0.13.1+2"
$env:Path="C:\Users\User\.jdks\py-embed-3.12;C:\Users\User\.jdks\winlibs\mingw64\bin;C:\Program Files (x86)\Microsoft Visual Studio\2022\BuildTools\Common7\IDE\CommonExtensions\Microsoft\CMake\CMake\bin;$env:JAVA_HOME\bin;$env:Path"

# Компиляция
.\gradlew.bat -PdesktopOnly=true --no-daemon compileKotlin compileTestKotlin -x compileNativeWidevine -x compileNativeRive -x compileCdmNativeHost --console=plain

# Точечные тесты (пример)
.\gradlew.bat -PdesktopOnly=true --no-daemon :test --tests '*ShortcutBindingsTest*' -x compileNativeWidevine -x compileNativeRive -x compileCdmNativeHost -x :innertube:test -x :shazamkit:test --console=plain

# Нативная сборка + портативный ZIP (~7 минут)
.\gradlew.bat -PdesktopOnly=true --no-daemon createGraalvmNativeDistributable zipWindowsPortable "-PgraalvmHome=C:\Users\User\.jdks\graalvm\graalvm-jdk-25.0.4+7.1" --console=plain
```

Артефакты: `build\compose\binaries\3.0.0\main\graalvm-app\PurrWave\PurrWave.exe` (~229 МБ) и `release\PurrWave-3.0.0-Windows-Portable-x64.zip` (~149 МБ). Перед пересборкой закрывать процессы: `Get-Process -Name PurrWave -ErrorAction SilentlyContinue | Stop-Process -Force`.

### Карта ключевых файлов

| Что | Где |
|---|---|
| Бренд, ссылки, канал обновлений | `core/Brand.kt` |
| Настройки (Prefs) и `PlayerPreferences` | `core/Prefs.kt`, `data/local/PlayerPreferences.kt` |
| Тема, палитра, фигуры, `LocalUiDensity` | `ui/theme/Theme.kt`, `KittyTuneTheme.kt`, `UiDensity.kt`, `DesktopDensity.kt`, `WallpaperBackdrop.kt` |
| Общие UI-компоненты | `ui/common/` (`EmptyStateView.kt`, `SettingsComponents.kt`, `AppSearchField.kt`, `SectionHeaders.kt`, `Shimmer.kt`, `PressFeedback.kt`, `PlaylistCover.kt`, `KittyModalBottomSheet.kt`, `ScrollableLazyRow.kt`) |
| Главная, полки, hero, плеер-бар, сайдбар | `ui/main/HomeContent.kt`, `HomeShelves.kt`, `HomeHero.kt`, `HomeFeed.kt`, `PlayerBar.kt`, `Sidebar.kt`, `MainScreen.kt`, `MainTopBar.kt`, `NowPlayingPanel.kt`, `WhatsNew.kt`/`WhatsNewDialog.kt` |
| Мини-плеер | `ui/player/mini/MiniLyricsPlayer.kt`, `MiniPlayerAppearance.kt`, `MiniPlayerSettingsWindow.kt` |
| Плеер, эффекты, пресеты | `ui/player/PlayerViewModel.kt`, `PlayerModels.kt`, `BuiltInAudioFxPresets.kt`, `ui/player/` |
| Поиск, обзор, чарты, новинки, теги | `ui/home/` (`SearchLanding.kt`, `ChartsScreen.kt`, `NewReleasesScreen.kt`, `ExplorerScreens.kt`, `TagScreen.kt`) |
| Библиотека, плейлисты, папки | `ui/library/` (`LibraryScreen.kt`, `PlaylistDetailScreen.kt`, `FolderComponents.kt`, `EditPlaylistScreen.kt`) |
| История, лента, сообщения | `ui/history/HistoryScreen.kt`, `ui/feed/FeedScreen.kt`, `ui/messages/InboxScreen.kt` |
| Профиль и настройки | `ui/profile/ProfileScreen.kt`, `AppearanceSettingsScreen.kt`, `PanelSettingsPages.kt`, `SettingsSearchCatalog.kt`, `SettingsSearch.kt` |
| Трек, годовой обзор, шеринг | `ui/track/TrackDetailScreen.kt`, `ui/yearlyplayback/`, `ui/share/ShareCard.kt` |
| Горячие клавиши | `core/ShortcutBindings.kt`, `core/GlobalShortcutDispatcher.kt`, `ui/main/KeyboardShortcutsDialog.kt`, `MainScreen.kt` (обработчик) |
| Питомец, будильник, игры, караоке | `ui/pet/`, `ui/alarm/`, `ui/game/`, `ui/player/karaoke` (внутри `ui/player/`) |
| Строки и ресурсы | `src/main/resources/i18n/strings-{en,ru,de,fr,hu,pt-BR,tr,vi}.xml`, `R.kt`, `src/main/resources/icons/`, `src/main/resources/drawable/` |
| Тесты, включая визуальные | `src/test/kotlin/` (рендер через `ImageComposeScene` → `build/previews/*.png`) |

### Конвенции

- **Строки UI.** Любой новый текст — на все 8 языков в `strings-*.xml` (ключ `snake_case`). Если обращаешься как `R.string.имя` — добавь константу в `R.kt`. Тест `LocalizationParityTest` проверяет паритет ключей и аргументов `%1$s`.
- **Настройки.** Ключ + `getX()/setX()` + `xFlow()` в `PlayerPreferences`, чтение в UI через `collectAsState`; поиск по настройкам — добавить `control("ключ", "подзаголовок", aliases = [...])` в `SettingsSearchCatalog.kt`.
- **Тема.** Цвета только из `MaterialTheme.colorScheme` (жёсткие `Color(0xFF…)` — лишь в игровых/артовых местах). Прозрачности — через `copy(alpha = …)`.
- **Формы.** Карточки и крупные блоки — 16–32 dp, мелкие — 8–14 dp; новые компоненты делай в стиле `EmptyStateView`/`SettingsItem` (градиентный контейнер, иконка в фигуре, жирный заголовок).
- **Картинки.** PNG или SVG в `src/main/resources/drawable/`; в коде — `appPainterResource("drawable/имя.png")` (поддерживает `.svg`, `.xml`-вектор и растровые PNG/JPG). Вес одной PNG — до ~500 КБ; фон прозрачный, если не задумано иное. Не вшивать текст в картинки (локализация отдельно).
- **Иконки приложения.** Мастер-набор: `icons/kittytune.ico` (16–256), `kittytune.icns`, `kittytune.png`, `kittytune_linux.png`, `kittytune.svg`, `variants/default.png`. Варианты иконок — в `icons/variants/`.
- **Тесты.** JVM-тесты — только `:test` (корневой проект). Визуальные тесты рендерят `ImageComposeScene` и сохраняют PNG в `build/previews/`; примеры: `EmptyStateViewRenderTest.kt`, `HomeStatsCardRenderTest.kt`, `KittyThemeTest.kt`.
- **Коммиты.** Автор: `mp0_0 <310716983+mpOO00@users.noreply.github.com>` (в этой среде git-конфиг не задан — используй `git -c user.name=... -c user.email=... commit`). Сообщения — по-русски, по смыслу. Никогда не коммить секреты/токены.
- **GPL-3.0.** Апстрим — KittyTune Desktop (alananasss / alananasss). Кредиты и лицензия сохраняются; наши изменения — тоже под GPL-3.0.

---

## Часть I. Исходные 40 пунктов (статус на d963c97f)

### Брендинг и идентичность

- [x] Название PurrWave в интерфейсе, окнах, меню, уведомлениях и переводах (8 языков).
- [x] Свои папки данных: `%APPDATA%\PurrWave`, `%LOCALAPPDATA%\PurrWaveCache`, `Music\PurrWave`.
- [x] Имя сборки PurrWave (`PurrWave.exe`), свой MSI-код обновления (ставится рядом с KittyTune, не поверх).
- [x] Свои идентификаторы ОС: AUMID `PurrWave.PurrWave`, MPRIS `org.mpris.MediaPlayer2.purrwave`, Linux app_id `purrwave`, macOS bundle `com.purrwave.desktop`.
- [x] Своя палитра темы PurrWave (фиолетовый неон, тёмная и светлая) и новый цвет по умолчанию.
- [x] Отключены встроенные обновления KittyTune: форк не скачивает чужие установщики (`core/Brand.kt`).
- [x] 1. Новый логотип PurrWave (кот-волна): `kittytune.ico` (16–256 px), `kittytune.icns`, `kittytune.png`, `kittytune_linux.png`, `kittytune.svg`, `variants/default.png`, монохромный `drawable/purrwave_mark.svg` для шер-карточек и годового обзора; остальные альтернативные иконки-варианты — от апстрима.
- [ ] 2. Переименовать Kotlin-пакет `com.alananasss.kittytune` → `com.purrwave.desktop` и нативные библиотеки (`libkittytune_*`), чтобы полностью отвязаться от пространства имён апстрима.
- [x] 3. GitHub-репозиторий форка создан — [mpOO00/PurrWave](https://github.com/mpOO00/PurrWave); ссылки в README и «О программе» переведены на него; отдельный сайт — в планах.
- [x] 4. Канал обновлений привязан к `mpOO00/PurrWave` (`Brand.UPDATE_REPO`); осталось опубликовать релиз с установщиком/ZIP.
- [ ] 5. Свой deep-link `purrwave://` для Together/Connect. Ссылки Together готовы, интеграция Connect остаётся открытой.
- [x] 6. Заменить остатки внутренних имён апстрима: шрифт отображается как «PurrWave Flex»; маркеры частей плейлистов пишутся как `↳ PurrWave · part` (старые `↳ KittyTune · part` по-прежнему читаются и вычищаются); переменные окружения читаются как `PURRWAVE_*` с запасным `KITTYTUNE_*` (`core/EnvCompat.kt`); User-Agent LrcLib — `PurrWaveDesktop/3.1`. Служебные ключи нативных WSL/DRM-модулей сохраняют прежние имена ради совместимости.
- [ ] 7. Собственные сборки: портативный ZIP, MSI, `.deb`, `.rpm`, AppImage и подпись кода (Authenticode) для Windows. (Windows: портативный ZIP, конфигурация MSI и Setup.exe собираются; осталось подписать код и собрать Linux/macOS-пакеты в CI.)

### Интерфейс и UX

- [x] Плавнее переходы между экранами (fade-through с зумом 92%, shared-axis 320/100 мс) и пружинное нажатие карточек (быстрый вход, мягкий возврат).
- [x] Дизайн-проход по всем страницам: общее пустое состояние `EmptyStateView` (фирменная фигура с градиентом, заголовок, подсказка, действие) в поиске, обозревателе, новинках, тегах, ленте, сообщениях, истории и библиотеке; единая шкала скруглений Material-компонентов (14/16/20/24/32 dp); подъём тона у диалогов и «ручка» у нижних листов; подсветка при наведении в боковом меню и на карточках полок (кольцо и цвет заголовка); значок-бейдж в шапке чартов и акцентные разделители дат в истории.
- [x] 8. Мастер первого запуска под PurrWave: шаги настройки (`ui/setup`), подключение аккаунта и Discord, импорт профиля KittyTune и восстановление резервной копии; строки онбординга переведены на PurrWave на 8 языках.
- [x] 9. Импорт профиля из KittyTune при первом запуске: если папка PurrWave пуста, из соседней папки KittyTune один раз копируются настройки, база, темы и токены (старый профиль не трогается; отключается `PURRWAVE_NO_IMPORT=1`).
- [x] 10. Окно «Что нового в PurrWave» после обновления: показывается один раз для каждой ревизии карточки, строки на 8 языках, свежая установка его не видит.
- [x] 11. Редактор горячих клавиш: в окне `H` клик по сочетанию просит новую клавишу (буквы, стрелки, пробел; `Shift` — по желанию), при занятой клавише сочетания меняются местами, «Сбросить всё» возвращает умолчания; привязки хранятся в `shortcut_bindings` (`core/ShortcutBindings.kt`), обработчик клавиш читает их на лету.
- [x] 12. Новые раскладки мини-плеера: третий стиль «Только текст песни» (`MiniPlayerStyle.LYRICS_CARD`) — текст песни на всю карточку, без обложки, управление появляется при наведении; стили выбираются сегментами в настройках мини-плеера.
- [ ] 13. Расширенная доступность: контрастные темы, масштаб, озвучивание элементов.
- [x] 14. Настройка плотности интерфейса: «Компактная / Обычная / Просторная» (`UiDensity`, `ui_density_preference`) в «Внешний вид → Экран»; меняет отступы и высоту строк настроек, размеры иконок и зазоры панелей, не трогая размер текста (это не зум).

### Музыка и звук

- [x] 15. Фирменные пресеты PurrWave: эквалайзер «PurrWave», «PurrWave Night», «PurrWave Club» и встроенные пресеты эффектов «PurrWave Lo-Fi», «PurrWave 8D Night», «PurrWave Slowed», «PurrWave Club».
- [ ] 16. Пакетный экспорт треков с эффектами в MP3/FLAC/WAV с очередью и прогрессом.
- [ ] 17. Больше пресетов Automix (кроссфейд по жанрам, BPM, тональностям).
- [ ] 18. Умная локальная медиатека: поиск дубликатов, автотеги, обложки, структура папок.
- [ ] 19. Офлайн-режим «всё скачано»: единый список, приоритеты загрузок, лимиты кэша.
- [ ] 20. Автоплейлисты по настроению на основе BPM, энергии и тональности (анализ уже есть в апстриме).
- [ ] 21. Улучшенные караоке-режимы: дуэт, запись вокала, оценка попадания в ноты.
- [ ] 22. Собственная радио-станция PurrWave Radio (поток подборок из лайков и рекомендаций).

### Социальные функции

- [ ] 23. Together: собственные комнаты и приглашения PurrWave, свой релей/веб-страница приглашений.
- [ ] 24. Connect: проверка связки с KittyTune для Android и план собственного мобильного компаньона.
- [ ] 25. Discord Rich Presence: собственное приложение Discord (новый Application ID) и статус PurrWave.
- [x] 26. Шеринг карточек песен/текстов/итогов года с брендом PurrWave и QR-кодом: `ShareCardSheet` + `QrCoverRenderer` (ссылка/обложка в QR), `ArtistShare`, карточки треков, плейлистов и итогов года.
- [x] 27. Синхронизация настроек между устройствами: экспорт/импорт профиля через резервную копию (настройки, плейлисты, лайки, история, статистика) и синхронизация Sync через Connect.
- [x] 28. Резервные копии PurrWave: формат `FullBackupData` v2 (`BackupManager`), создание/восстановление в «Хранилище» и мастере первого запуска, перенос профиля из KittyTune (`LegacyProfileImport`).
- [ ] 29. Темы сообщества: импорт/экспорт `.pwtheme`, галерея палитр.
- [ ] 30. Плагины/расширения: пользовательские DSP-цепочки и скрипты без пересборки приложения.

### Инженерия и качество

- [x] 31. Нативный билд GraalVM под Windows собирается: `PurrWave.exe` (~229 МБ) и `release/PurrWave-3.0.0-Windows-Portable-x64.zip` (~149 МБ); команды — в шпаргалке выше.
- [x] 32. Тесты со старыми именами проверены и зелёные: `AppIconInstallerTest` 6/6, `DiscordPresenceTest` 5/5, `DiscordArtworkTest` 10/10, `WindowsAppIdHelperStressTest` 8/8, `LinuxAppIdHelperTest` 4 (2 пропуска на Windows), `MprisServiceTest` 1 (пропуск на Windows).
- [ ] 33. CI форка: Windows-workflow (`windows-portable.yml`) собирает портативный ZIP и Setup.exe (`scripts/build-windows.ps1` → `packageGraalvmExe`), проверяет версию внутри архива и выгружает артефакты; Linux/macOS-job'ы и MSI — впереди.
- [ ] 34. Автообновление через собственные GitHub Releases с подписью.
- [x] 35. Обновлены ссылки исходников и сборки в README, имена пакетов и пути профиля в `docs/WINDOWS.md`, статус нативной сборки в `native/README.md`.
- [ ] 36. Свой CLI: `purrwave play/pause/next`, экспорт и управление плеером из терминала.
- [ ] 37. Убрать зависимость от апстрим-сервисов (crowdin, ko-fi, сайт, вместе-сервер) или явно оформить как опциональные.

### Право и сообщество

- [x] 38. В `NOTICE` указаны авторы апстрима и лицензия GPL-3.0, в `CHANGES.md` описаны изменения форка.
- [x] 39. В «О программе» есть ссылка на KittyTune Desktop с указанием alananasss. Ko-fi подписан как поддержка апстрима.
- [ ] 40. Публичная страница релизов и канал обратной связи (issues/discussions) форка.

---

## Часть II. «Волна 2» — пункты 41–160

> Всё, что ниже, — новые задачи. Порядок выполнения — в разделе «Приоритеты».
> Где написано «пункт N» — имеется в виду номер в этом документе.

### A. Арт, иллюстрации и генерация изображений (41–60)

- [ ] 41. **Иллюстрированные пустые состояния.** Добавить в `EmptyStateView` (`ui/common/EmptyStateView.kt`) необязательный параметр `imagePath: String?` (рисуется через `appPainterResource`, ~180–220 dp) и подготовить 10 PNG 512×512 для состояний: поиск, библиотека, история, скачивания, папка, лента, сообщения, плейлисты, офлайн, ошибка. Файлы — `drawable/empty/il_empty_*.png` (промпты ниже). Если файла нет — остаётся текущая градиентная фигура с иконкой.
- [ ] 42. **Маскот PurrWave — 8 эмоций.** PNG 1024×1024 с прозрачным фоном в `drawable/mascot/`: `mascot_listening.png`, `mascot_sleeping.png`, `mascot_singing.png`, `mascot_dancing.png`, `mascot_sad.png`, `mascot_surprised.png`, `mascot_celebrating.png`, `mascot_meditating.png`. Где использовать: онбординг, пустые состояния, мини-плеер на паузе (маленький котик 36–48 dp), сплэш, «Что нового», питомец.
- [ ] 43. **Сезонные варианты иконки приложения.** Зима, Новый год, Хэллоуин, день кошек: PNG 1024×1024 → `.ico` (16–256) в `icons/variants/`, добавить в список вариантов иконки (`AppIconVariants`, `AppIconInstaller`) и опцию «авто по сезону».
- [ ] 44. **Обложки-заглушки для плейлистов без арта.** 12 абстрактных обложек 512×512 (`drawable/covers/ph_01.png` … `ph_12.png`); в `ui/common/PlaylistCover.kt` выбирать детерминированно по хешу id/названия, если нет реальной обложки.
- [ ] 45. **Обложки для встроенных пресетов звука и эквалайзера.** По 512×512 PNG в `drawable/presets/` для «PurrWave Lo-Fi», «PurrWave 8D Night», «PurrWave Slowed», «PurrWave Club» и EQ-пресетов; показывать арт в карточках пресетов вместо однотонной плитки.
- [ ] 46. **Обои PurrWave для главной и полного плеера.** 8 абстрактных фонов 1920×1080 (4 тёмных, 4 светлых) в `drawable/backdrops/`; выбор в «Внешний вид → Обои» (к уже существующей системе обоев/панелей), лёгкое затемнение под текстом.
- [ ] 47. **Новые hero-раскладки главной с иллюстрациями** (продолжение `HomeHeroCustomizer`): «Ночной эфир», «Утренний кофе», «Дождливый день», «Неоновая волна» — баннеры 1600×600 + раскладки в `HomeHero.kt`.
- [ ] 48. **Иллюстрации мастера первого запуска** (п. 8): 6 картинок 1024×768 для шагов (знакомство, выбор источников, импорт из KittyTune, тема, горячие клавиши, готово) + маскот в каждом шаге.
- [ ] 49. **Стикеры и бейджи PurrWave** для годового обзора, Level Up и достижений: 20 PNG 256×256 (награды, штампы, звёзды, короны, ленты «Wrapped»).
- [ ] 50. **Арт для экрана распознавания музыки** (`ui/recognition`): 3 состояния 768×768 — «слушаю» (нос+звуковые волны), «нашёл» (нота в конфетти), «тишина» (спящий кот).
- [ ] 51. **Иконки жанров и настроений.** 24 иконки 256×256 в едином стиле (поп, рок, хип-хоп, электроника, джаз, классика, лоу-фай, инди, метал, R&B, фолк, эмбиент, танцы, рэп, аниме, игры, спорт, сон, фокус, вечеринка, романтика, грусть, радость, дорога). Использовать в тегах, поиске и подборках настроения.
- [ ] 52. **Аксессуары питомца** (`ui/pet`): слои PNG (шапка Санты, наушники, очки, шарф, бант, корона), выбор в настройках питомца, отрисовка поверх спрайта.
- [ ] 53. **Сплэш-экран при запуске.** Логотип-картинка + анимация (fade/scale, волна) на 1–2 с только пока идёт холодная инициализация; пропуск по клику или клавише.
- [ ] 54. **Шеринг-карточки 2.0** (`ui/share/ShareCard.kt`): 5 шаблонов — «Трек», «Плейлист», «Профиль», «Итоги года», «Сейчас играет»; 3 фона (PurrWave-градиент, размытая обложка, минимализм); QR-код на трек/релиз; экспорт 1080×1080 и 1080×1920.
- [ ] 55. **Авто-обложки для локальных папок** (`FolderComponents.kt`): детерминированный градиент по имени папки + силуэт маскота (виртуальная обложка, без файлов на диске).
- [x] 56. **OG-картинка и фавикон для сайта/релизов:** в `docs/art/site/` лежат PNG 1200×630, фавиконы PNG/ICO, исходник и промпт. Обложка добавлена в обе версии README.
- [ ] 57. **Промо-баннеры и скриншоты для README/релиза:** 3–4 баннера 1600×900 (мокап окна на градиенте), светлый и тёмный варианты.
- [ ] 58. **Версии логотипа:** монохромный белый/чёрный, контурный, для светлого и тёмного фона — `icons/logo/`; использовать в «О программе», шапках, футере.
- [ ] 59. **Лёгкие анимированные стикеры** (GIF/WebP ≤ 400 КБ) для «Что нового» и онбординга: маскот машет, подпрыгивает, слушает (если получится; иначе статичные).
- [x] 60. **Гайд по арту и библиотека исходников:** в `docs/art/` есть каталог ресурсов, исходник OG, промпт и правила учёта лицензий. Стиль и примеры описаны в `docs/BRAND.md`.

### B. Дизайн интерфейса: заметные улучшения (61–80)

- [ ] 61. **Полный визуальный аудит всех экранов** по скриншотам (главная, поиск, обзор, чарты, новинки, теги, библиотека, плейлист, история, лента, сообщения, профиль, настройки, полный/мини-плеер, распознавание, будильник, питомец, Together, караоке, годовой обзор). Таблица проблем: контраст, отступы, переполнение при масштабе 125–150 %, длинные названия и строки.
  Первый проход по тестовым превью: [таблица наблюдений](docs/development/purrwave-visual-audit.md).
- [ ] 62. **Shared-element переходы:** карточка полки → плейлист/трек/артист (обложка «перелетает»), обложка плеера → полный плеер. `SharedTransitionLayout` или ручная анимация bounds.
- [x] 63. **Единый `PageHeader`**: общий бейдж, заголовок, подзаголовок и слоты действий для Чартов, Новинок, Тегов, Обзора, Истории и Библиотеки. Добавлен рендер-тест при 150%.
- [ ] 64. **Единый скелетон-загрузчик:** shimmer повторяет форму контента (полки, сетка, список, заголовок) на всех экранах; нет пустоты и прыжков при загрузке.
- [ ] 65. **Главная 2.0:** приветствие по времени суток («Доброй ночи, {{имя}}») с мягкой анимацией, быстрые плитки, компактный режим.
- [ ] 66. **Карточка «Продолжить слушать»** (последний трек + позиция + Play) на главной.
- [ ] 67. **Боковая панель:** мини-обложка текущего трека в свёрнутом виде, drag-ручка ширины, двойной клик по ручке — сброс ширины.
- [ ] 68. **Полный плеер:** режим «плакат» (обложка во весь экран, лишнее скрыто), плавная смена фона под трек (переход палитры ~450 мс), подписи кнопок при широком окне.
- [ ] 69. **Очередь воспроизведения:** drag&drop перестановки, поиск по очереди, подсветка текущего, «убрать прослушанное».
- [ ] 70. **Библиотека:** липкие заголовки секций, плотность строк в связке с `UiDensity`, быстрый фильтр по первой букве, сохранение позиции скролла.
- [ ] 71. **Поиск:** подсветка совпадений в результатах, чипы-фильтры (всё/треки/артисты/плейлисты/альбомы), кнопка «Искать в источнике», единая история запросов с `SearchLanding`.
- [ ] 72. **Профиль:** баннер-шапка с градиентом из аватара, плитки статистики (треки/артисты/часы), витрина топ-5 треков, аккуратные табы.
- [ ] 73. **Плейлист:** липкая шапка при скролле (обложка уменьшается), кнопки Play/Shuffle/Скачать/В очередь, инфо-строка (треки · время · автор), быстрый поиск по плейлисту.
- [ ] 74. **Настройки:** поиск всегда наверху, липкие заголовки групп, «Недавние» в поиске, кнопка «Сбросить раздел».
- [ ] 75. **Мини-плеер: новые раскладки** — «Таблетка» (компактная: волна + текст), «Квадрат с обложкой» (обложка + название), «Только обложка» (управление по наведению); помнить размер для каждой раскладки.
- [ ] 76. **Тосты и уведомления:** единый стиль (иконка в тональном круге, текст, действие), позиция над плеером, авто-скрытие, «Отменить» для удаления.
- [ ] 77. **Контекстные меню:** единый компонент (иконка + подпись + горячая клавиша справа), разделители групп, разрушительные действия красным, анимация появления.
- [ ] 78. **Диалоги:** единая шапка (иконка в фигуре + заголовок + подзаголовок), кнопки внизу справа, адаптивная ширина, анимация scale+fade.
- [ ] 79. **Бейджи и индикаторы:** Lossless/Hi-Res/DRM-значки единого вида, одинаковая анимация PlayingBars во всех списках, плавное появление при старте трека.
- [ ] 80. **«Что нового»:** карточки-слайды с картинками (п. 41–42), точки-индикаторы, «Назад/Далее», запоминание просмотра (уже есть в `WhatsNew`).

### C. Музыка, звук и рекомендации (81–100)

- [ ] 81. **PurrWave Radio** (п. 22): бесконечный поток из лайков, истории и похожих треков; кнопки «в лайк», «пропустить», «не хочу это»; сохранение станций; обложка-волна.
- [ ] 82. **Умные миксы:** «Микс дня», «Открытия недели», «Для сна», «Для спорта», «Для работы» — локальная сборка из истории и лайков, обновление раз в день.
- [ ] 83. **Автоплейлисты по настроению** (BPM, энергия, тональность, валентность) с экспортом в обычный плейлист.
- [ ] 84. **Automix 2.0** (п. 17): кроссфейд по BPM/тональности (Camelot), выравнивание громкости перехода, лимитер, пресеты «Плавно», «Клуб», «Радио».
- [ ] 85. **Нормализация громкости** (ReplayGain/LUFS): опция «Выравнивать громкость», кэш измерений, индикатор.
- [ ] 86. **Эквалайзер 2.0:** 10 полос, графический редактор, АЧХ-визуализация, пресеты на устройство, «Авто» по жанру.
- [ ] 87. **Караоке 2.0** (п. 21): дуэт, запись вокала с оценкой попадания в ноты, экспорт записи, скрытие вокала (стемы уже есть).
- [ ] 88. **Пакетный экспорт с эффектами** (п. 16): MP3/FLAC/WAV, очередь, прогресс, теги и обложка, отмена.
- [ ] 89. **Офлайн-режим «всё скачано»** (п. 19): приоритеты, лимиты кэша, авто-очистка, «скачать все лайки/плейлист».
- [ ] 90. **Очередь загрузок:** пауза/продолжить, параллельность, докачка, уведомление о завершении.
- [ ] 91. **Умная локальная медиатека** (п. 18): дубликаты (теги/длительность), авто-теги, поиск обложек, сортировка по артисту/альбому.
- [ ] 92. **Импорт по ссылке** из Spotify/Apple Music/Яндекс/YouTube Music: парсинг плейлиста → поиск совпадений в SoundCloud/локальной библиотеке, таблица замен.
- [ ] 93. **Синхронизация лайков и плейлистов** между подключёнными источниками с отчётом о переносе.
- [ ] 94. **Локальные библиотеки:** M3U/CUE, FLAC-теги, встроенные обложки, наблюдатель за папками.
- [ ] 95. **Gapless playback и точные кроссфейды**: проверить нативно, настроить буферы, убрать щелчки.
- [ ] 96. **8D и пространственные эффекты 2.0:** визуализация сцены (точка-слушатель), пресеты скорости вращения.
- [ ] 97. **Визуализаторы:** спектр, волна, частицы — стиль, цвет из обложки, режим «на весь экран» и фон мини-плеера.
- [ ] 98. **Запись потока в файл** с тегами и таймером (для разрешённого контента).
- [ ] 99. **Таймер сна:** затухание через N минут, «до конца трека/плейлиста», опционально — завершение работы ПК.
- [ ] 100. **Редактор цепочки эффектов:** порядок эффектов, интенсивность, сохранение/экспорт `.pwfx`, встроенные PurrWave-пресеты уже есть.

### D. Социальное и интеграции (101–115)

- [ ] 101. **Together 2.0** (п. 23): собственные комнаты, приглашения `purrwave://join/…`, синхронное воспроизведение, чат-реакции, свой релей/страница приглашений.
- [ ] 102. **Connect** (п. 24): план собственного мобильного компаньона, QR-связка, веб-пульт по локальной сети.
- [ ] 103. **Discord Rich Presence 2.0** (п. 25): свой Application ID, обложка трека, кнопка «Слушать вместе», состояние паузы, настройка «показывать/скрывать».
- [ ] 104. **Поделиться «сейчас слушаю»:** текст + ссылка + картинка в буфер обмена и мессенджеры.
- [ ] 105. **Шеринг-карточки:** быстрый экспорт PNG и «поделиться» из меню трека/плейлиста/профиля (связать с п. 54).
- [ ] 106. **Last.fm / Libre.fm скробблинг:** настройка, офлайн-очередь, «now playing».
- [ ] 107. **Импорт/экспорт плейлистов:** M3U, XSPF, CSV.
- [ ] 108. **Системные медиа-интеграции:** Windows SMTC, Linux MPRIS, macOS Now Playing — довести до идеала (обложка, позиция, кнопки).
- [ ] 109. **Telegram-бот/уведомления** (опционально): управление плеером и «сейчас играет» в личке.
- [ ] 110. **Публичная «витрина» профиля:** статический HTML-экспорт с топ-треками, статистикой и ссылками.
- [ ] 111. **Копировать картинку в буфер** (обложка/шеринг-карточка) одной кнопкой.
- [ ] 112. **LAN-пульт:** веб-страница на локальном порту для управления с телефона (play/pause/next/volume).
- [ ] 113. **RSS/Atom лента релизов** любимых артистов из лайков.
- [ ] 114. **Уведомления о новых релизах** артистов из лайков (тост + вкладка «Новинки»).
- [ ] 115. **Импорт истории** из Spotify (extended streaming history JSON) для статистики и рекомендаций.

### E. Настройки, данные, платформа (116–135)

- [ ] 116. **Синхронизация настроек** (п. 27): экспорт/импорт профиля `.pwprofile` со версионированием.
- [ ] 117. **Резервные копии** (п. 28): свой формат, автобэкап по расписанию, миграция из KittyTune.
- [ ] 118. **Темы сообщества** (п. 29): `.pwtheme`, импорт/экспорт, галерея палитр.
- [ ] 119. **Конструктор тем:** подбор палитр, превью в реальном времени, сохранение в профиль.
- [ ] 120. **Плагины** (п. 30): пользовательские DSP-цепочки и UI-виджеты без пересборки; безопасная песочница, манифест.
- [ ] 121. **CLI `purrwave`** (п. 36): `play/pause/next/prev/like/volume/status`, `--json`, работает с запущенным приложением.
- [ ] 122. **Автообновление** (п. 34): GitHub Releases, проверка подписи, каналы `stable`/`beta`, откат.
- [ ] 123. **Установщик MSI + портативный режим:** данные рядом с exe при флажке/файле-маркере, ассоциации файлов.
- [ ] 124. **Пакеты Linux/macOS** (п. 7): `.deb`, `.rpm`, AppImage, Flatpak; `.dmg` + подпись; CI через GitHub Actions.
- [ ] 125. **Тесты:** починить ожидания старых имён (п. 32, `WindowsAppIdHelperStressTest` и др.) и поднять покрытие helper-логики (ShortcutBindings, UiDensity, темы, пресеты).
  На Windows прошли точечные проверки AppIconInstaller, Discord Presence и Windows App ID. Исправлены тесты будильника macOS, заметок к релизу и глобального поиска. Повторный полный прогон на временном профиле прошёл этап онбординга, но выявил отдельные сбои. Тесты, требующие Linux/MPRIS, нужно прогнать на Linux.
- [ ] 126. **Производительность:** бенчмарки старта/памяти, профилирование рекомпозиций, оптимизация списков и обложек.
- [ ] 127. **Локальные крэш-репорты:** сохранение стека и лога в папку данных, экспорт по кнопке (без внешних сервисов).
- [ ] 128. **Языки:** добавить `es`, `it`, `zh`, `ja`, `ko`, `pl`, `uk` (минимум ключевые экраны), проверить `LocalizationParityTest`.
- [ ] 129. **Доступность** (п. 13): контрастная тема, масштаб интерфейса, озвучивание (TalkBack/NVDA-совместимые семантики), полная навигация с клавиатуры и видимый фокус.
- [ ] 130. **Горячие клавиши 2.0:** профили привязок, экспорт/импорт, подсказки в меню, «конфликтные» предупреждения.
- [ ] 131. **Командная палитра (Ctrl+K):** поиск по настройкам, трекам, плейлистам и действиям (play/pause, тема, мини-плеер…).
- [ ] 132. **Восстановление сессии:** продолжить с последнего трека и позиции, вернуть окна и вкладки.
- [ ] 133. **Несколько профилей** на одном ПК (гость/пользователь), переключение без перезапуска.
- [ ] 134. **Приватность:** страница «Какие данные хранятся локально», отключение телеметрии/сетевых проверок, экспорт/удаление данных.
- [ ] 135. **Сайт-лендинг** (п. 40): страница возможностей, галерея скриншотов, кнопки загрузки, changelog.

### F. Инженерия, бренд и сообщество (136–160)

- [ ] 136. **Переименование пакета и нативки** (п. 2): `com.alananasss.kittytune` → `com.purrwave.desktop`, `libkittytune_*` → `libpurrwave_*` (аккуратно, с проверкой всех импортов и нативных вызовов).
- [x] 137. **Deep-link `purrwave://`** для Together: копирование из диалога, регистрация схемы в приложении и разбор старых `kittytune://` как алиаса. Проверки пройдены на Windows.
- [ ] 138. **Остатки имён апстрима** (п. 6): шрифт «PurrWave Flex» в UI везде, маркеры частей плейлиста, ключи WSL/DRM.
- [x] 139. **`NOTICE` и `CHANGES.md`** (п. 38): добавлены сведения об апстриме, лицензии и изменениях PurrWave.
- [x] 140. **Сведения об апстриме** (п. 39): ссылка на KittyTune Desktop и alananasss в «О программе», подписи на восьми языках.
- [ ] 141. **README 2.0:** картинки-баннеры, GIF-демо, скриншоты, инструкция сборки, список отличий от апстрима.
- [x] 142. **Документация:** добавлены руководства по архитектуре, сборке, темам и изображениям. Ссылки собраны в `docs/README.md`.
- [ ] 143. **GitHub Actions CI** (п. 33): сборка + тесты на PR, релиз по тегу (exe/ZIP/MSI/Linux/macOS), кэш Gradle.
- [x] 144. **Шаблоны issue/discussion, `CONTRIBUTING.md`**, правила PR: файлы добавлены локально. Форма обсуждений рассчитана на категорию `Ideas` со slug `ideas`.
- [x] 145. **Русская и английская версии README**: добавлен `README.ru.md` и ссылки на обе версии.
- [x] 146. **Changelog-генератор и страница релизов:** `cliff.toml` включает коммиты форка, `docs/RELEASES.md` описывает генерацию и ведёт на Releases. Локальный changelog проверен.
- [ ] 147. **Скриншоты для витрин** Windows/macOS/Linux с новым логотипом и артом.
- [x] 148. **Бренд-гайд** `docs/BRAND.md`: описаны палитра, гарнитура, знак, маскот и примеры промптов.
- [ ] 149. **Промо-ролик/GIF 10–15 секунд** (нарезка из анимаций приложения).
- [ ] 150. **Канал сообщества** (Telegram/Discord), обратная связь, бета-программа (канал `beta`, чеклист).
- [ ] 151. **Диагностика:** экспорт логов, информация о системе, проверка обновлений, «безопасный режим» запуска.
- [ ] 152. **Семантическое версионирование** и регулярные релизы, шаблон релиз-ноутов.
  Подготовлены правила версионирования и [шаблон релиз-ноутов](docs/RELEASE_NOTES_TEMPLATE.md). График выпусков остаётся открытым.
- [ ] 153. **Аудит зависимостей и лицензий** (GPL-3.0-совместимость, NOTICE для библиотек).
- [ ] 154. **Подпись кода Windows** (Authenticode) и доверие SmartScreen (п. 7).
- [x] 155. **Генератор иконок из мастер-PNG:** `scripts/generate-app-icons.ps1` выпускает PNG, ICO и ICNS. Поддерживает имена вариантов. Проверка добавлена в Windows workflow и прогнана локально.
- [ ] 156. **Улучшение рендера шрифтов и анимаций:** обзор плавности (60 fps), отсутствие «дёрганий» при ресайзе, корректный масштаб 125–200 %.
- [ ] 157. **Экспорт/импорт всех данных** одной кнопкой (настройки, плейлисты, лайки, кэш) — для переезда на новый ПК.
- [ ] 158. **Проверка сборки на чистой машине** (Windows 10/11, без JDK) и чек-лист зависимостей.
- [ ] 159. **Финальный релиз 4.0:** пройти чек-лист (все пункты Волны A и ключевые B), собрать exe/ZIP/MSI, обновить «Что нового», прикрепить ZIP к GitHub Releases.
- [ ] 160. **Сбор обратной связи после 4.0:** какие пункты зашли, что убрать, что добавить в «Волну 3».

---

## Генерация изображений: правила, папки и промпты

### Как встроить картинку в приложение

1. Сохрани PNG (прозрачный фон, если это иллюстрация) или SVG в `src/main/resources/drawable/…` (например, `drawable/empty/il_empty_search.png`).
2. В коде: `appPainterResource("drawable/empty/il_empty_search.png")` — функция поддерживает `.svg`, `.xml` и растровые PNG/JPG.
3. Для иконок приложения: мастер PNG 1024×1024 → `.ico` (16–256), `.icns`, PNG 512 — в `src/main/resources/icons/`; для вариантов — в `icons/variants/` (как `default.png`).
4. Не вшивай текст в картинки (строки — только через i18n). Вес PNG — до ~500 КБ (сжимай, при необходимости уменьшай до 512 px).
5. Тёмная и светлая темы: для UI-иллюстраций достаточно прозрачного фона и палитры PurrWave; для фонов проверяй читаемость текста поверх (добавляй затемнение/градиент в коде).

### Единый стиль (добавляй в конец каждого промпта)

```text
flat vector-style digital illustration, soft gradients, rounded organic shapes, palette of deep violet #7C4DDB, lavender #C9A7FF, mint #7CF5D0 and soft off-white, gentle glow, subtle grain, clean silhouette, no text, no watermark, transparent background, centered composition, high detail
```

### Промпты

**Пустые состояния (п. 41, 512×512, файлы `drawable/empty/`)**

- `il_empty_search.png`: `A large pastel magnifying glass tilted diagonally with a tiny curled-up sleeping purple cat inside its lens, a few floating stars and music notes around, flat vector-style digital illustration, soft gradients, rounded organic shapes, palette of deep violet #7C4DDB, lavender #C9A7FF, mint #7CF5D0 and soft off-white, gentle glow, subtle grain, clean silhouette, no text, no watermark, transparent background, centered composition, high detail`
- `il_empty_library.png`: `A cozy stack of rounded vinyl record sleeves and glossy discs forming a small shelf, a fluffy purple cat tail poking out from behind them, flat vector-style digital illustration, … (тот же хвост стиля)`
- `il_empty_history.png`: `A round vintage clock with small cat ears on top, a glowing orbit arrow circling it, tiny music notes drifting away, flat vector-style digital illustration, …`
- `il_empty_downloads.png`: `A soft violet cloud with a downward arrow, small vinyl records falling like gentle rain into an open rounded folder, flat vector-style digital illustration, …`
- `il_empty_folder.png`: `An open rounded lavender folder with a cute cat peeking out, tiny sparkles and a music note, flat vector-style digital illustration, …`
- `il_empty_feed.png`: `A paper plane made from a music note flying over soft clouds, leaving a trail of tiny cat paw prints, flat vector-style digital illustration, …`
- `il_empty_messages.png`: `Two rounded speech bubbles, one with cat ears and one with a music note, soft sparkles around, flat vector-style digital illustration, …`
- `il_empty_playlists.png`: `A glowing rounded gift box shaped like a vinyl sleeve with a ribbon made of a sound wave, confetti sparkles, flat vector-style digital illustration, …`
- `il_empty_offline.png`: `A crescent moon wearing headphones, tiny stars and a silent music note around, flat vector-style digital illustration, …`
- `il_empty_error.png`: `A soft cloud with a sleepy purple cat and a tiny unplugged music-note cable, flat vector-style digital illustration, …`

**Маскот (п. 42, 1024×1024, `drawable/mascot/`)**
Базовый герой: `A cute chubby round purple cat mascot whose tail is a glowing mint sound wave, big expressive eyes, small ears, soft gradient body from violet to lavender, flat vector character design, clean thick outlines, simple shapes`.
Вариации: `… listening to headphones, eyes closed, happy` (`mascot_listening`), `… sleeping with a tiny nightcap, holding a pillow, floating Z symbols` (`mascot_sleeping`), `… singing into a mint microphone with music notes` (`mascot_singing`), `… dancing with one paw up, notes swirling around` (`mascot_dancing`), `… sitting sad with drooping ears and one small tear` (`mascot_sad`), `… surprised with wide eyes and raised paws` (`mascot_surprised`), `… celebrating with confetti and a party popper` (`mascot_celebrating`), `… meditating in lotus pose with closed eyes and a calm glow` (`mascot_meditating`). Хвост стиля — как выше (прозрачный фон, без текста).

**Сезонные иконки (п. 43, 1024×1024 → .ico):**
`A premium app icon, rounded square with a smooth gradient from #7C4DDB to #B388FF, the purrwave mark — a stylized purple cat silhouette whose tail becomes a glowing mint sound wave — centered, with small seasonal accents: [snowflakes / a tiny Santa hat / carved pumpkin sparkles / cherry blossoms], glossy soft light, flat vector style, no text, 1:1`.

**Обложки-заглушки плейлистов (п. 44, 512×512, `drawable/covers/`):**
`Abstract album cover art, [theme], smooth gradient, organic wave shapes, purple lavender and mint palette, subtle grain, modern music streaming cover, no text, square`.
Темы: `neon wave lines`, `sunset grid horizon`, `liquid gradient blobs`, `soft ripples`, `glassy spheres`, `midnight stars`, `aurora ribbons`, `paper cut waves`, `glowing vinyl`, `clouds and dots`, `geometric petals`, `soundwave bars`.

**Обложки эффектов (п. 45):** `Album cover for [lo-fi / 8D night / slowed / club / equalizer] music preset, [cozy cassette and rain and cat / floating headphones and orbiting dots / melting clock and slow waves / disco lights and equalizer bars / glowing frequency curve], purple-mint palette, flat vector, 512×512, no text`.

**Обои (п. 46, 1920×1080, `drawable/backdrops/`):** `Atmospheric abstract desktop wallpaper, [theme], deep dark violet background with soft glowing waves, mint highlights, smooth gradients, subtle noise, no text, no logos, 16:9`. Темы: `aurora over mountains`, `liquid nebula`, `soundwave ocean`, `neon city bokeh`, `soft silk waves`, `starry night gradient`, `glass gradient layers`, `purple mist forest`.

**Hero-баннеры (п. 47, 1600×600):** `Wide horizontal music app hero banner, [theme], atmospheric illustration with plenty of empty space for overlay text, purple mint palette, flat vector, smooth gradient, no text, 8:3`. Темы: `night radio tower with glowing waves`, `morning coffee and cozy window`, `rainy window with headphones`, `neon wave tunnel`.

**Онбординг (п. 48, 1024×768):** `Friendly onboarding illustration, [step scene with the purple cat-wave mascot], soft rounded shapes, purple mint palette, clean composition, no text`. Сцены: встреча с маскотом; выбор источников (иконки сервисов в виде облачков/плиток); перенос профиля (коробка с пластинками переезжает); выбор темы (палитры и кисти); горячие клавиши (клавиатура с подсвеченными клавишами); готово (маскот в наушниках и конфетти).

**Иконки жанров (п. 51, 256×256):** `Minimal rounded icon inside a soft circular badge, [symbol], purple-mint palette, flat vector, subtle gradient, centered, transparent background, no text`. Символы: поп — звёзды, рок — молния, хип-хоп — цепочка/микрофон, электроника — волна, джаз — саксофон, классика — скрипичный ключ, лоу-фай — кассета, инди — гитара, метал — рога/огонь, R&B — сердце, фолк — акустическая гитара, эмбиент — облако, танцы — диско-шар, рэп — микрофон, аниме — зайчик/звезда, игры — геймпад, спорт — гантель, сон — луна, фокус — мишень, вечеринка — конфетти, романтика — сердечки, грусть — дождь, радость — солнце, дорога — дорога/наушники.

**Аксессуары питомца (п. 52, 512×512, прозрачный фон):** `Cute accessory for a small purple cat pet, [item], flat vector, clean outline, matching purple-mint palette, transparent background, centered, no text`. Предметы: `Santa hat`, `over-ear headphones`, `round glasses`, `striped scarf`, `bow tie`, `tiny crown`.

**Годовой обзор и достижения (п. 49, 256×256):** `Small celebratory badge sticker, [thing], purple-mint gradient, rounded shape, confetti, flat vector, transparent background, no text`. Предметы: `star trophy`, `crown`, `vinyl medal`, `flame streak`, `heart gem`, `headphone ribbon`, `wrapped gift`, `sparkle stamp`.

**Распознавание музыки (п. 50, 768×768):** `Illustration for a music recognition screen, [state], purple-mint palette, flat vector, soft glow, transparent background, no text`. Состояния: `a cat nose sniffing a glowing sound wave (listening)`, `a big musical note bursting in confetti and sparkles (found)`, `a sleepy cat curled in a silent cloud (silence)`.

**OG-картинка (п. 56, 1200×630):** `Wide open graph banner for a desktop music player called PurrWave, purple gradient background with a glowing mint sound wave, the cat-wave logo mark centered, floating vinyl records, modern bold flat vector style, generous empty space, no text, 1200x630`.

**Шаблоны шеринга (п. 54, фон 1080×1080):** `Background template for a music share card, [theme: purple gradient waves / blurred vinyl texture / minimal dark with mint glow], large empty center area for album art and text, decorative small sparkles, flat vector, no text`.

---

## Приоритеты: с чего начать новому чату

**Волна A — заметные быстрые победы (сделать первыми):**
- 61 (аудит), 63 (PageHeader), 75 (раскладки мини-плеера), 76/77/78 (тосты/меню/диалоги), 79 (бейджи), 65–66 (главная 2.0), 71 (поиск), 74 (настройки), 41–42 (иллюстрации и маскот — генерация картинок!), 44–46 (обложки, пресеты, обои), 54–56 (шеринг, OG), 131 (Ctrl+K), 129 (доступность).

**Волна B — крупные функции:**
- 81–84 (радио, миксы, автомикс), 87–91 (караоке, экспорт, офлайн, загрузки, медиатека), 101–106 (Together/Connect/Discord/шеринг/Last.fm), 116–122 (профиль, бэкапы, темы, плагины, CLI, автообновление), 130–132 (клавиши 2.0, командная палитра, сессия), 92–94 (импорт, синхронизация, локальные библиотеки).

**Волна C — инженерия, бренд и релиз:**
- 136–140 (пакет, deep-link, имена, NOTICE, апстрим), 141–148 (документация, CI, README, бренд-гайд), 123–125, 143, 153–155, 159–160 (релиз 4.0).

---

## Definition of Done для пункта

1. Код/контент реализован и не ломает существующие сценарии; при необходимости — фича-флаг в настройках.
2. Все новые строки — на 8 языках; `LocalizationParityTest` зелёный.
3. Добавлены/обновлены тесты (логика — JUnit, визуал — `ImageComposeScene` с превью в `build/previews/`), затронутые тесты прогнаны.
4. `compileKotlin compileTestKotlin` — BUILD SUCCESSFUL.
5. Если менялся код — пересобраны `PurrWave.exe` и портативный ZIP, выполнен смоук-запуск.
6. Пункт отмечен `[x]` в `ROADMAP.md` с коротким описанием; изменения закоммичены и запушены; в ответе — путь к файлам и артефактам.
7. Если добавлялись картинки — исходники и промпты лежат в `docs/art/`, файлы лёгкие, фон прозрачный (для UI-иллюстраций), текст не вшит.

---

## Известные мелочи и долги (не забыть)

- ZIP для релиза `v3.0.0` нужно **вручную прикрепить** к GitHub Releases — без этого встроенная проверка обновлений (`Brand.UPDATE_REPO`) ничего не найдёт.
- В `WindowsAppIdHelperStressTest` когда-то упоминался старый `KittyTune.lnk` — проверить при починке тестов по старым именам (п. 32/125).
- В «О программе» остаётся ссылка ko-fi апстрима (alan7383) — отвязать или явно оформить как «поддержать апстрим» (п. 37/140).
- Настройки/строки собираются с CRLF-переводами строк; при скриптовых правках сохраняй кодировку UTF-8.
- Рендер-тесты пишут превью в `build/previews/` — это удобно использовать для визуальной проверки изменений перед коммитом.
