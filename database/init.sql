-- ================================================================
--  База данных: Интегрированная система организации
--  образовательного процесса с модулем учёта успеваемости
--  СУБД: PostgreSQL 14+
--  Запуск: psql -U postgres -d edudb -f init.sql
-- ================================================================

-- Пользователи системы
CREATE TABLE IF NOT EXISTS users (
    id            SERIAL       PRIMARY KEY,
    login         VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role          VARCHAR(20)  NOT NULL CHECK (role IN ('ADMIN','TEACHER','STUDENT')),
    student_id    INTEGER      NULL
);

-- Учащиеся
CREATE TABLE IF NOT EXISTS students (
    id          SERIAL       PRIMARY KEY,
    first_name  VARCHAR(100) NOT NULL,
    last_name   VARCHAR(100) NOT NULL,
    patronymic  VARCHAR(100),
    group_name  VARCHAR(50)  NOT NULL,
    active      BOOLEAN      NOT NULL DEFAULT TRUE
);

-- Предметы
CREATE TABLE IF NOT EXISTS subjects (
    id         SERIAL       PRIMARY KEY,
    name       VARCHAR(200) NOT NULL UNIQUE,
    teacher_id INTEGER      NOT NULL REFERENCES users(id) ON DELETE CASCADE
);

-- Оценки
CREATE TABLE IF NOT EXISTS grades (
    id         SERIAL      PRIMARY KEY,
    student_id INTEGER     NOT NULL REFERENCES students(id) ON DELETE CASCADE,
    subject_id INTEGER     NOT NULL REFERENCES subjects(id) ON DELETE CASCADE,
    value      SMALLINT    NOT NULL CHECK (value BETWEEN 1 AND 10),
    grade_type VARCHAR(20) NOT NULL DEFAULT 'CURRENT'
                           CHECK (grade_type IN ('CURRENT','CONTROL','EXAM')),
    date       DATE        NOT NULL DEFAULT CURRENT_DATE,
    comment    TEXT
);

-- Посещаемость (UPSERT по student_id+subject_id+date)
CREATE TABLE IF NOT EXISTS attendance (
    id         SERIAL      PRIMARY KEY,
    student_id INTEGER     NOT NULL REFERENCES students(id) ON DELETE CASCADE,
    subject_id INTEGER     NOT NULL REFERENCES subjects(id) ON DELETE CASCADE,
    date       DATE        NOT NULL DEFAULT CURRENT_DATE,
    status     VARCHAR(20) NOT NULL DEFAULT 'PRESENT'
                           CHECK (status IN ('PRESENT','ABSENT','LATE','EXCUSED')),
    UNIQUE (student_id, subject_id, date)
);

-- Расписание
CREATE TABLE IF NOT EXISTS schedule (
    id         SERIAL      PRIMARY KEY,
    group_name VARCHAR(50) NOT NULL,
    subject_id INTEGER     NOT NULL REFERENCES subjects(id) ON DELETE CASCADE,
    day_of_week VARCHAR(3) NOT NULL CHECK (day_of_week IN ('MON','TUE','WED','THU','FRI','SAT')),
    time_slot  VARCHAR(20) NOT NULL,
    room       VARCHAR(50)
);

-- Уведомления
CREATE TABLE IF NOT EXISTS notifications (
    id                SERIAL        PRIMARY KEY,
    target_student_id INTEGER       NOT NULL DEFAULT 0,  -- 0 = broadcast
    from_teacher      VARCHAR(100)  NOT NULL,
    message           TEXT          NOT NULL,
    created_at        TIMESTAMPTZ   NOT NULL DEFAULT now(),
    is_read           BOOLEAN       NOT NULL DEFAULT FALSE
);

-- Внешний ключ users -> students
ALTER TABLE users
    ADD CONSTRAINT fk_users_student
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE SET NULL;

-- ================================================================
--  ТЕСТОВЫЕ ДАННЫЕ
-- ================================================================

-- Учащиеся
INSERT INTO students (first_name, last_name, patronymic, group_name) VALUES
    ('Иван',      'Иванов',    'Иванович',    '414371'),
    ('Мария',     'Петрова',   'Сергеевна',   '414371'),
    ('Алексей',   'Сидоров',   'Петрович',    '414372'),
    ('Екатерина', 'Козлова',   'Андреевна',   '414372'),
    ('Дмитрий',   'Новиков',   'Владимирович','414373'),
    ('Ольга',     'Морозова',  'Игоревна',    '414373')
