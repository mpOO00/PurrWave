# Архитектура PurrWave

PurrWave — настольное приложение на Kotlin и Compose Desktop. Точка входа — `Main.kt` в пространстве имён `com.alananasss.kittytune`. Она подготавливает профиль приложения, выбирает окно онбординга, входа или основного интерфейса и подключает интеграции ОС.

| Область | Где искать |
|---|---|
| Навигация, главная, боковая панель и плеер-бар | `ui/main/MainScreen.kt`, `HomeContent.kt`, `Sidebar.kt`, `PlayerBar.kt` |
| Управление воспроизведением и состояние эффектов | `ui/player/PlayerViewModel.kt`, `PlayerModels.kt` |
| Настройки и данные профиля | `core/AppDirs.kt`, `core/Prefs.kt`, `data/local/PlayerPreferences.kt` |
| Модели треков, исполнителей и плейлистов | `domain/` |
| Цвета, типографика, плотность и общие UI-компоненты | `ui/theme/`, `ui/common/` |
| Локализация | `src/main/resources/i18n/`, `core/Strings.kt`, `R.kt` |

Пути Kotlin в таблице указаны относительно `src/main/kotlin/com/alananasss/kittytune/`. Корневой модуль содержит приложение и JVM-тесты. Модули `innertube` и `shazamkit` вынесены в отдельные подпроекты Gradle. `native/` содержит платформенные компоненты, а проект `website` подключается при сборке без `-PdesktopOnly=true`.

Для новой настройки добавьте чтение и запись в `PlayerPreferences`, используйте её поток в Compose и зарегистрируйте видимый элемент в `SettingsSearchCatalog.kt`. Для новой строки интерфейса добавьте ключ и одинаковые позиционные аргументы во все восемь XML-словарей.
