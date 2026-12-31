package com.example.domain.model

import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter

data class BloodDonorItem(
    val id: String,
    val roll: String,
    val name: String,
    val session: String = "",
    val currentYear: Int = 0,
    val mobile: String = "",
    val bloodGroup: String,
    val availabilityStatus: String = "available", // available | out_of_city | sick
    val imageUrl: String = "",
    val addressPresent: String = "",
    val addressPerm: String = "",
    val lastDonationDate: String = "",
    val totalDonations: Int = 0,
    val willingToDonate: Boolean = true,
    val hidePhone: Boolean = false
)

data class BloodBannerSlideItem(
    val id: String,
    val imageUrl: String,
    val title: String = "",
    val createdAt: String = ""
)

data class BloodCampaignPrizeItem(
    val title: String,
    val imageUrl: String = ""
)

data class BloodCampaignItem(
    val id: String,
    val title: String,
    val startDate: String,
    val endDate: String,
    val isActive: Boolean = true,
    val description: String = "",
    val prizes: List<BloodCampaignPrizeItem> = emptyList(),
    val createdAt: String = ""
)

data class BloodDonationItem(
    val id: String,
    val studentRoll: String,
    val studentName: String,
    val studentSession: String = "",
    val donationDate: String = "",
    val location: String = "",
    val status: String = "pending", // pending | approved | rejected
    val campaignId: String = "",
    val createdAt: String = ""
)

data class BloodLeaderboardEntry(
    val roll: String,
    val name: String,
    val session: String,
    val bloodGroup: String,
    val imageUrl: String,
    val count: Int,
    val lastDate: String
)

data class BloodMonthlyActivityPoint(
    val labelBn: String,
    val yearMonth: YearMonth,
    val count: Int
)

data class BloodCompatibilityInfo(
    val bloodGroup: String,
    val canGiveTo: List<String>,
    val canReceiveFrom: List<String>,
    val giveNote: String,
    val receiveNote: String,
    val specialBanner: String? = null
)

data class EmergencyBloodBank(
    val name: String,
    val contactLabel: String,
    val dialNumbers: List<Pair<String, String>> // (displayLabel, asciiNumber)
)

data class BloodMythFact(
    val myth: String,
    val fact: String
)

data class BloodBenefitItem(
    val title: String,
    val description: String
)

object BloodSearchLogic {
    const val DONATION_COOLDOWN_DAYS = 120L
    const val ADMIN_PHONE_DISPLAY = "01735757133"
    const val ADMIN_WHATSAPP_URL = "https://wa.me/+8801735757133"
    private val DHAKA_ZONE = ZoneId.of("Asia/Dhaka")

    val ALL_BLOOD_GROUPS = listOf("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-")

    val FALLBACK_BANNER_SLIDES: List<BloodBannerSlideItem> = listOf(
        BloodBannerSlideItem(
            id = "fallback_1",
            imageUrl = "https://images.unsplash.com/photo-1615461066841-6116ecdccd04?auto=format&fit=crop&q=80&w=1200",
            title = "রক্তদান করুন, জীবন বাঁচান — পদার্থবিজ্ঞান বিভাগ, সরকারি আজিজুল হক কলেজ, বগুড়া"
        ),
        BloodBannerSlideItem(
            id = "fallback_2",
            imageUrl = "https://images.unsplash.com/photo-1536856130955-f28db1d950c1?auto=format&fit=crop&q=80&w=1200",
            title = "মুষ্টিমেয় রক্তদানে একজন মুমূর্ষু রোগী ফিরে পেতে পারে তার নতুন জীবন"
        )
    )

