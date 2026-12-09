package com.example.math

import java.text.DecimalFormat
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.sqrt

enum class MathCalculatorType(
    val titleEn: String,
    val titleBn: String,
    val subjectCode: String,
    val hint: String
) {
    PV_LUMP("Present Value (Lump Sum)", "বর্তমান মূল্য (PV)", "232513", "FV, r (%), n (years), m (compounding/yr)"),
    FV_LUMP("Future Value (Lump Sum)", "ভবিষ্যৎ মূল্য (FV)", "232513", "PV, r (%), n (years), m (compounding/yr)"),
    PVA("Present Value of Annuity", "বার্ষিক বৃত্তির বর্তমান মূল্য (PVA)", "232513", "PMT, r (%), n (years), due (0/1)"),
    FVA("Future Value of Annuity", "বার্ষিক বৃত্তির ভবিষ্যৎ মূল্য (FVA)", "232513", "PMT, r (%), n (years), due (0/1)"),
    NPV_IRR("Capital Budgeting: NPV, PI & IRR", "মূলধন বাজেটিং (NPV, PI ও IRR)", "232513", "Initial Investment, r (%), Cash Flows (comma-separated)"),
    BEP("Break-Even & CVP Analysis", "সমচ্ছেদ বিশ্লেষণ (BEP & Margin of Safety)", "232507", "Fixed Cost, Selling Price/unit, Variable Cost/unit, Actual/Target Profit"),
    DEPRECIATION("Depreciation (SLM & DBM)", "অবচয় হিসাব (সরলরৈখিক ও ক্রমহ্রাসমান)", "232503", "Cost, Salvage Value, Useful Life (years), DBM Rate (%)"),
    PORTFOLIO_RISK("Portfolio Return, Variance & Std Dev", "পোর্টফোলিও আয় ও আদর্শ বিচ্যুতি", "232513", "Returns (%) comma-separated, Probabilities (optional, comma-separated)"),
    CORRELATION("Correlation Coefficient (r)", "সহসম্বন্ধ গুণাঙ্ক (Correlation)", "232513", "Series X comma-separated, Series Y comma-separated"),
    VARIANCE_MATERIAL("Material Cost, Price & Usage Variance", "কাঁচামাল ব্যয় বিচ্যুতি বিশ্লেষণ", "232505", "SQ, SP, AQ, AP"),
    EOQ("Economic Order Quantity (EOQ)", "মিতব্যয়ী ফরমায়েশ পরিমাণ (EOQ)", "232505", "Annual Demand (A), Ordering Cost (O), Carrying Cost/unit (C)")
}

data class MathVerificationResult(
    val title: String,
    val givenBn: String,
    val requiredBn: String,
    val formulaText: String,
    val explanationBn: String,
    val substitutionText: String,
    val stepsText: String,
    val finalAnswerText: String,
    val verificationText: String,
    val numericSummary: Map<String, Double>
)

object AccountingMathEngine {
    private val moneyFmt = DecimalFormat("#,##0.00")
    private val pctFmt = DecimalFormat("0.0000")

    fun fmt(v: Double): String = moneyFmt.format(v)
    fun fmt4(v: Double): String = pctFmt.format(v)

    fun computePresentValue(fv: Double, annualRatePct: Double, years: Double, compoundingPerYear: Int = 1): MathVerificationResult {
        require(years > 0 && compoundingPerYear >= 1 && annualRatePct >= 0) { "Invalid TVM parameters" }
        val r = (annualRatePct / 100.0) / compoundingPerYear
        val totalN = years * compoundingPerYear
        val factor = (1.0 + r).pow(totalN)
        val pv = fv / factor
        val verifyFv = pv * factor
        return MathVerificationResult(
            title = "Present Value (বর্তমান মূল্য)",
            givenBn = "ভবিষ্যৎ মূল্য (FV) = ${fmt(fv)} টাকা\nসুদের হার (i) = ${fmt(annualRatePct)}% প্রতি বছর\nসময় (n) = $years বছর\nচক্রবৃদ্ধি সংখ্যা (m) = $compoundingPerYear বার/বছর",
            requiredBn = "বর্তমান মূল্য (PV) নির্ণয় করতে হবে।",
            formulaText = "PV = FV / (1 + i/m)^(n × m)",
            explanationBn = "এখানে FV হলো মেয়াদ শেষে প্রাপ্য অর্থ, i হলো বার্ষিক নামিক সুদের হার, m হলো বছরে চক্রবৃদ্ধির সংখ্যা এবং n হলো মোট বছর।",
            substitutionText = "PV = ${fmt(fv)} / (1 + ${fmt4(annualRatePct / 100.0)} / $compoundingPerYear)^(${years * compoundingPerYear})",
            stepsText = "১) পর্যায়ভিত্তিক সুদের হার (r) = ${fmt4(r)}\n২) মোট পর্যায় (n×m) = ${fmt(totalN)}\n৩) বাট্টাকরণ উৎপাদক (1 + r)^n = ${fmt4(factor)}\n৪) PV = ${fmt(fv)} ÷ ${fmt4(factor)} = ${fmt(pv)} টাকা",
            finalAnswerText = "বর্তমান মূল্য (PV) = ${fmt(pv)} টাকা",
            verificationText = "যাচাই: PV × (1 + r)^(n×m) = ${fmt(pv)} × ${fmt4(factor)} = ${fmt(verifyFv)} টাকা (প্রদত্ত FV = ${fmt(fv)} টাকার সমান)।",
            numericSummary = mapOf("PV" to pv, "Factor" to factor)
        )
    }

