# Релизы PurrWave

| Версия | Заметки | Сборки |
|---|---|---|
| 3.1.0 | [Изменения PurrWave](../CHANGES.md) | [GitHub Releases](https://github.com/mpOO00/PurrWave/releases) |
| 3.0.0 | [Изменения PurrWave](../CHANGES.md) | [GitHub Releases](https://github.com/mpOO00/PurrWave/releases) |

Локальные пакеты Windows появляются в `release/` после выполнения команд из [руководства по сборке](BUILDING.md).

## Подготовка выпуска

Версия приложения указана в `build.gradle.kts`, тег формируется как `vMAJOR.MINOR.PATCH`. Применяйте PATCH для совместимых исправлений, MINOR для совместимых возможностей и MAJOR для несовместимых изменений. Проверьте, что версия совпадает в имени архива и в `version.txt` внутри него.

Сгенерируйте черновик заметок через git-cliff. Для первого выпуска форка диапазон начинается с последнего коммита апстрима. Для следующих выпусков используйте последний тег PurrWave в начале диапазона.

```powershell
git-cliff --offline --config cliff.toml --tag v3.0.0 --output build/purrwave-changelog.md ee0d95f4..HEAD
```

Перенесите значимые для пользователей изменения в [шаблон](RELEASE_NOTES_TEMPLATE.md) и запишите, какие пакеты собраны и проверены. Перед публикацией проверьте запуск собранных пакетов и приложите их к релизу форка. [Команды git-cliff](https://git-cliff.org/docs/usage/args/)
