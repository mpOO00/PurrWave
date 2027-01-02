# Изображения в PurrWave

Иллюстрации интерфейса размещаются в `src/main/resources/drawable/`, варианты иконки приложения — в `src/main/resources/icons/variants/`. Для иллюстраций используйте PNG или SVG. Из Compose загрузите ресурс относительно корня ресурсов.

```kotlin
Image(
    painter = appPainterResource("drawable/empty/il_empty_search.png"),
    contentDescription = null,
)
```

Если изображение передаёт информацию, укажите локализованное описание. Декоративное изображение, смысл которого передаёт соседний текст, может иметь `contentDescription = null`.

Для небольших UI-иллюстраций используйте прозрачный фон и стремитесь уложиться примерно в 500 КБ на PNG. Оставляйте подписи в XML-словарях. Для фоновых изображений проверьте читаемость текста в обеих темах. Правила палитры и заготовки промптов собраны в разделе «Генерация изображений» [ROADMAP](../ROADMAP.md). Исходники и финальные промпты храните в `docs/art/` рядом с указанием, где используется изображение.

На Windows скрипт собирает PNG 512 px, ICO 16–256 px и ICNS 16–512 px из квадратного PNG размером от 512 px. Для каждого варианта передайте свой мастер и имя через `-Name`.

```powershell
./scripts/generate-app-icons.ps1 -Master src/main/resources/icons/kittytune.png -OutputDirectory build/generated-icons
```
