# VkApp

Перед началом прочитай [описание архитектуры](docs/architecture.md) и спецификацию задачи в `specs/`, если она есть. Открой затронутые исходники. При расхождении документации с кодом укажи, что требуется уточнить.

## Работа с кодом

- Используй Kotlin, отступ в четыре пробела и форматирование Android Studio. Для классов и Composable используй PascalCase, для функций и свойств — camelCase.
- Передавай в экран состояние и обработчики событий. Подписывайся на StateFlow через collectAsStateWithLifecycle(). Локальное состояние интерфейса, которое должно переживать поворот, храни через rememberSaveable.
- Оставляй сетевые вызовы и операции с Room в data. В domain не добавляй Android-ресурсы. Зависимости ViewModel передавай через конструктор с Hilt.
- Текст, подписи действий и описания изображений выноси в res/values/strings.xml и res/values-ru/strings.xml. Для счётчиков используй параметры строковых ресурсов.
- При изменении схемы Room добавь миграцию и зарегистрируй её в DatabaseModule. Сохраняй пользовательские отметки избранного и установки.
- Ограничь изменения задачей. Не перезаписывай чужие правки и не обновляй зависимости без необходимости.

## Ветки и коммиты

Работай в отдельной ветке от master. Перед началом посмотри `git status -sb` и `git diff`. Разделяй независимые изменения на отдельные коммиты. Заголовок пиши по-английски, например `Add: show app details`, `Fix: restore install progress` или `Docs: describe catalog data flow`.

Перед коммитом проверь `git diff --cached --stat` и `git diff --cached --check`. Не добавляй local.properties, ключи, настройки IDE и каталоги сборки. Для описания PR используй [prepare-pr](.agents/skills/prepare-pr/SKILL.md).

## Порядок проверки

Запускай команды из корня проекта. Используй Gradle Wrapper, JDK из Android Studio и Android SDK с версией compileSdk из app/build.gradle.kts.

### Сборка и модульные тесты

```sh
git diff --check
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
./gradlew :app:lintDebug
```

### Проверка экрана

Если инструменты SDK не добавлены в PATH, на macOS выполни в обоих терминалах:

```sh
export ANDROID_HOME="$HOME/Library/Android/sdk"
export PATH="$ANDROID_HOME/platform-tools:$ANDROID_HOME/emulator:$PATH"
```

В первом терминале выбери имя из списка и запусти эмулятор. Pixel_10 — пример имени.

```sh
emulator -list-avds
emulator -avd Pixel_10
```

После загрузки во втором терминале убедись, что подключено одно устройство. Запусти инструментальные тесты, установи debug-сборку и открой каталог.

```sh
adb devices
./gradlew :app:connectedDebugAndroidTest
./gradlew :app:installDebug
adb shell am start -n com.example.vkapp/.MainActivity
```

Открой изменённый экран. Проверь основной сценарий, отсутствие данных, ошибку, возврат назад и поворот. Повтори на планшете. Для фиксации результата на открытом экране выполни `adb exec-out screencap -p > screen.png`.

В отчёте укажи команды, устройства и фактические результаты. Отдельно перечисли пропущенные проверки и причины.
