package com.example.model

enum class SourceMode(
    val titleEn: String,
    val titleBn: String,
    val descriptionBn: String
) {
    SMART(
        titleEn = "Smart Mode",
        titleBn = "স্মার্ট মোড (ডিফল্ট)",
        descriptionBn = "প্রথমে আপনার আপলোড করা বই খুঁজবে; না পেলে AI জ্ঞান দিয়ে পরিপূরক উত্তর দেবে এবং উভয় উৎস আলাদাভাবে দেখাবে।"
    ),
    BOOK(
        titleEn = "Book Mode",
        titleBn = "বই ভিত্তিক মোড",
        descriptionBn = "শুধুমাত্র আপনার আপলোড করা পাঠ্যবই ও নোট থেকে পৃষ্ঠা নম্বরসহ উত্তর দেবে।"
    ),
    AI_KNOWLEDGE(
        titleEn = "AI Knowledge Mode",
        titleBn = "AI জ্ঞান মোড",
        descriptionBn = "সাধারণ অ্যাকাউন্টিং ও একাডেমিক জ্ঞান ব্যবহার করে বাংলায় বিস্তারিত উত্তর দেবে।"
    )
}

enum class TeacherPreset(
    val titleBn: String,
    val titleEn: String,
    val instruction: String
) {
    BEGINNER("সহজ পর্যায়", "Beginner", "Explain in very simple, beginner-friendly Bangla with step-by-step intuition and everyday Bangladeshi business examples."),
    ADVANCED("উচ্চতর বিশ্লেষণ", "Advanced", "Provide deep university-honours level academic analysis in Bangla with accounting standards (IAS/IFRS/ISA/Bangladesh laws) and critical nuances."),
    TOPIC_LESSON("টপিক ভিত্তিক পাঠ", "Topic Lesson", "Teach this topic as a complete structured lecture: definition, scope, key principles, formulas/provisions, and summary."),
    PRACTICAL_EXAMPLE("বাস্তব উদাহরণ", "Practical Example", "Focus heavily on real Bangladeshi company/market numerical or practical case examples."),
    COMPARISON("তুলনামূলক আলোচনা", "Comparison", "Compare similar accounting/legal/finance concepts in a clear structured comparison table and bullet points."),
    COMMON_MISTAKES("সাধারণ ভুলসমূহ", "Common Mistakes", "Highlight common errors NU BBA 3rd year students make in exams and calculations, and show how to avoid them."),
    QUICK_REVISION("দ্রুত রিভিশন", "Quick Revision", "Provide high-yield bullet revision notes, memory hooks, and exam checkpoints in Bangla."),
    SHORT_SUMMARY("সংক্ষিপ্ত সারসংক্ষেপ", "Short Summary", "Summarize the core idea clearly and concisely in under 180 words.")
}

enum class AnswerMarksCategory(val labelBn: String, val labelEn: String, val wordGuide: String) {
    TWO_MARKS("২ নম্বর", "2 Marks", "Concise, exact university 2-mark brief answer (60-110 words, clear definition + 1 key point/example)."),
    FIVE_MARKS("৫ নম্বর", "5 Marks", "Well-structured 5-mark short/analytical answer (220-350 words with definition, 4-5 clear headings/points, and brief example)."),
    TEN_MARKS("১০ নম্বর", "10 Marks", "Comprehensive 10-mark broad NU Honours examination answer (550-850 words with formal introduction, structured headings, detailed academic discussion, practical examples/formulas/tables, and conclusion without filler)."),
    CUSTOM("কাস্টম দৈর্ঘ্য", "Custom Length", "Adapt length precisely to the student's custom instruction while maintaining academic depth.")
}

enum class AnswerStyle(val labelBn: String, val labelEn: String, val promptGuide: String) {
    TEXTBOOK("বইয়ের মতো (Textbook)", "Textbook Style", "Formal academic Bengali closely preserving textbook terminology, definitions, and structure."),
    UNIVERSITY_EXAM("পরীক্ষার মান (NU Exam)", "University Exam Style", "National University Bangladesh Honours exam scoring format: Introduction (ভূমিকা), Definitions, Clear Headings, Sub-points, Practical Example/Diagram/Format, and Conclusion (উপসংহার)."),
    EASY_LEARNING("সহজ বাংলা (Easy Learning)", "Easy Learning Style", "Crystal clear, friendly Bangla explanation easy to memorize and understand while keeping English technical terms.")
}

enum class QuizFormat(val labelBn: String, val labelEn: String) {
    MCQ("বহুনির্বাচনী (MCQ)", "Multiple Choice"),
    TRUE_FALSE("সত্য / মিথ্যা", "True / False"),
    FILL_BLANK("শূন্যস্থান পূরণ", "Fill in the Blanks"),
    SHORT_ANSWER("সংক্ষিপ্ত প্রশ্ন", "Short Answer"),
    MATH_PROBLEM("গাণিতিক সমস্যা", "Mathematical Problem")
}

enum class ExamDifficulty(val labelBn: String, val labelEn: String) {
    BEGINNER("সহজ", "Beginner"),
    STANDARD_NU("জাতীয় বিশ্ববিদ্যালয় মান", "Standard NU"),
    CHALLENGING("উচ্চতর / কঠিন", "Challenging")
}

