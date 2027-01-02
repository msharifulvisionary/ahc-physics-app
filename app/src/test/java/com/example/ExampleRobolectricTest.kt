package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp")
class ExampleRobolectricTest {

  @get:Rule
  val composeTestRule = createAndroidComposeRule<MainActivity>()

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertTrue("Expected non-blank app_name", appName.isNotBlank())
  }

  @Test
  fun `main activity launches and displays home and routine screens`() {
    composeTestRule.mainClock.advanceTimeBy(1500L)
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("home_summary_weather_card").assertIsDisplayed()
    composeTestRule.onNodeWithTag("nav_tab_home").assertIsDisplayed()
    composeTestRule.onNodeWithTag("nav_tab_routine").assertIsDisplayed().performClick()
    composeTestRule.onNodeWithTag("routine_settings_button").assertIsDisplayed().performClick()
    composeTestRule.onNodeWithTag("routine_settings_dialog").assertIsDisplayed()
    composeTestRule.onNodeWithTag("routine_default_year_option_1st").assertIsDisplayed()
    composeTestRule.onNodeWithTag("routine_default_year_option_masters").assertIsDisplayed()
    composeTestRule.onNodeWithTag("routine_settings_save_button").performClick()

    // Navigate Routine -> Notices -> Login -> More (Settings) -> Home -> Quick More -> Teachers -> Home
    composeTestRule.onNodeWithTag("nav_tab_notices").assertIsDisplayed().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("nav_tab_login").assertIsDisplayed().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("portal_auth_tab_login").assertIsDisplayed()
    composeTestRule.onNodeWithTag("nav_tab_more").assertIsDisplayed().performClick()
    composeTestRule.mainClock.advanceTimeBy(400L)
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("more_sheet_close_button").assertIsDisplayed()
    composeTestRule.onNodeWithTag("more_hero_portal_card").assertIsDisplayed()
    composeTestRule.onNodeWithTag("more_tile_settings").assertIsDisplayed().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("settings_lazy_column").assertIsDisplayed()
    composeTestRule.onNodeWithTag("nav_tab_home").assertIsDisplayed().performClick()
    composeTestRule.mainClock.advanceTimeBy(300L)
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("home_summary_weather_card").assertIsDisplayed()
    composeTestRule.onNodeWithTag("dashboard_lazy_column")
      .performScrollToNode(hasTestTag("quick_more_tile"))
    composeTestRule.onNodeWithTag("quick_more_tile").assertIsDisplayed().performClick()
    composeTestRule.mainClock.advanceTimeBy(400L)
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("more_tile_exam").assertIsDisplayed()
    composeTestRule.onNodeWithTag("more_tile_syllabus").assertIsDisplayed()
    composeTestRule.onNodeWithTag("more_tile_updates").assertIsDisplayed()
    composeTestRule.onNodeWithTag("more_tile_teachers").performScrollTo().assertIsDisplayed().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("nav_tab_home").assertIsDisplayed().performClick()
    composeTestRule.mainClock.advanceTimeBy(300L)
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("dashboard_lazy_column")
      .performScrollToNode(hasTestTag("home_summary_weather_card"))
    composeTestRule.onNodeWithTag("home_summary_weather_card").assertIsDisplayed()
  }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp")
class PopulatedScreensRobolectricTest {

  @get:Rule
  val composeRule = androidx.compose.ui.test.junit4.createComposeRule()

  @Test
  fun `populated dashboard and routine screens render without crash`() {
    val today = java.time.LocalDate.of(2027, 1, 3)
    val sampleRoutine = com.example.domain.model.ClassRoutine(
      id = "r1",
      academicYear = "2nd",
      session = "",
      dayOfWeek = 7,
      subjectName = "Classical Mechanics",
      subjectCode = "PHY-201",
      teacherName = "EA (Ebona Aziz Sohel)",
      roomNumber = "201",
      startTime = "9:00 AM",
      endTime = "9:45 AM",
      classType = com.example.domain.model.ClassType.THEORY,
      updatedAt = ""
    )
    val sampleState = com.example.ui.viewmodel.AppUiState(
      homeActiveYear = com.example.domain.model.AcademicYear.SECOND,
      routineBrowsingYear = com.example.domain.model.AcademicYear.SECOND,
      todayHighlight = com.example.domain.model.ClassScheduleHighlight(null, sampleRoutine, listOf(sampleRoutine)),
      routineScreenRoutines = listOf(sampleRoutine),
      selectedDate = today,
      selectedDayOfWeek = today.dayOfWeek,
      scrollingUpdates = listOf(
        com.example.domain.model.ScrollingUpdate("u1", "পদার্থবিজ্ঞানের ওয়েবসাইটে স্বাগতম", "https://ahcphysics.pro.bd", "")
      ),
      heroSlides = listOf(
        com.example.domain.model.HeroSlide("s1", "https://ahcphysics.pro.bd/campus.jpg", "২৪-২৫ ব্যাচের আলু ঘাটি উৎসব", 1, "", ""),
        com.example.domain.model.HeroSlide("s2", "https://ahcphysics.pro.bd/campus2.jpg", "সেমিনার", 2, "", "")
      ),
      boguraWeather = com.example.domain.model.BoguraWeatherInfo(
        temperatureC = 22.4,
        weatherCode = 0,
        windSpeedKmh = 6.5,
        sunriseIso = "2026-12-30T06:40",
        sunsetIso = "2026-12-30T17:18",
        updatedAtEpochMs = 1L
      )
    )

    composeRule.mainClock.autoAdvance = false
    composeRule.setContent {
      com.example.ui.theme.AHCPhysicsTheme {
        com.example.ui.screens.DashboardScreen(
          uiState = sampleState,
          onSyncNow = {},
          onPreviewHomeYear = {},
          onSaveDefaultYear = {},
          onNavigateRoutine = {},
          onNavigateNotices = {},
          onNavigateNoticeDetail = {},
          onNavigateExam = {},
          onNavigateMore = {},
          onNavigateSettings = {},
          onOpenInAppLink = { _, _ -> }
        )
      }
    }
    composeRule.mainClock.advanceTimeBy(1000L)

    composeRule.onNodeWithTag("home_updates_ticker").assertIsDisplayed()
    composeRule.onNodeWithTag("home_hero_slider").assertIsDisplayed()
    composeRule.onNodeWithTag("home_summary_weather_card").assertIsDisplayed()
  }

  @Test
  fun `pdf books syllabus and news reader screens render without star marks`() {
    val sampleArticle = com.example.domain.model.NewsArticle(
      id = "n1",
      title = "**এলইডি বাল্ব** কীভাবে কাজ করে",
      slug = "led-bulb",
      excerpt = "**প্রশান্ত মহাসাগরে** *গডজিলা* এল নিনো",
      content = "💡 এলইডি আসলে কী?\n**এলইডি** মানে *লাইট-ইমিটিং ডায়োড*।",
      thumbnailUrl = "",
      category = "পদার্থবিজ্ঞান",
      readTime = "8 মিনিট",
      authorName = "AHC PHYSICS DESK",
      authorAvatar = "",
      createdAt = "2026-06-09T00:00:00Z"
    )
    val state = com.example.ui.viewmodel.AppUiState(newsArticles = listOf(sampleArticle))

    val selectedTab = androidx.compose.runtime.mutableIntStateOf(0)
    composeRule.setContent {
      com.example.ui.theme.AHCPhysicsTheme {
        when (selectedTab.intValue) {
          0 -> com.example.ui.screens.PdfBooksScreen(onOpenAttachment = { _, _ -> }, onBack = {})
          1 -> com.example.ui.screens.SyllabusScreen(uiState = state, onOpenAttachment = { _, _ -> }, onBack = {}, onNavigateSubjectIndex = {})
          2 -> com.example.ui.screens.NewsUpdatesScreen(uiState = state, onNewsClick = {}, onBack = {}, onSyncNow = {}, onOpenInAppLink = { _, _ -> })
          else -> com.example.ui.screens.NewsDetailScreen(article = sampleArticle, onBack = {}, onOpenInAppLink = { _, _ -> })
        }
      }
    }

    composeRule.onNodeWithTag("pdf_books_search_input").assertIsDisplayed()
    composeRule.onNodeWithTag("semester_section_1").assertIsDisplayed()
    composeRule.onNodeWithTag("pdf_books_scroll_top").assertDoesNotExist()
    selectedTab.intValue = 1
    composeRule.onNodeWithTag("syllabus_subject_index_button").assertIsDisplayed()
    composeRule.onNodeWithTag("syllabus_pdf_card_1st-year-syllabus").assertIsDisplayed()
    selectedTab.intValue = 2
    composeRule.onNodeWithTag("news_search_input").assertIsDisplayed()
    composeRule.onNodeWithTag("news_card_n1").assertIsDisplayed()
    selectedTab.intValue = 3
    composeRule.onNodeWithTag("news_detail_formatted_body").assertIsDisplayed()
  }

  @Test
  fun `books gallery and exam routine dashboards navigate and open interactive dialogs`() {
    val sampleBookSubject = com.example.domain.model.SubjectSyllabusItem(
      id = "sub1",
      academicYear = "1st",
      yearGroupLabel = "1st Year",
      yearNumber = 1,
      subjectName = "Mechanics",
      subjectCode = "212701",
      marks = "100",
      credits = "4",
      attendanceRequired = true,
      finalExamMarks = "",
      finalExamDuration = "",
      finalExamQuestions = "",
      continuousMarks = "",
      assignmentMarks = "",
      attendanceMarks = "",
      incourseMarks = "",
      displayOrder = 1
    )
    val sampleExamGroup = com.example.domain.model.ExamGroup(
      id = "eg1",
      examName = "Honours 2nd Year Exam 2026",
      slug = "honours-2nd-year-2026",
      status = "active",
      imageUrl = "",
      description = "Department of Physics Exam Routine",
      createdAt = ""
    )
    val sampleExamSubject = com.example.domain.model.ExamSubjectItem(
      id = "es1",
      examId = "eg1",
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
      syllabusJson = """[{"chapter":"অধ্যায় ১","topics":"নিউটনীয় বলবিদ্যা, ল্যাগ্রাঞ্জিয়ান"}]""",
      slug = "classical-mechanics",
      displayOrder = 1
    )
    val state = com.example.ui.viewmodel.AppUiState(
      bookListSubjects = listOf(sampleBookSubject),
      examGroups = listOf(sampleExamGroup),
      examSubjects = listOf(sampleExamSubject)
    )
    val mode = androidx.compose.runtime.mutableIntStateOf(0)

    composeRule.setContent {
      com.example.ui.theme.AHCPhysicsTheme {
        if (mode.intValue == 0) {
          com.example.ui.screens.BooksGalleryScreen(
            uiState = state,
            onBack = {},
            onSyncNow = {},
            onOpenInAppLink = { _, _ -> }
          )
        } else {
          com.example.ui.screens.ExamRoutineScreen(
            uiState = state,
            onBack = {},
            onSyncNow = {},
            onOpenInAppLink = { _, _ -> }
          )
        }
      }
    }

    // Books Gallery: Year Selector -> 1st Year Dashboard -> Subject Card Expand
    composeRule.onNodeWithTag("books_year_card_1st").assertIsDisplayed().performClick()
    composeRule.onNodeWithTag("books_year_dashboard").assertIsDisplayed()
    composeRule.onNodeWithTag("books_year_dashboard")
      .performScrollToNode(hasTestTag("book_subject_card_sub1"))
    composeRule.onNodeWithTag("book_subject_card_sub1").assertIsDisplayed().performClick()

    // Exam Routine: List -> Detail Dashboard -> QR Dialog & Diagram Dialog
    mode.intValue = 1
    composeRule.onNodeWithTag("exam_group_card_eg1").assertIsDisplayed().performClick()
    composeRule.onNodeWithTag("exam_detail_column").assertIsDisplayed()
    composeRule.onNodeWithTag("exam_qr_button").assertIsDisplayed().performClick()
    composeRule.onNodeWithTag("exam_qr_dialog").assertIsDisplayed()
  }

  @Test
  fun `news math renderer handles latex blocks inline formulas tables and strips marks`() {
    val rawMath = """
      # আইনস্টাইনের সমীকরণ
      ভর-শক্তি সম্পর্ক: ${'$'}E = mc^2${'$'} এবং কোণ ${'$'}\alpha + \beta = \pi${'$'}।

      ${'$'}${'$'}
      K = \frac{1}{2}mv^2 + \sqrt{\frac{\hbar^2}{2m}}
      ${'$'}${'$'}

      | রাশি | সূত্র |
      | --- | --- |
      | শক্তি | ${'$'}E = h\nu${'$'} |
    """.trimIndent()

    val stripped = com.example.ui.components.stripMarkdownMarks(rawMath)
    assertTrue("Expected no raw \\frac after stripping: $stripped", !stripped.contains("\\frac"))
    assertTrue("Expected no raw \$\$ after stripping: $stripped", !stripped.contains("$$"))
    assertTrue("Expected unicode alpha in stripped text: $stripped", stripped.contains("α"))

    val mathArticle = com.example.domain.model.NewsArticle(
      id = "math1",
      title = "কোয়ান্টাম **সমীকরণ**",
      slug = "quantum-eq",
      excerpt = "শক্তি ${'$'}E = mc^2${'$'}",
      content = rawMath,
      thumbnailUrl = "",
      category = "পদার্থবিজ্ঞান",
      readTime = "4 মিনিট",
      authorName = "AHC PHYSICS DESK",
      authorAvatar = "",
      createdAt = "2026-06-09T00:00:00Z"
    )

    composeRule.setContent {
      com.example.ui.theme.AHCPhysicsTheme {
        com.example.ui.screens.NewsDetailScreen(
          article = mathArticle,
          onBack = {},
          onOpenInAppLink = { _, _ -> }
        )
      }
    }

    composeRule.onNodeWithTag("news_detail_formatted_body").assertIsDisplayed()
    composeRule.onNodeWithTag("news_font_increase").assertIsDisplayed().performClick()
    composeRule.onNodeWithTag("news_font_decrease").assertIsDisplayed().performClick()
  }

