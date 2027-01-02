# Сборка PurrWave

Команды выполняются из корня репозитория. Подробности подготовки инструментов и ресурсов Windows описаны в [руководстве Windows](WINDOWS.md). Для нативной сборки нужен GraalVM JDK 25 и Windows C++ toolchain с MSVC и Windows SDK. Для нативных зависимостей используйте Python, CMake и MinGW-w64 из рабочего окружения проекта.

## Компиляция и тесты на Windows

Укажите JDK 21 в `JAVA_HOME` и добавьте его `bin` в `PATH`.

```powershell
.\gradlew.bat -PdesktopOnly=true --no-daemon compileKotlin compileTestKotlin -x compileNativeWidevine -x compileNativeRive -x compileCdmNativeHost --console=plain
.\gradlew.bat -PdesktopOnly=true --no-daemon :test -x compileNativeWidevine -x compileNativeRive -x compileCdmNativeHost --console=plain
```

Для одной проверки добавьте `--tests '*ИмяТеста*'`. Тесты, использующие интеграции ОС, могут пропускаться на другой платформе. Снимки рендер-тестов появляются в `build/previews/`, а результаты JUnit — в `build/test-results/test/`.

## Нативный EXE и портативный ZIP

Укажите фактический путь к GraalVM и дайте Gradle доступ к инструментам сборки. Перед пересборкой закройте запущенный экземпляр PurrWave.

```powershell
.\gradlew.bat -PdesktopOnly=true --no-daemon enableSegmentHeap packageGraalvmExe zipWindowsPortable "-PgraalvmHome=C:\path\to\graalvm-jdk-25" --console=plain
```

`packageGraalvmExe` собирает установщик Windows (NSIS через electron-builder): готовый файл появляется в `build/compose/binaries/<версия>/main/graalvm-exe/purrwave-<версия>-win-x64.exe`, а `scripts/build-windows.ps1` копирует его в `release/PurrWave-<версия>-Setup.exe` и считает SHA-256. `zipWindowsPortable` кладёт портативный архив в `release/PurrWave-<версия>-Windows-Portable-x64.zip`. Для версии 3.1.0 исполняемый файл приложения — в `build/compose/binaries/3.1.0/main/graalvm-app/PurrWave/PurrWave.exe`. Для смоук-проверки извлеките архив целиком (или запустите Setup.exe), запустите приложение и проверьте, что открывается ожидаемое окно.