enum class DocType(val labelBn: String, val labelEn: String) {
    PDF("পিডিএফ বই", "PDF Textbook"),
    IMAGE("বইয়ের ছবি / স্ক্যান", "Scanned Page"),
    NOTE("হাতের নোট", "Handwritten Note"),
    SYLLABUS("অফিশিয়াল সিলেবাস", "Official Syllabus"),
    QUESTION_PAPER("প্রশ্নপত্র", "Question Paper")
}

enum class SavedItemType(val labelBn: String, val labelEn: String) {
    NOTE("ব্যক্তিগত নোট", "Personal Note"),
    SAVED_ANSWER("সংরক্ষিত উত্তর", "Saved Answer"),
    MATH_SOLUTION("গাণিতিক সমাধান", "Math Solution"),
    BOOKMARK_QUESTION("বুকমার্ক প্রশ্ন", "Bookmarked Question")
}

data class AccountingSubject(
    val code: String,
    val nameEn: String,
    val nameBn: String,
    val shortTag: String,
    val focusBn: String,
    val isQuantitative: Boolean
)

object NuAccountingSubjects {
    val all: List<AccountingSubject> = listOf(
        AccountingSubject(
            code = "232501",
            nameEn = "Audit and Assurance",
            nameBn = "নিরীক্ষা ও নিশ্চয়তা",
            shortTag = "Audit",
            focusBn = "নিরীক্ষা নীতি, ISA মানদণ্ড, অভ্যন্তরীণ নিয়ন্ত্রণ, ভাউচিং, ভেরিফিকেশন ও নিরীক্ষা প্রতিবেদন",
            isQuantitative = false
        ),
        AccountingSubject(
            code = "232503",
            nameEn = "Advanced Accounting-I",
            nameBn = "উচ্চতর হিসাববিজ্ঞান-১",
            shortTag = "Adv. Acc-I",
            focusBn = "অংশীদারি হিসাব, কোম্পানি হিসাব, শেয়ার ও ঋণপত্র, অবচয় ও আর্থিক বিবরণী",
            isQuantitative = true
        ),
        AccountingSubject(
            code = "232505",
            nameEn = "Cost Accounting",
            nameBn = "উৎপাদন ব্যয় হিসাববিজ্ঞান",
            shortTag = "Cost Acc.",
            focusBn = "ব্যয় বিবরণী (Cost Sheet), কাঁচামাল নিয়ন্ত্রণ (EOQ), মজুরি, ওভারহেড, জব ও প্রসেস কস্টিং",
            isQuantitative = true
        ),
        AccountingSubject(
            code = "232507",
            nameEn = "Management Accounting",
            nameBn = "ব্যবস্থাপনা হিসাববিজ্ঞান",
            shortTag = "Mgmt Acc.",
            focusBn = "সমচ্ছেদ বিশ্লেষণ (CVP), প্রান্তিক ব্যয় হিসাব, নগদ বাজেট, বিচ্যুতি বিশ্লেষণ ও অনুপাত বিশ্লেষণ",
            isQuantitative = true
        ),
        AccountingSubject(
            code = "232509",
            nameEn = "Business and Commercial Laws",
            nameBn = "ব্যবসায় ও বাণিজ্যিক আইন",
            shortTag = "Biz Law",
            focusBn = "চুক্তি আইন ১৮৭২, পণ্য বিক্রয় আইন ১৯৩০, হস্তান্তরযোগ্য দলিল আইন, অংশীদারি ও কোম্পানি আইন",
            isQuantitative = false
        ),
        AccountingSubject(
            code = "232511",
            nameEn = "Entrepreneurship",
            nameBn = "উদ্যোক্তা উন্নয়ন",
            shortTag = "Entrepreneur",
            focusBn = "উদ্যোগ সৃষ্টি, ব্যবসায়িক পরিকল্পনা, এসএমই অর্থায়ন, ঝুঁকি ব্যবস্থাপনা ও বাংলাদেশের উদ্যোক্তা পরিবেশ",
            isQuantitative = false
        ),
        AccountingSubject(
            code = "232513",
            nameEn = "Financial Management",
            nameBn = "আর্থিক ব্যবস্থাপনা",
            shortTag = "Fin. Mgmt",
            focusBn = "অর্থের সময়মূল্য (TVM), মূলধন বাজেটিং (NPV, IRR), মূলধন ব্যয়, ঝুঁকি ও আয় এবং লভ্যাংশ নীতি",
            isQuantitative = true
        ),
        AccountingSubject(
            code = "232515",
            nameEn = "Banking and Insurance: Theories, Laws and Accounts",
            nameBn = "ব্যাংকিং ও বীমা: তত্ত্ব, আইন ও হিসাব",
            shortTag = "Bank & Ins.",
            focusBn = "বাণিজ্যিক ও কেন্দ্রীয় ব্যাংকিং, ব্যাংক হিসাব ও আর্থিক বিবরণী, জীবন ও সাধারণ বীমা দাবি ও হিসাব",
            isQuantitative = true
        )
    )

    fun byCode(code: String): AccountingSubject =
        all.firstOrNull { it.code == code } ?: all.first()
}