    fun cleanBloodGroup(raw: String?): String {
        val cleaned = raw.orEmpty()
            .trim()
            .uppercase()
            .replace(Regex("""\s+"""), " ")
        return when (cleaned) {
            "A+", "A POSITIVE", "A+VE", "এ+", "এ পজিটিভ" -> "A+"
            "B+", "B POSITIVE", "B+VE", "বি+", "বি পজিটিভ" -> "B+"
            "O+", "O POSITIVE", "O+VE", "ও+", "ও পজিটিভ" -> "O+"
            "AB+", "AB POSITIVE", "AB+VE", "এবি+", "এবি পজিটিভ" -> "AB+"
            "A-", "A NEGATIVE", "A-VE", "এ-", "এ নেগেটিভ" -> "A-"
            "B-", "B NEGATIVE", "B-VE", "বি-", "বি নেগেটিভ" -> "B-"
            "O-", "O NEGATIVE", "O-VE", "ও-", "ও নেগেটিভ" -> "O-"
            "AB-", "AB NEGATIVE", "AB-VE", "এবি-", "এবি নেগেটিভ" -> "AB-"
            else -> if (cleaned in ALL_BLOOD_GROUPS) cleaned else ""
        }
    }

    fun parseDateOrNull(raw: String?): LocalDate? {
        val s = raw?.trim().orEmpty()
        if (s.isEmpty()) return null
        return runCatching { LocalDate.parse(s.take(10), DateTimeFormatter.ISO_LOCAL_DATE) }.getOrNull()
    }

    fun getNextDonationDate(lastDonationDate: String?): LocalDate? {
        val parsed = parseDateOrNull(lastDonationDate) ?: return null
        return parsed.plusDays(DONATION_COOLDOWN_DAYS)
    }

    fun isEligibleToDonate(
        lastDonationDate: String?,
        willingToDonate: Boolean,
        today: LocalDate = LocalDate.now(DHAKA_ZONE)
    ): Boolean {
        if (!willingToDonate) return false
        val nextDate = getNextDonationDate(lastDonationDate) ?: return true
        return !today.isBefore(nextDate)
    }

    fun formatDateBn(raw: String?): String {
        val d = parseDateOrNull(raw) ?: return "কখনো দেননি"
        val day = AcademicScheduleLogic.toBengaliDigits(d.dayOfMonth.toString())
        val month = AcademicScheduleLogic.bengaliMonthName(d.monthValue)
        val year = AcademicScheduleLogic.toBengaliDigits(d.year.toString())
        return "$day $month $year"
    }

    fun availabilityLabelBn(status: String): String = when (status.lowercase()) {
        "out_of_city" -> "শহরের বাইরে"
        "sick" -> "অসুস্থ"
        else -> "প্রস্তুত"
    }

    fun donorTierLabel(totalDonations: Int): String? = when {
        totalDonations >= 10 -> "গোল্ড"
        totalDonations >= 5 -> "সিলভার"
        totalDonations >= 3 -> "ব্রোঞ্জ"
        else -> null
    }

    fun filterDonors(
        donors: List<BloodDonorItem>,
        searchTerm: String,
        locationSearch: String,
        bloodFilter: String,
        availabilityFilter: String,
        today: LocalDate = LocalDate.now(DHAKA_ZONE)
    ): List<BloodDonorItem> {
        val query = searchTerm.trim().lowercase()
        val queryBg = cleanBloodGroup(searchTerm)
        val locQuery = locationSearch.trim().lowercase()
        val targetBg = cleanBloodGroup(bloodFilter)

        return donors
            .filter { donor ->
                val donorBg = cleanBloodGroup(donor.bloodGroup)
                if (donorBg.isEmpty()) return@filter false

                if (targetBg.isNotEmpty() && donorBg != targetBg) return@filter false

                if (query.isNotEmpty()) {
                    val matchesBg = queryBg.isNotEmpty() && donorBg == queryBg
                    val matchesText = donor.name.lowercase().contains(query) ||
                        donor.roll.lowercase().contains(query) ||
                        donor.addressPresent.lowercase().contains(query) ||
                        donor.addressPerm.lowercase().contains(query) ||
                        donor.session.lowercase().contains(query) ||
                        donorBg.lowercase().contains(query) ||
                        donor.bloodGroup.lowercase().contains(query) ||
                        (!donor.hidePhone && donor.mobile.lowercase().contains(query))
                    if (!matchesBg && !matchesText) return@filter false
                }

                if (locQuery.isNotEmpty()) {
                    val matchesLoc = donor.addressPresent.lowercase().contains(locQuery) ||
                        donor.addressPerm.lowercase().contains(locQuery)
                    if (!matchesLoc) return@filter false
                }

                val eligible = isEligibleToDonate(donor.lastDonationDate, donor.willingToDonate, today)
                when (availabilityFilter) {
                    "available" -> eligible && (donor.availabilityStatus.isBlank() || donor.availabilityStatus == "available")
                    "eligible" -> eligible
                    else -> true
                }
            }
            .sortedBy { it.roll.filter(Char::isDigit).toIntOrNull() ?: Int.MAX_VALUE }
    }

