package com.example

import com.example.data.local.parseChaptersJson
import com.example.data.remote.RawJsonStringAdapter
import com.example.data.remote.SupabaseConfig
import com.example.data.remote.SyllabusSubjectRowDto
import com.example.domain.model.AcademicScheduleLogic
import com.example.domain.model.ClassRoutine
import com.example.domain.model.ClassType
import com.example.domain.model.ExamInfo
import com.example.ui.theme.containsBengali
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalTime

class AcademicScheduleLogicTest {

    @Test
    fun resolveTodayHighlight_identifiesCurrentAndNextClass() {
        val classes = listOf(
            ClassRoutine("2", "1st", "2024-25", 1, "Optics", "PHY-102", "Prof. Rahman", "204", "11:00", "12:00", ClassType.THEORY, ""),
            ClassRoutine("1", "1st", "2024-25", 1, "Mechanics", "PHY-101", "Dr. Karim", "201", "09:30", "10:30", ClassType.THEORY, ""),
            ClassRoutine("3", "1st", "2024-25", 1, "Optics Lab", "PHY-103", "Lab Instructor", "Lab-1", "13:30", "15:30", ClassType.PRACTICAL, "")
        )

        val highlightDuringFirst = AcademicScheduleLogic.resolveTodayHighlight(classes, LocalTime.of(10, 0))
        assertEquals("1", highlightDuringFirst.currentClass?.id)
        assertEquals("2", highlightDuringFirst.nextClass?.id)
        assertEquals(listOf("1", "2", "3"), highlightDuringFirst.orderedToday.map { it.id })

        val highlightBetween = AcademicScheduleLogic.resolveTodayHighlight(classes, LocalTime.of(10, 45))
        assertNull(highlightBetween.currentClass)
        assertEquals("2", highlightBetween.nextClass?.id)

        val highlightAfterAll = AcademicScheduleLogic.resolveTodayHighlight(classes, LocalTime.of(16, 0))
        assertNull(highlightAfterAll.currentClass)
        assertNull(highlightAfterAll.nextClass)
    }

    @Test
    fun computeExamCountdown_handlesFutureAndPastDates() {
        val now = Instant.parse("2026-12-01T00:00:00Z")
        val futureExam = ExamInfo("e1", "Quantum Mechanics Mid", "3rd", "2024-25", "2026-12-11T06:30:00Z", "", "Room 301")
        val pastExam = ExamInfo("e2", "Classical Mechanics", "3rd", "2024-25", "2026-11-25T06:00:00Z", "", "Room 302")

        val futureCd = AcademicScheduleLogic.computeExamCountdown(futureExam, now)
        assertFalse(futureCd.isPast)
        assertEquals(10L, futureCd.daysRemaining)
        assertEquals(6L, futureCd.hoursRemaining)
        assertEquals(30L, futureCd.minutesRemaining)

        val pastCd = AcademicScheduleLogic.computeExamCountdown(pastExam, now)
        assertTrue(pastCd.isPast)

        val next = AcademicScheduleLogic.nextUpcomingExam(listOf(pastExam, futureExam), now)
        assertNotNull(next)
        assertEquals("e1", next?.exam?.id)
    }

    @Test
    fun safeHttpsUrlOrNull_rejectsNonHttpsUrls() {
        assertEquals("https://ahcphysics.pro.bd/", AcademicScheduleLogic.safeHttpsUrlOrNull("https://ahcphysics.pro.bd/"))
        assertNull(AcademicScheduleLogic.safeHttpsUrlOrNull("http://ahcphysics.pro.bd/"))
        assertNull(AcademicScheduleLogic.safeHttpsUrlOrNull("javascript:alert(1)"))
        assertNull(AcademicScheduleLogic.safeHttpsUrlOrNull(""))
    }

    @Test
    fun toBengaliDigits_andContainsBengali_workCorrectly() {
        assertEquals("২০২৪-২৫", AcademicScheduleLogic.toBengaliDigits("2024-25"))
        assertTrue(containsBengali("পদার্থবিজ্ঞান বিভাগ"))
        assertFalse(containsBengali("AHC Physics 101"))
    }

    @Test
    fun parseChaptersJson_handlesObjectAndArrayFormats() {
        val objectJson = """
            {
              "Chapter 1: Vectors": ["Dot Product", "Cross Product"],
              "Chapter 2: Kinematics": ["Projectile Motion"]
            }
        """.trimIndent()
        val objChapters = parseChaptersJson(objectJson)
        assertEquals(2, objChapters.size)
        assertEquals("Chapter 1: Vectors", objChapters[0].title)
        assertEquals(listOf("Dot Product", "Cross Product"), objChapters[0].topics)

        val arrayJson = """
            [
              {"chapter": "Wave Optics", "topics": ["Interference", "Diffraction"]}
            ]
        """.trimIndent()
        val arrChapters = parseChaptersJson(arrayJson)
        assertEquals(1, arrChapters.size)
        assertEquals("Wave Optics", arrChapters[0].title)
        assertEquals(listOf("Interference", "Diffraction"), arrChapters[0].topics)
    }