    fun computeFutureValue(pv: Double, annualRatePct: Double, years: Double, compoundingPerYear: Int = 1): MathVerificationResult {
        require(years > 0 && compoundingPerYear >= 1 && annualRatePct >= 0) { "Invalid TVM parameters" }
        val r = (annualRatePct / 100.0) / compoundingPerYear
        val totalN = years * compoundingPerYear
        val factor = (1.0 + r).pow(totalN)
        val fv = pv * factor
        val verifyPv = fv / factor
        return MathVerificationResult(
            title = "Future Value (ভবিষ্যৎ মূল্য)",
            givenBn = "বর্তমান মূল্য (PV) = ${fmt(pv)} টাকা\nসুদের হার (i) = ${fmt(annualRatePct)}%\nসময় (n) = $years বছর\nচক্রবৃদ্ধি (m) = $compoundingPerYear",
            requiredBn = "ভবিষ্যৎ মূল্য (FV) নির্ণয় করতে হবে।",
            formulaText = "FV = PV × (1 + i/m)^(n × m)",
            explanationBn = "PV হলো আজকের বিনিয়োগকৃত মূলধন, এবং (1 + i/m)^(n×m) হলো চক্রবৃদ্ধি উৎপাদক (Compounding Factor)।",
            substitutionText = "FV = ${fmt(pv)} × (1 + ${fmt4(r)})^($totalN)",
            stepsText = "১) r = ${fmt4(r)}, মোট সময়কাল = ${fmt(totalN)}\n২) (1 + r)^n = ${fmt4(factor)}\n৩) FV = ${fmt(pv)} × ${fmt4(factor)} = ${fmt(fv)} টাকা",
            finalAnswerText = "ভবিষ্যৎ মূল্য (FV) = ${fmt(fv)} টাকা",
            verificationText = "যাচাই: FV ÷ (1 + r)^n = ${fmt(fv)} ÷ ${fmt4(factor)} = ${fmt(verifyPv)} টাকা (প্রদত্ত PV-এর সমান)।",
            numericSummary = mapOf("FV" to fv, "InterestEarned" to (fv - pv))
        )
    }

