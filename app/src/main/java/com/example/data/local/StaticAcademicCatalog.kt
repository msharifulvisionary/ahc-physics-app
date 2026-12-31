package com.example.data.local

import com.example.domain.model.PdfBookItem
import com.example.domain.model.SyllabusPdfItem

/**
 * Exact static website datasets exported from `pages/Syllabus.tsx` (RESOURCES)
 * and `pages/PDFBooks.tsx` (semesterData) on https://ahcphysics.pro.bd/.
 */
object StaticAcademicCatalog {

    val officialSyllabusPdfs: List<SyllabusPdfItem> = listOf(
        SyllabusPdfItem(
            id = "1st-year-syllabus",
            title = "পদার্থবিজ্ঞান অনার্স ১ম বর্ষ সিলেবাস",
            academicYear = "1st",
            categoryLabel = "১ম বর্ষ সিলেবাস",
            description = "অনার্স প্রথম বর্ষের পদার্থবিজ্ঞান বিষয়ের পূর্ণাঙ্গ পাঠ্যসূচি (মেজর ও নন-মেজর বিষয়সমূহ এবং মার্কিং স্কিম)।",
            pdfUrl = "https://drive.google.com/file/d/1h4ycAfU7yE3reikNlxoyBIYCSTwYgtyJ/view?usp=drivesdk"
        ),
        SyllabusPdfItem(
            id = "2nd-year-syllabus",
            title = "পদার্থবিজ্ঞান অনার্স ২য় বর্ষ সিলেবাস",
            academicYear = "2nd",
            categoryLabel = "২য় বর্ষ সিলেবাস",
            description = "জাতীয় বিশ্ববিদ্যালয় অনুমোদিত পদার্থবিজ্ঞান অনার্স ২য় বর্ষের সকল তাত্ত্বিক ও ব্যবহারিক কোর্সের অনুমোদিত পাঠ্যসূচি।",
            pdfUrl = "https://drive.google.com/uc?export=download&id=1YTYycQTdFncAWirH16oDBZ_Qr8iT1-uY"
        ),
        SyllabusPdfItem(
            id = "2nd-year-applied-ict-syllabus",
            title = "Applied Information & Communication Technology (ICT) সিলেবাস",
            academicYear = "2nd",
            categoryLabel = "২য় বর্ষ আবশ্যিক আইসিটি",
            description = "বি.এ., বি.এসসি., বি.এস.এস. এবং বি.বি.এ. (অনার্স) ২য় বর্ষের শিক্ষার্থীদের জন্য আবশ্যিক কোর্স (Applied ICT)। নম্বর: ৭৫, ক্রেডিট: ৩।",
            pdfUrl = "https://drive.google.com/uc?export=download&id=19zyAfLMcv4gufrcEg6YMNtNTWR6Wp5U0"
        ),
        SyllabusPdfItem(
            id = "2nd-year-functional-english-syllabus",
            title = "Paper-I Functional English সিলেবাস",
            academicYear = "2nd",
            categoryLabel = "২য় বর্ষ আবশ্যিক ইংলিশ",
            description = "বি.এ., বি.এসসি., বি.এস.এস. এবং বি.বি.এ. (অনার্স) ২য় বর্ষের শিক্ষার্থীদের জন্য আবশ্যিক কোর্স (Paper-I Functional English)। নম্বর: ১০০, ক্রেডিট: ৪।",
            pdfUrl = "https://drive.google.com/uc?export=download&id=17Tt0agY_Djs62u29zQouj4hcsRJNSINe"
        ),
        SyllabusPdfItem(
            id = "3rd-year-syllabus",
            title = "পদার্থবিজ্ঞান অনার্স ৩য় বর্ষ সিলেবাস",
            academicYear = "3rd",
            categoryLabel = "৩য় বর্ষ সিলেবাস",
            description = "জাতীয় বিশ্ববিদ্যালয় অনুমোদিত পদার্থবিজ্ঞান অনার্স ৩য় বর্ষের পূর্ণাঙ্গ কোর্স আউটলাইন ও বিষয়ভিত্তিক কারিকুলাম।",
            pdfUrl = "https://drive.google.com/uc?export=download&id=1PAdQAkhO6X6Pta5vfre03HHk6GRho_jo"
        ),
        SyllabusPdfItem(
            id = "4th-year-syllabus",
            title = "পদার্থবিজ্ঞান অনার্স ৪র্থ বর্ষ সিলেবাস",
            academicYear = "4th",
            categoryLabel = "৪র্থ বর্ষ সিলেবাস",
            description = "জাতীয় বিশ্ববিদ্যালয় অনুমোদিত পদার্থবিজ্ঞান অনার্স ৪র্থ বর্ষের সকল থিওরি, প্র্যাকটিক্যাল ও প্রজেক্ট/ভাইভা পরীক্ষার সিলেবাস।",
            pdfUrl = "https://drive.google.com/uc?export=download&id=1oq2hg7ZzUVHnVjbsza-iucgny-jvAcxl"
        ),
        SyllabusPdfItem(
            id = "1st-year-sample-question",
            title = "অফিসিয়াল Sample Question — অনার্স ১ম বর্ষ ২০২৪–২৫",
            academicYear = "1st",
            categoryLabel = "স্যাম্পল কোশ্চেন ২০২৪-২৫",
            description = "জাতীয় বিশ্ববিদ্যালয় অনুমোদিত অনার্স ১ম বর্ষ ২০২৪-২৫ শিক্ষাবর্ষের ফাইনাল পরীক্ষার অফিশিয়াল স্যাম্পল প্রশ্নপত্র (PDF)। পরীক্ষার প্রস্তুতি ও মান বণ্টনের জন্য এটি খুবই গুরুত্বপূর্ণ।",
            pdfUrl = "https://drive.google.com/uc?export=download&id=1WBLn6ok5GdHJ-lqHuRG_MFDeTXMWSAPR"
        )
    )

