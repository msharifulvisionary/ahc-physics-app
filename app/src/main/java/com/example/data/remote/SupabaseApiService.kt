package com.example.data.remote

import retrofit2.http.GET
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
        @Query("select") select: String = "id,year_group,subject_name,subject_code,index_link,syllabus_image_url,chapters_data",
        @Query("order") order: String = "id.asc",
        @Query("limit") limit: Int = SupabaseSchemaConfig.LIMIT_SYLLABUS_SUBJECTS
    ): List<SyllabusSubjectRowDto>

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
}

interface UpdateCheckApiService {
    @GET
    suspend fun fetchManifest(@Url url: String): AppUpdateManifestDto
}

interface WeatherApiService {
    @GET
    suspend fun fetchBoguraWeather(@Url url: String = AppEndpoints.BOGURA_WEATHER_URL): OpenMeteoResponseDto
}