    fun computeAnnuityPV(pmt: Double, ratePct: Double, periods: Int, isDue: Boolean = false): MathVerificationResult {
        require(periods > 0 && ratePct >= 0) { "Periods must be > 0" }
        val r = ratePct / 100.0
        val ordinaryPva = if (r == 0.0) pmt * periods else pmt * ((1.0 - (1.0 + r).pow(-periods)) / r)
        val finalPva = if (isDue) ordinaryPva * (1.0 + r) else ordinaryPva
        val labelBn = if (isDue) "অগ্রিম বার্ষিক বৃত্তি (Annuity Due)" else "সাধারণ বার্ষিক বৃত্তি (Ordinary Annuity)"
        return MathVerificationResult(
            title = "Present Value of Annuity ($labelBn)",
            givenBn = "কিস্তির পরিমাণ (A/PMT) = ${fmt(pmt)} টাকা\nসুদের হার (r) = ${fmt(ratePct)}%\nকিস্তির সংখ্যা (n) = $periods\nধরন = $labelBn",
            requiredBn = "বার্ষিক বৃত্তির বর্তমান মূল্য (PVA) নির্ণয় করতে হবে।",
            formulaText = if (isDue) "PVA(Due) = A × [(1 - (1 + r)^-n) / r] × (1 + r)" else "PVA = A × [(1 - (1 + r)^-n) / r]",
            explanationBn = "প্রতিটি কিস্তির পরিমাণ সমান হলে এই সূত্রের মাধ্যমে সব কিস্তির আজকের সমতুল্য মূল্য বের করা হয়।",
            substitutionText = "PVA = ${fmt(pmt)} × [(1 - (1 + ${fmt4(r)})^-$periods) / ${fmt4(r)}]" + if (isDue) " × (1 + ${fmt4(r)})" else "",
            stepsText = "১) Ordinary PVA = ${fmt(ordinaryPva)} টাকা\n" + if (isDue) "২) Annuity Due গুণক (1 + r) = ${fmt4(1 + r)}\n৩) PVA(Due) = ${fmt(finalPva)} টাকা" else "২) মোট বর্তমান মূল্য = ${fmt(finalPva)} টাকা",
            finalAnswerText = "PVA = ${fmt(finalPva)} টাকা",
            verificationText = "যাচাই: মোট নগদ প্রবাহ = ${fmt(pmt * periods)} টাকা; বাট্টাকৃত বর্তমান মূল্য সর্বদা মোট প্রবাহের চেয়ে কম (${fmt(finalPva)} < ${fmt(pmt * periods)})।",
            numericSummary = mapOf("PVA" to finalPva)
        )
    }

    fun computeAnnuityFV(pmt: Double, ratePct: Double, periods: Int, isDue: Boolean = false): MathVerificationResult {
        require(periods > 0 && ratePct >= 0) { "Periods must be > 0" }
        val r = ratePct / 100.0
        val ordinaryFva = if (r == 0.0) pmt * periods else pmt * (((1.0 + r).pow(periods) - 1.0) / r)
        val finalFva = if (isDue) ordinaryFva * (1.0 + r) else ordinaryFva
        val labelBn = if (isDue) "অগ্রিম বার্ষিক বৃত্তি (Annuity Due)" else "সাধারণ বার্ষিক বৃত্তি (Ordinary Annuity)"
        return MathVerificationResult(
            title = "Future Value of Annuity ($labelBn)",
            givenBn = "কিস্তি (A/PMT) = ${fmt(pmt)} টাকা, সুদ (r) = ${fmt(ratePct)}%, সময় (n) = $periods, ধরন = $labelBn",
            requiredBn = "বার্ষিক বৃত্তির ভবিষ্যৎ মূল্য (FVA) নির্ণয়।",
            formulaText = if (isDue) "FVA(Due) = A × [((1 + r)^n - 1) / r] × (1 + r)" else "FVA = A × [((1 + r)^n - 1) / r]",
            explanationBn = "প্রতি বছর নির্দিষ্ট পরিমাণ অর্থ জমা করলে মেয়াদ শেষে সুদসহ মোট সঞ্চয়ের পরিমাণ FVA সূত্র দিয়ে নির্ণয় করা হয়।",
            substitutionText = "FVA = ${fmt(pmt)} × [((1 + ${fmt4(r)})^$periods - 1) / ${fmt4(r)}]",
            stepsText = "১) Ordinary FVA = ${fmt(ordinaryFva)} টাকা\n২) চূড়ান্ত FVA = ${fmt(finalFva)} টাকা",
            finalAnswerText = "FVA = ${fmt(finalFva)} টাকা",
            verificationText = "যাচাই: মূল জমা = ${fmt(pmt * periods)} টাকা; অর্জিত সুদ = ${fmt(finalFva - pmt * periods)} টাকা।",
            numericSummary = mapOf("FVA" to finalFva)
        )
    }