    @Test
    fun supabaseConfig_rejectsPlaceholdersAndAcceptsRealHttpsValues() {
        val placeholder = SupabaseConfig(
            projectUrl = "YOUR_SUPABASE_URL",
            publishableKey = "YOUR_SUPABASE_PUBLISHABLE_KEY",
            updateCheckUrl = "YOUR_APP_UPDATE_CHECK_URL"
        )
        assertFalse(placeholder.isSupabaseConfigured)
        assertTrue(placeholder.isUpdateCheckConfigured)
        assertEquals("https://ahcphysics.pro.bd/app-update.json", placeholder.effectiveUpdateCheckUrl)

        val configured = SupabaseConfig(
            projectUrl = "https://example.supabase.co",
            publishableKey = "sb_publishable_demo_token",
            updateCheckUrl = "https://ahcphysics.pro.bd/custom-update.json"
        )
        assertTrue(configured.isSupabaseConfigured)
        assertTrue(configured.isUpdateCheckConfigured)
        assertEquals("https://ahcphysics.pro.bd/custom-update.json", configured.effectiveUpdateCheckUrl)
        assertEquals("https://example.supabase.co/rest/v1/", configured.restBaseUrl)
    }

    @Test
    fun appUpdateManifestDto_parsesExactWebsiteJson() {
        val json = """
            {
              "latestVersionCode": 2,
              "latestVersionName": "1.1.0",
              "downloadUrl": "https://ahcphysics.pro.bd/downloads/ahc-physics.apk",
              "releaseNotes": "Bug fixes and widget improvements",
              "forceUpdate": true
            }
        """.trimIndent()
        val moshi = com.squareup.moshi.Moshi.Builder()
            .addLast(com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory())
            .build()
        val adapter = moshi.adapter(com.example.data.remote.AppUpdateManifestDto::class.java)
        val parsed = adapter.fromJson(json)
        assertNotNull(parsed)
        assertEquals(2, parsed?.latestVersionCode)
        assertEquals("1.1.0", parsed?.latestVersionName)
        assertEquals("https://ahcphysics.pro.bd/downloads/ahc-physics.apk", parsed?.downloadUrl)
        assertEquals("Bug fixes and widget improvements", parsed?.releaseNotes)
        assertEquals(true, parsed?.forceUpdate)
    }

    @Test
    fun liveSchemaMappers_andRawJsonStringAdapter_workCorrectly() {
        val moshi = com.squareup.moshi.Moshi.Builder()
            .add(com.example.data.remote.FlexibleIdAdapter())
            .add(RawJsonStringAdapter())
            .addLast(com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory())
            .build()

        val routineJson = """
            {"id": 42, "year_group": "2nd Year", "day_name": "Sunday", "start_time": "10:00 am", "end_time": "11:00 am", "subject_name": "Electricity & Magnetism Lab", "teacher_name": "Prof. Hasan"}
        """.trimIndent()
        val routine = moshi.adapter(com.example.data.remote.ClassRoutineRowDto::class.java).fromJson(routineJson)
        assertEquals("42", routine?.id)
        assertEquals("2nd", com.example.data.remote.SupabaseSchemaConfig.fromSupabaseYearGroup(routine?.yearGroup))
        assertEquals(7, com.example.data.remote.SupabaseSchemaConfig.dayNameToIsoDayOfWeek(routine?.dayName))
        assertEquals(LocalTime.of(10, 0), AcademicScheduleLogic.parseLocalTime(routine?.startTime.orEmpty()))

        val syllabusJson = """
            {"id": 7, "year_group": "1st Year", "subject_name": "Mechanics", "subject_code": "PHY-101", "chapters_data": {"Ch 1": ["Newton Laws"]}}
        """.trimIndent()
        val syllabusDto = moshi.adapter(SyllabusSubjectRowDto::class.java).fromJson(syllabusJson)
        assertEquals("7", syllabusDto?.id)
        val parsedChapters = parseChaptersJson(syllabusDto?.chaptersData.orEmpty())
        assertEquals(1, parsedChapters.size)
        assertEquals("Ch 1", parsedChapters[0].title)

        val newsJson = """
            {"id": "550e8400-e29b-41d4-a716-446655440000", "title": "Seminar", "slug": "physics-seminar", "status": "published"}
        """.trimIndent()
        val news = moshi.adapter(com.example.data.remote.NewsRowDto::class.java).fromJson(newsJson)
        assertEquals("550e8400-e29b-41d4-a716-446655440000", news?.id)
        assertEquals("https://ahcphysics.pro.bd/news/physics-seminar", com.example.data.remote.AppEndpoints.newsDetailUrl(news?.slug.orEmpty()))

        val iso = AcademicScheduleLogic.combineBstDateTimeToIso("2026-12-29", "10:00 AM")
        assertEquals("2026-12-29T04:00:00Z", iso)

        assertEquals("https://ahcphysics.pro.bd/routine/3rd-year", com.example.data.remote.AppEndpoints.routineUrlForYear("3rd"))
        assertEquals("https://ahcphysics.pro.bd/notice/exam-notice-1", com.example.data.remote.AppEndpoints.noticeDetailUrl("exam-notice-1"))
        assertEquals("https://ahcphysics.pro.bd/books/masters", com.example.data.remote.AppEndpoints.booksUrlForYear("masters"))
        assertEquals("https://ahcphysics.pro.bd/syllabus?year=1st", com.example.data.remote.AppEndpoints.syllabusUrlForYear("1st"))
    }

