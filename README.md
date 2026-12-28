# 11A_14_Ivelin_Leshin

**HolterLog**

Java приложение за анализ на ЕКГ записи (подобни на Холтер): импортира запис от CSV, открива сърдечните удари (R-пикове), смята пулса и маркира ритъмни събития (брадикардия, тахикардия, пауза, неравномерен ритъм). Приложението се използва през малък REST API. Данните се пазят в PostgreSQL.

> Статус: дизайн и скелет на проекта; логиката и REST API-то още не са реализирани. Описание: `docs/HolterLog-idea.pdf`, модел на данните: `docs/HolterLog-phase2-ER-model.pdf`.
> Промяна спрямо фаза 1: вместо конзолен интерфейс приложението ще предлага REST API.
> Учебен проект: не поставя диагнози и не замества лекар. Използват се само публични или анонимни записи.

## Функционалности
- **UC1** Пациенти и импорт на запис от CSV
- **UC2** Анализ на запис (избор на алгоритъм за откриване на удари)
- **UC3** Преглед на събитията по запис
- **UC4** Отчет за записа
- *(допълнително)* UC5 сравнение на два детектора

## REST API (планирано)
| Заявка | Какво прави | UC |
|---|---|---|
| `POST /patients` | добавя пациент | UC1 |
| `POST /patients/{id}/recordings` | импортира запис от CSV | UC1 |
| `POST /recordings/{id}/analyses` | анализира записа с избран алгоритъм | UC2 |
| `GET /recordings/{id}/events` | събитията по записа, с филтър по тип | UC3 |
| `GET /recordings/{id}/report` | отчет за записа | UC4 |

## Архитектура
```
ui -> service -> repository (интерфейси) <- repository.memory / repository.jdbc (PostgreSQL)
        |    \-> io (SignalReader интерфейс) <- CsvSignalReader
        +-----> domain <---- (domain не зависи от нищо)
```
- `ui` – REST API: приема HTTP заявки и връща отговори, без правила и SQL
- `service` – импорт, анализ, отчет
- `domain` – Patient, Recording, BeatSeries, RhythmEvent, алгоритми (`detect/`) и правила (`rules/`)
- `repository` – интерфейси за данни + реализации в паметта и PostgreSQL
- `io` – четене на CSV

> TODO: добави диаграмата (Фиг. 3 от PDF-а) като картинка в `docs/`.

## Шаблони за дизайн
| Шаблон | Проблем | Защо пасва | Къде в кода |
|---|---|---|---|
| Strategy | Има различни алгоритми за откриване на удари (прост праг, адаптивен) и потребителят трябва да избира | Два реални алгоритъма; нов = нов клас, без промяна на `AnalysisService` | `domain/detect/`, `AnalysisService.analyze()` |
| Repository | Анализът не бива да зависи от PostgreSQL; тестове без база | Сменяемо хранилище; бързи тестове с `InMemory…` | `repository/`, свързване в `Main` |

## Стартиране
> TODO: проверете стъпките със свеж `git clone`, когато има код.
```
cp .env.example .env            # фиктивни стойности за локална база
docker compose up -d            # стартира PostgreSQL и зарежда db/schema.sql
mvn package                     # билд + unit тестове
java -Xmx2g -jar target/holterlog.jar  # стартира REST API-то (когато бъде реализирано); 2 GB heap, вж. Recording.MAX_SAMPLES
```

## Тестове
```
mvn test                        # unit тестове (без Docker)
mvn verify -Pintegration        # тестове за Jdbc… срещу базата от docker-compose
```

## CI
GitHub Actions (`.github/workflows/ci.yml`) билдва проекта и пуска unit тестовете при push и pull request към `main`.

## Технологии
Java 21 · Maven · REST API · PostgreSQL 16 (Docker) · JDBC · JUnit 5 · ArchUnit · GitHub Actions