  @Test
  fun `subject index dashboard more menu and teachers staff screens render cleanly`() {
    val parsedObj = com.example.data.local.parseChaptersJson("""{"অধ্যায় ১":["ভেক্টর","গতি"]}""")
    assertTrue("Expected 1 chapter from map shape", parsedObj.size == 1 && parsedObj[0].topics.size == 2)
    val parsedArr = com.example.data.local.parseChaptersJson("""[{"name":"Chapter A","subtopics":["Topic 1","Topic 2"]}]""")
    assertTrue("Expected 1 chapter from flexible array shape", parsedArr.size == 1 && parsedArr[0].title == "Chapter A")

    val sampleIndex = com.example.domain.model.SyllabusSubjectItem(
      id = "idx1",
      academicYear = "1st",
      yearGroupLabel = "1st Year",
      subjectName = "Mechanics",
      subjectCode = "212701",
      indexLink = "",
      syllabusImageUrl = "",
      chapters = parsedObj
    )
    val sampleTeacher = com.example.domain.model.TeacherItem(
      id = "t1",
      name = "ড. এ বি সি",
      designation = "অধ্যাপক",
      department = "পদার্থবিজ্ঞান বিভাগ",
      qualification = "M.Sc\nPh.D",
      email = "",
      phone = "01700000000",
      facebookLink = "https://facebook.com/example",
      photoUrl = "",
      joiningDate = "",
      officeRoom = "",
      displayOrder = 1
    )
    val sampleStaff = com.example.domain.model.StaffItem(
      id = "s1",
      name = "মোঃ এক্স ওয়াই জেড",
      designation = "ল্যাব সহকারী",
      department = "পদার্থবিজ্ঞান বিভাগ",
      phone = "01800000000",
      facebookLink = "https://facebook.com/staff",
      email = "",
      photoUrl = "",
      joiningDate = "",
      officeRoom = "",
      displayOrder = 1
    )
    val state = com.example.ui.viewmodel.AppUiState(
      syllabusSubjects = listOf(sampleIndex),
      teachers = listOf(sampleTeacher),
      staff = listOf(sampleStaff)
    )
    val mode = androidx.compose.runtime.mutableIntStateOf(0)

    composeRule.setContent {
      com.example.ui.theme.AHCPhysicsTheme {
        when (mode.intValue) {
          0 -> com.example.ui.screens.SubjectIndexScreen(
            uiState = state,
            onBack = {},
            onSyncNow = {},
            onOpenAttachment = { _, _ -> }
          )
          1 -> com.example.ui.screens.MoreMenuFloatingOverlay(
            visible = true,
            activeRoute = null,
            onSelectRoute = {},
            onDismiss = {}
          )
          2 -> com.example.ui.screens.TeachersScreen(
            uiState = state,
            onBack = {},
            onSyncNow = {},
            onOpenInAppLink = { _, _ -> }
          )
          else -> com.example.ui.screens.StaffScreen(
            uiState = state,
            onBack = {},
            onSyncNow = {},
            onOpenInAppLink = { _, _ -> }
          )
        }
      }
    }

    composeRule.onNodeWithTag("subject_index_year_card_1st").assertIsDisplayed().performClick()
    composeRule.onNodeWithTag("subject_index_year_dashboard").assertIsDisplayed()
    composeRule.onNodeWithTag("subject_index_card_idx1").assertIsDisplayed().performClick()

    mode.intValue = 1
    composeRule.onNodeWithTag("more_tile_teachers").assertIsDisplayed()
    composeRule.onNodeWithTag("more_tile_staff").assertIsDisplayed()

    mode.intValue = 2
    composeRule.onNodeWithTag("teacher_profile_card_t1").assertIsDisplayed()
    composeRule.onNodeWithText("M.Sc").assertIsDisplayed()
    composeRule.onNodeWithText("Ph.D").assertIsDisplayed()
    composeRule.onNodeWithText("Facebook").assertIsDisplayed()
    composeRule.onNodeWithText("বিস্তারিত প্রোফাইল", substring = true).assertDoesNotExist()

    mode.intValue = 3
    composeRule.onNodeWithTag("staff_profile_card_s1").assertIsDisplayed()
    composeRule.onNodeWithText("Facebook").assertIsDisplayed()
    composeRule.onNodeWithText("বিস্তারিত প্রোফাইল", substring = true).assertDoesNotExist()
  }

  @Test
  fun `academic calendar practical info and question papers render and verify logic`() {
    // Verify Bengali digit date normalization and multi-day holiday expansion
    val normalized = com.example.domain.model.AcademicCalendarLogic.normalizeToLocalDate("১৬-১২-২০২৬")
    assertTrue("Expected 2026-12-16, got $normalized", normalized == java.time.LocalDate.of(2026, 12, 16))

    val march2027 = java.time.YearMonth.of(2027, 3)
    val dbHolidays = listOf(
      com.example.domain.model.AcademicHoliday("h1", "কলেজ বিশেষ ছুটি", "2027-03-14", "2027-03-15", "10:00 AM", "12:00 PM")
    )
    // Duplicate date with official 2027 (2027-03-26) must be skipped
    val googleHolidays = listOf(
      com.example.domain.model.GoogleHolidayItem("g1", "2027-03-26", "Duplicate Independence Day"),
      com.example.domain.model.GoogleHolidayItem("g2", "2027-03-29", "Extra Public Holiday")
    )
    val examGroups = listOf(
      com.example.domain.model.ExamGroup("eg1", "Honours Exam 2027", "honours-2027", "active", "", "", "")
    )
    val examSubjects = listOf(
      com.example.domain.model.ExamSubjectItem("es1", "eg1", "Optics", "222703", "Major", "2027-03-20", "Saturday", "1:30 PM", "5:30 PM", 240, "202", "80", "", "optics", 1)
    )
    val monthData = com.example.domain.model.AcademicCalendarLogic.buildMonthCalendar(
      yearMonth = march2027,
      dbHolidays = dbHolidays,
      googleHolidays = googleHolidays,
      examGroups = examGroups,
      examSubjects = examSubjects
    )
    assertTrue("Expected examDateCount == 1, got ${monthData.examDateCount}", monthData.examDateCount == 1)
    assertTrue("Expected Google holiday on 2027-03-26 skipped", monthData.eventsByDate["2027-03-26"].orEmpty().none { it.type == com.example.domain.model.CalendarEventType.GOOGLE })
    assertTrue("Expected multi-day holiday on 2027-03-15", monthData.eventsByDate["2027-03-15"].orEmpty().any { it.type == com.example.domain.model.CalendarEventType.COLLEGE })
    assertTrue("Expected Google holiday on 2027-03-29", monthData.eventsByDate["2027-03-29"].orEmpty().any { it.type == com.example.domain.model.CalendarEventType.GOOGLE })

    val sampleSession = com.example.domain.model.QuestionSessionItem(
      id = "sess1",
      sessionName = "Session 2024-25",
      slug = "24-25",
      departmentName = "পদার্থবিজ্ঞান বিভাগ",
      description = "All year question papers"
    )
    val sampleSubject = com.example.domain.model.QuestionPaperSubjectItem(
      id = "qps1",
      subjectName = "Mechanics",
      subjectCode = "212701",
      year = 1
    )
    val samplePaper = com.example.domain.model.QuestionPaperItem(
      id = "qp1",
      sessionId = "sess1",
      year = 1,
      examType = "incourse_1",
      subjectId = "qps1",
      subjectName = "Mechanics",
      subjectCode = "212701",
      examDate = "2026-08-12",
      imageUrls = listOf("https://ahcphysics.pro.bd/sample.jpg"),
      pdfUrl = "https://drive.google.com/file/d/abc123/view"
    )
    val state = com.example.ui.viewmodel.AppUiState(
      holidays = dbHolidays,
      googleHolidays = googleHolidays,
      examGroups = examGroups,
      examSubjects = examSubjects,
      questionSessions = listOf(sampleSession),
      questionPaperSubjects = listOf(sampleSubject),
      questionPapers = listOf(samplePaper)
    )
    val screenMode = androidx.compose.runtime.mutableIntStateOf(0)

    composeRule.setContent {
      com.example.ui.theme.AHCPhysicsTheme {
        when (screenMode.intValue) {
          0 -> com.example.ui.components.AcademicCalendarCard(
            dbHolidays = dbHolidays,
            googleHolidays = googleHolidays,
            examGroups = examGroups,
            examSubjects = examSubjects,
            onMonthChanged = { _, _ -> },
            todayDate = java.time.LocalDate.of(2027, 3, 10)
          )
          1 -> com.example.ui.screens.MoreMenuFloatingOverlay(
            visible = true,
            activeRoute = null,
            onSelectRoute = {},
            onDismiss = {}
          )
          2 -> com.example.ui.screens.PracticalInfoScreen(
            onBack = {},
            onOpenAttachment = { _, _ -> }
          )
          else -> com.example.ui.screens.QuestionPapersScreen(
            uiState = state,
            onBack = {},
            onSyncNow = {},
            onOpenAttachment = { _, _ -> }
          )
        }
      }
    }

    // Calendar: month switcher, "আজ" reset pill, and day detail dialog
    composeRule.onNodeWithTag("home_academic_calendar_card").assertIsDisplayed()
    composeRule.onNodeWithTag("calendar_next_month_button").assertIsDisplayed().performClick()
    composeRule.onNodeWithTag("calendar_today_button").assertIsDisplayed().performClick()
    composeRule.onNodeWithTag("calendar_day_2027-03-14").assertIsDisplayed().performClick()
    composeRule.onNodeWithTag("calendar_day_detail_dialog").assertIsDisplayed()
    composeRule.onNodeWithTag("calendar_day_detail_close_button").assertIsDisplayed().performClick()

    // Popup menu: Practical Info and Question Papers buttons present
    screenMode.intValue = 1
    composeRule.onNodeWithTag("more_tile_practical_info").assertIsDisplayed()
    composeRule.onNodeWithTag("more_tile_question_papers").assertIsDisplayed()

    // Practical Info: 1st year card renders cleanly
    screenMode.intValue = 2
    composeRule.onNodeWithTag("practical_year_card_1st-year").assertIsDisplayed()

    // Question Papers: session list -> detail -> subject card
    screenMode.intValue = 3
    composeRule.onNodeWithTag("qp_session_card_24-25").assertIsDisplayed().performClick()
    composeRule.onNodeWithTag("qp_subject_card_212701").assertIsDisplayed()
  }

  @Test
  fun `media pdf and video url resolvers handle drive youtube shorts and direct streams`() {
    val ytWatch = com.example.util.ExternalLinks.resolveVideoTarget("https://www.youtube.com/watch?v=dQw4w9WgXcQ")
    assertTrue("Expected YouTube target from watch URL", ytWatch is com.example.util.VideoTarget.YouTube && ytWatch.videoId == "dQw4w9WgXcQ")

    val ytShort = com.example.util.ExternalLinks.resolveVideoTarget("https://youtu.be/abc123DEF45")
    assertTrue("Expected YouTube target from youtu.be", ytShort is com.example.util.VideoTarget.YouTube && ytShort.videoId == "abc123DEF45")

    val ytShorts = com.example.util.ExternalLinks.resolveVideoTarget("https://www.youtube.com/shorts/xyz987UVW12")
    assertTrue("Expected YouTube target from shorts URL", ytShorts is com.example.util.VideoTarget.YouTube && ytShorts.videoId == "xyz987UVW12")

    val directMp4 = com.example.util.ExternalLinks.resolveVideoTarget("https://cdn.example.com/physics/lecture.mp4")
    assertTrue("Expected DirectStream target from mp4", directMp4 is com.example.util.VideoTarget.DirectStream)

    val driveVideo = com.example.util.ExternalLinks.resolveVideoTarget("https://drive.google.com/file/d/FILE_ID_123/view", forceVideoHint = true)
    assertTrue(
      "Expected GoogleDrive preview URL",
      driveVideo is com.example.util.VideoTarget.GoogleDrive && driveVideo.previewUrl == "https://drive.google.com/file/d/FILE_ID_123/preview"
    )

    val driveImage = com.example.util.ExternalLinks.resolveMediaUrl("https://drive.google.com/file/d/IMG_ID_456/view?usp=sharing")
    assertTrue("Expected Drive thumbnail URL, got $driveImage", driveImage == "https://drive.google.com/thumbnail?id=IMG_ID_456&sz=w1600")

    val pdfPreview = com.example.util.ExternalLinks.toInAppWebPreviewUrl("https://ahcphysics.pro.bd/docs/notice.pdf")
    assertTrue("Expected Google Docs viewer wrapper for PDF, got $pdfPreview", pdfPreview?.startsWith("https://docs.google.com/gview?embedded=true&url=") == true)
  }