    @Test
    fun staticCatalog_andGoogleDriveNormalization_areValid() {
        assertEquals(7, com.example.data.local.StaticAcademicCatalog.officialSyllabusPdfs.size)
        assertEquals(23, com.example.data.local.StaticAcademicCatalog.semesterPdfBooks.size)

        val driveView = "https://drive.google.com/file/d/1h4ycAfU7yE3reikNlxoyBIYCSTwYgtyJ/view?usp=drivesdk"
        assertEquals(
            "https://drive.google.com/uc?export=download&id=1h4ycAfU7yE3reikNlxoyBIYCSTwYgtyJ",
            com.example.util.ExternalLinks.normalizeDirectDownloadUrl(driveView)
        )
    }

    @Test
    fun holidayScheduleLogic_resolvesFullPartialAndOfficialHolidays() {
        val fullHoliday = com.example.domain.model.AcademicHoliday(
            id = "h1",
            title = "শীতকালীন অবকাশ",
            startDate = "2026-12-17",
            endDate = "2026-12-31"
        )
        val partialHoliday = com.example.domain.model.AcademicHoliday(
            id = "h2",
            title = "বিভাগীয় সেমিনার",
            startDate = "2027-01-03",
            endDate = "2027-01-03",
            startTime = "10:00",
            endTime = "12:00"
        )

        // Full-day DB holiday on Wednesday
        val winterStatus = com.example.domain.model.HolidayScheduleLogic.resolveDayHolidayStatus(
            java.time.LocalDate.of(2026, 12, 30),
            listOf(fullHoliday)
        )
        assertTrue(winterStatus.isClosedDay)
        assertFalse(winterStatus.isWeekend)
        assertEquals("শীতকালীন অবকাশ", winterStatus.homeClosureReason)

        // Official 2027 holiday priority
        val feb21Status = com.example.domain.model.HolidayScheduleLogic.resolveDayHolidayStatus(
            java.time.LocalDate.of(2027, 2, 21),
            emptyList()
        )
        assertTrue(feb21Status.isClosedDay)
        assertEquals("শহীদ দিবস ও আন্তর্জাতিক মাতৃভাষা দিবস", feb21Status.homeClosureReason)

        // Partial-day holiday overlap check on Sunday (2027-01-03)
        val partialStatus = com.example.domain.model.HolidayScheduleLogic.resolveDayHolidayStatus(
            java.time.LocalDate.of(2027, 1, 3),
            listOf(partialHoliday)
        )
        assertFalse(partialStatus.isClosedDay)
        assertEquals(1, partialStatus.partialHolidays.size)

        val morningClass = ClassRoutine("r1", "2nd", "", 7, "Mechanics", "", "EA", "101", "9:00 AM", "9:45 AM", ClassType.THEORY, "")
        val middayClass = ClassRoutine("r2", "2nd", "", 7, "Optics", "", "MR", "101", "10:30 AM", "11:15 AM", ClassType.THEORY, "")

        assertNull(com.example.domain.model.HolidayScheduleLogic.findOverlappingPartialHoliday(morningClass, partialStatus.partialHolidays))
        assertEquals("বিভাগীয় সেমিনার", com.example.domain.model.HolidayScheduleLogic.findOverlappingPartialHoliday(middayClass, partialStatus.partialHolidays)?.title)

        // Weather meta & time formatting
        assertEquals("পরিষ্কার আকাশ", com.example.domain.model.HolidayScheduleLogic.getWeatherMeta(0).labelBn)
        assertEquals("বৃষ্টিপাত", com.example.domain.model.HolidayScheduleLogic.getWeatherMeta(61).labelBn)
        assertEquals("০৬:৪০ AM", com.example.domain.model.HolidayScheduleLogic.formatSunTimeBn("2026-12-30T06:40"))
    }