    fun computeNpvAndIrr(initialInvestment: Double, discountRatePct: Double, cashFlows: List<Double>): MathVerificationResult {
        require(initialInvestment > 0 && cashFlows.isNotEmpty()) { "Initial investment > 0 and at least 1 cash flow required" }
        val r = discountRatePct / 100.0
        val pvSteps = StringBuilder()
        var totalPv = 0.0
        cashFlows.forEachIndexed { idx, cf ->
            val year = idx + 1
            val df = 1.0 / (1.0 + r).pow(year)
            val pv = cf * df
            totalPv += pv
            pvSteps.append("বছর $year: CF = ${fmt(cf)}, PVIF(${fmt(discountRatePct)}%, $year) = ${fmt4(df)}, PV = ${fmt(pv)}\n")
        }
        val npv = totalPv - initialInvestment
        val pi = totalPv / initialInvestment
        val irrPct = solveIrrPercent(initialInvestment, cashFlows)

        val npvAtIrr = irrPct?.let { pct ->
            val ir = pct / 100.0
            cashFlows.mapIndexed { idx, cf -> cf / (1.0 + ir).pow(idx + 1) }.sum() - initialInvestment
        }

        val irrText = irrPct?.let { "${fmt(it)}%" } ?: "নির্ণয়যোগ্য নয় (সব নগদ প্রবাহের যোগফল ঋণাত্মক বা সাইন পরিবর্তন নেই)"
        val decisionBn = if (npv >= 0) "প্রকল্পটি গ্রহণযোগ্য (NPV ≥ 0 এবং PI ≥ 1)" else "প্রকল্পটি বর্জনযোগ্য (NPV < 0)"

        return MathVerificationResult(
            title = "Capital Budgeting (NPV, PI & IRR)",
            givenBn = "প্রাথমিক বিনিয়োগ (NCO) = ${fmt(initialInvestment)} টাকা\nবাট্টার হার (k) = ${fmt(discountRatePct)}%\nনগদ আন্তঃপ্রবাহ (CF₁..CFₙ) = ${cashFlows.joinToString(", ") { fmt(it) }}",
            requiredBn = "নিট বর্তমান মূল্য (NPV), মুনাফাযোগ্যতা সূচক (PI) ও অভ্যন্তরীণ আয়ের হার (IRR) নির্ণয়।",
            formulaText = "NPV = Σ [CFₜ / (1 + k)ᵗ] - NCO\nPI = Total PV / NCO\nIRR: যে হারে NPV = 0",
            explanationBn = "মূলধন বাজেটিংয়ে প্রকল্পের নিট লাভজনকতা যাচাইয়ের জন্য ভবিষ্যৎ নগদ প্রবাহগুলোকে মূলধন ব্যয়ের (k) মাধ্যমে বর্তমান মূল্যে রূপান্তর করা হয়।",
            substitutionText = "Total PV = ${fmt(totalPv)}, NCO = ${fmt(initialInvestment)}",
            stepsText = "${pvSteps}মোট বর্তমান মূল্য (Total PV) = ${fmt(totalPv)} টাকা\nNPV = ${fmt(totalPv)} - ${fmt(initialInvestment)} = ${fmt(npv)} টাকা\nPI = ${fmt(totalPv)} / ${fmt(initialInvestment)} = ${fmt4(pi)}\nIRR = $irrText",
            finalAnswerText = "NPV = ${fmt(npv)} টাকা | PI = ${fmt4(pi)} | IRR = $irrText\nসিদ্ধান্ত: $decisionBn",
            verificationText = if (irrPct != null && npvAtIrr != null) {
                "যাচাই: IRR (${fmt(irrPct)}%) হারে বাট্টাকরণ করলে NPV = ${fmt4(npvAtIrr)} টাকা (≈ 0) হয়, যা হিসাবের নির্ভুলতা প্রমাণ করে।"
            } else {
                "যাচাই: Total PV (${fmt(totalPv)}) - NCO (${fmt(initialInvestment)}) = ${fmt(npv)} টাকা।"
            },
            numericSummary = buildMap {
                put("TotalPV", totalPv)
                put("NPV", npv)
                put("PI", pi)
                if (irrPct != null) put("IRR", irrPct)
            }
        )
    }

    fun solveIrrPercent(initialInvestment: Double, cashFlows: List<Double>): Double? {
        fun npvAt(rate: Double): Double {
            if (rate <= -0.999) return Double.POSITIVE_INFINITY
            return cashFlows.mapIndexed { idx, cf ->
                cf / (1.0 + rate).pow(idx + 1)
            }.sum() - initialInvestment
        }
        var low = -0.95
        var high = 5.0
        var fLow = npvAt(low)
        var fHigh = npvAt(high)
        if (fLow * fHigh > 0) {
            high = 20.0
            fHigh = npvAt(high)
            if (fLow * fHigh > 0) return null
        }
        repeat(100) {
            val mid = (low + high) / 2.0
            val fMid = npvAt(mid)
            if (abs(fMid) < 1e-7) return mid * 100.0
            if (fLow * fMid <= 0) {
                high = mid
                fHigh = fMid
            } else {
                low = mid
                fLow = fMid
            }
        }
        return ((low + high) / 2.0) * 100.0
    }

