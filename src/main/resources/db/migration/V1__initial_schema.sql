CREATE TABLE students (
    id BIGSERIAL PRIMARY KEY,
    student_number VARCHAR(50) NOT NULL UNIQUE,
    full_name VARCHAR(150) NOT NULL,
    email VARCHAR(180),
    department VARCHAR(100),
    semester VARCHAR(50),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE UNIQUE INDEX uk_students_email ON students(email) WHERE email IS NOT NULL;

CREATE TABLE exams (
    id BIGSERIAL PRIMARY KEY,
    exam_code VARCHAR(50) NOT NULL UNIQUE,
    title VARCHAR(180) NOT NULL,
    department VARCHAR(100),
    semester VARCHAR(50),
    duration_minutes INTEGER NOT NULL CHECK (duration_minutes > 0),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE faculty (
    id BIGSERIAL PRIMARY KEY,
    employee_code VARCHAR(50) NOT NULL UNIQUE,
    full_name VARCHAR(150) NOT NULL,
    email VARCHAR(180),
    department VARCHAR(100),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE rooms (
    id BIGSERIAL PRIMARY KEY,
    room_code VARCHAR(50) NOT NULL UNIQUE,
    building VARCHAR(100),
    capacity INTEGER NOT NULL CHECK (capacity > 0),
    room_type VARCHAR(100),
    notes VARCHAR(500),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE time_slots (
    id BIGSERIAL PRIMARY KEY,
    slot_date DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    label VARCHAR(100),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT ck_slot_time CHECK (end_time > start_time)
);
CREATE INDEX idx_time_slots_date ON time_slots(slot_date, start_time);

CREATE TABLE student_exams (
    id BIGSERIAL PRIMARY KEY,
    student_id BIGINT NOT NULL REFERENCES students(id),
    exam_id BIGINT NOT NULL REFERENCES exams(id),
    status VARCHAR(20) NOT NULL DEFAULT 'REGISTERED',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(student_id, exam_id)
);
CREATE INDEX idx_student_exams_exam ON student_exams(exam_id);
CREATE INDEX idx_student_exams_student ON student_exams(student_id);

CREATE TABLE schedule_runs (
    id BIGSERIAL PRIMARY KEY,
    status VARCHAR(20) NOT NULL,
    published BOOLEAN NOT NULL DEFAULT FALSE,
    start_date DATE,
    end_date DATE,
    diagnostics TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    published_at TIMESTAMP
);

CREATE TABLE scheduled_exams (
    id BIGSERIAL PRIMARY KEY,
    schedule_run_id BIGINT NOT NULL REFERENCES schedule_runs(id) ON DELETE CASCADE,
    exam_id BIGINT NOT NULL REFERENCES exams(id),
    slot_id BIGINT NOT NULL REFERENCES time_slots(id),
    candidate_count INTEGER NOT NULL DEFAULT 0,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    UNIQUE(schedule_run_id, exam_id)
);
CREATE INDEX idx_scheduled_exams_run ON scheduled_exams(schedule_run_id);

CREATE TABLE room_allocations (
    id BIGSERIAL PRIMARY KEY,
    scheduled_exam_id BIGINT NOT NULL REFERENCES scheduled_exams(id) ON DELETE CASCADE,
    room_id BIGINT NOT NULL REFERENCES rooms(id),
    allocated_capacity INTEGER NOT NULL CHECK (allocated_capacity >= 0),
    UNIQUE(scheduled_exam_id, room_id)
);

CREATE TABLE student_seat_allocations (
    id BIGSERIAL PRIMARY KEY,
    scheduled_exam_id BIGINT NOT NULL REFERENCES scheduled_exams(id) ON DELETE CASCADE,
    student_id BIGINT NOT NULL REFERENCES students(id),
    room_id BIGINT NOT NULL REFERENCES rooms(id),
    seat_number VARCHAR(20) NOT NULL,
    UNIQUE(scheduled_exam_id, student_id),
    UNIQUE(scheduled_exam_id, room_id, seat_number)
);
CREATE INDEX idx_seats_scheduled ON student_seat_allocations(scheduled_exam_id);

CREATE TABLE faculty_assignments (
    id BIGSERIAL PRIMARY KEY,
    scheduled_exam_id BIGINT NOT NULL REFERENCES scheduled_exams(id) ON DELETE CASCADE,
    faculty_id BIGINT NOT NULL REFERENCES faculty(id),
    room_id BIGINT REFERENCES rooms(id),
    UNIQUE(scheduled_exam_id, faculty_id)
);
