package com.example.data.remote

import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Url

interface SupabaseApiService {

    @GET(SupabaseSchemaConfig.TABLE_CLASS_ROUTINE)
    suspend fun fetchClassRoutine(
        @Query("select") select: String = "id,year_group,day_name,start_time,end_time,subject_name,teacher_name,teacher_image_url",
        @Query("order") order: String = "id.asc",
        @Query("limit") limit: Int = SupabaseSchemaConfig.LIMIT_ROUTINE
    ): List<ClassRoutineRowDto>

    @GET(SupabaseSchemaConfig.TABLE_NOTICES)
    suspend fun fetchNotices(
        @Query("select") select: String = "id,title,description,date,download_link,slug,display_order,created_at",
        @Query("order") order: String = "created_at.desc",
        @Query("limit") limit: Int = SupabaseSchemaConfig.LIMIT_NOTICES
    ): List<NoticeRowDto>

    @GET(SupabaseSchemaConfig.TABLE_NEWS)
    suspend fun fetchPublishedNews(
        @Query("select") select: String = "id,title,slug,excerpt,content,thumbnail_url,category,status,read_time,author_name,author_avatar,created_at",
        @Query("status") status: String = "eq.published",
        @Query("order") order: String = "created_at.desc",
        @Query("limit") limit: Int = SupabaseSchemaConfig.LIMIT_NEWS
    ): List<NewsRowDto>

    @GET(SupabaseSchemaConfig.TABLE_NOTES)
    suspend fun fetchNotes(
        @Query("select") select: String = "id,title,description,date,download_link,slug,display_order,created_at",
        @Query("order") order: String = "created_at.desc",
        @Query("limit") limit: Int = SupabaseSchemaConfig.LIMIT_NOTES
    ): List<NoteRowDto>

    @GET(SupabaseSchemaConfig.TABLE_EXAMS)
    suspend fun fetchExams(
        @Query("select") select: String = "id,exam_name,slug,status,image_url,description,created_at",
        @Query("order") order: String = "created_at.desc",
        @Query("limit") limit: Int = SupabaseSchemaConfig.LIMIT_EXAMS
    ): List<ExamRowDto>

    @GET(SupabaseSchemaConfig.TABLE_EXAM_SUBJECTS)
    suspend fun fetchExamSubjects(
        @Query("select") select: String = "id,exam_id,subject_name,subject_code,subject_type,exam_date,exam_day,start_time,end_time,duration_minutes,room_no,full_marks,syllabus,slug,display_order",
        @Query("order") order: String = "exam_date.asc",
        @Query("limit") limit: Int = SupabaseSchemaConfig.LIMIT_EXAM_SUBJECTS
    ): List<ExamSubjectRowDto>

    @GET(SupabaseSchemaConfig.TABLE_EXAM_GALLERY)
    suspend fun fetchExamGallery(
        @Query("select") select: String = "id,exam_id,title,image_url,created_at",
        @Query("order") order: String = "created_at.desc",
        @Query("limit") limit: Int = SupabaseSchemaConfig.LIMIT_EXAM_GALLERY
    ): List<ExamGalleryRowDto>

    @GET(SupabaseSchemaConfig.TABLE_SYLLABUS_SUBJECTS)
    suspend fun fetchSyllabusSubjects(
        @Query("select") select: String = "id,year_group,subject_name,index_link,syllabus_image_url,chapters_data",
        @Query("order") order: String = "id.asc",
        @Query("limit") limit: Int = SupabaseSchemaConfig.LIMIT_SYLLABUS_SUBJECTS
    ): List<SyllabusSubjectRowDto>

    @GET(SupabaseSchemaConfig.TABLE_TEACHERS)
    suspend fun fetchTeachers(
        @Query("select") select: String = "id,name,designation,image_url,mobile,facebook_link,education,slug,display_order,created_at",
        @Query("order") order: String = "display_order.asc,created_at.desc",
        @Query("limit") limit: Int = SupabaseSchemaConfig.LIMIT_TEACHERS
    ): List<TeacherRowDto>

    @GET(SupabaseSchemaConfig.TABLE_STAFF)
    suspend fun fetchStaff(
        @Query("select") select: String = "id,name,designation,image_url,mobile,facebook_link,slug,display_order,created_at",
        @Query("order") order: String = "display_order.asc,created_at.desc",
        @Query("limit") limit: Int = SupabaseSchemaConfig.LIMIT_STAFF
    ): List<StaffRowDto>

    @GET(SupabaseSchemaConfig.TABLE_BOOK_IMAGES)
    suspend fun fetchBookImages(
        @Query("select") select: String = "id,year_group,title,image_url,display_order,created_at",
        @Query("order") order: String = "display_order.asc,created_at.asc",
        @Query("limit") limit: Int = SupabaseSchemaConfig.LIMIT_BOOK_IMAGES
    ): List<BookImageRowDto>