    /**
     * Merges students' total_donations with approved blood_donations records without double-counting
     * existing students (matching the verified web leaderboard rule).
     */
    fun buildLeaderboard(
        donors: List<BloodDonorItem>,
        donations: List<BloodDonationItem>,
        campaignId: String? = null
    ): List<BloodLeaderboardEntry> {
        val map = linkedMapOf<String, BloodLeaderboardEntry>()

        if (campaignId == null) {
            donors.forEach { d ->
                if (d.totalDonations > 0) {
                    map[d.roll] = BloodLeaderboardEntry(
                        roll = d.roll,
                        name = d.name,
                        session = d.session,
                        bloodGroup = cleanBloodGroup(d.bloodGroup),
                        imageUrl = d.imageUrl,
                        count = d.totalDonations,
                        lastDate = d.lastDonationDate
                    )
                }
            }
        }

        val approved = donations.filter {
            it.status.equals("approved", ignoreCase = true) &&
                (campaignId == null || it.campaignId == campaignId)
        }
        val donorByRoll = donors.associateBy { it.roll }

        approved.forEach { claim ->
            val key = claim.studentRoll.ifBlank { claim.id }
            val existing = map[key]
            val donor = donorByRoll[claim.studentRoll]
            if (existing == null) {
                map[key] = BloodLeaderboardEntry(
                    roll = claim.studentRoll,
                    name = claim.studentName.ifBlank { donor?.name.orEmpty() },
                    session = claim.studentSession.ifBlank { donor?.session.orEmpty() },
                    bloodGroup = cleanBloodGroup(donor?.bloodGroup),
                    imageUrl = donor?.imageUrl.orEmpty(),
                    count = 1,
                    lastDate = claim.donationDate
                )
            } else {
                val newerDate = if (claim.donationDate > existing.lastDate) claim.donationDate else existing.lastDate
                val nextCount = if (campaignId != null) existing.count + 1 else existing.count
                map[key] = existing.copy(count = nextCount, lastDate = newerDate)
            }
        }

        return map.values.sortedWith(
            compareByDescending<BloodLeaderboardEntry> { it.count }
                .thenByDescending { it.lastDate }
        )
    }