    fun computeBreakEven(fixedCost: Double, sellingPrice: Double, variableCost: Double, actualSalesUnits: Double? = null): MathVerificationResult {
        val cmPerUnit = sellingPrice - variableCost
        require(cmPerUnit > 0) { "Selling Price must be greater than Variable Cost per unit" }
        val pvRatio = cmPerUnit / sellingPrice
        val bepUnits = fixedCost / cmPerUnit
        val bepTaka = fixedCost / pvRatio
        val mosText = if (actualSalesUnits != null && actualSalesUnits > 0) {
            val actualSalesTk = actualSalesUnits * sellingPrice
            val mosUnits = actualSalesUnits - bepUnits
            val mosTk = actualSalesTk - bepTaka
            val mosPct = (mosTk / actualSalesTk) * 100.0
            val profit = (actualSalesUnits * cmPerUnit) - fixedCost
            "\nপ্রকৃত বিক্রয়ে মুনাফা = ${fmt(profit)} টাকা\nনিরাপত্তা প্রান্ত (MOS) = ${fmt(mosUnits)} একক বা ${fmt(mosTk)} টাকা (${fmt(mosPct)}%)"
        } else ""

        return MathVerificationResult(
            title = "Break-Even & CVP Analysis (সমচ্ছেদ বিশ্লেষণ)",
            givenBn = "স্থায়ী ব্যয় (FC) = ${fmt(fixedCost)} টাকা\nএকক প্রতি বিক্রয়মূল্য (SP) = ${fmt(sellingPrice)} টাকা\nএকক প্রতি পরিবর্তনশীল ব্যয় (VC) = ${fmt(variableCost)} টাকা" +
                if (actualSalesUnits != null) "\nপ্রকৃত বিক্রয় একক = ${fmt(actualSalesUnits)} একক" else "",
            requiredBn = "দত্তাংশ (CM), P/V অনুপাত, সমচ্ছেদ বিন্দু (একক ও টাকায়) নির্ণয়।",
            formulaText = "CM = SP - VC\nP/V Ratio = (CM / SP) × 100\nBEP (Units) = FC / CM\nBEP (Tk) = FC / P/V Ratio",
            explanationBn = "সমচ্ছেদ বিন্দু হলো সেই বিক্রয় পরিমাণ যেখানে মোট আয় এবং মোট ব্যয় সমান হয় অর্থাৎ লাভ বা ক্ষতি শূন্য।",
            substitutionText = "CM = ${fmt(sellingPrice)} - ${fmt(variableCost)} = ${fmt(cmPerUnit)}\nBEP(Units) = ${fmt(fixedCost)} / ${fmt(cmPerUnit)}",
            stepsText = "১) একক প্রতি দত্তাংশ (CM) = ${fmt(cmPerUnit)} টাকা\n২) P/V অনুপাত = ${fmt(pvRatio * 100)}%\n৩) BEP (একক) = ${fmt(bepUnits)} একক\n৪) BEP (টাকা) = ${fmt(bepTaka)} টাকা$mosText",
            finalAnswerText = "BEP = ${fmt(bepUnits)} একক বা ${fmt(bepTaka)} টাকা | P/V Ratio = ${fmt(pvRatio * 100)}%",
            verificationText = "যাচাই: BEP এককে মোট দত্তাংশ = ${fmt(bepUnits)} × ${fmt(cmPerUnit)} = ${fmt(bepUnits * cmPerUnit)} টাকা (স্থায়ী ব্যয় ${fmt(fixedCost)} টাকার সমান, তাই মুনাফা = 0)।",
            numericSummary = mapOf("CM" to cmPerUnit, "PVRatioPct" to (pvRatio * 100.0), "BepUnits" to bepUnits, "BepTaka" to bepTaka)
        )
    }

