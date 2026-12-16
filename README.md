# UI-тесты Books to Scrape и Wikipedia для Android

Учебный проект по дисциплине «Тестирование сервисов и приложений». Один Maven-проект объединяет два независимых набора TestNG. Selenium WebDriver проверяет [каталог книг](https://books.toscrape.com/), Appium с UiAutomator2 управляет установленным приложением Wikipedia на Android.

## Быстрый запуск

Выполняйте команды из корня проекта. Для веб-набора достаточно JDK 21, Maven, Google Chrome и доступа в интернет. Android нужен только для мобильных тестов и общего прогона.

**На уже настроенном Mac** можно запустить оба набора одной командой.

```bash
bash scripts/run-macos.sh
```

Скрипт выбирает версии Java и Node.js, проверяет устройство Wiki_API_35 на порту 5554, запускает недостающие процессы эмулятора и Appium, дожидается готовности и выполняет `mvn clean test`. По завершении он останавливает только запущенные им процессы. Сценарии сбрасывают данные Wikipedia в этом эмуляторе. При первом запуске на другом компьютере сначала [подготовьте Android](#android).

Для запуска через Maven выберите нужную группу. Перед запуском мобильных тестов и общего набора включите эмулятор и сервер Appium.

| Что запустить | Команда | Ожидаемое число проверок |
|---|---|---:|
| Только каталог | `mvn clean test -Dgroups=web` | 6 |
| Только приложение после [настройки Android](#android) | `mvn clean test -Dgroups=mobile` | 4 |
| Оба набора | `mvn clean test` | 10 |

Пять веб-сценариев дают шесть запусков, так как TestNG DataProvider подставляет в W02 две категории. В проекте девять разных сценариев. Тесты запускаются последовательно.

## Сценарии и проверки

| ID | Действие | Ожидаемый результат |
|---|---|---|
| W01 | Открыть список книг | Заголовок All products, число карточек соответствует диапазону выдачи, есть названия, ссылки и цены в фунтах |
| W02 | Перейти через меню в Travel и Poetry | Заголовок выбранного раздела и соответствующая книга — It's Only the Himalayas или Olio |
| W03 | В Mystery перейти со страницы 1 на 2 и вернуться | Категория сохраняется, книги не повторяются, в конце нет ссылки вперёд, при возврате восстановлен порядок |
| W04 | Открыть книгу из списка | Полное название и цена совпадают с каталогом, книга в наличии |
| W05 | Из A Light in the Attic вернуться по ссылке Poetry | В открытой категории есть ссылка на исходную книгу |
| M01 | Ввести Earth в поиск | В выдаче есть точный результат Earth |
| M02 | Найти и открыть Moon | Заголовок статьи Moon, в тексте есть упоминание естественного спутника |
| M03 | В статье Earth найти planet, затем дописать вымышленное окончание | Сначала есть совпадения, после уточнения счётчик показывает 0/0 |
| M04 | В статье Moon выбрать Russian | Заголовок русской версии — «Луна» |

## Проверенное окружение

| Компонент | Версия или конфигурация |
|---|---|
| Система | macOS 27.2, Apple Silicon |
| Сборка | Microsoft OpenJDK 21.0.9 и Maven 3.9.11 |
| Браузер | Chrome и ChromeDriver 159.0.8154.107, фоновый режим |
| Сервер | Node.js 24.24.0, npm 11.21.3, Appium 4.1.0, UiAutomator2 10.8.6 |
| Устройство | Android Emulator 37.3.10, профиль Pixel 6, Android 15 (API 35), Google APIs ARM64, язык en-US |
| Приложение | Wikipedia 50625-r-2026-12-14, пакет `org.wikipedia` |

## Веб-тесты

1. Установите JDK 21, Maven 3.9 и Google Chrome. В выводе `mvn -version` проверьте используемую версию Java. В macOS можно выбрать её командой `export JAVA_HOME=$(/usr/libexec/java_home -v 21)`.
2. Выполните `mvn clean test -Dgroups=web`. Maven загрузит библиотеки из [pom.xml](pom.xml). WebDriverManager подберёт ChromeDriver для установленного Chrome.
3. Для запуска с окном браузера используйте `mvn test -Dgroups=web -Dweb.headless=false`. По умолчанию Chrome работает в фоновом режиме.

<a id="android"></a>
## Мобильные тесты

Используйте **отдельный тестовый эмулятор** без личной информации. Для изоляции сценариев Appium сбрасывает данные Wikipedia при создании сессии. Язык интерфейса — английский (США). Нужен доступ к Wikipedia из Android. Регистрация в приложении не требуется.

### 1. Подготовить окружение

Установите JDK 21, Maven 3.9, Node.js с npm и [Android SDK Command-line Tools](https://developer.android.com/studio#command-tools). Укажите корень SDK в `ANDROID_HOME`. В PATH должны быть каталоги `cmdline-tools/latest/bin`, `platform-tools` и `emulator` из SDK.

В macOS с nvm установите Node.js из [.nvmrc](.nvmrc) командой `nvm install`. В каждом новом терминале из корня проекта выберите версии Java и Node.js и подключите пути к SDK.

```bash
source scripts/env-macos.sh
```

Скрипт использует SDK в `$HOME/Library/Android/sdk`, если `ANDROID_HOME` ещё не задан. Изменения действуют в текущем терминале.

### 2. Создать устройство один раз

Если устройство Wiki_API_35 уже есть в выводе `emulator -list-avds`, переходите к следующему шагу. Для Apple Silicon используйте образ ARM64. На машине x86_64 замените `arm64-v8a` на `x86_64` в обеих командах. При установке ознакомьтесь с [лицензией SDK](https://developer.android.com/studio/terms).

```bash
sdkmanager "platform-tools" "emulator" "platforms;android-35" "build-tools;35.0.0" "system-images;android-35;google_apis;arm64-v8a"
avdmanager create avd -n Wiki_API_35 -k "system-images;android-35;google_apis;arm64-v8a" -d pixel_6
```

На вопрос о собственном профиле оборудования ответьте `no`. В установленной версии Command-line Tools команда `sdkmanager` выводит предупреждение и передаёт установку Android CLI. Можно также создать Pixel 6 с Android 15 (API 35, Google APIs) через Device Manager в Android Studio.

### 3. Запустить эмулятор и установить Wikipedia

В первом терминале запустите эмулятор. Чтобы увидеть интерфейс, уберите параметр `-no-window`.

```bash
emulator -avd Wiki_API_35 -port 5554 -no-window -no-snapshot -no-audio -gpu auto -memory 3072
```

Во втором терминале подключите окружение и проверьте готовность. Статус устройства должен быть `device`, а последняя команда должна вернуть `1`.

```bash
adb devices -l
adb -s emulator-5554 shell getprop sys.boot_completed
```

Для первого запуска скачайте [стабильный APK 50625 из архива Wikimedia](https://releases.wikimedia.org/mobile/android/wikipedia/stable/wikipedia-50625-r-2026-12-14.apk) и установите его в эмулятор. В macOS и Linux это можно сделать из терминала.

```bash
curl -fL https://releases.wikimedia.org/mobile/android/wikipedia/stable/wikipedia-50625-r-2026-12-14.apk -o /tmp/wikipedia-50625.apk
adb -s emulator-5554 install /tmp/wikipedia-50625.apk
adb -s emulator-5554 shell cmd package resolve-activity --brief org.wikipedia
```

Ожидаемая стартовая Activity — `org.wikipedia/.main.MainActivity`. Проверить сборку можно командой `adb -s emulator-5554 shell dumpsys package org.wikipedia | grep versionName`. Ожидается `50625-r-2026-12-14`. Повторная установка при каждом запуске не требуется. В другой версии приложения могут измениться экраны первого запуска и локаторы.

Тесты сами проходят приветственные экраны, выбирают Search и закрывают предложения добавить виджет и посмотреть обзор года, если они появляются.

### 4. Подготовить и запустить Appium

Установите сервер и драйвер один раз в выбранной версии Node.js.

```bash
npm install -g appium@4.1.0
appium driver install uiautomator2@10.8.6
appium driver doctor uiautomator2
```

Убедитесь, что диагностика не требует обязательных исправлений. Запустите сервер во втором терминале и оставьте его работающим на время тестирования.

```bash
appium --address 127.0.0.1 --port 4723
```

### 5. Выполнить тесты

В третьем терминале из корня проекта выполните `mvn clean test -Dgroups=mobile`. Для общего прогона выполните `mvn clean test`. По завершении остановите Appium через Ctrl+C и эмулятор командой `adb -s emulator-5554 emu kill`.

## Параметры запуска

Значения из [config.properties](src/test/resources/config.properties) переопределяются через `-Dимя=значение` без изменения кода.

| Параметр | Значение по умолчанию | Назначение |
|---|---|---|
| `web.url` | `https://books.toscrape.com/` | Адрес каталога с завершающим слешем |
| `web.headless` | `true` | Фоновый режим Chrome |
| `web.timeout`, `mobile.timeout` | `15`, `25` | Время явного ожидания элемента в секундах |
| `appium.url` | `http://127.0.0.1:4723` | Адрес сервера Appium |
| `android.udid` | `emulator-5554` | Идентификатор из `adb devices` |
| `android.package` | `org.wikipedia` | Пакет приложения |
| `android.activity` | `org.wikipedia.main.MainActivity` | Стартовая Activity |

Можно запустить один метод или выбрать другой тестовый эмулятор для мобильной группы.

```bash
mvn test -Dtest=CatalogTest#detailsMatchCatalog
mvn test -Dgroups=mobile -Dandroid.udid=emulator-5556 -Dmobile.timeout=40
```

## Структура

- [Веб-тесты](src/test/java/tests/web/CatalogTest.java) и [мобильные тесты](src/test/java/tests/mobile/WikipediaTest.java) содержат шаги и проверки TestNG.
- [Страницы каталога](src/test/java/pages/web) и [экраны приложения](src/test/java/screens/mobile) содержат локаторы, действия и явные ожидания.
- [Фабрики драйверов](src/test/java/drivers) создают независимую сессию перед каждым тестом. [Завершение сессии](src/test/java/tests/support/Session.java) выполняется и при падении теста.
- В [pom.xml](pom.xml) закреплены Selenium 4.50.0, Appium Java Client 11.1.0, TestNG 7.11.0, WebDriverManager 6.3.2 и Maven Surefire 3.5.4.

## Отчёты и диагностика

[Контрольный запуск 16 декабря 2026 года](docs/test-report.md) прошёл в чистой копии проекта. Все 10 проверок успешны, без ошибок и пропусков. В репозитории есть [исходный XML TestNG](docs/testng-results.xml).

Откройте `target/surefire-reports/index.html` после запуска. Для машинной обработки доступен `target/surefire-reports/testng-results.xml`. При выборе одной группы в XML в поле `ignored` попадают методы другой группы. Количество пропусков среди выбранных проверок отражено в `skipped`.

При ошибке теста с активным драйвером снимок экрана сохраняется в `target/screenshots/`. Команда `mvn clean` удаляет локальные результаты предыдущего запуска.

| Симптом | Что проверить |
|---|---|
| Chrome запускается, в логе есть предупреждение о CDP | В проверенной версии Chrome такое предупреждение не влияет на сценарии. Они используют стандартные команды WebDriver |
| Нет сессии Appium | Запущен ли сервер, совпадает ли адрес, есть ли UiAutomator2 в `appium driver list --installed` |
| Устройство в состоянии offline | Дождитесь статуса device в `adb devices -l`, проверьте завершение загрузки и совпадение UDID |
| Не найден элемент Wikipedia | Проверьте APK, язык приложения и доступ в интернет на эмуляторе. Сверьте фактический экран со снимком ошибки |
| Maven сообщает `No tests were executed` | Проверьте имя группы или метода. Пустой запуск завершает сборку с ошибкой |