    fun buildMonthlyActivity(
        donors: List<BloodDonorItem>,
        donations: List<BloodDonationItem>,
        monthsBack: Int = 6,
        today: LocalDate = LocalDate.now(DHAKA_ZONE)
    ): List<BloodMonthlyActivityPoint> {
        val currentYm = YearMonth.from(today)
        val buckets = (monthsBack - 1 downTo 0).map { currentYm.minusMonths(it.toLong()) }
        val counts = mutableMapOf<YearMonth, Int>()
        buckets.forEach { counts[it] = 0 }

        val countedKeys = mutableSetOf<String>()
        donations
            .filter { it.status.equals("approved", ignoreCase = true) }
            .forEach { d ->
                val date = parseDateOrNull(d.donationDate) ?: return@forEach
                val ym = YearMonth.from(date)
                if (counts.containsKey(ym)) {
                    counts[ym] = (counts[ym] ?: 0) + 1
                    countedKeys.add("${d.studentRoll}_$ym")
                }
            }

        donors.forEach { donor ->
            val date = parseDateOrNull(donor.lastDonationDate) ?: return@forEach
            val ym = YearMonth.from(date)
            val dedupeKey = "${donor.roll}_$ym"
            if (counts.containsKey(ym) && dedupeKey !in countedKeys) {
                counts[ym] = (counts[ym] ?: 0) + 1
            }
        }

        return buckets.map { ym ->
            val shortMonth = AcademicScheduleLogic.bengaliMonthName(ym.monthValue).take(3)
            BloodMonthlyActivityPoint(
                labelBn = shortMonth,
                yearMonth = ym,
                count = counts[ym] ?: 0
            )
        }
    }

    fun compatibilityFor(rawGroup: String): BloodCompatibilityInfo {
        val bg = cleanBloodGroup(rawGroup).ifBlank { "O+" }
        return when (bg) {
            "O+" -> BloodCompatibilityInfo(
                bloodGroup = "O+",
                canGiveTo = listOf("O+", "A+", "B+", "AB+"),
                canReceiveFrom = listOf("O+", "O-"),
                giveNote = "O+ ব্যক্তি শুধুমাত্র পজিটিভ রক্তের গ্রুপের ব্যক্তিদের রক্ত দিতে পারেন।",
                receiveNote = "O গ্রুপের রোগীরা শুধুমাত্র O গ্রুপের রক্তই গ্রহণ করতে পারেন।"
            )
            "O-" -> BloodCompatibilityInfo(
                bloodGroup = "O-",
                canGiveTo = ALL_BLOOD_GROUPS,
                canReceiveFrom = listOf("O-"),
                giveNote = "O- ব্যক্তি যেকোনো গ্রুপের রোগীকে জরুরি মুহূর্তে রক্ত দিতে পারেন।",
                receiveNote = "O গ্রুপের রোগীরা শুধুমাত্র O গ্রুপের রক্তই গ্রহণ করতে পারেন।",
                specialBanner = "সার্বজনীন রক্তদাতা (Universal Donor)"
            )
            "A+" -> BloodCompatibilityInfo(
                bloodGroup = "A+",
                canGiveTo = listOf("A+", "AB+"),
                canReceiveFrom = listOf("A+", "A-", "O+", "O-"),
                giveNote = "A+ ব্যক্তি শুধুমাত্র A+ এবং AB+ রোগীদের রক্ত দিতে পারেন।",
                receiveNote = "A গ্রুপের রোগীরা শুধুমাত্র A এবং O গ্রুপের রক্ত নিতে পারেন।"
            )
            "A-" -> BloodCompatibilityInfo(
                bloodGroup = "A-",
                canGiveTo = listOf("A+", "A-", "AB+", "AB-"),
                canReceiveFrom = listOf("A-", "O-"),
                giveNote = "নেগেটিভ রক্তের গ্রুপ সাধারণত পজিটিভ ও নেগেটিভ উভয় গ্রুপকেই দিতে পারে।",
                receiveNote = "A গ্রুপের রোগীরা শুধুমাত্র A এবং O গ্রুপের রক্ত নিতে পারেন।"
            )
            "B+" -> BloodCompatibilityInfo(
                bloodGroup = "B+",
                canGiveTo = listOf("B+", "AB+"),
                canReceiveFrom = listOf("B+", "B-", "O+", "O-"),
                giveNote = "B+ ব্যক্তি শুধুমাত্র B+ এবং AB+ রোগীদের রক্ত দিতে পারেন।",
                receiveNote = "B গ্রুপের রোগীরা শুধুমাত্র B এবং O গ্রুপের রক্ত নিতে পারেন।"
            )
            "B-" -> BloodCompatibilityInfo(
                bloodGroup = "B-",
                canGiveTo = listOf("B+", "B-", "AB+", "AB-"),
                canReceiveFrom = listOf("B-", "O-"),
                giveNote = "নেগেটিভ রক্তের গ্রুপ সাধারণত পজিটিভ ও নেগেটিভ উভয় গ্রুপকেই দিতে পারে।",
                receiveNote = "B গ্রুপের রোগীরা শুধুমাত্র B এবং O গ্রুপের রক্ত নিতে পারেন।"
            )
            "AB+" -> BloodCompatibilityInfo(
                bloodGroup = "AB+",
                canGiveTo = listOf("AB+"),
                canReceiveFrom = ALL_BLOOD_GROUPS,
                giveNote = "AB+ ব্যক্তি শুধুমাত্র অন্য AB+ গ্রুপের রোগীকে রক্ত দিতে পারেন।",
                receiveNote = "AB+ রোগীরা সকল গ্রুপের রক্তই নিরাপদে গ্রহণ করতে পারেন।",
                specialBanner = "সার্বজনীন রক্তগ্রহীতা (Universal Recipient)"
            )
            else -> BloodCompatibilityInfo(
                bloodGroup = "AB-",
                canGiveTo = listOf("AB+", "AB-"),
                canReceiveFrom = listOf("AB-", "A-", "B-", "O-"),
                giveNote = "নেগেটিভ রক্তের গ্রুপ সাধারণত পজিটিভ ও নেগেটিভ উভয় গ্রুপকেই দিতে পারে।",
                receiveNote = "AB- রোগীরা নেগেটিভ সব গ্রুপ (AB-, A-, B-, O-) থেকে রক্ত নিতে পারেন।"
            )
        }
    }