    fun computeDepreciation(cost: Double, salvage: Double, lifeYears: Int, dbmRatePct: Double = 20.0): MathVerificationResult {
        require(lifeYears > 0 && cost >= salvage) { "Cost must be >= salvage and life > 0" }
        val slmAnnual = (cost - salvage) / lifeYears
        val slmRate = (slmAnnual / (cost - salvage).coerceAtLeast(1.0)) * 100.0
        val sydSum = lifeYears * (lifeYears + 1) / 2.0
        val sydYear1 = (cost - salvage) * (lifeYears / sydSum)

        val dbmSchedule = StringBuilder()
        var bookVal = cost
        val rate = dbmRatePct / 100.0
        for (yr in 1..lifeYears.coerceAtMost(5)) {
            val dep = bookVal * rate
            bookVal -= dep
            dbmSchedule.append("বছর $yr (DBM ${fmt(dbmRatePct)}%): অবচয় = ${fmt(dep)}, সমাপনী বইমূল্য = ${fmt(bookVal)}\n")
        }

        return MathVerificationResult(
            title = "Depreciation Calculation (অবচয় হিসাব)",
            givenBn = "সম্পত্তির ক্রয়মূল্য = ${fmt(cost)} টাকা\nভগ্নাবশেষ মূল্য = ${fmt(salvage)} টাকা\nআয়ুষ্কাল = $lifeYears বছর\nDBM হার = ${fmt(dbmRatePct)}%",
            requiredBn = "সরলরৈখিক (SLM), ক্রমহ্রাসমান জের (DBM) ও বর্ষসংখ্যা সমষ্টি পদ্ধতিতে (SYD) অবচয় নির্ণয়।",
            formulaText = "SLM = (Cost - Salvage) / Life\nDBM = Book Value × Rate\nSYD Year 1 = (Cost - Salvage) × (n / Σn)",
            explanationBn = "স্থায়ী সম্পত্তির মূল্য ব্যবহারের ফলে যে হ্রাস ঘটে তাকে অবচয় বলে।",
            substitutionText = "SLM = (${fmt(cost)} - ${fmt(salvage)}) / $lifeYears",
            stepsText = "১) সরলরৈখিক বার্ষিক অবচয় = ${fmt(slmAnnual)} টাকা (হার ${fmt(slmRate)}%)\n২) SYD প্রথম বছরের অবচয় = ${fmt(sydYear1)} টাকা\n৩) ক্রমহ্রাসমান জের সূচি:\n$dbmSchedule",
            finalAnswerText = "SLM বার্ষিক অবচয় = ${fmt(slmAnnual)} টাকা | SYD ১ম বছর = ${fmt(sydYear1)} টাকা",
            verificationText = "যাচাই: SLM অনুযায়ী $lifeYears বছরে মোট অবচয় = ${fmt(slmAnnual * lifeYears)} টাকা; ক্রয়মূল্য - মোট অবচয় = ${fmt(cost - slmAnnual * lifeYears)} টাকা (ভগ্নাবশেষ মূল্যের সমান)।",
            numericSummary = mapOf("SLM" to slmAnnual, "SYD1" to sydYear1)
        )
    }

    fun computeRiskAndReturn(returnsPct: List<Double>, probabilities: List<Double>? = null): MathVerificationResult {
        require(returnsPct.isNotEmpty()) { "At least 1 return value required" }
        val probs = if (probabilities.isNullOrEmpty()) {
            List(returnsPct.size) { 1.0 / returnsPct.size }
        } else {
            require(probabilities.size == returnsPct.size) { "Returns and probabilities count must match" }
            val sumP = probabilities.sum()
            require(abs(sumP - 1.0) < 0.02) { "Sum of probabilities must equal 1.0 (currently ${fmt4(sumP)})" }
            probabilities
        }
        val expectedReturn = returnsPct.zip(probs).sumOf { (r, p) -> r * p }
        val variance = if (probabilities.isNullOrEmpty() && returnsPct.size > 1) {
            returnsPct.sumOf { (it - expectedReturn).pow(2) } / (returnsPct.size - 1)
        } else {
            returnsPct.zip(probs).sumOf { (r, p) -> ((r - expectedReturn).pow(2)) * p }
        }
        val stdDev = sqrt(variance)
        val cv = if (expectedReturn != 0.0) stdDev / abs(expectedReturn) else 0.0

        return MathVerificationResult(
            title = "Expected Return, Variance & Standard Deviation",
            givenBn = "আয়ের হারসমূহ (%) = ${returnsPct.joinToString(", ") { fmt(it) }}\n" +
                if (probabilities.isNullOrEmpty()) "সমান সম্ভাবনা / নমুনা তথ্য (Sample n = ${returnsPct.size})"
                else "সম্ভাবনাসমূহ = ${probs.joinToString(", ") { fmt4(it) }}",
            requiredBn = "প্রত্যাশিত আয় (E(R)), ভেদাঙ্ক (σ²), আদর্শ বিচ্যুতি (σ) ও বিভেদাঙ্ক (CV) নির্ণয়।",
            formulaText = "E(R) = Σ(Rᵢ × Pᵢ)\nσ² = Σ[(Rᵢ - E(R))² × Pᵢ]\nσ = √σ²\nCV = σ / E(R)",
            explanationBn = "আদর্শ বিচ্যুতি (σ) বিনিয়োগের মোট ঝুঁকি পরিমাপ করে এবং CV প্রতি একক আয়ের বিপরীতে ঝুঁকি নির্দেশ করে।",
            substitutionText = "E(R) = ${fmt4(expectedReturn)}%, σ² = ${fmt4(variance)}",
            stepsText = "১) প্রত্যাশিত আয় E(R) = ${fmt(expectedReturn)}%\n২) ভেদাঙ্ক (Variance) = ${fmt4(variance)}\n৩) আদর্শ বিচ্যুতি (σ) = √${fmt4(variance)} = ${fmt4(stdDev)}%\n৪) বিভেদাঙ্ক (CV) = ${fmt4(cv)}",
            finalAnswerText = "E(R) = ${fmt(expectedReturn)}% | σ = ${fmt(stdDev)}% | CV = ${fmt4(cv)}",
            verificationText = "যাচাই: σ² = (${fmt4(stdDev)})² = ${fmt4(stdDev * stdDev)} (ভেদাঙ্কের সমান)।",
            numericSummary = mapOf("ExpectedReturn" to expectedReturn, "StdDev" to stdDev, "CV" to cv)
        )
    }

