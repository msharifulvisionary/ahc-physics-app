-- ============================================================================
-- AHC Physics Android App ONLY - Student Portal & Syllabus Tracker SQL Schema
-- Prefix: bd_ (Isolated completely from ahcphysics.pro.bd website tables)
-- Engine: Supabase PostgreSQL 15+
-- ============================================================================

CREATE EXTENSION IF NOT EXISTS pgcrypto;

-- 1. Students account table (app-only, isolated via bd_ prefix)
CREATE TABLE IF NOT EXISTS public.bd_students (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    full_name TEXT NOT NULL CHECK (char_length(trim(full_name)) >= 2),
    academic_session TEXT NOT NULL CHECK (char_length(trim(academic_session)) >= 4),
    academic_year TEXT NOT NULL CHECK (academic_year IN ('1st', '2nd', '3rd', '4th', 'masters')),
    roll_number TEXT NOT NULL CHECK (char_length(trim(roll_number)) >= 1),
    registration_number TEXT NOT NULL CHECK (char_length(trim(registration_number)) >= 1),
    username TEXT NOT NULL UNIQUE CHECK (char_length(trim(username)) >= 3),
    password_hash TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT bd_students_unique_session_roll UNIQUE (academic_session, roll_number),
    CONSTRAINT bd_students_unique_reg UNIQUE (registration_number)
);

CREATE INDEX IF NOT EXISTS idx_bd_students_username_lower
    ON public.bd_students (lower(username));
CREATE INDEX IF NOT EXISTS idx_bd_students_roll
    ON public.bd_students (roll_number);

-- 2. Opaque token session table for Android client authentication
CREATE TABLE IF NOT EXISTS public.bd_student_sessions (
    token TEXT PRIMARY KEY,
    student_id UUID NOT NULL REFERENCES public.bd_students(id) ON DELETE CASCADE,
    device_label TEXT NOT NULL DEFAULT 'android',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    expires_at TIMESTAMPTZ NOT NULL DEFAULT (now() + interval '90 days')
);

CREATE INDEX IF NOT EXISTS idx_bd_student_sessions_student_id
    ON public.bd_student_sessions (student_id);