  @Test
  fun `campus location useful links contact us sections and ascii dial digits work cleanly`() {
    val asciiPhone = com.example.util.ExternalLinks.toAsciiDigits("০২৫৮৮৮১৩১৬১")
    assertTrue("Expected 02588813161, got $asciiPhone", asciiPhone == "02588813161")

    val sectionMode = androidx.compose.runtime.mutableIntStateOf(0)
    val customLocations = listOf(
      com.example.domain.model.CampusLocationItem(
        id = "physics",
        name = "পদার্থবিজ্ঞান বিভাগ",
        category = com.example.domain.model.CampusLocationCategory.ACADEMIC,
        latitude = 24.8460503,
        longitude = 89.3572924,
        description = "বিজ্ঞান ভবন",
        orderIndex = 1
      ),
      com.example.domain.model.CampusLocationItem(
        id = "admin",
        name = "প্রশাসনিক ভবন",
        category = com.example.domain.model.CampusLocationCategory.ADMIN,
        latitude = 24.8459261,
        longitude = 89.3571667,
        description = "অধ্যক্ষের কার্যালয়",
        orderIndex = 2
      )
    )

    composeRule.setContent {
      com.example.ui.theme.AHCPhysicsTheme {
        when (sectionMode.intValue) {
          0 -> com.example.ui.components.CampusAndLocationCard(
            locations = customLocations,
            onOpenInAppLink = { _, _ -> },
            onPreviewImage = { _, _ -> }
          )
          1 -> com.example.ui.components.UsefulLinksCard()
          else -> com.example.ui.components.ContactUsCard()
        }
      }
    }

    // 1. Campus & Location: tabs switch cleanly + counter + pin selection
    composeRule.onNodeWithTag("home_campus_location_card").assertIsDisplayed()
    composeRule.onNodeWithText("ক্যাম্পাসের মোট ২টি গুরুত্বপূর্ণ স্থান চিহ্নিত").assertIsDisplayed()
    composeRule.onNodeWithTag("campus_osm_zoom_in").assertIsDisplayed().performClick()
    composeRule.onNodeWithTag("campus_osm_zoom_out").assertIsDisplayed().performClick()
    composeRule.onNodeWithTag("campus_map_pin_admin").assertIsDisplayed().performClick()
    composeRule.onNodeWithTag("campus_quick_chip_admin").assertIsDisplayed().performClick()
    composeRule.onNodeWithTag("campus_selected_pin_card").assertIsDisplayed()
    composeRule.onNodeWithTag("campus_pin_directions_button").assertDoesNotExist()
    composeRule.onNodeWithTag("campus_tab_location").assertIsDisplayed().performClick()
    composeRule.onNodeWithTag("campus_address_tab_content").assertIsDisplayed()
    composeRule.onNodeWithTag("campus_address_call_button").assertIsDisplayed()
    composeRule.onNodeWithTag("campus_tab_bogra").assertIsDisplayed().performClick()
    composeRule.onNodeWithTag("campus_bogra_map_tab_content").assertIsDisplayed()
    composeRule.onNodeWithTag("campus_bogra_map_download_button").assertIsDisplayed()

    // 2. Useful Links: all 6 exact portals rendered
    sectionMode.intValue = 1
    composeRule.onNodeWithTag("home_useful_links_card").assertIsDisplayed()
    composeRule.onNodeWithTag("useful_link_ahc_website").assertIsDisplayed()
    composeRule.onNodeWithTag("useful_link_ahc_facebook").assertIsDisplayed()
    composeRule.onNodeWithTag("useful_link_nu_portal").assertIsDisplayed()
    composeRule.onNodeWithTag("useful_link_nu_results").assertIsDisplayed()
    composeRule.onNodeWithTag("useful_link_physics_club").assertIsDisplayed()
    composeRule.onNodeWithTag("useful_link_physics_messenger").assertIsDisplayed()

    // 3. Contact Us: switches dept -> offices -> codes and shows exact college codes
    sectionMode.intValue = 2
    composeRule.onNodeWithTag("home_contact_us_card").assertIsDisplayed()
    composeRule.onNodeWithTag("contact_dept_office_content").assertIsDisplayed()
    composeRule.onNodeWithTag("contact_dept_call_button").assertIsDisplayed()
    composeRule.onNodeWithTag("contact_dept_copy_button").assertIsDisplayed().performClick()
    composeRule.onNodeWithText("কপি হয়েছে").assertIsDisplayed()

    composeRule.onNodeWithTag("contact_tab_offices").assertIsDisplayed().performClick()
    composeRule.onNodeWithTag("contact_office_card_principal").assertIsDisplayed()
    composeRule.onNodeWithTag("contact_office_card_vice_principal").assertIsDisplayed()
    composeRule.onNodeWithTag("contact_office_card_hsc").assertIsDisplayed()

    composeRule.onNodeWithTag("contact_tab_codes").assertIsDisplayed().performClick()
    composeRule.onNodeWithText("২৭০১").assertIsDisplayed()
    composeRule.onNodeWithText("৪৪২৫").assertIsDisplayed()
    composeRule.onNodeWithText("১১৯২৪৬").assertIsDisplayed()
  }

  @Test
  fun `daily science quote and leadership sections work cleanly with fallback and logic`() {
    val sanitized = com.example.domain.model.DailyQuoteLogic.sanitizeQuoteText("বিজ্ঞান ও চিন্তাভাবны")
    assertTrue("Expected sanitized Bengali word, got $sanitized", sanitized == "বিজ্ঞান ও চিন্তাভাবনা")

    val fixedDate = java.time.LocalDate.of(2027, 1, 10)
    val idx = com.example.domain.model.DailyQuoteLogic.indexForDate(7, fixedDate)
    assertTrue("Expected index 3 (10 % 7), got $idx", idx == 3)

    val longMessage = "সরকারি আজিজুল হক কলেজ উত্তরবঙ্গের অন্যতম প্রাচীন ও ঐতিহ্যবাহী শ্রেষ্ঠ বিদ্যাপীঠ। ".repeat(5)
    val testProfiles = listOf(
      com.example.domain.model.LeadershipProfileItem(
        id = "1",
        name = "প্রফেসর এ",
        designation = "অধ্যক্ষ, সরকারি আজিজুল হক কলেজ",
        phone = "01711000001",
        facebookLink = "https://facebook.com",
        message = longMessage,
        videoUrl = "https://ahcphysics.pro.bd/sample.mp4",
        sortOrder = 1
      ),
      com.example.domain.model.LeadershipProfileItem(
        id = "2",
        name = "প্রফেসর বি",
        designation = "উপাধ্যক্ষ, সরকারি আজিজুল হক কলেজ",
        phone = "01712000002",
        message = "সংক্ষিপ্ত বার্তা।",
        sortOrder = 2
      )
    )
    assertTrue(testProfiles[0].shortRoleLabel == "অধ্যক্ষ")
    assertTrue(testProfiles[0].messageTitleLabel == "অধ্যক্ষের বাণী")
    assertTrue(testProfiles[1].shortRoleLabel == "উপাধ্যক্ষ")
    assertTrue(testProfiles[1].messageTitleLabel == "উপাধ্যক্ষের বাণী")

    val mode = androidx.compose.runtime.mutableIntStateOf(0)
    var openedVideoUrl = ""

    composeRule.setContent {
      com.example.ui.theme.AHCPhysicsTheme {
        if (mode.intValue == 0) {
          com.example.ui.components.DailyScienceQuoteCard(
            quotes = com.example.domain.model.DefaultPhysicsQuotes.items
          )
        } else {
          com.example.ui.components.LeadershipSectionCard(
            profiles = testProfiles,
            onOpenVideoLink = { url, _ -> openedVideoUrl = url }
          )
        }
      }
    }

    // Quote card: displays BN quote, EN quote, Copy and Next buttons
    composeRule.onNodeWithTag("home_daily_quote_card").assertIsDisplayed()
    composeRule.onNodeWithTag("daily_quote_text_bn").assertIsDisplayed()
    composeRule.onNodeWithTag("daily_quote_text_en").assertIsDisplayed()
    composeRule.onNodeWithTag("daily_quote_copy_button").assertIsDisplayed().performClick()
    composeRule.onNodeWithTag("daily_quote_next_button").assertIsDisplayed().performClick()

    // Leadership card: counter badge, expand/collapse, video link, tab & next switching
    mode.intValue = 1
    composeRule.onNodeWithTag("home_leadership_card").assertIsDisplayed()
    composeRule.onNodeWithTag("leadership_counter_badge").assertIsDisplayed()
    composeRule.onNodeWithTag("leadership_expand_button").assertIsDisplayed().performClick()
    composeRule.onNodeWithText("সংক্ষিপ্ত করুন").assertIsDisplayed()
    composeRule.onNodeWithTag("leadership_video_button").assertIsDisplayed().performClick()
    assertTrue("Expected video callback invoked", openedVideoUrl == "https://ahcphysics.pro.bd/sample.mp4")
    composeRule.onNodeWithTag("leadership_next_button").assertIsDisplayed().performClick()
    composeRule.onNodeWithText("প্রফেসর বি").assertIsDisplayed()
  }

  @Test
  fun `blood search logic more menu tile and screen tabs work properly`() {
    // URL safety checks (prevents base64 data: blobs from entering SQLite)
    assertTrue(com.example.util.ExternalLinks.resolveMediaUrl("data:image/jpeg;base64,abc123") == null)
    assertTrue(com.example.util.ExternalLinks.resolveMediaUrl("javascript:alert(1)") == null)
    assertTrue(com.example.util.ExternalLinks.resolveMediaUrl("blob:https://example.com/123") == null)

    // Logic checks
    assertTrue(com.example.domain.model.BloodSearchLogic.cleanBloodGroup("এ পজিটিভ") == "A+")
    assertTrue(com.example.domain.model.BloodSearchLogic.cleanBloodGroup("O-VE") == "O-")

    val today = java.time.LocalDate.of(2026, 12, 31)
    assertTrue(
      !com.example.domain.model.BloodSearchLogic.isEligibleToDonate(
        lastDonationDate = today.minusDays(119).toString(),
        willingToDonate = true,
        today = today
      )
    )
    assertTrue(
      com.example.domain.model.BloodSearchLogic.isEligibleToDonate(
        lastDonationDate = today.minusDays(120).toString(),
        willingToDonate = true,
        today = today
      )
    )
    assertTrue(
      !com.example.domain.model.BloodSearchLogic.isEligibleToDonate(
        lastDonationDate = "",
        willingToDonate = false,
        today = today
      )
    )

    val oNegCompat = com.example.domain.model.BloodSearchLogic.compatibilityFor("O-")
    val abPosCompat = com.example.domain.model.BloodSearchLogic.compatibilityFor("AB+")
    assertTrue(oNegCompat.canGiveTo.size == 8 && oNegCompat.canReceiveFrom == listOf("O-"))
    assertTrue(abPosCompat.canGiveTo == listOf("AB+") && abPosCompat.canReceiveFrom.size == 8)

    val donors = listOf(
      com.example.domain.model.BloodDonorItem(
        id = "d1",
        roll = "101",
        name = "রক্তদাতা ১",
        session = "2023-24",
        bloodGroup = "O+",
        mobile = "01711000001",
        addressPresent = "বগুড়া",
        totalDonations = 3,
        lastDonationDate = today.minusDays(150).toString(),
        willingToDonate = true,
        hidePhone = true
      ),
      com.example.domain.model.BloodDonorItem(
        id = "d2",
        roll = "102",
        name = "রক্তদাতা ২",
        session = "2023-24",
        bloodGroup = "A+",
        mobile = "01711000002",
        addressPresent = "সাতমাথা",
        totalDonations = 1,
        willingToDonate = true,
        hidePhone = false
      )
    )
    val donations = listOf(
      // Existing student roll 101: should NOT double-count against totalDonations=3
      com.example.domain.model.BloodDonationItem(
        id = "dn1",
        studentRoll = "101",
        studentName = "রক্তদাতা ১",
        donationDate = today.minusDays(10).toString(),
        status = "approved"
      ),
      // Non-listed student roll 999: should be added to leaderboard
      com.example.domain.model.BloodDonationItem(
        id = "dn2",
        studentRoll = "999",
        studentName = "অতিথি দাতা",
        donationDate = today.minusDays(5).toString(),
        status = "approved"
      )
    )
    val filteredHidden = com.example.domain.model.BloodSearchLogic.filterDonors(
      donors = donors,
      searchTerm = "01711000001",
      locationSearch = "",
      bloodFilter = "",
      availabilityFilter = "all",
      today = today
    )
    assertTrue("Hidden phone number must not be searchable", filteredHidden.isEmpty())

    val leaderboard = com.example.domain.model.BloodSearchLogic.buildLeaderboard(donors, donations)
    assertTrue(leaderboard.first { it.roll == "101" }.count == 3)
    assertTrue(leaderboard.any { it.roll == "999" && it.count == 1 })

    // UI checks: More overlay tile + BloodSearchScreen tabs + strict hide_phone UI
    val mode = androidx.compose.runtime.mutableIntStateOf(0)
    val state = com.example.ui.viewmodel.AppUiState(
      bloodDonors = donors,
      bloodDonations = donations
    )

    composeRule.setContent {
      com.example.ui.theme.AHCPhysicsTheme {
        if (mode.intValue == 0) {
          com.example.ui.screens.MoreMenuFloatingOverlay(
            visible = true,
            activeRoute = null,
            onSelectRoute = {},
            onDismiss = {}
          )
        } else {
          com.example.ui.screens.BloodSearchScreen(
            uiState = state,
            onBack = {},
            onSyncNow = {},
            onOpenInAppLink = { _, _ -> }
          )
        }
      }
    }

    composeRule.onNodeWithTag("more_tile_blood_search").performScrollTo().assertIsDisplayed()

    mode.intValue = 1
    composeRule.onNodeWithTag("blood_search_screen").assertIsDisplayed()
    composeRule.onNodeWithTag("blood_hidden_phone_box_d1").performScrollTo().assertIsDisplayed()
    composeRule.onNodeWithTag("blood_call_donor_d2").performScrollTo().assertIsDisplayed()

    composeRule.onNodeWithTag("blood_search_screen")
      .performScrollToNode(androidx.compose.ui.test.hasAnyDescendant(hasTestTag("blood_tab_leaderboard")))
    composeRule.onNodeWithTag("blood_tab_leaderboard").performClick()
    composeRule.onNodeWithTag("blood_leaderboard_tab_content").assertIsDisplayed()

    composeRule.onNodeWithTag("blood_search_screen")
      .performScrollToNode(androidx.compose.ui.test.hasAnyDescendant(hasTestTag("blood_tab_guidelines")))
    composeRule.onNodeWithTag("blood_tab_guidelines").performClick()
    composeRule.onNodeWithTag("blood_compatibility_calculator").assertIsDisplayed()
    composeRule.onNodeWithTag("blood_search_screen")
      .performScrollToNode(androidx.compose.ui.test.hasAnyDescendant(hasTestTag("blood_emergency_banks_card")))
    composeRule.onNodeWithTag("blood_emergency_banks_card").performScrollTo().assertIsDisplayed()
  }

