# Домашнее задание. Автотесты для мобильного приложения на Android

Тестирование open-source Android-приложения [Fossify Notes](https://github.com/FossifyOrg/Notes) с использованием **Kotlin и Kaspresso**. Для запуска тестов на эмуляторе настроен **GitHub Actions**.

## Технологии

- Kotlin
- JUnit 4
- Kaspresso
- UI Automator

## Подготовка окружения

Для локального запуска тестов необходимы Android Studio, JDK 17 и Android SDK.

**1. Клонировать репозиторий и перейти в папку проекта**

```powershell
git clone --branch android-tests https://github.com/qsshae-vi/auto_testing_course.git
```

**2. Открыть проект в Android Studio**

Через **File → Open** выбрать корневую папку проекта и дождаться завершения синхронизации Gradle.

**3. Запустить эмулятор**

В **Device Manager** создать и запустить виртуальное устройство. Для локального тестирования и запуска в CI использовался Android 11 (API 30).

## Запуск тестов

Для запуска всех тестов в терминале Android Studio из корня проекта выполнить команду

```powershell
.\gradlew.bat :app:connectedFossDebugAndroidTest
```

Для запуска отдельного теста открыть [NotesTest.kt](app/src/androidTest/kotlin/org/fossify/notes/tests/NotesTest.kt) и нажать кнопку запуска рядом с соответствующим методом.

## Реализованные тесты

1. Открытие редактора текстовой заметки через кнопку создания на верхней панели;
2. Ввод и отображение текста в редакторе;
3. Проверка наличия созданной заметки в списке по её названию;
4. Создание заметки по кнопке из списка заметок.
5. Переименование заметки;
6. Попытка создания заметки с пустым названием;
7. Проверка сохранности введённого текста после открытия и закрытия шторки уведомлений.

## Структура проекта

```text
app/src/androidTest/kotlin/org/fossify/notes/
├── screens/
│   ├── components/
│   │   └── NotesAppBar.kt
│   ├── NewNoteDialogScreen.kt
│   ├── NoteEditorScreen.kt
│   ├── NotesScreen.kt
│   ├── OpenNoteDialogScreen.kt
│   └── RenameNoteTitleDialogScreen.kt
├── tests/
│   └── NotesTest.kt
└── utils/
    └── TestData.kt
```

## Скриншоты, логи и обработка прерываний

На ключевых этапах выполнения тестов создаются скриншоты с помощью `device.screenshots.take()`. После локального запуска их можно найти через **Device Explorer** на эмуляторе в папке

```text
/sdcard/Documents/screenshots/org.fossify.notes.tests.NotesTest/
```

Для логирования используется `testLogger.i()`. Чтобы посмотреть сообщения из тестов, в **Logcat** указать фильтр `tag:KASPRESSO_TEST`.

В тесте `shouldKeepTextAfterNotificationInterruption()` с помощью UI Automator открывается шторка уведомлений. После её закрытия текст в редакторе сравнивается с текстом, введённым до прерывания.

## Запуск в CI

При каждом `push` в ветку `android-tests` автоматически запускается [Android Tests](.github/workflows/android-tests.yml). GitHub Actions подготавливает окружение, запускает эмулятор Android 11 (API 30) и выполняет задачу `:app:connectedFossDebugAndroidTest`.

Ход выполнения можно посмотреть во вкладке [Actions → Android Tests](https://github.com/qsshae-vi/auto_testing_course/actions/workflows/android-tests.yml).

## Отчётность

**После локального запуска** открыть в браузере файл

```text
app/build/reports/androidTests/connected/debug/flavors/foss/index.html
```

**После запуска в CI** открыть нужный запуск в GitHub Actions, в разделе **Artifacts** скачать архив `test-reports` и распаковать его целиком. В архиве сохраняются HTML- и XML-отчёты Gradle. Для просмотра результатов в браузере открыть файл

```text
reports/androidTests/connected/debug/flavors/foss/index.html
```

## Исходное приложение

Добавлено первым коммитом текущей ветки. Последующие коммиты содержат изменения, внесённые в рамках выполнения домашнего задания.
Разработчики приложения - [Fossify](https://github.com/FossifyOrg). [Оригинальное описание приложения](README-Fossify.md) и [лицензия GNU GPL v3](LICENSE) сохранены в репозитории. 