    val emergencyBanks = listOf(
        EmergencyBloodBank(
            name = "রেড ক্রিসেন্ট ব্লাড ব্যাংক (বগুড়া)",
            contactLabel = "ফোন: ০১৭১২-৩৪৫৬৭৮ / ০৫১-৬৪৪৪৫",
            dialNumbers = listOf("০১৭১২-৩৪৫৬৭৮" to "01712345678", "০৫১-৬৪৪৪৫" to "05164445")
        ),
        EmergencyBloodBank(
            name = "শহীদ জিয়াউর রহমান মেডিকেল ব্লাড ব্যাংক",
            contactLabel = "জরুরি হটলাইন: ১৬২৬৩ (স্বাস্থ্য বাতায়ন)",
            dialNumbers = listOf("১৬২৬৩" to "16263")
        )
    )

    val eligibilityRules = listOf(
        "বয়স ১৮ থেকে ৬০ বছরের মধ্যে হতে হবে।",
        "ওজন কমপক্ষে ৫০ কেজি (পুরুষ) এবং ৪৫ কেজি (মহিলা) হতে হবে।",
        "শারীরিক ও মানসিকভাবে সম্পূর্ণ সুস্থ ও রোগমুক্ত হতে হবে।",
        "হিমোগ্লোবিন লেভেল স্বাভাবিক (পুরুষদের ১২.৫ এবং মহিলাদের ১১.৫ g/dL) থাকা আবশ্যক।",
        "বিগত ৩ থেকে ৪ মাসের মধ্যে (১২০ দিন) রক্তদান করেননি এমন ব্যক্তি।"
    )

    val disqualificationPermanent = listOf(
        "হেপাটাইটিস বি বা সি, এইচআইভি (AIDS), সিফিলিস আক্রান্ত রোগী।",
        "অনিয়ন্ত্রিত ডায়াবেটিস, গুরুতর হৃদরোগ বা কিডনি জটিলতা।",
        "ক্যান্সার বা দীর্ঘমেয়াদি রক্তসংক্রান্ত ব্যাধি।"
    )