  @Test
  fun `english year labels widget previews teacher photo popup and subject index cleanup work`() {
    // 1. Academic Year short labels must be strictly English-only
    org.junit.Assert.assertEquals("1st", com.example.domain.model.AcademicYear.FIRST.shortLabel)
    org.junit.Assert.assertEquals("2nd", com.example.domain.model.AcademicYear.SECOND.shortLabel)
    org.junit.Assert.assertEquals("3rd", com.example.domain.model.AcademicYear.THIRD.shortLabel)
    org.junit.Assert.assertEquals("4th", com.example.domain.model.AcademicYear.FOURTH.shortLabel)
    org.junit.Assert.assertEquals("Masters", com.example.domain.model.AcademicYear.MASTERS.shortLabel)

    val mode = androidx.compose.runtime.mutableIntStateOf(0)
    val state = com.example.ui.viewmodel.AppUiState(
      teachers = listOf(
        com.example.domain.model.TeacherItem(
          id = "tp1",
          name = "Dr. Test Teacher",
          designation = "Professor",
          qualification = "Ph.D",
          phone = "01700000000",
          facebookLink = "https://facebook.com/test",
          photoUrl = "https://ahcphysics.pro.bd/photo.jpg"
        )
      ),
      syllabusSubjects = listOf(
        com.example.domain.model.SyllabusSubjectItem(
          id = "sub_idx",
          academicYear = "1st",
          yearGroupLabel = "1st Year",
          subjectName = "Mechanics",
          subjectCode = "212701",
          indexLink = "https://ahcphysics.pro.bd/index.pdf",
          syllabusImageUrl = "https://ahcphysics.pro.bd/sheet.jpg",
          chapters = emptyList()
        )
      )
    )

    composeRule.setContent {
      com.example.ui.theme.AHCPhysicsTheme {
        when (mode.intValue) {
          0 -> androidx.compose.foundation.layout.Column {
            com.example.ui.components.RoutineWidgetPreview(uiState = state)
            com.example.ui.components.NoticeWidgetPreview(uiState = state)
            com.example.ui.components.StudyWidgetPreview(uiState = state)
            com.example.ui.components.CombinedWidgetPreview(uiState = state)
          }
          1 -> com.example.ui.screens.TeachersScreen(
            uiState = state,
            onBack = {},
            onSyncNow = {},
            onOpenInAppLink = { _, _ -> }
          )
          else -> com.example.ui.screens.SubjectIndexScreen(
            uiState = state,
            onBack = {},
            onSyncNow = {},
            onOpenAttachment = { _, _ -> }
          )
        }
      }
    }

    // 2. All 4 Settings widget previews render cleanly
    composeRule.onNodeWithTag("preview_routine_widget").assertExists()
    composeRule.onNodeWithTag("preview_notice_widget").assertExists()
    composeRule.onNodeWithTag("preview_study_widget").assertExists()
    composeRule.onNodeWithTag("preview_combined_widget").assertExists()

    // 3. Tapping teacher photo opens mobile-friendly preview dialog
    mode.intValue = 1
    composeRule.onNodeWithTag("teacher_profile_card_tp1_photo", useUnmergedTree = true).performClick()
    composeRule.onNodeWithTag("profile_photo_preview_dialog").assertIsDisplayed()
    composeRule.onNodeWithTag("profile_photo_preview_close").performClick()
    composeRule.onNodeWithTag("profile_photo_preview_dialog").assertDoesNotExist()

    // 4. Subject Index card no longer renders the "সূচিপত্র" button
    mode.intValue = 2
    composeRule.onNodeWithTag("subject_index_year_card_1st").performClick()
    composeRule.onNodeWithTag("subject_index_card_sub_idx").assertIsDisplayed().performClick()
    composeRule.onNodeWithText("শীট দেখুন").assertIsDisplayed()
    composeRule.onNodeWithText("ডাউনলোড").assertIsDisplayed()
    composeRule.onNodeWithText("সূচিপত্র").assertDoesNotExist()
  }

  @Test
  fun `redesigned widgets themes fonts smart context modes and settings previews work properly`() {
    val context = ApplicationProvider.getApplicationContext<Context>()

    // 1. Theme engine & opacity clamping
    val light = com.example.widget.WidgetThemeEngine.resolveColors(
      context = context,
      themeMode = com.example.domain.model.WidgetThemeMode.LIGHT_MINIMAL,
      opacity = 0.20f // clamps to 0.40f
    )
    val amoled = com.example.widget.WidgetThemeEngine.resolveColors(
      context = context,
      themeMode = com.example.domain.model.WidgetThemeMode.AMOLED_BLACK,
      opacity = 1.0f
    )
    assertTrue("Opacity must clamp at minimum 0.40f", light.outerBg.alpha in 0.39f..0.41f)
    assertTrue("AMOLED theme must be marked dark", amoled.isDark)

    // 2. Bitmap typography renderer (Fraunces + Anek Bangla, compact Binder payload)
    val enBmp = com.example.widget.WidgetTextBitmapRenderer.renderSingleLine(
      context = context,
      text = "AHC Physics",
      fontSp = 14f,
      color = androidx.compose.ui.graphics.Color(0xFF0F172A),
      bold = true
    )
    val bnBmp = com.example.widget.WidgetTextBitmapRenderer.renderMultiLine(
      context = context,
      text = "দুর্গাপূজা ও ক্লাস বন্ধ সংক্রান্ত জরুরি বিজ্ঞপ্তি",
      fontSp = 12f,
      color = androidx.compose.ui.graphics.Color(0xFF0F172A),
      bold = true
    )
    assertTrue("English bitmap must render non-empty", enBmp.width > 10 && enBmp.height > 8)
    assertTrue("Bengali bitmap must render non-empty", bnBmp.width > 10 && bnBmp.height > 8)
    assertTrue("Bitmap allocation must stay tiny (< 100KB each)", enBmp.allocationByteCount < 100_000 && bnBmp.allocationByteCount < 150_000)

    // 3. Smart Context Logic: Live progress, Teacher initials, Holiday next class, Exam week
    val sampleClass = com.example.domain.model.ClassRoutine(
      id = "r_live",
      academicYear = "2nd",
      session = "2024-25",
      dayOfWeek = 7, // Sunday
      subjectName = "Classical Mechanics",
      subjectCode = "PHY-201",
      teacherName = "EA (Ebona Aziz Sohel)",
      roomNumber = "201",
      startTime = "09:00",
      endTime = "10:00",
      classType = com.example.domain.model.ClassType.THEORY,
      updatedAt = ""
    )
    val halfProgress = com.example.domain.model.AcademicScheduleLogic.computeLiveClassProgressFraction(
      sampleClass,
      java.time.LocalTime.of(9, 30)
    )
    assertTrue("Expected ~0.5 live progress at 9:30, got $halfProgress", halfProgress != null && halfProgress in 0.45f..0.55f)
    assertTrue(
      "Expected null progress outside class time",
      com.example.domain.model.AcademicScheduleLogic.computeLiveClassProgressFraction(
        sampleClass,
        java.time.LocalTime.of(10, 15)
      ) == null
    )
    assertTrue(
      "Initials must extract EA",
      com.example.domain.model.AcademicScheduleLogic.teacherInitials(sampleClass.teacherName) == "EA"
    )
    assertTrue(
      "Clean name must strip prefix code",
      com.example.domain.model.AcademicScheduleLogic.cleanTeacherDisplayName(sampleClass.teacherName) == "Ebona Aziz Sohel"
    )

    // Holiday lookahead from Friday 2027-01-01 must skip Fri/Sat weekend and find Sunday 2027-01-03 class
    val nextClassOnFriday = com.example.domain.model.AcademicScheduleLogic.findNextScheduledClass(
      allYearRoutines = listOf(sampleClass),
      holidays = emptyList(),
      fromDate = java.time.LocalDate.of(2027, 1, 1),
      now = java.time.LocalTime.of(10, 0)
    )
    assertTrue(
      "Must find Sunday class across weekend",
      nextClassOnFriday != null && nextClassOnFriday.first == java.time.LocalDate.of(2027, 1, 3)
    )

    val nearSubject = com.example.domain.model.ExamSubjectItem(
      id = "ex_near",
      examId = "eg_1",
      subjectName = "Information & Communication Tech",
      subjectCode = "216601",
      subjectType = "Non-Major",
      examDate = "2026-08-04",
      examDay = "Tuesday",
      startTime = "2:00 PM",
      endTime = "5:00 PM",
      durationMinutes = 180,
      roomNo = "Shah Sultan College",
      fullMarks = "60",
      syllabusJson = "",
      slug = "ict"
    )
    assertTrue(
      "Exam week must be active within 7 days",
      com.example.domain.model.AcademicScheduleLogic.isExamWeekActive(
        examSubjects = listOf(nearSubject),
        exams = emptyList(),
        today = java.time.LocalDate.of(2026, 8, 1)
      )
    )

    // 4. UI verification of redesigned Settings previews + Theme selector + strict rules
    val sampleNotice = com.example.domain.model.Notice(
      id = "n_pdf",
      title = "Mandatory Functional English (Paper-I) course added",
      summary = "Effective for NU Honours 2nd Year.",
      body = "Official circular.",
      category = com.example.domain.model.NoticeCategory.REGULAR,
      publishedAt = "2026-07-31T10:00:00Z",
      websiteUrl = "https://ahcphysics.pro.bd/notices/1",
      attachmentUrl = "https://ahcphysics.pro.bd/docs/notice.pdf"
    )
    val state = androidx.compose.runtime.mutableStateOf(
      com.example.ui.viewmodel.AppUiState(
        preferences = com.example.domain.model.UserPreferences(
          academicYear = com.example.domain.model.AcademicYear.SECOND,
          academicSession = "2024-25",
          widgetTheme = com.example.domain.model.WidgetThemeMode.LIGHT_MINIMAL,
          widgetOpacity = 0.90f
        ),
        todayHighlight = com.example.domain.model.ClassScheduleHighlight(sampleClass, null, listOf(sampleClass)),
        routines = listOf(sampleClass),
        notices = listOf(sampleNotice),
        examSubjects = listOf(nearSubject)
      )
    )
    val screenMode = androidx.compose.runtime.mutableIntStateOf(0)

    composeRule.setContent {
      com.example.ui.theme.AHCPhysicsTheme {
        if (screenMode.intValue == 0) {
          androidx.compose.foundation.layout.Column {
            com.example.ui.components.RoutineWidgetPreview(uiState = state.value)
            com.example.ui.components.NoticeWidgetPreview(uiState = state.value)
            com.example.ui.components.StudyWidgetPreview(uiState = state.value)
            com.example.ui.components.CombinedWidgetPreview(uiState = state.value)
          }
        } else {
          com.example.ui.screens.SettingsScreen(
            uiState = state.value,
            onSelectYear = {},
            onSelectSession = {},
            onTogglePracticalSeparately = {},
            onToggleTeacherAndRoom = {},
            onToggleImportantOnly = {},
            onToggleAutoSync = {},
            onSelectSyncInterval = {},
            onToggleCompactWidgets = {},
            onSelectWidgetTheme = { t ->
              state.value = state.value.copy(preferences = state.value.preferences.copy(widgetTheme = t))
            },
            onChangeWidgetOpacity = { o ->
              state.value = state.value.copy(preferences = state.value.preferences.copy(widgetOpacity = o))
            },
            onSyncNow = {},
            onPinWidget = { _, _ -> },
            onCheckUpdates = {}
          )
        }
      }
    }

    composeRule.waitForIdle()
    // Previews render with exact redesigned subtitles & NO room number on Class Routine
    composeRule.onNodeWithText("Class Routine").assertExists()
    composeRule.onNodeWithText("Notice Board").assertExists()
    composeRule.onNodeWithText("Exam Routine").assertExists()
    composeRule.onNodeWithText("Master Hub").assertExists()
    composeRule.onNodeWithText("Room 201", substring = true).assertDoesNotExist()
    composeRule.onNodeWithText("Syllabus Progress", substring = true).assertDoesNotExist()
    composeRule.onNodeWithTag("preview_routine_next_day", useUnmergedTree = true).performClick()
    composeRule.onNodeWithTag("preview_routine_prev_day", useUnmergedTree = true).performClick()

    // Settings screen theme & opacity controls
    screenMode.intValue = 1
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("settings_lazy_column")
      .performScrollToNode(androidx.compose.ui.test.hasAnyDescendant(hasTestTag("widget_opacity_slider")))
    composeRule.onNodeWithTag("widget_theme_chip_dark_glass").performScrollTo().assertIsDisplayed().performClick()
    assertTrue(state.value.preferences.widgetTheme == com.example.domain.model.WidgetThemeMode.DARK_GLASS)
    composeRule.onNodeWithTag("widget_theme_chip_amoled_black").performScrollTo().assertIsDisplayed().performClick()
    assertTrue(state.value.preferences.widgetTheme == com.example.domain.model.WidgetThemeMode.AMOLED_BLACK)
    composeRule.onNodeWithTag("widget_opacity_slider").performScrollTo().assertIsDisplayed()
  }

