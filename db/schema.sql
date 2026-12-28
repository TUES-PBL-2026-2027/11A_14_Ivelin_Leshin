-- HolterLog – схема на базата данни (PostgreSQL 16)
-- Зарежда се автоматично от docker-compose при първо стартиране на празна база.

BEGIN;

-- Справочни таблици: допустимите стойности са данни, а не част от схемата.
-- Нов алгоритъм или ново правило = нов ред (INSERT), без ALTER TABLE.
CREATE TABLE detector_type (
    code        VARCHAR(20)  PRIMARY KEY,
    description VARCHAR(200) NOT NULL
);

CREATE TABLE event_type (
    code        VARCHAR(30)  PRIMARY KEY,
    description VARCHAR(200) NOT NULL
);

-- Пациент: пази се само анонимен код, без имена и лични данни.
CREATE TABLE patient (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    code        VARCHAR(20)  NOT NULL,
    note        VARCHAR(200),
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT patient_code_unique UNIQUE (code),
    CONSTRAINT patient_code_format CHECK (code ~ '^[A-Z0-9-]{3,20}$')
);

-- ЕКГ запис: отсчетите са 16-битови цели числа (little-endian) в BYTEA.
CREATE TABLE recording (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    patient_id      BIGINT       NOT NULL REFERENCES patient (id) ON DELETE RESTRICT,
    label           VARCHAR(100) NOT NULL,
    started_at      TIMESTAMPTZ  NOT NULL,
    sample_rate_hz  INT          NOT NULL,
    sample_count    INT          NOT NULL,
    samples         BYTEA        NOT NULL,
    imported_at     TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT recording_label_not_blank   CHECK (btrim(label) <> ''),
    CONSTRAINT recording_label_unique      UNIQUE (patient_id, label),
    CONSTRAINT recording_rate_range        CHECK (sample_rate_hz BETWEEN 50 AND 2000),
    CONSTRAINT recording_count_positive    CHECK (sample_count > 0),
    -- Same limit as Recording.MAX_SAMPLES: what one analysis can hold in a 2 GB Java heap.
    CONSTRAINT recording_max_samples       CHECK (sample_count <= 30000000),
    CONSTRAINT recording_samples_match     CHECK (octet_length(samples)::BIGINT = 2 * sample_count::BIGINT)
);

-- Анализ: един запис може да се анализира с няколко алгоритъма (нужно за UC5),
-- но най-много веднъж с всеки. Повторен анализ със същия алгоритъм замества стария.
CREATE TABLE analysis (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    recording_id  BIGINT      NOT NULL REFERENCES recording (id) ON DELETE CASCADE,
    detector      VARCHAR(20) NOT NULL REFERENCES detector_type (code),
    analyzed_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT analysis_one_per_detector UNIQUE (recording_id, detector)
);

-- Открит удар (R-пик): слаба единица, идентифицира се чрез анализа и индекса на отсчета.
CREATE TABLE beat (
    analysis_id   BIGINT NOT NULL REFERENCES analysis (id) ON DELETE CASCADE,
    sample_index  INT    NOT NULL,
    PRIMARY KEY (analysis_id, sample_index),
    CONSTRAINT beat_index_non_negative CHECK (sample_index >= 0)
);

-- Ритъмно събитие, маркирано от правило.
CREATE TABLE rhythm_event (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    analysis_id   BIGINT       NOT NULL REFERENCES analysis (id) ON DELETE CASCADE,
    event_type    VARCHAR(30)  NOT NULL REFERENCES event_type (code),
    start_sample  INT          NOT NULL,
    end_sample    INT          NOT NULL,
    details       VARCHAR(200),
    CONSTRAINT rhythm_event_start_non_negative CHECK (start_sample >= 0),
    CONSTRAINT rhythm_event_range              CHECK (end_sample >= start_sample)
);

-- PostgreSQL не индексира външните ключове автоматично. Търсенията по
-- recording.patient_id, analysis.recording_id и beat.analysis_id са покрити от
-- UNIQUE и PRIMARY KEY индексите (ключът е първа колона). Остава само този:
CREATE INDEX rhythm_event_analysis_idx ON rhythm_event (analysis_id, event_type);

-- Начални данни за справочните таблици.
INSERT INTO detector_type (code, description) VALUES
    ('THRESHOLD', 'Прост праг върху квадрата на производната'),
    ('ADAPTIVE',  'Адаптивен праг (опростен Pan–Tompkins)');

INSERT INTO event_type (code, description) VALUES
    ('BRADYCARDIA',      'Пулс 50 удара/мин или по-нисък за поне 5 поредни удара'),
    ('TACHYCARDIA',      'Пулс 100 удара/мин или по-висок за поне 5 поредни удара'),
    ('PAUSE',            'RR интервал над 2 секунди'),
    ('IRREGULAR_RHYTHM', 'Рязка промяна на RR интервалите между съседни удари');

COMMIT;
