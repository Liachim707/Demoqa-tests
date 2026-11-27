# DemoQA UI-тесты и мониторинг

## Описание проекта

Проект содержит автоматизированные UI-тесты сайта [DemoQA](https://demoqa.com/), написанные на Java 17 с использованием Maven, Selenide и JUnit 5.

Сейчас выполняются две проверки:
- **ElementsTest** — открывает раздел Elements и проверяет, что пункт Text Box отображается на странице.
- **FormsTest** — открывает раздел Forms и проверяет, что пункт Practice Form отображается на странице.

Тесты можно запускать локально в установленном браузере или удалённо в Chrome через Selenoid. Результаты последнего запуска передаются в Prometheus через Pushgateway и отображаются на дашборде Grafana.

## Используемые технологии

- Java 17
- Maven
- Selenide
- JUnit 5
- Selenoid и Selenoid UI
- Docker Compose
- Prometheus и Prometheus Pushgateway
- Grafana

## Требования

Для запуска необходимы:
- JDK 17;
- Maven 3.8 или новее;
- Docker Desktop с поддержкой Docker Compose;
- доступ в интернет для загрузки Docker-образов и открытия DemoQA.

Проверьте установку:
```bash
java -version
mvn -version
docker compose version
```

## Локальный запуск тестов

Из корневой папки проекта выполните:
```bash
mvn clean test
```

Selenide автоматически управляет локальным браузером. По умолчанию используется Chrome. Если требуется указать браузер явно:
```bash
mvn clean test -Dselenide.browser=chrome
```

## Запуск Selenoid и мониторинга

1. Запустите Docker Desktop.
2. Загрузите образ Chrome, указанный в `selenoid/browsers.json`:
   ```bash
   docker pull selenoid/chrome:128.0
   ```
3. Запустите инфраструктуру из корня проекта:
   ```bash
   docker compose up -d
   ```
4. Убедитесь, что контейнеры запущены:
   ```bash
   docker compose ps
   ```

Открыть интерфейсы можно по адресам:
- Selenoid UI: http://localhost:8080
- Prometheus: http://localhost:9090
- Pushgateway: http://localhost:9091
- Grafana: http://localhost:3000

## Удалённый запуск тестов в Selenoid

После запуска Docker Compose выполните тесты на компьютере:
```bash
mvn clean test -Dselenide.remote=http://localhost:4444/wd/hub
```

Selenide подключится к Selenoid, а браузерная сессия Chrome будет создана в Docker-контейнере. В Selenoid UI можно наблюдать за браузерными сессиями во время выполнения.

## Метрики и Grafana

JUnit Platform listener `PrometheusTestExecutionListener` собирает результаты тестового запуска и после завершения тестов отправляет их в Pushgateway. Prometheus забирает опубликованные данные из Pushgateway, а Grafana использует Prometheus как источник данных.

На дашборде **DemoQA — результаты автотестов** доступны:
- количество успешных тестов;
- количество упавших тестов;
- количество прерванных тестов;
- длительность последнего тестового запуска;
- время последней публикации результатов.

Метрики отражают последний завершившийся запуск Maven-тестов. Чтобы обновить данные, повторно выполните локальную или удалённую команду запуска. После этого обновите дашборд Grafana.

При первом запуске откройте http://localhost:3000 и войдите с учётными данными по умолчанию: логин `admin`, пароль `admin`. Grafana предложит сменить пароль. Источник Prometheus и дашборд подключаются автоматически через provisioning.

## Остановка инфраструктуры

Из корневой папки проекта:
```bash
docker compose down
```

Чтобы также удалить сохранённые данные контейнеров (если позднее будут добавлены volumes), используйте:
```bash
docker compose down -v
```

## Структура проекта

```text
.
├── docker-compose.yml
├── grafana/
│   ├── dashboards/
│   │   └── demoqa-tests.json
│   └── provisioning/
│       ├── dashboards/
│       │   └── dashboards.yml
│       └── datasources/
│           └── prometheus.yml
├── prometheus/
│   └── prometheus.yml
├── selenoid/
│   └── browsers.json
├── src/
│   └── test/
│       ├── java/
│       │   └── tests/
│       │       ├── ElementsTest.java
│       │       ├── FormsTest.java
│       │       └── PrometheusTestExecutionListener.java
│       └── resources/
│           └── META-INF/
│               └── services/
│                   └── org.junit.platform.launcher.TestExecutionListener
└── pom.xml
```

## Скриншоты и видеодемонстрация

Скриншоты фактического запуска тестов, Selenoid UI и дашборда Grafana следует сделать после локального запуска инфраструктуры. Добавьте их в репозиторий (например, в папку `screenshots/`) и при необходимости вставьте ссылки в этот раздел.

Видеодемонстрацию выполнения тестов и просмотра метрик необходимо записать на компьютере, где запущены Docker Desktop и браузер.