    val disqualificationTemporary = listOf(
        "সাম্প্রতিক ৬ মাসের মধ্যে ট্যাটু/পিয়ার্সিং করানো ব্যক্তি।",
        "অ্যান্টিবায়োটিক সেবন করছেন (কোর্স শেষ হওয়ার ১৪ দিন পর্যন্ত)।",
        "গর্ভবতী বা দুগ্ধদানকারী মা এবং পিরিয়ড চলাকালীন সময়।"
    )

    val healthBenefits = listOf(
        BloodBenefitItem(
            title = "হৃদরোগের ঝুঁকি হ্রাস",
            description = "নিয়মিত রক্তদানে রক্তে অতিরিক্ত আয়রনের মাত্রা নিয়ন্ত্রণে থাকে, যা হার্ট অ্যাটাক ও স্ট্রোকের ঝুঁকি অনেক কমায়।"
        ),
        BloodBenefitItem(
            title = "নতুন লোহিত রক্তকণিকা তৈরি",
            description = "রক্তদানের পর অস্থিমজ্জা সচল হয়ে ওঠে এবং দ্রুত নতুন, তাজা লোহিত রক্তকণিকা গঠন শুরু করে।"
        ),
        BloodBenefitItem(
            title = "বিনামূল্যে হেলথ চেকআপ",
            description = "রক্তদানের সময় বিনামূল্যে রক্তচাপ, হিমোগ্লোবিন এবং ৫টি মারাত্মক সংক্রামক রোগের স্ক্রিনিং টেস্ট হয়ে যায়।"
        ),
        BloodBenefitItem(
            title = "মানসিক তৃপ্তি ও আনন্দ",
            description = "একটি জীবনের প্রাণ রক্ষা করার মাধ্যমে যে মানসিক তৃপ্তি ও আত্মিক সুখ পাওয়া যায়, তা অমূল্য।"
        )
    )

    val beforeDonationTips = listOf(
        "পূর্বের রাতে অন্তত ৬-৮ ঘণ্টা ভালো ঘুম নিশ্চিত করুন।",
        "রক্তদানের ২-৩ ঘণ্টা আগে পর্যাপ্ত পুষ্টিকর খাবার গ্রহণ করুন (খালি পেটে দেবেন না)।",
        "প্রচুর পানি ও তরল জাতীয় খাবার পান করুন।"
    )

    val afterDonationTips = listOf(
        "রক্তদানের পর ১০-১৫ মিনিট বিশ্রাম নিন। হঠাৎ দ্রুত উঠে দাঁড়াবেন না।",
        "পরবর্তী ২৪ ঘণ্টার মধ্যে প্রচুর তরল (পানি, জুস, ডাবের পানি) পান করুন।",
        "ভারী ব্যায়াম বা ভারী পরিশ্রম থেকে অন্তত ২৪ ঘণ্টা বিরত থাকুন।"
    )

    val mythsVsFacts = listOf(
        BloodMythFact(
            myth = "রক্ত দিলে শরীর স্থায়ীভাবে দুর্বল হয়ে যায় বা রোগ প্রতিরোধ ক্ষমতা কমে।",
            fact = "মানবদেহে সাধারণ প্রয়োজনের অতিরিক্ত রক্ত থাকে। রক্তদানের ২৪-৪৮ ঘণ্টার মধ্যে তরল অংশ এবং ৩ সপ্তাহের মধ্যে লোহিত কণিকা পুরোপুরি পূরণ হয়ে যায়।"
        ),
        BloodMythFact(
            myth = "রক্তদানের সময় বিভিন্ন সংক্রামক রোগে আক্রান্ত হওয়ার ভয় থাকে।",
            fact = "প্রতিটি রক্তদানে একেবারেই নতুন, জীবাণুমুক্ত (Sterilized) ডিসপোজেবল সূচ ও ব্যাগ ব্যবহার করা হয়। ফলে কোনো সংক্রমণের সুযোগ নেই।"
        )
    )
}