    fun computeCorrelation(xs: List<Double>, ys: List<Double>): MathVerificationResult {
        require(xs.size >= 2 && xs.size == ys.size) { "Series X and Y must have the same length (>= 2)" }
        val n = xs.size
        val meanX = xs.average()
        val meanY = ys.average()
        var num = 0.0
        var denX = 0.0
        var denY = 0.0
        for (i in 0 until n) {
            val dx = xs[i] - meanX
            val dy = ys[i] - meanY
            num += dx * dy
            denX += dx * dx
            denY += dy * dy
        }
        val den = sqrt(denX * denY)
        require(den > 0) { "Variance of X and Y must be non-zero" }
        val r = num / den
        val interp = when {
            r > 0.7 -> "উচ্চ ধনাত্মক সহসম্বন্ধ"
            r > 0.0 -> "ধনাত্মক সহসম্বন্ধ"
            r < -0.7 -> "উচ্চ ঋণাত্মক সহসম্বন্ধ (পোর্টফোলিও ঝুঁকি কমাতে কার্যকর)"
            r < 0.0 -> "ঋণাত্মক সহসম্বন্ধ"
            else -> "শূন্য সহসম্বন্ধ"
        }
        return MathVerificationResult(
            title = "Correlation Coefficient (সহসম্বন্ধ গুণাঙ্ক r)",
            givenBn = "X = ${xs.joinToString(", ") { fmt(it) }}\nY = ${ys.joinToString(", ") { fmt(it) }}",
            requiredBn = "পিয়ারসনের সহসম্বন্ধ গুণাঙ্ক (r) নির্ণয়।",
            formulaText = "r = Σ[(X - X̄)(Y - Ȳ)] / √[Σ(X - X̄)² × Σ(Y - Ȳ)²]",
            explanationBn = "r এর মান -1 থেকে +1 এর মধ্যে থাকে। ঋণাত্মক r পোর্টফোলিও বৈচিত্র্যকরণে ঝুঁকি কমায়।",
            substitutionText = "Σdx·dy = ${fmt4(num)}, Σdx² = ${fmt4(denX)}, Σdy² = ${fmt4(denY)}",
            stepsText = "১) X̄ = ${fmt4(meanX)}, Ȳ = ${fmt4(meanY)}\n২) লব = ${fmt4(num)}\n৩) হর = √(${fmt4(denX)} × ${fmt4(denY)}) = ${fmt4(den)}\n৪) r = ${fmt4(r)} ($interp)",
            finalAnswerText = "r = ${fmt4(r)} ($interp)",
            verificationText = "যাচাই: সহসম্বন্ধ গুণাঙ্ক r সর্বদা -1 ≤ r ≤ +1 সীমার মধ্যে থাকে; প্রাপ্ত মান ${fmt4(r)} বৈধ।",
            numericSummary = mapOf("r" to r)
        )
    }