    @GET(SupabaseSchemaConfig.TABLE_SUBJECTS)
    suspend fun fetchSubjects(
        @Query("select") select: String = "id,year_group,year,subject_name,subject_code,marks,credits,attendance_required,final_exam_marks,final_exam_duration,final_exam_questions,continuous_marks,assignment_marks,attendance_marks,incourse_marks,display_order,created_at",
        @Query("order") order: String = "display_order.asc,created_at.asc",
        @Query("limit") limit: Int = SupabaseSchemaConfig.LIMIT_SUBJECTS
    ): List<SubjectRowDto>

    @GET(SupabaseSchemaConfig.TABLE_SCROLLING_TEXTS)
    suspend fun fetchScrollingTexts(
        @Query("select") select: String = "id,text,link,created_at",
        @Query("order") order: String = "created_at.desc",
        @Query("limit") limit: Int = SupabaseSchemaConfig.LIMIT_SCROLLING_TEXTS
    ): List<ScrollingTextRowDto>

    @GET(SupabaseSchemaConfig.TABLE_IMAGE_SLIDES)
    suspend fun fetchImageSlides(
        @Query("select") select: String = "id,image_url,title,display_order,video_url,created_at",
        @Query("order") order: String = "display_order.asc,id.asc",
        @Query("limit") limit: Int = SupabaseSchemaConfig.LIMIT_IMAGE_SLIDES
    ): List<ImageSlideRowDto>

    @GET(SupabaseSchemaConfig.TABLE_HOLIDAYS)
    suspend fun fetchHolidays(
        @Query("select") select: String = "id,title,start_date,end_date,start_time,end_time",
        @Query("order") order: String = "start_date.asc",
        @Query("limit") limit: Int = SupabaseSchemaConfig.LIMIT_HOLIDAYS
    ): List<HolidayRowDto>

    @GET(SupabaseSchemaConfig.TABLE_SITE_SETTINGS)
    suspend fun fetchSiteSetting(
        @Query("select") select: String = "key,value",
        @Query("key") keyFilter: String
    ): List<SiteSettingRowDto>

    @GET(SupabaseSchemaConfig.TABLE_QUESTION_SESSIONS)
    suspend fun fetchQuestionSessions(
        @Query("select") select: String = "id,name,slug,department,description,cover_image,display_order,created_at",
        @Query("order") order: String = "display_order.asc",
        @Query("limit") limit: Int = SupabaseSchemaConfig.LIMIT_QUESTION_SESSIONS
    ): List<QuestionSessionRowDto>

    @GET(SupabaseSchemaConfig.TABLE_QUESTION_PAPERS)
    suspend fun fetchQuestionPapers(
        @Query("select") select: String = "id,session_id,year,exam_type,subject_id,subject_name,subject_code,exam_date,image_urls,pdf_url,created_at,updated_at",
        @Query("order") order: String = "exam_date.asc.nullslast,created_at.asc",
        @Query("limit") limit: Int = SupabaseSchemaConfig.LIMIT_QUESTION_PAPERS
    ): List<QuestionPaperRowDto>

    @GET(SupabaseSchemaConfig.TABLE_QUESTION_PAPER_SUBJECTS)
    suspend fun fetchQuestionPaperSubjects(
        @Query("select") select: String = "id,subject_name,subject_code,year,year_group,marks,credits,created_at",
        @Query("order") order: String = "id.asc",
        @Query("limit") limit: Int = SupabaseSchemaConfig.LIMIT_QUESTION_PAPER_SUBJECTS
    ): List<QuestionPaperSubjectRowDto>

    @GET(SupabaseSchemaConfig.TABLE_QUESTION_EXCLUDED_SUBJECTS)
    suspend fun fetchQuestionExcludedSubjects(
        @Query("select") select: String = "id,session_id,session_slug,year,exam_type,subject_id,subject_code,subject_name,created_at",
        @Query("limit") limit: Int = SupabaseSchemaConfig.LIMIT_QUESTION_EXCLUDED
    ): List<QuestionExcludedSubjectRowDto>

    @GET(SupabaseSchemaConfig.TABLE_CAMPUS_LOCATIONS)
    suspend fun fetchCampusLocations(
        @Query("select") select: String = "id,name,category,latitude,longitude,description,icon_name,order_index",
        @Query("order") order: String = "order_index.asc",
        @Query("limit") limit: Int = SupabaseSchemaConfig.LIMIT_CAMPUS_LOCATIONS
    ): List<CampusLocationRowDto>

    @GET(SupabaseSchemaConfig.TABLE_LEADERSHIP)
    suspend fun fetchLeadership(
        @Query("select") select: String = "id,name,designation,image_url,phone,facebook_link,message,video_url",
        @Query("order") order: String = "id.asc",
        @Query("limit") limit: Int = SupabaseSchemaConfig.LIMIT_LEADERSHIP
    ): List<LeadershipRowDto>