    val semesterPdfBooks: List<PdfBookItem> = listOf(
        PdfBookItem(
            id = "sem-1-book-1",
            title = "১. মেকানিক্স (Mechanics)",
            author = "",
            academicYear = "1st",
            semesterLabel = "সেমিস্টার I ও II",
            coverImageUrl = "",
            pdfUrl = "https://drive.google.com/uc?export=download&id=1rkINqfrMLnuri3WYB59vfyPTdOe6_5kC"
        ),
        PdfBookItem(
            id = "sem-1-book-2",
            title = "২. বিদ্যুৎ (Electricity)",
            author = "",
            academicYear = "1st",
            semesterLabel = "সেমিস্টার I ও II",
            coverImageUrl = "",
            pdfUrl = "https://drive.google.com/uc?export=download&id=1sdJHReIUOm11maYJDP3TrOBLnum01Zvs"
        ),
        PdfBookItem(
            id = "sem-1-book-3",
            title = "৩. দোলন তত্ত্ব (Theory of Oscillations)",
            author = "",
            academicYear = "1st",
            semesterLabel = "সেমিস্টার I ও II",
            coverImageUrl = "",
            pdfUrl = "https://drive.google.com/uc?export=download&id=1sSdGqBdyffZAJEVkzhnJPV1rtnUlHoRv"
        ),
        PdfBookItem(
            id = "sem-1-book-4",
            title = "৪. তাপ ও উষ্ণতত্ত্ব (Heat and Thermodynamics)",
            author = "",
            academicYear = "1st",
            semesterLabel = "সেমিস্টার I ও II",
            coverImageUrl = "",
            pdfUrl = "https://drive.google.com/uc?export=download&id=1smcEens4dIQAbJ7XOGiYzfqGq0FYrD8X"
        ),
        PdfBookItem(
            id = "sem-1-book-5",
            title = "৫. প্রকৌশল উষ্ণতত্ত্ব (Engineering Thermodynamics)",
            author = "",
            academicYear = "1st",
            semesterLabel = "সেমিস্টার I ও II",
            coverImageUrl = "",
            pdfUrl = "https://drive.google.com/uc?export=download&id=1smcEens4dIQAbJ7XOGiYzfqGq0FYrD8X"
        ),
        PdfBookItem(
            id = "sem-1-book-6",
            title = "৬. পদার্থবিজ্ঞানের মূলনীতি (Fundamentals of Physics)",
            author = "",
            academicYear = "1st",
            semesterLabel = "সেমিস্টার I ও II",
            coverImageUrl = "",
            pdfUrl = "https://drive.google.com/uc?export=download&id=1spuau_nvxrCxS_cvy0GR3q3XukkQC_q0"
        ),
        PdfBookItem(
            id = "sem-1-book-7",
            title = "৭. মৌলিক উষ্ণতত্ত্ব (Basic Thermodynamics)",
            author = "",
            academicYear = "1st",
            semesterLabel = "সেমিস্টার I ও II",
            coverImageUrl = "",
            pdfUrl = "https://drive.google.com/uc?export=download&id=1smcEens4dIQAbJ7XOGiYzfqGq0FYrD8X"
        ),
        PdfBookItem(
            id = "sem-1-book-8",
            title = "৮. বিশ্ববিদ্যালয় পদার্থবিজ্ঞান (University Physics)",
            author = "",
            academicYear = "1st",
            semesterLabel = "সেমিস্টার I ও II",
            coverImageUrl = "",
            pdfUrl = "https://drive.google.com/uc?export=download&id=1sirkdFj1VpU8rfm-qlFri28NqKMvMKWl"
        ),
        PdfBookItem(
            id = "sem-2-book-1",
            title = "১. পদার্থের সাধারণ ধর্ম (General Properties of Matter)",
            author = "",
            academicYear = "1st",
            semesterLabel = "সেমিস্টর II ও III",
            coverImageUrl = "",
            pdfUrl = "https://drive.google.com/uc?export=download&id=1sS3S9VnrXs_gqraNY6z3INh0_Zsao5by"
        ),
        PdfBookItem(
            id = "sem-2-book-2",
            title = "২. চুম্বকত্ব (Magnetism)",
            author = "",
            academicYear = "1st",
            semesterLabel = "সেমিস্টর II ও III",
            coverImageUrl = "",
            pdfUrl = "https://drive.google.com/uc?export=download&id=1sdJHReIUOm11maYJDP3TrOBLnum01Zvs"
        ),
        PdfBookItem(
            id = "sem-2-book-3",
            title = "৩. তরঙ্গ ও শব্দবিজ্ঞান (Waves and Acoustics)",
            author = "",
            academicYear = "1st",
            semesterLabel = "সেমিস্টর II ও III",
            coverImageUrl = "",
            pdfUrl = "https://drive.google.com/uc?export=download&id=1sPo8TSzYh_g76igC054KZeadukeSA_D4"
        ),
        PdfBookItem(
            id = "sem-3-book-1",
            title = "১. তাপগতিবিদ্যা (Thermodynamics)",
            author = "",
            academicYear = "2nd",
            semesterLabel = "সেমিস্টার III ও IV",
            coverImageUrl = "",
            pdfUrl = "https://drive.google.com/uc?export=download&id=1smcEens4dIQAbJ7XOGiYzfqGq0FYrD8X"
        ),
        PdfBookItem(
            id = "sem-3-book-2",
            title = "২. জ্যামিতিক আলোকবিদ্যা (Geometrical Optics)",
            author = "",
            academicYear = "2nd",
            semesterLabel = "সেমিস্টার III ও IV",
            coverImageUrl = "",
            pdfUrl = "https://drive.google.com/uc?export=download&id=1sP1lbPXyUCm2ekQGXO8bzm0qQrqztlnR"
        ),
        PdfBookItem(
            id = "sem-3-book-3",
            title = "৩. প্রাথমিক কঠিন পদার্থ পদার্থবিদ্যা (Elementary Solid State Physics)",
            author = "",
            academicYear = "2nd",
            semesterLabel = "সেমিস্টার III ও IV",
            coverImageUrl = "",
            pdfUrl = "https://drive.google.com/uc?export=download&id=1sNzd4owz5MWcn_rMKfdgvqUKcbXEvyXQ"
        ),
        PdfBookItem(
            id = "sem-4-book-1",
            title = "১. তাপ স্থানান্তর প্রক্রিয়া (Heat Transfer Mechanism)",
            author = "",
            academicYear = "2nd",
            semesterLabel = "সেমিস্টার IV ও V",
            coverImageUrl = "",
            pdfUrl = "https://drive.google.com/uc?export=download&id=1rnpFP5I0jpxvMSeioHXr8NGgr7hJvuke"
        ),
        PdfBookItem(
            id = "sem-4-book-2",
            title = "২. ভৌত আলোকবিদ্যা (Physical Optics)",
            author = "",
            academicYear = "2nd",
            semesterLabel = "সেমিস্টার IV ও V",
            coverImageUrl = "",
            pdfUrl = "https://drive.google.com/uc?export=download&id=1sCciAyVTfk_DCSyV0pm82H7iF_tEuOxM"
        ),
        PdfBookItem(
            id = "sem-4-book-3",
            title = "৩. পরিসংখ্যান পদার্থবিদ্যা (Statistical Physics)",
            author = "",
            academicYear = "2nd",
            semesterLabel = "সেমিস্টার IV ও V",
            coverImageUrl = "",
            pdfUrl = "https://drive.google.com/uc?export=download&id=1sH4CXccW-TFNiEC772dr69Cxw8voLNye"
        ),
        PdfBookItem(
            id = "sem-5-book-1",
            title = "১. কোয়ান্টাম মেকানিক্স (Quantum Mechanics)",
            author = "",
            academicYear = "3rd",
            semesterLabel = "সেমিস্টার V ও VI",
            coverImageUrl = "",
            pdfUrl = "https://drive.google.com/uc?export=download&id=1sElSFpCoLaxG8L0yNw_io9pMf2iRPId9"
        ),
        PdfBookItem(
            id = "sem-5-book-2",
            title = "২. পারমাণবিক ও আণবিক পদার্থবিদ্যা (Atomic and Molecular Physics)",
            author = "",
            academicYear = "3rd",
            semesterLabel = "সেমিস্টার V ও VI",
            coverImageUrl = "",
            pdfUrl = "https://drive.google.com/uc?export=download&id=1rq37y0PeSN0KP2v2w9EHeDaDyoghCkgG"
        ),
        PdfBookItem(
            id = "sem-5-book-3",
            title = "৩. মৌলিক ইলেকট্রনিক্স (Basic Electronics)",
            author = "",
            academicYear = "3rd",
            semesterLabel = "সেমিস্টার V ও VI",
            coverImageUrl = "",
            pdfUrl = "https://drive.google.com/uc?export=download&id=1rwVQfpa43hM_WXipBdfi01N3L9DitaDW"
        ),
        PdfBookItem(
            id = "sem-6-book-1",
            title = "১. বিশেষ আপেক্ষিকতা ও তড়িৎচুম্বকীয় তরঙ্গ (Special Relativity & Electromagnetic Waves)",
            author = "",
            academicYear = "3rd",
            semesterLabel = "সেমিস্টার VI ও VII",
            coverImageUrl = "",
            pdfUrl = "https://drive.google.com/uc?export=download&id=1sElZuSNl8C-q-GUkurtKgDmdMwsteGdc"
        ),
        PdfBookItem(
            id = "sem-6-book-2",
            title = "২. উপপারমাণবিক পদার্থবিদ্যা (Subatomic Physics)",
            author = "",
            academicYear = "3rd",
            semesterLabel = "সেমিস্টার VI ও VII",
            coverImageUrl = "",
            pdfUrl = "https://drive.google.com/uc?export=download&id=1rlmz-elcdrdxqlDGOwNfBcBP-6bR3haf"
        ),
        PdfBookItem(
            id = "sem-6-book-3",
            title = "৩. অ্যানালগ ও ডিজিটাল ইলেকট্রনিক্স (Analog and Digital Electronics)",
            author = "",
            academicYear = "3rd",
            semesterLabel = "সেমিস্টার VI ও VII",
            coverImageUrl = "",
            pdfUrl = "https://drive.google.com/uc?export=download&id=1rpUgduGeet_Gg0BEE5QwUw_DvVdqCOWa"
        )
    )
}