    fun computeMaterialVariance(sq: Double, sp: Double, aq: Double, ap: Double): MathVerificationResult {
        val standardCost = sq * sp
        val actualCost = aq * ap
        val mcv = standardCost - actualCost
        val mpv = (sp - ap) * aq
        val muv = (sq - aq) * sp
        fun tag(v: Double) = if (v >= 0) "${fmt(v)} (Favourable / অনুকূল)" else "${fmt(abs(v))} (Adverse / প্রতিকূল)"
        return MathVerificationResult(
            title = "Material Variance Analysis (কাঁচামাল বিচ্যুতি)",
            givenBn = "প্রমিত পরিমাণ (SQ) = ${fmt(sq)}, প্রমিত দর (SP) = ${fmt(sp)}\nপ্রকৃত পরিমাণ (AQ) = ${fmt(aq)}, প্রকৃত দর (AP) = ${fmt(ap)}",
            requiredBn = "MCV, MPV এবং MUV নির্ণয় ও যাচাই।",
            formulaText = "MCV = (SQ×SP) - (AQ×AP)\nMPV = (SP - AP) × AQ\nMUV = (SQ - AQ) × SP",
            explanationBn = "ধনাত্মক ফলাফল অনুকূল (Favourable) এবং ঋণাত্মক ফলাফল প্রতিকূল (Adverse) বিচ্যুতি নির্দেশ করে।",
            substitutionText = "MCV = (${fmt(sq)}×${fmt(sp)}) - (${fmt(aq)}×${fmt(ap)})",
            stepsText = "১) MCV = ${fmt(standardCost)} - ${fmt(actualCost)} = ${tag(mcv)}\n২) MPV = (${fmt(sp)} - ${fmt(ap)}) × ${fmt(aq)} = ${tag(mpv)}\n৩) MUV = (${fmt(sq)} - ${fmt(aq)}) × ${fmt(sp)} = ${tag(muv)}",
            finalAnswerText = "MCV = ${tag(mcv)}\nMPV = ${tag(mpv)}\nMUV = ${tag(muv)}",
            verificationText = "যাচাই: MPV + MUV = ${fmt(mpv)} + ${fmt(muv)} = ${fmt(mpv + muv)} (যা MCV = ${fmt(mcv)} এর সমান)।",
            numericSummary = mapOf("MCV" to mcv, "MPV" to mpv, "MUV" to muv)
        )
    }

    fun computeEoq(annualDemand: Double, orderingCost: Double, carryingCost: Double): MathVerificationResult {
        require(annualDemand > 0 && orderingCost > 0 && carryingCost > 0) { "All EOQ inputs must be > 0" }
        val eoq = sqrt((2.0 * annualDemand * orderingCost) / carryingCost)
        val ordersPerYear = annualDemand / eoq
        val totalOrderCost = ordersPerYear * orderingCost
        val totalCarryCost = (eoq / 2.0) * carryingCost
        return MathVerificationResult(
            title = "Economic Order Quantity (EOQ)",
            givenBn = "বার্ষিক চাহিদা (A) = ${fmt(annualDemand)} একক\nপ্রতি ফরমায়েশ ব্যয় (O) = ${fmt(orderingCost)} টাকা\nএকক প্রতি বহন ব্যয় (C) = ${fmt(carryingCost)} টাকা",
            requiredBn = "মিতব্যয়ী ফরমায়েশ পরিমাণ (EOQ) এবং মোট মজুত ব্যয় নির্ণয়।",
            formulaText = "EOQ = √[(2 × A × O) / C]",
            explanationBn = "EOQ স্তরে বার্ষিক ফরমায়েশ ব্যয় ও বহন ব্যয় সমান হয় এবং মোট মজুত ব্যয় সর্বনিম্ন থাকে।",
            substitutionText = "EOQ = √[(2 × ${fmt(annualDemand)} × ${fmt(orderingCost)}) / ${fmt(carryingCost)}]",
            stepsText = "১) 2×A×O = ${fmt(2.0 * annualDemand * orderingCost)}\n২) EOQ = ${fmt(eoq)} একক\n৩) বার্ষিক ফরমায়েশ সংখ্যা = ${fmt(ordersPerYear)} বার\n৪) মোট ব্যয় = ${fmt(totalOrderCost + totalCarryCost)} টাকা",
            finalAnswerText = "EOQ = ${fmt(eoq)} একক",
            verificationText = "যাচাই: EOQ-তে ফরমায়েশ ব্যয় (${fmt(totalOrderCost)}) এবং বহন ব্যয় (${fmt(totalCarryCost)}) ঠিক সমান!",
            numericSummary = mapOf("EOQ" to eoq, "TotalCost" to (totalOrderCost + totalCarryCost))
        )
    }
}