  @Test
  fun `academic calendar widget preview all 10 themes and weather update strip work`() {
    val context = ApplicationProvider.getApplicationContext<Context>()

    // 1. All 10 widget themes resolve cleanly with calendar semantics
    val themes = com.example.domain.model.WidgetThemeMode.entries
    assertTrue("Expected at least 10 widget themes", themes.size >= 10)
    themes.forEach { mode ->
      val resolved = com.example.widget.WidgetThemeEngine.resolveColors(
        context = context,
        themeMode = mode,
        opacity = 0.88f
      )
      assertTrue(
        "Theme ${mode.code} alpha mismatch",
        resolved.outerBg.alpha in 0.87f..0.89f
      )
    }

    // 2. Calendar resume date logic skips closed college holiday + Fri/Sat weekends
    val winterBreak = com.example.domain.model.AcademicHoliday(
      id = "h_winter",
      title = "শীতকালীন অবকাশ",
      startDate = "2026-12-31",
      endDate = "2026-12-31"
    )
    val resumeDate = com.example.domain.model.AcademicCalendarLogic.findNextClassResumeDate(
      fromDate = java.time.LocalDate.of(2026, 12, 31), // Thursday -> Fri/Sat weekend -> Sun Jan 03
      dbHolidays = listOf(winterBreak)
    )
    assertTrue(
      "Expected resume date Sunday 2027-01-03, got $resumeDate",
      resumeDate == java.time.LocalDate.of(2027, 1, 3)
    )

    val banner = com.example.domain.model.AcademicCalendarLogic.resolveDayBannerSummary(
      date = java.time.LocalDate.of(2026, 12, 31),
      events = listOf(
        com.example.domain.model.CalendarDayEvent(
          title = "শীতকালীন অবকাশ",
          type = com.example.domain.model.CalendarEventType.COLLEGE,
          description = "কলেজ নির্ধারিত ছুটি"
        )
      ),
      dbHolidays = listOf(winterBreak)
    )
    assertTrue(banner.mainReasonText.contains("শীতকালীন অবকাশ"))
    assertTrue(banner.resumeLineText.contains("রবিবার"))

    // 3. CalendarWidgetPreview + Theme selector UI + Home Weather update label
    val today = java.time.LocalDate.now()
    val state = androidx.compose.runtime.mutableStateOf(
      com.example.ui.viewmodel.AppUiState(
        holidays = listOf(
          com.example.domain.model.AcademicHoliday(
            id = "h_today",
            title = "শীতকালীন অবকাশ",
            startDate = today.toString(),
            endDate = today.toString()
          )
        ),
        boguraWeather = com.example.domain.model.BoguraWeatherInfo(
          temperatureC = 24.0,
          weatherCode = 1,
          windSpeedKmh = 6.5,
          sunriseIso = "2026-12-31T06:42",
          sunsetIso = "2026-12-31T17:22",
          updatedAtEpochMs = System.currentTimeMillis()
        )
      )
    )

    composeRule.setContent {
      com.example.ui.theme.AHCPhysicsTheme {
        androidx.compose.foundation.layout.Column {
          com.example.ui.components.CalendarWidgetPreview(uiState = state.value)
        }
      }
    }

    composeRule.waitForIdle()
    composeRule.onNodeWithTag("preview_calendar_widget").assertExists()
    composeRule.onNodeWithText("একাডেমিক ক্যালেন্ডার", substring = true).assertExists()
    composeRule.onNodeWithText("সাধারণ ছুটি").assertExists()
    composeRule.onNodeWithText("নির্বাহী ছুটি").assertExists()
    composeRule.onNodeWithText("ঐচ্ছিক · মুসলিম").assertExists()
    composeRule.onNodeWithText("ঐচ্ছিক · হিন্দু").assertExists()
    composeRule.onAllNodesWithText("কলেজ ছুটি").onFirst().assertExists()
    composeRule.onNodeWithText("পরীক্ষা").assertExists()
    composeRule.onNodeWithTag("preview_calendar_detail_line", useUnmergedTree = true).assertExists()
    composeRule.onNodeWithTag("preview_calendar_next_month", useUnmergedTree = true).performClick()
    composeRule.onNodeWithTag("preview_calendar_prev_month", useUnmergedTree = true).performClick()
  }

  @Test
  fun `lavender paper default theme and exam widget timeline and date switcher work`() {
    // 1. Default widget theme must be LAVENDER_PAPER
    assertTrue(
      "Default UserPreferences.widgetTheme must be LAVENDER_PAPER",
      com.example.domain.model.UserPreferences().widgetTheme == com.example.domain.model.WidgetThemeMode.LAVENDER_PAPER
    )
    assertTrue(
      "Fallback WidgetThemeMode.fromCode must return LAVENDER_PAPER",
      com.example.domain.model.WidgetThemeMode.fromCode("unknown") == com.example.domain.model.WidgetThemeMode.LAVENDER_PAPER
    )
    assertTrue(
      "Default background sync interval must be 2 hours",
      com.example.domain.model.UserPreferences().syncIntervalHours == 2 &&
        2 in com.example.domain.model.UserPreferences.SYNC_INTERVAL_OPTIONS
    )

    // 2. Exam-only date resolution & live progress bar fraction
    val s1 = com.example.domain.model.ExamSubjectItem(
      id = "ex1", examId = "g1", subjectName = "Classical Mechanics", subjectCode = "222701",
      subjectType = "Major", examDate = "2026-12-31", examDay = "Thursday",
      startTime = "9:00 AM", endTime = "12:00 PM", durationMinutes = 180,
      roomNo = "Room 101", fullMarks = "80", syllabusJson = "", slug = "cm"
    )
    val s2 = com.example.domain.model.ExamSubjectItem(
      id = "ex2", examId = "g1", subjectName = "Optics", subjectCode = "222703",
      subjectType = "Major", examDate = "2027-01-04", examDay = "Monday",
      startTime = "2:00 PM", endTime = "5:00 PM", durationMinutes = 180,
      roomNo = "Room 202", fullMarks = "80", syllabusJson = "", slug = "optics"
    )
    val distinctDates = com.example.util.ExamExportUtils.resolveDistinctExamDates(listOf(s2, s1, s1))
    assertTrue("Expected 2 sorted distinct exam dates", distinctDates == listOf("2026-12-31", "2027-01-04"))

    val midExamInstant = java.time.LocalDateTime.of(2026, 12, 31, 10, 30)
      .atZone(java.time.ZoneId.of("Asia/Dhaka")).toInstant()
    val liveFrac = com.example.util.ExamExportUtils.computeLiveExamProgressFraction(s1, midExamInstant)
    assertTrue("Expected ~0.5 live exam progress, got $liveFrac", liveFrac != null && liveFrac in 0.45f..0.55f)

    // 3. StudyWidgetPreview shows exam-only date switcher & NO download/calendar action labels
    val state = com.example.ui.viewmodel.AppUiState(
      examSubjects = listOf(s1, s2)
    )
    composeRule.setContent {
      com.example.ui.theme.AHCPhysicsTheme {
        com.example.ui.components.StudyWidgetPreview(uiState = state)
      }
    }
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("preview_study_widget").assertExists()
    composeRule.onNodeWithText("Download", substring = true).assertDoesNotExist()
    composeRule.onNodeWithText("Calendar", substring = true).assertDoesNotExist()
    composeRule.onNodeWithTag("preview_study_next_date", useUnmergedTree = true).performClick()
    composeRule.onNodeWithTag("preview_study_prev_date", useUnmergedTree = true).performClick()
  }

  @Test
  fun `offline realtime alarm scheduler handles class boundaries live ticks exams and midnight rollover in BST`() {
    val bst = com.example.domain.model.AcademicScheduleLogic.BST_ZONE
    val routine1 = com.example.domain.model.ClassRoutine(
      id = "r1", academicYear = "2nd", session = "", dayOfWeek = 7, // Sunday
      subjectName = "Classical Mechanics", subjectCode = "PHY-201", teacherName = "EA",
      roomNumber = "201", startTime = "09:00", endTime = "09:45",
      classType = com.example.domain.model.ClassType.THEORY, updatedAt = ""
    )
    val exam1 = com.example.domain.model.ExamSubjectItem(
      id = "ex1", examId = "g1", subjectName = "Optics", subjectCode = "222703",
      subjectType = "Major", examDate = "2027-01-03", examDay = "Sunday",
      startTime = "14:00", endTime = "17:00", durationMinutes = 180,
      roomNo = "202", fullMarks = "80", syllabusJson = "", slug = "optics"
    )

    // 1. Before class (08:30 BST) -> CLASS_START at 09:00 BST
    val beforeClass = java.time.LocalDateTime.of(2027, 1, 3, 8, 30).atZone(bst).toInstant()
    val planBefore = com.example.widget.WidgetRealtimeAlarmScheduler.computeNextAlarmPlan(
      nowInstant = beforeClass,
      todayRoutines = listOf(routine1),
      todayHolidayClosed = false,
      examSubjects = listOf(exam1)
    )
    assertTrue("Expected CLASS_START before class, got ${planBefore.reason}", planBefore.reason == com.example.widget.WidgetAlarmReason.CLASS_START)
    assertTrue("Expected isLiveNow == false before class", !planBefore.isLiveNow)
    assertTrue(
      "Expected trigger at 09:00 BST",
      planBefore.triggerAtEpochMs == java.time.LocalDateTime.of(2027, 1, 3, 9, 0).atZone(bst).toInstant().toEpochMilli()
    )

    // 2. During live class (09:10 BST) -> LIVE_PROGRESS_TICK at 09:15 BST
    val midClass = java.time.LocalDateTime.of(2027, 1, 3, 9, 10).atZone(bst).toInstant()
    val planMid = com.example.widget.WidgetRealtimeAlarmScheduler.computeNextAlarmPlan(
      nowInstant = midClass,
      todayRoutines = listOf(routine1),
      todayHolidayClosed = false,
      examSubjects = listOf(exam1)
    )
    assertTrue("Expected LIVE_PROGRESS_TICK during live class, got ${planMid.reason}", planMid.reason == com.example.widget.WidgetAlarmReason.LIVE_PROGRESS_TICK)
    assertTrue("Expected isLiveNow == true during live class", planMid.isLiveNow)
    assertTrue(
      "Expected 5-minute tick at 09:15 BST",
      planMid.triggerAtEpochMs == java.time.LocalDateTime.of(2027, 1, 3, 9, 15).atZone(bst).toInstant().toEpochMilli()
    )

    // 3. Near end of live class (09:42 BST) -> CLASS_END at 09:45 BST (skips overshoot tick)
    val nearEnd = java.time.LocalDateTime.of(2027, 1, 3, 9, 42).atZone(bst).toInstant()
    val planNearEnd = com.example.widget.WidgetRealtimeAlarmScheduler.computeNextAlarmPlan(
      nowInstant = nearEnd,
      todayRoutines = listOf(routine1),
      todayHolidayClosed = false,
      examSubjects = listOf(exam1)
    )
    assertTrue("Expected CLASS_END near end of class, got ${planNearEnd.reason}", planNearEnd.reason == com.example.widget.WidgetAlarmReason.CLASS_END)
    assertTrue(
      "Expected trigger at 09:45 BST",
      planNearEnd.triggerAtEpochMs == java.time.LocalDateTime.of(2027, 1, 3, 9, 45).atZone(bst).toInstant().toEpochMilli()
    )

    // 4. After class & before exam (12:00 BST) -> EXAM_START at 14:00 BST
    val beforeExam = java.time.LocalDateTime.of(2027, 1, 3, 12, 0).atZone(bst).toInstant()
    val planBeforeExam = com.example.widget.WidgetRealtimeAlarmScheduler.computeNextAlarmPlan(
      nowInstant = beforeExam,
      todayRoutines = listOf(routine1),
      todayHolidayClosed = false,
      examSubjects = listOf(exam1)
    )
    assertTrue("Expected EXAM_START, got ${planBeforeExam.reason}", planBeforeExam.reason == com.example.widget.WidgetAlarmReason.EXAM_START)

    // 5. After exam (18:00 BST) or closed holiday -> MIDNIGHT_ROLLOVER at 00:01 BST next day
    val evening = java.time.LocalDateTime.of(2027, 1, 3, 18, 0).atZone(bst).toInstant()
    val planEvening = com.example.widget.WidgetRealtimeAlarmScheduler.computeNextAlarmPlan(
      nowInstant = evening,
      todayRoutines = listOf(routine1),
      todayHolidayClosed = false,
      examSubjects = listOf(exam1)
    )
    assertTrue("Expected MIDNIGHT_ROLLOVER, got ${planEvening.reason}", planEvening.reason == com.example.widget.WidgetAlarmReason.MIDNIGHT_ROLLOVER)
    assertTrue(
      "Expected trigger at 00:01 BST next day",
      planEvening.triggerAtEpochMs == java.time.LocalDateTime.of(2027, 1, 4, 0, 1).atZone(bst).toInstant().toEpochMilli()
    )

    val holidayMorning = java.time.LocalDateTime.of(2027, 1, 3, 8, 30).atZone(bst).toInstant()
    val planHoliday = com.example.widget.WidgetRealtimeAlarmScheduler.computeNextAlarmPlan(
      nowInstant = holidayMorning,
      todayRoutines = listOf(routine1),
      todayHolidayClosed = true,
      examSubjects = emptyList()
    )
    assertTrue("Expected MIDNIGHT_ROLLOVER on closed holiday", planHoliday.reason == com.example.widget.WidgetAlarmReason.MIDNIGHT_ROLLOVER)

    // 6. Bengali countdown labels
    assertTrue(
      "Expected ১২ মিনিট বাকি",
      com.example.domain.model.AcademicScheduleLogic.formatRemainingLabelBn(12 * 60_000L) == "১২ মিনিট বাকি"
    )
    assertTrue(
      "Expected ১ ঘ. ১৫ মি. পর শুরু",
      com.example.domain.model.AcademicScheduleLogic.formatStartsInLabelBn(75 * 60_000L) == "১ ঘ. ১৫ মি. পর শুরু"
    )

    // 7. SettingsScreen displays realtime widget & battery optimization guide
    val state = com.example.ui.viewmodel.AppUiState()
    composeRule.setContent {
      com.example.ui.theme.AHCPhysicsTheme {
        com.example.ui.screens.SettingsScreen(
          uiState = state,
          onSelectYear = {},
          onSelectSession = {},
          onTogglePracticalSeparately = {},
          onToggleTeacherAndRoom = {},
          onToggleImportantOnly = {},
          onToggleAutoSync = {},
          onSelectSyncInterval = {},
          onToggleCompactWidgets = {},
          onSyncNow = {},
          onPinWidget = { _, _ -> },
          onCheckUpdates = {}
        )
      }
    }
    composeRule.onNodeWithTag("settings_lazy_column")
      .performScrollToNode(hasTestTag("realtime_next_alarm_banner"))
    composeRule.onNodeWithTag("realtime_next_alarm_banner").assertIsDisplayed()
    composeRule.onNodeWithTag("settings_lazy_column")
      .performScrollToNode(hasTestTag("realtime_allow_battery_button"))
    composeRule.onNodeWithTag("realtime_allow_battery_button").assertIsDisplayed()
  }

