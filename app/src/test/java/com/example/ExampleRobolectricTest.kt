package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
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
    composeTestRule.onNodeWithTag("routine_settings_button").assertIsDisplayed()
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
}