    @Test
    fun newsMarkdownFormatter_stripsAllStarMarksAndDeduplicatesCaptions() {
        val rawMarkdown = "## 💡 **এলইডি আসলে কী?**\n**এলইডি** মানে *লাইট-ইমিটিং ডায়োড* এবং অর্ধপরিবাহী **সেমিকন্ডাক্টর*।"
        val stripped = com.example.ui.components.stripMarkdownMarks(rawMarkdown)
        assertFalse(stripped.contains('*'))
        assertFalse(stripped.contains('#'))
        assertTrue(stripped.contains("এলইডি আসলে কী?"))

        val formatted = com.example.ui.components.formatInlineMarkdown(
            "**এলইডি** মানে *লাইট-ইমিটিং ডায়োড* এবং **অসমাপ্ত"
        )
        assertFalse(formatted.text.contains('*'))
        assertTrue(formatted.text.contains("এলইডি মানে লাইট-ইমিটিং ডায়োড এবং অসমাপ্ত"))

        assertEquals("চিত্র: এলইডি বাল্ব", com.example.ui.components.cleanImageCaption("চিত্র: চিত্র : **এলইডি বাল্ব**"))
    }

    @Test
    fun subjectRowDto_andExamExportUtils_workCorrectly() {
        val moshi = com.squareup.moshi.Moshi.Builder()
            .add(com.example.data.remote.FlexibleIdAdapter())
            .add(RawJsonStringAdapter())
            .addLast(com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory())
            .build()
        val subjectJson = """
            {
              "id": 101,
              "year_group": "1st Year",
              "year_number": 1,
              "subject_name": "Mechanics",
              "subject_code": "212701",
              "marks": "100",
              "credits": "4",
              "attendance_required": true,
              "final_exam_marks": "80",
              "continuous_marks": "20"
            }
        """.trimIndent()
        val dto = moshi.adapter(com.example.data.remote.SubjectRowDto::class.java).fromJson(subjectJson)
        assertNotNull(dto)
        assertEquals("101", dto?.id)
        assertEquals("1st", com.example.data.remote.SupabaseSchemaConfig.fromSupabaseYearGroup(dto?.yearGroup))
        assertEquals("212701", dto?.subjectCode)

        // BST date/status check
        val subPast = com.example.domain.model.ExamSubjectItem(
            id = "es1",
            examId = "e1",
            subjectName = "Classical Mechanics",
            subjectCode = "222701",
            subjectType = "Major",
            examDate = "2026-07-28",
            examDay = "Tuesday",
            startTime = "1:30 PM",
            endTime = "5:30 PM",
            durationMinutes = 240,
            roomNo = "204",
            fullMarks = "80",
            syllabusJson = """[{"chapter":"অধ্যায় ১","topics":"নিউটনীয় বলবিদ্যা, **গতিসূত্র**, জড়তার ভ্রামক"}]""",
            slug = "classical-mechanics"
        )
        // 1:30 PM BST = 07:30 UTC; 5:30 PM BST = 11:30 UTC
        val ongoingInstant = Instant.parse("2026-07-28T09:00:00Z")
        val completedInstant = Instant.parse("2026-07-28T12:00:00Z")
        assertEquals(com.example.util.ExamSubjectStatus.ONGOING, com.example.util.ExamExportUtils.resolveSubjectStatus(subPast, ongoingInstant))
        assertEquals(com.example.util.ExamSubjectStatus.COMPLETED, com.example.util.ExamExportUtils.resolveSubjectStatus(subPast, completedInstant))
        assertTrue(com.example.util.ExamExportUtils.isEntireExamCompleted(listOf(subPast), completedInstant))

        val (day, month) = com.example.util.ExamExportUtils.formatDateBox("2026-07-28")
        assertEquals("28", day)
        assertEquals("JUL", month)

        val chapters = com.example.util.ExamExportUtils.parseExamSyllabusChapters(subPast.syllabusJson)
        assertEquals(1, chapters.size)
        assertEquals(listOf("নিউটনীয় বলবিদ্যা", "গতিসূত্র", "জড়তার ভ্রামক"), chapters[0].topics)

        val ics = com.example.util.ExamExportUtils.buildBulkIcsContent("২য় বর্ষ পরীক্ষা", listOf(subPast))
        assertTrue(ics.contains("BEGIN:VCALENDAR"))
        assertTrue(ics.contains("DTSTART:20260728T073000Z"))
        assertTrue(ics.contains("DTEND:20260728T113000Z"))
    }
}