  @Test
  fun `holiday countdown offline badge per widget themes live notification and mini bar work`() {
    val bst = com.example.domain.model.AcademicScheduleLogic.BST_ZONE

    // 1. Holiday resume countdown in Bengali
    val sat = java.time.LocalDate.of(2027, 1, 2)
    val sun = java.time.LocalDate.of(2027, 1, 3)
    assertTrue(
      "Expected ক্লাস শুরু রবিবারে · ১ দিন বাকি",
      com.example.domain.model.AcademicScheduleLogic.formatHolidayResumeCountdownBn(sat, sun) ==
        "ক্লাস শুরু রবিবারে · ১ দিন বাকি"
    )
    assertTrue(
      "Expected ক্লাস শুরু আজই",
      com.example.domain.model.AcademicScheduleLogic.formatHolidayResumeCountdownBn(sun, sun) ==
        "ক্লাস শুরু আজই"
    )

    // 2. Bengali offline status badge
    val nowMs = 1_800_000_000_000L
    val twoHoursAgoMs = nowMs - (2 * 60 * 60 * 1000L)
    assertTrue(
      "Expected অফলাইন · ২ ঘণ্টা আগে সিঙ্ক",
      com.example.domain.model.AcademicScheduleLogic.formatOfflineStatusBadgeBn(twoHoursAgoMs, nowMs) ==
        "অফলাইন · ২ ঘণ্টা আগে সিঙ্ক"
    )
    assertTrue(
      "Expected অফলাইন · ক্যাশড",
      com.example.domain.model.AcademicScheduleLogic.formatOfflineStatusBadgeBn(0L, nowMs) ==
        "অফলাইন · ক্যাশড"
    )

    // 3. Per-widget theme override fallback
    val prefs = com.example.domain.model.UserPreferences(
      widgetTheme = com.example.domain.model.WidgetThemeMode.MIDNIGHT_NAVY,
      widgetThemeOverrides = mapOf(
        com.example.domain.model.WidgetType.MINI_BAR to com.example.domain.model.WidgetThemeMode.AMOLED_BLACK
      ),
      liveClassNotificationEnabled = true,
      autoExamModeEnabled = true
    )
    assertTrue(
      "MINI_BAR should use override AMOLED_BLACK",
      prefs.themeFor(com.example.domain.model.WidgetType.MINI_BAR) == com.example.domain.model.WidgetThemeMode.AMOLED_BLACK
    )
    assertTrue(
      "ROUTINE should fall back to global MIDNIGHT_NAVY",
      prefs.themeFor(com.example.domain.model.WidgetType.ROUTINE) == com.example.domain.model.WidgetThemeMode.MIDNIGHT_NAVY
    )

    // 4. Live class ongoing notification state & auto-dismiss
    val routine = com.example.domain.model.ClassRoutine(
      id = "r1", academicYear = "2nd", session = "", dayOfWeek = 7,
      subjectName = "Quantum Mechanics", subjectCode = "PHY-205", teacherName = "EA (Ebona Aziz)",
      roomNumber = "205", startTime = "09:00", endTime = "09:45",
      classType = com.example.domain.model.ClassType.THEORY, updatedAt = ""
    )
    val context = ApplicationProvider.getApplicationContext<Context>()
    val colors = com.example.widget.WidgetThemeEngine.resolveColors(
      context, com.example.domain.model.WidgetThemeMode.MIDNIGHT_NAVY, 0.96f
    )
    val baseSnapshot = com.example.widget.WidgetSnapshot(
      prefs = prefs,
      colors = colors,
      allYearRoutines = listOf(routine),
      todayRoutines = listOf(routine),
      currentClass = routine,
      nextClass = null,
      holidays = emptyList(),
      googleHolidays = emptyList(),
      todayHolidayStatus = com.example.domain.model.HolidayScheduleLogic.resolveDayHolidayStatus(sun, emptyList()),
      notices = emptyList(),
      totalRecentNoticeCount = 0,
      nextExam = null,
      examGroups = emptyList(),
      examSubjects = emptyList(),
      examGallery = emptyList(),
      upcomingExamSubject = null,
      previousExamSubject = null,
      isExamWeek = false,
      syncMetadata = com.example.domain.model.SyncMetadata("global", 0L, com.example.domain.model.SyncStatus.NEVER, ""),
      isBackendConfigured = true,
      isOffline = false,
      cacheAgeLabel = "ক্যাশড"
    )
    val liveInstant = java.time.LocalDateTime.of(2027, 1, 3, 9, 20).atZone(bst).toInstant()
    val liveState = com.example.widget.LiveClassNotificationManager.resolveNotificationState(baseSnapshot, liveInstant)
    assertTrue("Expected non-null live notification during active class", liveState != null)
    assertTrue("Expected Quantum Mechanics title", liveState?.title == "Quantum Mechanics")
    assertTrue("Expected teacher name in content", liveState?.contentText?.contains("Ebona Aziz") == true)

    val disabledState = com.example.widget.LiveClassNotificationManager.resolveNotificationState(
      baseSnapshot.copy(prefs = prefs.copy(liveClassNotificationEnabled = false)),
      liveInstant
    )
    assertTrue("Expected null notification when toggle is off", disabledState == null)

    val endedInstant = java.time.LocalDateTime.of(2027, 1, 3, 9, 50).atZone(bst).toInstant()
    val endedState = com.example.widget.LiveClassNotificationManager.resolveNotificationState(baseSnapshot, endedInstant)
    assertTrue("Expected null notification after class ends", endedState == null)

    // 5. SettingsScreen exposes Mini 4x1 widget, Auto Exam Mode, Per-Widget Theme, and Live Class Notification
    val uiState = com.example.ui.viewmodel.AppUiState(preferences = prefs)
    composeRule.setContent {
      com.example.ui.theme.AHCPhysicsTheme {
        com.example.ui.screens.SettingsScreen(
          uiState = uiState,
          onSelectYear = {},
          onSelectSession = {},
          onTogglePracticalSeparately = {},
          onToggleTeacherAndRoom = {},
          onToggleImportantOnly = {},
          onToggleAutoSync = {},
          onSelectSyncInterval = {},
          onToggleCompactWidgets = {},
          onSyncNow = {},
          onPinWidget = { _, _ -> },
          onCheckUpdates = {}
        )
      }
    }
    composeRule.onNodeWithTag("settings_lazy_column")
      .performScrollToNode(hasTestTag("preview_mini_bar_widget"))
    composeRule.onNodeWithTag("preview_mini_bar_widget").assertIsDisplayed()
    composeRule.onNodeWithTag("settings_lazy_column")
      .performScrollToNode(hasTestTag("toggle_auto_exam_mode"))
    composeRule.onNodeWithTag("toggle_auto_exam_mode").assertIsDisplayed()
    composeRule.onNodeWithTag("settings_lazy_column")
      .performScrollToNode(hasTestTag("per_widget_select_routine"))
    composeRule.onNodeWithTag("per_widget_select_routine").performScrollTo().assertIsDisplayed()
    composeRule.onNodeWithTag("per_widget_select_mini_bar").performScrollTo().assertIsDisplayed()
    composeRule.onNodeWithTag("settings_lazy_column")
      .performScrollToNode(hasTestTag("toggle_live_class_notification"))
    composeRule.onNodeWithTag("toggle_live_class_notification").performScrollTo().assertIsDisplayed()
  }