-- 3. Exam date & daily/weekly study goal planner
CREATE TABLE IF NOT EXISTS public.bd_student_targets (
    student_id UUID PRIMARY KEY REFERENCES public.bd_students(id) ON DELETE CASCADE,
    target_exam_date DATE NULL,
    target_exam_title TEXT NOT NULL DEFAULT '',
    daily_topic_goal INT NOT NULL DEFAULT 3 CHECK (daily_topic_goal BETWEEN 1 AND 30),
    weekly_chapter_goal INT NOT NULL DEFAULT 2 CHECK (weekly_chapter_goal BETWEEN 1 AND 20),
    reminder_enabled BOOLEAN NOT NULL DEFAULT FALSE,
    reminder_time TEXT NOT NULL DEFAULT '20:00',
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- 4. Topic-level completion tracking mapped to app syllabus_subjects & chapters
CREATE TABLE IF NOT EXISTS public.bd_student_topic_progress (
    student_id UUID NOT NULL REFERENCES public.bd_students(id) ON DELETE CASCADE,
    topic_key TEXT NOT NULL,
    subject_id TEXT NOT NULL,
    chapter_index INT NOT NULL CHECK (chapter_index >= 0),
    topic_index INT NOT NULL CHECK (topic_index >= 0),
    status TEXT NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING', 'REVIEW', 'COMPLETED')),
    completed_date DATE NULL,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (student_id, topic_key)
);

CREATE INDEX IF NOT EXISTS idx_bd_student_progress_subject
    ON public.bd_student_topic_progress (student_id, subject_id);

-- 5. Per-chapter quick revision notes
CREATE TABLE IF NOT EXISTS public.bd_student_chapter_notes (
    student_id UUID NOT NULL REFERENCES public.bd_students(id) ON DELETE CASCADE,
    chapter_key TEXT NOT NULL,
    note_text TEXT NOT NULL DEFAULT '',
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (student_id, chapter_key)
);

-- 6. Daily activity log for streak & 7-day / 30-day progress charts
CREATE TABLE IF NOT EXISTS public.bd_student_study_logs (
    student_id UUID NOT NULL REFERENCES public.bd_students(id) ON DELETE CASCADE,
    study_date DATE NOT NULL,
    topics_completed INT NOT NULL DEFAULT 0 CHECK (topics_completed >= 0),
    minutes_studied INT NOT NULL DEFAULT 0 CHECK (minutes_studied >= 0),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (student_id, study_date)
);

-- Automatic updated_at trigger function
CREATE OR REPLACE FUNCTION public.bd_set_updated_at()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
BEGIN
    NEW.updated_at = now();
    RETURN NEW;
END;
$$;

DROP TRIGGER IF EXISTS trg_bd_students_updated_at ON public.bd_students;
CREATE TRIGGER trg_bd_students_updated_at
    BEFORE UPDATE ON public.bd_students
    FOR EACH ROW EXECUTE FUNCTION public.bd_set_updated_at();

DROP TRIGGER IF EXISTS trg_bd_student_targets_updated_at ON public.bd_student_targets;
CREATE TRIGGER trg_bd_student_targets_updated_at
    BEFORE UPDATE ON public.bd_student_targets
    FOR EACH ROW EXECUTE FUNCTION public.bd_set_updated_at();

DROP TRIGGER IF EXISTS trg_bd_student_progress_updated_at ON public.bd_student_topic_progress;
CREATE TRIGGER trg_bd_student_progress_updated_at
    BEFORE UPDATE ON public.bd_student_topic_progress
    FOR EACH ROW EXECUTE FUNCTION public.bd_set_updated_at();

DROP TRIGGER IF EXISTS trg_bd_student_notes_updated_at ON public.bd_student_chapter_notes;
CREATE TRIGGER trg_bd_student_notes_updated_at
    BEFORE UPDATE ON public.bd_student_chapter_notes
    FOR EACH ROW EXECUTE FUNCTION public.bd_set_updated_at();

-- Strict RLS: Block direct PostgREST table reads/writes from anon/authenticated;
-- all access flows safely through SECURITY DEFINER RPC functions below.
ALTER TABLE public.bd_students ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.bd_student_sessions ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.bd_student_targets ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.bd_student_topic_progress ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.bd_student_chapter_notes ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.bd_student_study_logs ENABLE ROW LEVEL SECURITY;

-- Internal helper: resolve active student_id from opaque session token
CREATE OR REPLACE FUNCTION public.bd_resolve_student_id(p_session_token TEXT)
RETURNS UUID
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public, extensions
AS $$
DECLARE
    v_student_id UUID;
BEGIN
    IF p_session_token IS NULL OR length(trim(p_session_token)) < 16 THEN
        RETURN NULL;
    END IF;

    SELECT s.student_id
    INTO v_student_id
    FROM public.bd_student_sessions s
    WHERE s.token = trim(p_session_token)
      AND s.expires_at > now()
    LIMIT 1;

    RETURN v_student_id;
END;
$$;

-- RPC 1: Register new student (bcrypt hashing done strictly on DB server)
CREATE OR REPLACE FUNCTION public.bd_register_student(
    p_full_name TEXT,
    p_academic_session TEXT,
    p_academic_year TEXT,
    p_roll_number TEXT,
    p_registration_number TEXT,
    p_username TEXT,
    p_password TEXT,
    p_device_label TEXT DEFAULT 'android'
)
RETURNS JSONB
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public, extensions
AS $$
DECLARE
    v_username TEXT := lower(trim(coalesce(p_username, '')));
    v_session TEXT := trim(coalesce(p_academic_session, ''));
    v_year TEXT := lower(trim(coalesce(p_academic_year, '1st')));
    v_roll TEXT := trim(coalesce(p_roll_number, ''));
    v_reg TEXT := trim(coalesce(p_registration_number, ''));
    v_name TEXT := trim(coalesce(p_full_name, ''));
    v_student public.bd_students%ROWTYPE;
    v_token TEXT;
BEGIN
    IF char_length(v_name) < 2 THEN
        RETURN jsonb_build_object('ok', false, 'error', 'সঠিক পূর্ণ নাম লিখুন');
    END IF;
    IF char_length(v_session) < 4 THEN
        RETURN jsonb_build_object('ok', false, 'error', 'সঠিক সেশন নির্বাচন করুন');
    END IF;
    IF v_year NOT IN ('1st', '2nd', '3rd', '4th', 'masters') THEN
        RETURN jsonb_build_object('ok', false, 'error', 'সঠিক বর্ষ নির্বাচন করুন');
    END IF;
    IF char_length(v_roll) < 1 OR char_length(v_reg) < 1 THEN
        RETURN jsonb_build_object('ok', false, 'error', 'রোল ও রেজিস্ট্রেশন নম্বর আবশ্যক');
    END IF;
    IF char_length(v_username) < 3 OR v_username !~ '^[a-z0-9._-]+$' THEN
        RETURN jsonb_build_object('ok', false, 'error', 'ইউজারনেম কমপক্ষে ৩ অক্ষরের হতে হবে (a-z, 0-9, ., _, -)');
    END IF;
    IF coalesce(char_length(p_password), 0) < 6 THEN
        RETURN jsonb_build_object('ok', false, 'error', 'পাসওয়ার্ড কমপক্ষে ৬ অক্ষরের হতে হবে');
    END IF;

    IF EXISTS (SELECT 1 FROM public.bd_students WHERE lower(username) = v_username) THEN
        RETURN jsonb_build_object('ok', false, 'error', 'এই ইউজারনেম ইতিমধ্যে ব্যবহৃত হয়েছে');
    END IF;
    IF EXISTS (SELECT 1 FROM public.bd_students WHERE academic_session = v_session AND roll_number = v_roll) THEN
        RETURN jsonb_build_object('ok', false, 'error', 'এই সেশনে এই রোল নম্বর ইতিমধ্যে নিবন্ধিত');
    END IF;
    IF EXISTS (SELECT 1 FROM public.bd_students WHERE registration_number = v_reg) THEN
        RETURN jsonb_build_object('ok', false, 'error', 'এই রেজিস্ট্রেশন নম্বর ইতিমধ্যে নিবন্ধিত');
    END IF;

    INSERT INTO public.bd_students (
        full_name, academic_session, academic_year,
        roll_number, registration_number, username, password_hash
    ) VALUES (
        v_name, v_session, v_year,
        v_roll, v_reg, v_username,
        extensions.crypt(p_password, extensions.gen_salt('bf', 10))
    )
    RETURNING * INTO v_student;

    INSERT INTO public.bd_student_targets (student_id)
    VALUES (v_student.id)
    ON CONFLICT (student_id) DO NOTHING;

    v_token := encode(extensions.gen_random_bytes(32), 'hex');
    INSERT INTO public.bd_student_sessions (token, student_id, device_label)
    VALUES (v_token, v_student.id, coalesce(nullif(trim(p_device_label), ''), 'android'));

    RETURN jsonb_build_object(
        'ok', true,
        'session_token', v_token,
        'student', jsonb_build_object(
            'id', v_student.id::TEXT,
            'full_name', v_student.full_name,
            'academic_session', v_student.academic_session,
            'academic_year', v_student.academic_year,
            'roll_number', v_student.roll_number,
            'registration_number', v_student.registration_number,
            'username', v_student.username,
            'created_at', v_student.created_at
        )
    );
END;
$$;

-- RPC 2: Login with username OR roll_number + password
CREATE OR REPLACE FUNCTION public.bd_login_student(
    p_identifier TEXT,
    p_password TEXT,
    p_device_label TEXT DEFAULT 'android'
)
RETURNS JSONB
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public, extensions
AS $$
DECLARE
    v_ident TEXT := trim(coalesce(p_identifier, ''));
    v_student public.bd_students%ROWTYPE;
    v_token TEXT;
    v_target public.bd_student_targets%ROWTYPE;
    v_progress JSONB;
    v_notes JSONB;
    v_logs JSONB;
BEGIN
    IF v_ident = '' OR coalesce(p_password, '') = '' THEN
        RETURN jsonb_build_object('ok', false, 'error', 'ইউজারনেম/রোল এবং পাসওয়ার্ড দিন');
    END IF;

    SELECT *
    INTO v_student
    FROM public.bd_students
    WHERE lower(username) = lower(v_ident)
       OR roll_number = v_ident
    ORDER BY created_at DESC
    LIMIT 1;

    IF v_student.id IS NULL OR
       extensions.crypt(p_password, v_student.password_hash) <> v_student.password_hash THEN
        RETURN jsonb_build_object('ok', false, 'error', 'ভুল ইউজারনেম/রোল অথবা পাসওয়ার্ড');
    END IF;

    v_token := encode(extensions.gen_random_bytes(32), 'hex');
    INSERT INTO public.bd_student_sessions (token, student_id, device_label)
    VALUES (v_token, v_student.id, coalesce(nullif(trim(p_device_label), ''), 'android'));

    SELECT * INTO v_target
    FROM public.bd_student_targets
    WHERE student_id = v_student.id;

    SELECT coalesce(jsonb_agg(jsonb_build_object(
        'topic_key', topic_key,
        'subject_id', subject_id,
        'chapter_index', chapter_index,
        'topic_index', topic_index,
        'status', status,
        'completed_date', completed_date
    )), '[]'::jsonb)
    INTO v_progress
    FROM public.bd_student_topic_progress
    WHERE student_id = v_student.id;

    SELECT coalesce(jsonb_agg(jsonb_build_object(
        'chapter_key', chapter_key,
        'note_text', note_text
    )), '[]'::jsonb)
    INTO v_notes
    FROM public.bd_student_chapter_notes
    WHERE student_id = v_student.id;

    SELECT coalesce(jsonb_agg(jsonb_build_object(
        'study_date', study_date,
        'topics_completed', topics_completed,
        'minutes_studied', minutes_studied
    ) ORDER BY study_date ASC), '[]'::jsonb)
    INTO v_logs
    FROM public.bd_student_study_logs
    WHERE student_id = v_student.id;

    RETURN jsonb_build_object(
        'ok', true,
        'session_token', v_token,
        'student', jsonb_build_object(
            'id', v_student.id::TEXT,
            'full_name', v_student.full_name,
            'academic_session', v_student.academic_session,
            'academic_year', v_student.academic_year,
            'roll_number', v_student.roll_number,
            'registration_number', v_student.registration_number,
            'username', v_student.username,
            'created_at', v_student.created_at
        ),
        'target', CASE WHEN v_target.student_id IS NULL THEN NULL ELSE jsonb_build_object(
            'target_exam_date', v_target.target_exam_date,
            'target_exam_title', v_target.target_exam_title,
            'daily_topic_goal', v_target.daily_topic_goal,
            'weekly_chapter_goal', v_target.weekly_chapter_goal,
            'reminder_enabled', v_target.reminder_enabled,
            'reminder_time', v_target.reminder_time
        ) END,
        'progress', v_progress,
        'notes', v_notes,
        'study_logs', v_logs
    );
END;
$$;

-- RPC 3: Logout current session token
CREATE OR REPLACE FUNCTION public.bd_logout_student(p_session_token TEXT)
RETURNS JSONB
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public, extensions
AS $$
BEGIN
    DELETE FROM public.bd_student_sessions
    WHERE token = trim(coalesce(p_session_token, ''));
    RETURN jsonb_build_object('ok', true);
END;
$$;

-- RPC 4: Update student profile fields
CREATE OR REPLACE FUNCTION public.bd_update_student_profile(
    p_session_token TEXT,
    p_full_name TEXT,
    p_academic_session TEXT,
    p_academic_year TEXT,
    p_roll_number TEXT,
    p_registration_number TEXT
)
RETURNS JSONB
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public, extensions
AS $$
DECLARE
    v_student_id UUID := public.bd_resolve_student_id(p_session_token);
    v_student public.bd_students%ROWTYPE;
    v_year TEXT := lower(trim(coalesce(p_academic_year, '1st')));
    v_session TEXT := trim(coalesce(p_academic_session, ''));
    v_roll TEXT := trim(coalesce(p_roll_number, ''));
    v_reg TEXT := trim(coalesce(p_registration_number, ''));
    v_name TEXT := trim(coalesce(p_full_name, ''));
BEGIN
    IF v_student_id IS NULL THEN
        RETURN jsonb_build_object('ok', false, 'error', 'সেশন মেয়াদোত্তীর্ণ হয়েছে, আবার লগইন করুন');
    END IF;
    IF char_length(v_name) < 2 OR char_length(v_roll) < 1 OR char_length(v_reg) < 1 THEN
        RETURN jsonb_build_object('ok', false, 'error', 'সবগুলো প্রোফাইল তথ্য সঠিকভাবে পূরণ করুন');
    END IF;
    IF v_year NOT IN ('1st', '2nd', '3rd', '4th', 'masters') THEN
        RETURN jsonb_build_object('ok', false, 'error', 'সঠিক বর্ষ নির্বাচন করুন');
    END IF;
    IF EXISTS (
        SELECT 1 FROM public.bd_students
        WHERE id <> v_student_id AND academic_session = v_session AND roll_number = v_roll
    ) THEN
        RETURN jsonb_build_object('ok', false, 'error', 'এই সেশনে রোল নম্বরটি অন্য অ্যাকাউন্টে ব্যবহৃত হয়েছে');
    END IF;
    IF EXISTS (
        SELECT 1 FROM public.bd_students
        WHERE id <> v_student_id AND registration_number = v_reg
    ) THEN
        RETURN jsonb_build_object('ok', false, 'error', 'রেজিস্ট্রেশন নম্বরটি অন্য অ্যাকাউন্টে ব্যবহৃত হয়েছে');
    END IF;

    UPDATE public.bd_students
    SET full_name = v_name,
        academic_session = v_session,
        academic_year = v_year,
        roll_number = v_roll,
        registration_number = v_reg
    WHERE id = v_student_id
    RETURNING * INTO v_student;

    RETURN jsonb_build_object(
        'ok', true,
        'student', jsonb_build_object(
            'id', v_student.id::TEXT,
            'full_name', v_student.full_name,
            'academic_session', v_student.academic_session,
            'academic_year', v_student.academic_year,
            'roll_number', v_student.roll_number,
            'registration_number', v_student.registration_number,
            'username', v_student.username,
            'created_at', v_student.created_at
        )
    );
END;
$$;

-- RPC 5: Fetch full portal state for logged-in student
CREATE OR REPLACE FUNCTION public.bd_fetch_student_portal_data(p_session_token TEXT)
RETURNS JSONB
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public, extensions
AS $$
DECLARE
    v_student_id UUID := public.bd_resolve_student_id(p_session_token);
    v_student public.bd_students%ROWTYPE;
    v_target public.bd_student_targets%ROWTYPE;
    v_progress JSONB;
    v_notes JSONB;
    v_logs JSONB;
BEGIN
    IF v_student_id IS NULL THEN
        RETURN jsonb_build_object('ok', false, 'error', 'সেশন মেয়াদোত্তীর্ণ হয়েছে');
    END IF;

    SELECT * INTO v_student FROM public.bd_students WHERE id = v_student_id;
    SELECT * INTO v_target FROM public.bd_student_targets WHERE student_id = v_student_id;

    SELECT coalesce(jsonb_agg(jsonb_build_object(
        'topic_key', topic_key,
        'subject_id', subject_id,
        'chapter_index', chapter_index,
        'topic_index', topic_index,
        'status', status,
        'completed_date', completed_date
    )), '[]'::jsonb)
    INTO v_progress
    FROM public.bd_student_topic_progress
    WHERE student_id = v_student_id;

    SELECT coalesce(jsonb_agg(jsonb_build_object(
        'chapter_key', chapter_key,
        'note_text', note_text
    )), '[]'::jsonb)
    INTO v_notes
    FROM public.bd_student_chapter_notes
    WHERE student_id = v_student_id;

    SELECT coalesce(jsonb_agg(jsonb_build_object(
        'study_date', study_date,
        'topics_completed', topics_completed,
        'minutes_studied', minutes_studied
    ) ORDER BY study_date ASC), '[]'::jsonb)
    INTO v_logs
    FROM public.bd_student_study_logs
    WHERE student_id = v_student_id;

    RETURN jsonb_build_object(
        'ok', true,
        'student', jsonb_build_object(
            'id', v_student.id::TEXT,
            'full_name', v_student.full_name,
            'academic_session', v_student.academic_session,
            'academic_year', v_student.academic_year,
            'roll_number', v_student.roll_number,
            'registration_number', v_student.registration_number,
            'username', v_student.username,
            'created_at', v_student.created_at
        ),
        'target', CASE WHEN v_target.student_id IS NULL THEN NULL ELSE jsonb_build_object(
            'target_exam_date', v_target.target_exam_date,
            'target_exam_title', v_target.target_exam_title,
            'daily_topic_goal', v_target.daily_topic_goal,
            'weekly_chapter_goal', v_target.weekly_chapter_goal,
            'reminder_enabled', v_target.reminder_enabled,
            'reminder_time', v_target.reminder_time
        ) END,
        'progress', v_progress,
        'notes', v_notes,
        'study_logs', v_logs
    );
END;
$$;

-- RPC 6: Upsert targets, topic progress, chapter notes & daily logs atomically
CREATE OR REPLACE FUNCTION public.bd_sync_student_portal_data(
    p_session_token TEXT,
    p_target JSONB DEFAULT NULL,
    p_progress JSONB DEFAULT '[]'::jsonb,
    p_notes JSONB DEFAULT '[]'::jsonb,
    p_study_logs JSONB DEFAULT '[]'::jsonb
)
RETURNS JSONB
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public, extensions
AS $$
DECLARE
    v_student_id UUID := public.bd_resolve_student_id(p_session_token);
    v_item JSONB;
    v_status TEXT;
BEGIN
    IF v_student_id IS NULL THEN
        RETURN jsonb_build_object('ok', false, 'error', 'সেশন মেয়াদোত্তীর্ণ হয়েছে');
    END IF;

    IF p_target IS NOT NULL AND jsonb_typeof(p_target) = 'object' THEN
        INSERT INTO public.bd_student_targets (
            student_id,
            target_exam_date,
            target_exam_title,
            daily_topic_goal,
            weekly_chapter_goal,
            reminder_enabled,
            reminder_time
        ) VALUES (
            v_student_id,
            NULLIF(p_target->>'target_exam_date', '')::DATE,
            coalesce(p_target->>'target_exam_title', ''),
            LEAST(30, GREATEST(1, coalesce((p_target->>'daily_topic_goal')::INT, 3))),
            LEAST(20, GREATEST(1, coalesce((p_target->>'weekly_chapter_goal')::INT, 2))),
            coalesce((p_target->>'reminder_enabled')::BOOLEAN, FALSE),
            coalesce(NULLIF(p_target->>'reminder_time', ''), '20:00')
        )
        ON CONFLICT (student_id) DO UPDATE SET
            target_exam_date = EXCLUDED.target_exam_date,
            target_exam_title = EXCLUDED.target_exam_title,
            daily_topic_goal = EXCLUDED.daily_topic_goal,
            weekly_chapter_goal = EXCLUDED.weekly_chapter_goal,
            reminder_enabled = EXCLUDED.reminder_enabled,
            reminder_time = EXCLUDED.reminder_time;
    END IF;

    IF p_progress IS NOT NULL AND jsonb_typeof(p_progress) = 'array' THEN
        FOR v_item IN SELECT * FROM jsonb_array_elements(p_progress)
        LOOP
            v_status := upper(coalesce(v_item->>'status', 'PENDING'));
            IF v_status NOT IN ('PENDING', 'REVIEW', 'COMPLETED') THEN
                v_status := 'PENDING';
            END IF;

            INSERT INTO public.bd_student_topic_progress (
                student_id, topic_key, subject_id, chapter_index, topic_index, status, completed_date
            ) VALUES (
                v_student_id,
                v_item->>'topic_key',
                coalesce(v_item->>'subject_id', ''),
                GREATEST(0, coalesce((v_item->>'chapter_index')::INT, 0)),
                GREATEST(0, coalesce((v_item->>'topic_index')::INT, 0)),
                v_status,
                NULLIF(v_item->>'completed_date', '')::DATE
            )
            ON CONFLICT (student_id, topic_key) DO UPDATE SET
                status = EXCLUDED.status,
                completed_date = EXCLUDED.completed_date;
        END LOOP;
    END IF;

    IF p_notes IS NOT NULL AND jsonb_typeof(p_notes) = 'array' THEN
        FOR v_item IN SELECT * FROM jsonb_array_elements(p_notes)
        LOOP
            INSERT INTO public.bd_student_chapter_notes (
                student_id, chapter_key, note_text
            ) VALUES (
                v_student_id,
                v_item->>'chapter_key',
                coalesce(v_item->>'note_text', '')
            )
            ON CONFLICT (student_id, chapter_key) DO UPDATE SET
                note_text = EXCLUDED.note_text;
        END LOOP;
    END IF;

    IF p_study_logs IS NOT NULL AND jsonb_typeof(p_study_logs) = 'array' THEN
        FOR v_item IN SELECT * FROM jsonb_array_elements(p_study_logs)
        LOOP
            INSERT INTO public.bd_student_study_logs (
                student_id, study_date, topics_completed, minutes_studied
            ) VALUES (
                v_student_id,
                (v_item->>'study_date')::DATE,
                GREATEST(0, coalesce((v_item->>'topics_completed')::INT, 0)),
                GREATEST(0, coalesce((v_item->>'minutes_studied')::INT, 0))
            )
            ON CONFLICT (student_id, study_date) DO UPDATE SET
                topics_completed = EXCLUDED.topics_completed,
                minutes_studied = EXCLUDED.minutes_studied;
        END LOOP;
    END IF;

    RETURN jsonb_build_object('ok', true, 'synced_at', now());
END;
$$;

-- Restrict base function grants & explicitly allow anon/authenticated to execute RPCs
REVOKE ALL ON FUNCTION public.bd_resolve_student_id(TEXT) FROM PUBLIC;
GRANT EXECUTE ON FUNCTION public.bd_register_student(TEXT, TEXT, TEXT, TEXT, TEXT, TEXT, TEXT, TEXT) TO anon, authenticated;
GRANT EXECUTE ON FUNCTION public.bd_login_student(TEXT, TEXT, TEXT) TO anon, authenticated;
GRANT EXECUTE ON FUNCTION public.bd_logout_student(TEXT) TO anon, authenticated;
GRANT EXECUTE ON FUNCTION public.bd_update_student_profile(TEXT, TEXT, TEXT, TEXT, TEXT, TEXT) TO anon, authenticated;
GRANT EXECUTE ON FUNCTION public.bd_fetch_student_portal_data(TEXT) TO anon, authenticated;
GRANT EXECUTE ON FUNCTION public.bd_sync_student_portal_data(TEXT, JSONB, JSONB, JSONB, JSONB) TO anon, authenticated;