    @GET(SupabaseSchemaConfig.TABLE_PHYSICS_QUOTES)
    suspend fun fetchPhysicsQuotes(
        @Query("select") select: String = "id,quote_text,quote_text_bn,author_name,author_image_url,created_at",
        @Query("order") order: String = "created_at.asc",
        @Query("limit") limit: Int = SupabaseSchemaConfig.LIMIT_PHYSICS_QUOTES
    ): List<PhysicsQuoteRowDto>

    @GET(SupabaseSchemaConfig.TABLE_STUDENTS)
    suspend fun fetchBloodDonors(
        @Query("select") select: String = "id,roll,name,session,current_year,mobile,blood_group,availability_status,image_url,address_present,address_perm,last_donation_date,total_donations,willing_to_donate,hide_phone",
        @Query("limit") limit: Int = SupabaseSchemaConfig.LIMIT_STUDENTS
    ): List<StudentDonorRowDto>

    @GET(SupabaseSchemaConfig.TABLE_STUDENTS)
    suspend fun fetchBloodDonorsBasic(
        @Query("select") select: String = "id,roll,name,session,current_year,mobile,blood_group,image_url,address_present,address_perm,last_donation_date,total_donations,willing_to_donate,hide_phone",
        @Query("limit") limit: Int = SupabaseSchemaConfig.LIMIT_STUDENTS
    ): List<StudentDonorRowDto>

    @GET(SupabaseSchemaConfig.TABLE_BLOOD_BANNER_SLIDES)
    suspend fun fetchBloodBannerSlides(
        @Query("select") select: String = "id,image_url,title,created_at",
        @Query("order") order: String = "created_at.desc",
        @Query("limit") limit: Int = SupabaseSchemaConfig.LIMIT_BLOOD_SLIDES
    ): List<BloodBannerSlideRowDto>

    @GET(SupabaseSchemaConfig.TABLE_BLOOD_CAMPAIGNS)
    suspend fun fetchBloodCampaigns(
        @Query("select") select: String = "id,title,start_date,end_date,is_active,description,prize_images,created_at",
        @Query("order") order: String = "created_at.desc",
        @Query("limit") limit: Int = SupabaseSchemaConfig.LIMIT_BLOOD_CAMPAIGNS
    ): List<BloodCampaignRowDto>

    @GET(SupabaseSchemaConfig.TABLE_BLOOD_DONATIONS)
    suspend fun fetchBloodDonations(
        @Query("select") select: String = "id,student_roll,student_name,student_session,donation_date,location,status,campaign_id,created_at",
        @Query("order") order: String = "created_at.desc",
        @Query("limit") limit: Int = SupabaseSchemaConfig.LIMIT_BLOOD_DONATIONS
    ): List<BloodDonationRowDto>

    // App-only Student Portal RPCs (bd_* isolated Supabase functions)
    @POST("rpc/bd_register_student")
    suspend fun bdRegisterStudent(@Body body: BdRegisterRequestDto): Response<ResponseBody>

    @POST("rpc/bd_login_student")
    suspend fun bdLoginStudent(@Body body: BdLoginRequestDto): Response<ResponseBody>

    @POST("rpc/bd_logout_student")
    suspend fun bdLogoutStudent(@Body body: BdSessionTokenRequestDto): Response<ResponseBody>

    @POST("rpc/bd_update_student_profile")
    suspend fun bdUpdateStudentProfile(@Body body: BdUpdateProfileRequestDto): Response<ResponseBody>

    @POST("rpc/bd_fetch_student_portal_data")
    suspend fun bdFetchStudentPortalData(@Body body: BdSessionTokenRequestDto): Response<ResponseBody>

    @POST("rpc/bd_sync_student_portal_data")
    suspend fun bdSyncStudentPortalData(@Body body: RequestBody): Response<ResponseBody>
}

interface UpdateCheckApiService {
    @GET
    suspend fun fetchManifest(@Url url: String): AppUpdateManifestDto
}

interface WeatherApiService {
    @GET
    suspend fun fetchBoguraWeather(@Url url: String = AppEndpoints.BOGURA_WEATHER_URL): OpenMeteoResponseDto
}

interface GoogleCalendarApiService {
    @GET("calendar/v3/calendars/{calendarId}/events")
    suspend fun fetchPublicHolidays(
        @Path("calendarId") calendarId: String = AppEndpoints.GOOGLE_CALENDAR_BD_ID,
        @Query("key") apiKey: String,
        @Query("timeMin") timeMinIso: String,
        @Query("timeMax") timeMaxIso: String,
        @Query("singleEvents") singleEvents: Boolean = true
    ): GoogleCalendarEventsResponseDto
}