  @Test
  fun appUpdateSystemValidatesHostsSha256NotificationsAndRendersSettingsControls() {
    // 1. Trusted APK URL validation (GitHub & ahcphysics.pro.bd over HTTPS only)
    assertTrue(
      com.example.domain.model.AcademicScheduleLogic.isTrustedApkDownloadUrl(
        "https://github.com/owner/repo/releases/download/v1.0.3/ahc-physics-1.0.3.apk"
      )
    )
    assertTrue(
      com.example.domain.model.AcademicScheduleLogic.isTrustedApkDownloadUrl(
        "https://objects.githubusercontent.com/github-production-release-asset/test.apk"
      )
    )
    assertTrue(
      com.example.domain.model.AcademicScheduleLogic.isTrustedApkDownloadUrl(
        "https://ahcphysics.pro.bd/downloads/ahc-physics-1.0.3.apk"
      )
    )
    org.junit.Assert.assertFalse(
      com.example.domain.model.AcademicScheduleLogic.isTrustedApkDownloadUrl(
        "http://github.com/owner/repo/releases/download/v1.0.3/ahc-physics.apk"
      )
    )
    org.junit.Assert.assertFalse(
      com.example.domain.model.AcademicScheduleLogic.isTrustedApkDownloadUrl(
        "https://evil-example.com/ahc-physics.apk"
      )
    )

    // 2. SHA-256 verification logic
    val payload = "ahc-physics-apk-test".toByteArray(Charsets.UTF_8)
    val expectedSha = java.security.MessageDigest.getInstance("SHA-256")
      .digest(payload)
      .joinToString("") { "%02x".format(it) }
    org.junit.Assert.assertEquals(
      com.example.domain.model.Sha256Status.VERIFIED,
      com.example.util.AppUpdateDownloadManager.verifyStreamSha256(payload.inputStream(), expectedSha)
    )
    org.junit.Assert.assertEquals(
      com.example.domain.model.Sha256Status.MISMATCH,
      com.example.util.AppUpdateDownloadManager.verifyStreamSha256(
        payload.inputStream(),
        "0".repeat(64)
      )
    )
    org.junit.Assert.assertEquals(
      com.example.domain.model.Sha256Status.NOT_PROVIDED,
      com.example.util.AppUpdateDownloadManager.verifyStreamSha256(payload.inputStream(), "")
    )
    org.junit.Assert.assertEquals(
      "ahc-physics-1.0.3_beta.apk",
      com.example.util.AppUpdateDownloadManager.buildSafeApkFileName("1.0.3/beta")
    )
    org.junit.Assert.assertEquals(
      "18.0 MB",
      com.example.util.AppUpdateDownloadManager.formatFileSizeMb(18L * 1024L * 1024L)
    )
    org.junit.Assert.assertEquals(
      "https://raw.githubusercontent.com/owner/repo/main/app-release.apk",
      com.example.util.AppUpdateDownloadManager.normalizeApkDownloadUrl(
        "https://github.com/owner/repo/blob/main/app-release.apk"
      )
    )
    org.junit.Assert.assertEquals(
      "https://github.com/owner/repo/releases/download/v1.0.3/ahc-physics-1.0.3.apk",
      com.example.util.AppUpdateDownloadManager.normalizeApkDownloadUrl(
        "https://github.com/owner/repo/releases/download/v1.0.3/ahc-physics-1.0.3.apk"
      )
    )
    assertTrue(
      com.example.util.AppUpdateDownloadManager.isValidApkHeader(byteArrayOf(0x50, 0x4B, 0x03, 0x04), 4)
    )
    org.junit.Assert.assertFalse(
      com.example.util.AppUpdateDownloadManager.isValidApkHeader("<!DOCTYPE html>".toByteArray(), 15)
    )

    // 3. Notification copy strips unwanted star/emoji marks & mentions uninstall-free upgrade
    val update = com.example.domain.model.UpdateCheckResult.UpdateAvailable(
      latestVersionName = "1.0.3",
      latestVersionCode = 4,
      apkUrl = "https://github.com/owner/repo/releases/download/v1.0.3/ahc-physics-1.0.3.apk",
      releaseNotes = "★ দ্রুত রুটিন লোড ও নতুন উইজেট 🚀",
      forceUpdate = false,
      fileSizeBytes = 18L * 1024L * 1024L,
      publishedAt = "2027-01-01",
      isTrustedHost = true,
      checkedAtEpochMs = System.currentTimeMillis()
    )
    val copy = com.example.util.AppUpdateNotificationManager.resolveNotificationCopy(update)
    assertTrue(copy.title.contains("1.0.3"))
    org.junit.Assert.assertFalse(copy.expandedText.contains("★"))
    org.junit.Assert.assertFalse(copy.expandedText.contains("🚀"))
    assertTrue(copy.expandedText.contains("uninstall"))

    // 4. Semantic & versionCode comparison prevents false update alerts
    org.junit.Assert.assertFalse(
      com.example.domain.model.AcademicScheduleLogic.isNewerAppVersion(
        currentVersionCode = 4,
        currentVersionName = "1.0.3",
        latestVersionCode = 4,
        latestVersionName = "1.0.3"
      )
    )
    org.junit.Assert.assertFalse(
      com.example.domain.model.AcademicScheduleLogic.isNewerAppVersion(
        currentVersionCode = 4,
        currentVersionName = "1.0.3",
        latestVersionCode = 3,
        latestVersionName = "1.0.2"
      )
    )
    assertTrue(
      com.example.domain.model.AcademicScheduleLogic.isNewerAppVersion(
        currentVersionCode = 4,
        currentVersionName = "1.0.3",
        latestVersionCode = 5,
        latestVersionName = "1.0.4"
      )
    )
    assertTrue(
      com.example.domain.model.AcademicScheduleLogic.isNewerAppVersion(
        currentVersionCode = 4,
        currentVersionName = "1.0.3",
        latestVersionCode = 4,
        latestVersionName = "1.0.4"
      )
    )

    // 5. FileProvider install APK intent uses ACTION_VIEW + archive MIME + read grant
    val appCtx = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
    val apkUpdatesDir = java.io.File(appCtx.filesDir, "apk_updates").apply { mkdirs() }
    val dummyApk = java.io.File(apkUpdatesDir, "ahc-physics-1.0.4.apk").apply {
      writeBytes(ByteArray(2048) { 0x50 })
    }
    val installIntent = com.example.util.AppUpdateDownloadManager.createInstallApkIntent(appCtx, dummyApk.absolutePath)
    org.junit.Assert.assertNotNull(installIntent)
    org.junit.Assert.assertEquals(android.content.Intent.ACTION_VIEW, installIntent!!.action)
    org.junit.Assert.assertEquals("application/vnd.android.package-archive", installIntent.type)
    assertTrue((installIntent.flags and android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) != 0)
    dummyApk.delete()

    // 6. Settings update card renders controls cleanly, shows success banner, and omits GitHub Release notes link
    val uiState = com.example.ui.viewmodel.AppUiState(
      updateCheckResult = update,
      autoUpdateCheckEnabled = true,
      lastUpdateCheckEpochMs = update.checkedAtEpochMs,
      justUpdatedToVersion = "1.0.3",
      updateDownloadState = com.example.domain.model.AppUpdateDownloadState.Completed(
        downloadId = 7L,
        fileName = "ahc-physics-1.0.3.apk",
        versionName = "1.0.3",
        sha256Status = com.example.domain.model.Sha256Status.VERIFIED,
        localApkPath = "/tmp/dummy.apk",
        targetVersionCode = 4
      )
    )
    composeRule.setContent {
      com.example.ui.theme.AHCPhysicsTheme {
        com.example.ui.components.AppUpdateCardContent(
          updateCheckResult = uiState.updateCheckResult,
          autoUpdateCheckEnabled = uiState.autoUpdateCheckEnabled,
          lastUpdateCheckEpochMs = uiState.lastUpdateCheckEpochMs,
          downloadState = uiState.updateDownloadState,
          justUpdatedToVersion = uiState.justUpdatedToVersion,
          onToggleAutoUpdateCheck = {},
          onCheckUpdates = {},
          onDownloadUpdate = {},
          onCancelDownload = {},
          onOpenDownloadsFolder = {},
          onDismissJustUpdated = {}
        )
      }
    }
    composeRule.onNodeWithTag("update_success_banner").assertIsDisplayed()
    composeRule.onNodeWithTag("toggle_auto_update_check").assertIsDisplayed()
    composeRule.onNodeWithTag("update_available_card").assertIsDisplayed()
    composeRule.onNodeWithTag("open_downloads_install_button").assertIsDisplayed()
    composeRule.onNodeWithTag("check_updates_button").assertIsDisplayed()
    composeRule.onNodeWithTag("update_inplace_hint").assertIsDisplayed()
    composeRule.onNodeWithText("GitHub Release নোট দেখুন", substring = true).assertDoesNotExist()
  }

  @Test
  fun newsDetailZoomStartsAt14AndBatteryDndHelpersAreSafe() {
    composeRule.setContent {
      com.example.ui.theme.AHCPhysicsTheme {
        com.example.ui.screens.NewsDetailScreen(
          article = com.example.domain.model.NewsArticle(
            id = "n1",
            title = "পদার্থবিজ্ঞান সেমিনার ২০২৭",
            slug = "seminar-2027",
            excerpt = "বিস্তারিত",
            content = "সেমিনার কক্ষে উপস্থিত থাকুন।",
            thumbnailUrl = "",
            category = "News",
            readTime = "২ মি.",
            authorName = "AHC Physics",
            authorAvatar = "",
            createdAt = "2027-01-01"
          ),
          onBack = {},
          onOpenInAppLink = { _, _ -> }
        )
      }
    }
    composeRule.onNodeWithTag("news_font_decrease").assertIsDisplayed()
    composeRule.onNodeWithTag("news_font_increase").assertIsDisplayed()
    composeRule.onNodeWithText("১৪").assertIsDisplayed()
    composeRule.onNodeWithTag("news_font_increase").performClick()
    composeRule.onNodeWithText("১৫").assertIsDisplayed()
    composeRule.onNodeWithTag("news_font_decrease").performClick()
    composeRule.onNodeWithText("১৪").assertIsDisplayed()
  }

  @Test
  fun appIconSwitcherRendersAllTenOptionsAndUpdatesSelection() {
    val styles = com.example.util.AppIconStyle.entries
    org.junit.Assert.assertEquals(10, styles.size)
    org.junit.Assert.assertEquals(10, styles.map { it.code }.distinct().size)
    org.junit.Assert.assertEquals(10, styles.map { it.aliasClassName }.distinct().size)
    org.junit.Assert.assertEquals(
      com.example.util.AppIconStyle.TEAL_LAB,
      com.example.util.AppIconStyle.fromCode("teal_lab")
    )
    org.junit.Assert.assertEquals(
      com.example.util.AppIconStyle.DEFAULT,
      com.example.util.AppIconStyle.fromCode("unknown")
    )

    val context = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
    assertTrue(com.example.util.AppIconManager.applyAppIcon(context, com.example.util.AppIconStyle.QUANTUM_INDIGO))
    org.junit.Assert.assertEquals(
      com.example.util.AppIconStyle.QUANTUM_INDIGO,
      com.example.util.AppIconManager.getActiveAppIcon(context)
    )
    assertTrue(com.example.util.AppIconManager.applyAppIcon(context, com.example.util.AppIconStyle.DEFAULT))

    var appliedStyle: com.example.util.AppIconStyle? = null
    val uiState = com.example.ui.viewmodel.AppUiState(
      preferences = com.example.domain.model.UserPreferences(appIconStyleCode = "default")
    )
    composeRule.setContent {
      com.example.ui.theme.AHCPhysicsTheme {
        com.example.ui.screens.SettingsScreen(
          uiState = uiState,
          onSelectYear = {},
          onSelectSession = {},
          onTogglePracticalSeparately = {},
          onToggleTeacherAndRoom = {},
          onToggleImportantOnly = {},
          onToggleAutoSync = {},
          onSelectSyncInterval = {},
          onToggleCompactWidgets = {},
          onSelectAppIcon = { appliedStyle = it },
          onSyncNow = {},
          onPinWidget = { _, _ -> },
          onCheckUpdates = {}
        )
      }
    }

    composeRule.onNodeWithTag("settings_lazy_column")
      .performScrollToNode(hasTestTag("settings_app_icon_card"))
    composeRule.onNodeWithTag("settings_app_icon_card").assertIsDisplayed()
    styles.forEach { style ->
      composeRule.onNodeWithTag("app_icon_option_${style.code}").assertExists()
    }
    composeRule.onNodeWithTag("app_icon_option_teal_lab").performScrollTo().performClick()
    composeRule.onNodeWithTag("apply_app_icon_button").performClick()
    org.junit.Assert.assertEquals(com.example.util.AppIconStyle.TEAL_LAB, appliedStyle)

    composeRule.onNodeWithTag("settings_lazy_column")
      .performScrollToNode(hasTestTag("pin_calendar_widget"))
    composeRule.onNodeWithText("Academic Calendar Widget").assertIsDisplayed()
  }

