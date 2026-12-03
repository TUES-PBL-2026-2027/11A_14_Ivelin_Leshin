# 11A_14_Ivelin_Leshin

HolterLog

Java приложение за анализ на ЕКГ записи (подобни на Холтер): импортира запис от CSV, открива сърдечните удари (R-пикове), смята пулса и маркира ритъмни събития (брадикардия, тахикардия, пауза, неравномерен ритъм). Данните се пазят в PostgreSQL.

Статус: фаза 1 – идея и дизайн. Пълното описание е в docs/HolterLog-idea.pdf. Учебен проект: не поставя диагнози и не замества лекар. Използват се само публични или анонимни записи.

Функционалности
UC1 Пациенти и импорт на запис от CSV
UC2 Анализ на запис (избор на алгоритъм за откриване на удари)
UC3 Преглед на събитията по запис
UC4 Отчет за записа
(допълнително) UC5 сравнение на два детектора
Архитектура
ui -> service -> repository (интерфейси) <- repository.memory / repository.jdbc (PostgreSQL)
        |    \-> io (SignalReader интерфейс) <- CsvSignalReader
        +-----> domain <---- (domain не зависи от нищо)
ui – само вход/изход, без правила и SQL
service – импорт, анализ, отчет
domain – Patient, Recording, BeatSeries, RhythmEvent, алгоритми (detect/) и правила (rules/)
repository – интерфейси за данни + реализации в паметта и PostgreSQL
io – четене на CSV

TODO: добави диаграмата (Фиг. 3 от PDF-а) като картинка в docs/.

Шаблони за дизайн
Шаблон	Проблем	Защо пасва	Къде в кода
Strategy	Има различни алгоритми за откриване на удари (прост праг, адаптивен) и потребителят трябва да избира	Два реални алгоритъма; нов = нов клас, без промяна на AnalysisService	domain/detect/, AnalysisService.analyze()
Repository	Анализът не бива да зависи от PostgreSQL; тестове без база	Сменяемо хранилище; бързи тестове с InMemory…	repository/, свързване в Main
Стартиране

TODO: проверете стъпките със свеж git clone, когато има код.

cp .env.example .env            # фиктивни стойности за локална база
docker compose up -d            # стартира PostgreSQL и зарежда db/schema.sql
mvn package                     # билд + unit тестове
java -jar target/holterlog.jar  # стартиране
Тестове
mvn test                        # unit тестове (без Docker)
mvn verify -Pintegration        # тестове за Jdbc… срещу базата от docker-compose
Технологии

Java 21 · Maven · PostgreSQL 16 (Docker) · JDBC · JUnit 5 · ArchUnit