ON CONFLICT DO NOTHING;

-- Пользователи (пароли: admin/teacher1/student1 — BCrypt $2a$10$...)
-- admin:    пароль "admin"
-- teacher1: пароль "teacher"
-- student1: пароль "student"
INSERT INTO users (login, password_hash, role, student_id) VALUES
    ('admin',
     '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
     'ADMIN', NULL),
    ('teacher1',
     '$2a$10$elRGe.atHQqUm5tZCyN4DesYfuCmVlV3CaaqFx/oC.uHnEjx8WWKS',
     'TEACHER', NULL),
    ('teacher2',
     '$2a$10$elRGe.atHQqUm5tZCyN4DesYfuCmVlV3CaaqFx/oC.uHnEjx8WWKS',
     'TEACHER', NULL),
    ('student1',
     '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi',
     'STUDENT', 1)
ON CONFLICT DO NOTHING;

-- Предметы
INSERT INTO subjects (name, teacher_id)
SELECT 'Математический анализ', id FROM users WHERE login='teacher1' LIMIT 1
ON CONFLICT DO NOTHING;
INSERT INTO subjects (name, teacher_id)
SELECT 'Объектно-ориентированное программирование', id FROM users WHERE login='teacher1' LIMIT 1
ON CONFLICT DO NOTHING;
INSERT INTO subjects (name, teacher_id)
SELECT 'Базы данных', id FROM users WHERE login='teacher2' LIMIT 1
ON CONFLICT DO NOTHING;
INSERT INTO subjects (name, teacher_id)
SELECT 'Алгоритмы и структуры данных', id FROM users WHERE login='teacher2' LIMIT 1
ON CONFLICT DO NOTHING;

-- Оценки
INSERT INTO grades (student_id, subject_id, value, grade_type, date, comment)
SELECT s.id, sub.id, 8, 'CURRENT', '2026-03-15', 'Контрольная работа №1'
FROM students s, subjects sub WHERE s.last_name='Иванов' AND sub.name='Математический анализ'
ON CONFLICT DO NOTHING;

INSERT INTO grades (student_id, subject_id, value, grade_type, date, comment)
SELECT s.id, sub.id, 9, 'CONTROL', '2026-03-20', NULL
FROM students s, subjects sub WHERE s.last_name='Иванов' AND sub.name='Объектно-ориентированное программирование'
ON CONFLICT DO NOTHING;

INSERT INTO grades (student_id, subject_id, value, grade_type, date, comment)
SELECT s.id, sub.id, 7, 'CURRENT', '2026-03-15', NULL
FROM students s, subjects sub WHERE s.last_name='Петрова' AND sub.name='Математический анализ'
ON CONFLICT DO NOTHING;

-- Посещаемость
INSERT INTO attendance (student_id, subject_id, date, status)
SELECT s.id, sub.id, '2026-03-15', 'PRESENT'
FROM students s, subjects sub WHERE s.last_name='Иванов' AND sub.name='Математический анализ'
ON CONFLICT DO NOTHING;

INSERT INTO attendance (student_id, subject_id, date, status)
SELECT s.id, sub.id, '2026-03-20', 'ABSENT'
FROM students s, subjects sub WHERE s.last_name='Иванов' AND sub.name='Объектно-ориентированное программирование'
ON CONFLICT DO NOTHING;

-- Расписание
INSERT INTO schedule (group_name, subject_id, day_of_week, time_slot, room)
SELECT '414371', id, 'MON', '09:00–10:35', '201а' FROM subjects WHERE name='Математический анализ'
ON CONFLICT DO NOTHING;
INSERT INTO schedule (group_name, subject_id, day_of_week, time_slot, room)
SELECT '414371', id, 'WED', '11:00–12:35', '305' FROM subjects WHERE name='Объектно-ориентированное программирование'
ON CONFLICT DO NOTHING;
INSERT INTO schedule (group_name, subject_id, day_of_week, time_slot, room)
SELECT '414372', id, 'TUE', '09:00–10:35', '112' FROM subjects WHERE name='Базы данных'
ON CONFLICT DO NOTHING;

-- Уведомление
INSERT INTO notifications (target_student_id, from_teacher, message)
VALUES (0, 'teacher1', 'Уважаемые студенты! Контрольная работа перенесена на 10 апреля.');

SELECT 'База данных edudb успешно инициализирована.' AS status;
SELECT 'Логины: admin/teacher1/teacher2/student1  |  Пароли: admin/teacher/teacher/student' AS credentials;