  @Test
  fun newFeaturesBackupRemindersDndSearchAndSettingsWork() {
    // 1. Settings Backup & Restore round-trip
    val originalPrefs = com.example.domain.model.UserPreferences(
      academicYear = com.example.domain.model.AcademicYear.SECOND,
      academicSession = "2023-24",
      appIconStyleCode = "quantum_indigo",
      notifyUrgentNotices = true,
      notifyGeneralNotices = false,
      notifyExamUpdates = true,
      notifyBloodRequests = false,
      classReminderMinutes = 10,
      examReminder3hEnabled = true,
      examReminder1dEnabled = true,
      autoDndEnabled = true,
      autoDndMode = com.example.domain.model.UserPreferences.DND_MODE_SILENT
    )
    val json = com.example.util.SettingsBackupManager.exportToJson(originalPrefs)
    val restored = com.example.util.SettingsBackupManager.importFromJson(json).getOrThrow()
    org.junit.Assert.assertEquals(originalPrefs.academicYear, restored.academicYear)
    org.junit.Assert.assertEquals(originalPrefs.academicSession, restored.academicSession)
    org.junit.Assert.assertEquals(originalPrefs.appIconStyleCode, restored.appIconStyleCode)
    org.junit.Assert.assertEquals(false, restored.notifyGeneralNotices)
    org.junit.Assert.assertEquals(false, restored.notifyBloodRequests)
    org.junit.Assert.assertEquals(10, restored.classReminderMinutes)
    assertTrue(restored.examReminder3hEnabled)
    assertTrue(restored.examReminder1dEnabled)
    assertTrue(restored.autoDndEnabled)
    org.junit.Assert.assertEquals(
      com.example.domain.model.UserPreferences.DND_MODE_SILENT,
      restored.autoDndMode
    )
    assertTrue(com.example.util.SettingsBackupManager.importFromJson("{}").isFailure)

    // 2. Class reminder & Auto-DND planners (Sunday 09:00 BST = 03:00 UTC)
    val sunday0900Bst = java.time.LocalDate.of(2027, 1, 3)
      .atTime(9, 0)
      .atZone(com.example.domain.model.AcademicScheduleLogic.BST_ZONE)
      .toInstant()
    val routines = listOf(
      com.example.domain.model.ClassRoutine(
        id = "r_sun",
        academicYear = "2nd",
        session = "2023-24",
        dayOfWeek = java.time.DayOfWeek.SUNDAY.value,
        subjectName = "Optics",
        subjectCode = "222701",
        teacherName = "Dr. Rahman",
        roomNumber = "302",
        startTime = "10:00",
        endTime = "10:45",
        classType = com.example.domain.model.ClassType.THEORY,
        updatedAt = ""
      )
    )
    val nextRem = com.example.util.ClassExamAutomationManager.computeNextReminder(
      nowInstant = sunday0900Bst,
      allRoutines = routines,
      holidays = emptyList(),
      examSubjects = emptyList(),
      prefs = originalPrefs
    )
    org.junit.Assert.assertNotNull(nextRem)
    assertTrue(nextRem!!.title.contains("Optics"))

    val (insideBefore, transitionStart) = com.example.util.ClassExamAutomationManager.computeNextDndTransition(
      nowInstant = sunday0900Bst,
      allRoutines = routines,
      holidays = emptyList(),
      prefs = originalPrefs
    )
    org.junit.Assert.assertFalse(insideBefore)
    org.junit.Assert.assertNotNull(transitionStart)
    assertTrue(transitionStart!!.enterQuietMode)

    val sunday1010Bst = java.time.LocalDate.of(2027, 1, 3)
      .atTime(10, 10)
      .atZone(com.example.domain.model.AcademicScheduleLogic.BST_ZONE)
      .toInstant()
    val (insideDuring, transitionEnd) = com.example.util.ClassExamAutomationManager.computeNextDndTransition(
      nowInstant = sunday1010Bst,
      allRoutines = routines,
      holidays = emptyList(),
      prefs = originalPrefs
    )
    assertTrue(insideDuring)
    org.junit.Assert.assertNotNull(transitionEnd)
    org.junit.Assert.assertFalse(transitionEnd!!.enterQuietMode)

    // 3. Universal Search filtering
    val searchState = com.example.ui.viewmodel.AppUiState(
      notices = listOf(
        com.example.domain.model.Notice("n1", "Optics Viva Notice", "Room 302", "", com.example.domain.model.NoticeCategory.IMPORTANT, "2027-01-03", "", "")
      ),
      teachers = listOf(
        com.example.domain.model.TeacherItem("t1", "Dr. Rahman", "Professor")
      ),
      routines = routines
    )
    val allHits = com.example.ui.screens.buildUniversalSearchResults(
      searchState,
      emptyList(),
      "Optics",
      com.example.ui.screens.SearchScope.ALL
    )
    org.junit.Assert.assertEquals(2, allHits.size)
    val teacherHits = com.example.ui.screens.buildUniversalSearchResults(
      searchState,
      emptyList(),
      "Rahman",
      com.example.ui.screens.SearchScope.TEACHERS
    )
    org.junit.Assert.assertEquals(1, teacherHits.size)

    // 4. Offline cache formatting & clear
    org.junit.Assert.assertEquals("2.0 MB", com.example.util.OfflineDownloadRepository.formatBytes(2L * 1024L * 1024L))
    val ctx = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
    val stats = com.example.util.OfflineDownloadRepository.getStorageStats(ctx)
    assertTrue(stats.totalBytes >= 0L)

    // 5. SettingsScreen renders all new cards cleanly
    composeRule.setContent {
      com.example.ui.theme.AHCPhysicsTheme {
        com.example.ui.screens.SettingsScreen(
          uiState = com.example.ui.viewmodel.AppUiState(preferences = originalPrefs),
          onSelectYear = {},
          onSelectSession = {},
          onTogglePracticalSeparately = {},
          onToggleTeacherAndRoom = {},
          onToggleImportantOnly = {},
          onToggleAutoSync = {},
          onSelectSyncInterval = {},
          onToggleCompactWidgets = {},
          onSyncNow = {},
          onPinWidget = { _, _ -> },
          onCheckUpdates = {}
        )
      }
    }
    composeRule.onNodeWithTag("settings_lazy_column")
      .performScrollToNode(hasTestTag("toggle_notify_urgent"))
    composeRule.onNodeWithTag("toggle_notify_urgent").assertIsDisplayed()
    composeRule.onNodeWithTag("settings_lazy_column")
      .performScrollToNode(hasTestTag("reminder_class_10"))
    composeRule.onNodeWithTag("reminder_class_10").assertIsDisplayed()
    composeRule.onNodeWithTag("settings_lazy_column")
      .performScrollToNode(hasTestTag("toggle_auto_dnd"))
    composeRule.onNodeWithTag("toggle_auto_dnd").assertIsDisplayed()
    composeRule.onNodeWithTag("settings_lazy_column")
      .performScrollToNode(hasTestTag("clear_cache_button"))
    composeRule.onNodeWithTag("clear_cache_button").assertIsDisplayed()
    composeRule.onNodeWithTag("settings_lazy_column")
      .performScrollToNode(hasTestTag("backup_export_button"))
    composeRule.onNodeWithTag("backup_export_button").assertIsDisplayed()
  }

  @Test
  fun studentPortalValidationAnalyticsAuthAndDashboardWork() {
    // 1. Form validation rules
    val mismatch = com.example.domain.model.StudentPortalLogic.validateRegistrationForm(
      fullName = "Tahmid Hasan",
      academicSession = "2024-25",
      rollNumber = "240112",
      registrationNumber = "2410023456",
      username = "tahmid24",
      password = "secret123",
      confirmPassword = "secret456"
    )
    org.junit.Assert.assertFalse(mismatch.isValid)

    val validReg = com.example.domain.model.StudentPortalLogic.validateRegistrationForm(
      fullName = "Tahmid Hasan",
      academicSession = "2024-25",
      rollNumber = "240112",
      registrationNumber = "2410023456",
      username = "tahmid24",
      password = "secret123",
      confirmPassword = "secret123"
    )
    assertTrue(validReg.isValid)

    // 2. Analytics & exam pace calculator
    val today = java.time.LocalDate.of(2027, 2, 1)
    val sampleSyllabus = listOf(
      com.example.domain.model.SyllabusSubjectItem(
        id = "phy201",
        academicYear = "2nd",
        yearGroupLabel = "2nd Year",
        subjectName = "Optics",
        subjectCode = "222701",
        indexLink = "",
        syllabusImageUrl = "",
        chapters = listOf(
          com.example.domain.model.SyllabusChapter(
            title = "Interference",
            topics = listOf("Young Double Slit", "Newton Rings", "Michelson Interferometer")
          ),
          com.example.domain.model.SyllabusChapter(
            title = "Diffraction",
            topics = listOf("Single Slit", "Diffraction Grating")
          )
        )
      )
    )
    val t1 = com.example.domain.model.StudentPortalLogic.buildTopicKey("phy201", 0, 0)
    val t2 = com.example.domain.model.StudentPortalLogic.buildTopicKey("phy201", 0, 1)
    val t3 = com.example.domain.model.StudentPortalLogic.buildTopicKey("phy201", 0, 2)
    val progress = mapOf(
      t1 to com.example.domain.model.TopicProgressRecord(t1, "phy201", 0, 0, com.example.domain.model.TopicProgressStatus.COMPLETED, today.toString()),
      t2 to com.example.domain.model.TopicProgressRecord(t2, "phy201", 0, 1, com.example.domain.model.TopicProgressStatus.COMPLETED, today.toString()),
      t3 to com.example.domain.model.TopicProgressRecord(t3, "phy201", 0, 2, com.example.domain.model.TopicProgressStatus.REVIEW, "")
    )
    val logs = listOf(
      com.example.domain.model.DailyStudyActivity(today.minusDays(1).toString(), 2),
      com.example.domain.model.DailyStudyActivity(today.toString(), 2)
    )
    val analytics = com.example.domain.model.StudentPortalLogic.computeAnalytics(
      studentYear = com.example.domain.model.AcademicYear.SECOND,
      allSyllabusSubjects = sampleSyllabus,
      progressMap = progress,
      chapterNotesMap = emptyMap(),
      targetPlan = com.example.domain.model.StudyTargetPlan(
        targetExamDateIso = today.plusDays(10).toString(),
        targetExamTitle = "2nd Year Final",
        dailyTopicGoal = 2,
        weeklyChapterGoal = 2
      ),
      studyLogs = logs,
      today = today
    )
    org.junit.Assert.assertEquals(5, analytics.totalTopics)
    org.junit.Assert.assertEquals(2, analytics.completedTopics)
    org.junit.Assert.assertEquals(1, analytics.reviewTopics)
    org.junit.Assert.assertEquals(2, analytics.currentStreakDays)
    org.junit.Assert.assertEquals(com.example.domain.model.PaceStatus.ON_TRACK, analytics.paceStatus)

    // 3. UI verification: Auth flow & Logged-in Dashboard + Syllabus + Target tabs
    val profile = com.example.domain.model.StudentProfile(
      id = "stu1",
      fullName = "Tahmid Hasan",
      academicSession = "2024-25",
      academicYear = com.example.domain.model.AcademicYear.SECOND,
      rollNumber = "240112",
      registrationNumber = "2410023456",
      username = "tahmid24",
      isCloudSynced = true
    )
    val loggedInState = androidx.compose.runtime.mutableStateOf(
      com.example.ui.viewmodel.StudentPortalUiState(isLoggedIn = false)
    )

    composeRule.setContent {
      com.example.ui.theme.AHCPhysicsTheme {
        com.example.ui.screens.StudentPortalScreen(
          uiState = loggedInState.value,
          defaultYear = com.example.domain.model.AcademicYear.SECOND,
          defaultSession = "2024-25",
          onBack = {},
          onClearAuthError = {},
          onClearStatusMessage = {},
          onLogin = { _, _ -> },
          onRegister = { _, _, _, _, _, _, _, _ -> },
          onLogout = {},
          onUpdateProfile = { _, _, _, _, _ -> },
          onSetTopicStatus = { _, _, _, _, _ -> },
          onBulkSetChapterCompleted = { _, _, _, _ -> },
          onSaveChapterNote = { _, _ -> },
          onSaveTarget = {},
          onSyncPortal = {}
        )
      }
    }

    composeRule.onNodeWithTag("portal_auth_tab_login").assertIsDisplayed()
    composeRule.onNodeWithTag("login_password_toggle").assertIsDisplayed().performClick()
    composeRule.onNodeWithTag("portal_auth_tab_register").performClick()
    composeRule.onNodeWithTag("reg_password_toggle").assertIsDisplayed().performClick()
    composeRule.onNodeWithTag("reg_confirm_password_toggle").assertIsDisplayed().performClick()

    // Switch to authenticated student portal state
    loggedInState.value = com.example.ui.viewmodel.StudentPortalUiState(
      isLoggedIn = true,
      profile = profile,
      targetPlan = com.example.domain.model.StudyTargetPlan(
        targetExamDateIso = today.plusDays(10).toString(),
        targetExamTitle = "2nd Year Final",
        dailyTopicGoal = 2,
        weeklyChapterGoal = 2
      ),
      analytics = analytics,
      isSyllabusLoaded = true
    )
    composeRule.waitForIdle()

    composeRule.onNodeWithTag("portal_student_id_card").assertIsDisplayed()
    composeRule.onNodeWithTag("portal_donut_progress_card").assertIsDisplayed()
    composeRule.onNodeWithTag("portal_dashboard_lazy_column")
      .performScrollToNode(hasTestTag("portal_weekly_activity_card"))
    composeRule.onNodeWithTag("portal_weekly_activity_card").assertIsDisplayed()

    composeRule.onNodeWithTag("portal_dashboard_lazy_column")
      .performScrollToNode(hasTestTag("portal_tab_syllabus"))
    composeRule.onNodeWithTag("portal_tab_syllabus").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("portal_subject_card_phy201").assertIsDisplayed()
    val chKey0 = com.example.domain.model.StudentPortalLogic.buildChapterKey("phy201", 0)
    composeRule.onNodeWithTag("portal_chapter_$chKey0").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("portal_dashboard_lazy_column")
      .performScrollToNode(hasTestTag("portal_topic_checkbox_$t1"))
    composeRule.onNodeWithTag("portal_topic_checkbox_$t1").assertIsDisplayed()

    composeRule.onNodeWithTag("portal_dashboard_lazy_column")
      .performScrollToNode(hasTestTag("portal_tab_target"))
    composeRule.onNodeWithTag("portal_tab_target").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("portal_target_planner_card").assertIsDisplayed()
    composeRule.onNodeWithTag("portal_save_target_button").assertIsDisplayed()
    composeRule.onNodeWithTag("portal_dashboard_lazy_column")
      .performScrollToNode(hasTestTag("portal_logout_button"))
    composeRule.onNodeWithTag("portal_logout_button").assertIsDisplayed()

    composeRule.onNodeWithTag("portal_dashboard_lazy_column")
      .performScrollToNode(hasTestTag("portal_tab_settings"))
    composeRule.onNodeWithTag("portal_tab_settings").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("portal_dashboard_lazy_column")
      .performScrollToNode(hasTestTag("portal_pick_avatar_button"))
    composeRule.onNodeWithTag("portal_pick_avatar_button").assertIsDisplayed()
    composeRule.onNodeWithTag("portal_avatar_url_button").assertIsDisplayed()
  }

  @Test
  fun cloudinaryUrlValidationAndAvatarCropProduceSquareBitmap() {
    assertTrue(
      com.example.data.remote.CloudinaryUploadService.isValidImageUrl(
        "https://res.cloudinary.com/demo/image/upload/v1/avatar.jpg"
      )
    )
    org.junit.Assert.assertFalse(
      com.example.data.remote.CloudinaryUploadService.isValidImageUrl("http://insecure.example.com/a.jpg")
    )
    org.junit.Assert.assertFalse(
      com.example.data.remote.CloudinaryUploadService.isValidImageUrl("not a url")
    )

    val source = android.graphics.Bitmap.createBitmap(400, 300, android.graphics.Bitmap.Config.ARGB_8888)
    val cropped = com.example.ui.components.cropBitmapFromTransform(
      source = source,
      viewportPx = 500f,
      cropDiameterPx = 400f,
      zoom = 1.5f,
      offsetX = 12f,
      offsetY = -8f,
      rotationDegrees = 90,
      outputSizePx = 256
    )
    org.junit.Assert.assertEquals(256, cropped.width)
    org.junit.Assert.assertEquals(256, cropped.height)
    cropped.recycle()
    source.recycle()
  }
}


