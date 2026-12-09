package com.example.data

import com.example.math.MathCalculatorType

data class AccountingFormula(
    val id: String,
    val nameEn: String,
    val nameBn: String,
    val expression: String,
    val variablesBn: String,
    val explanationBn: String,
    val subjectCode: String,
    val chapter: String,
    val whenToUseBn: String,
    val solvedExampleBn: String,
    val calculatorType: MathCalculatorType? = null
)

object FormulaCatalog {
    val allFormulas: List<AccountingFormula> = listOf(
        // 232513 - Financial Management
        AccountingFormula(
            id = "fm_pv_lump",
            nameEn = "Present Value (Single Cash Flow)",
            nameBn = "এককালীন নগদ প্রবাহের বর্তমান মূল্য",
            expression = "PV = FV / (1 + i/m)^(n × m)",
            variablesBn = "PV = বর্তমান মূল্য, FV = ভবিষ্যৎ মূল্য, i = বার্ষিক সুদের হার, m = বছরে চক্রবৃদ্ধি সংখ্যা, n = বছর",
            explanationBn = "ভবিষ্যতে নির্দিষ্ট সময়ে প্রাপ্ত অর্থের আজকের ন্যায্য মূল্য নির্ণয়ে এই সূত্র ব্যবহৃত হয়।",
            subjectCode = "232513",
            chapter = "Time Value of Money",
            whenToUseBn = "যখন ভবিষ্যতে এককালীন একটি নির্দিষ্ট টাকা পাওয়া যাবে বা পরিশোধ করতে হবে।",
            solvedExampleBn = "৫ বছর পর ১০% চক্রবৃদ্ধি সুদে ৫০,০০০ টাকা পেতে হলে আজ জমা দিতে হবে: PV = ৫০,০০০ / (১.১০)⁵ = ৩১,০৪৬.০৭ টাকা।",
            calculatorType = MathCalculatorType.PV_LUMP
        ),
        AccountingFormula(
            id = "fm_fv_lump",
            nameEn = "Future Value (Single Cash Flow)",
            nameBn = "এককালীন নগদ প্রবাহের ভবিষ্যৎ মূল্য",
            expression = "FV = PV × (1 + i/m)^(n × m)",
            variablesBn = "FV = ভবিষ্যৎ মূল্য, PV = বর্তমান মূলধন, i = বার্ষিক সুদের হার, m = চক্রবৃদ্ধি, n = বছর",
            explanationBn = "আজ বিনিয়োগ করা অর্থ নির্দিষ্ট মেয়াদ শেষে চক্রবৃদ্ধি সুদসহ কত টাকায় পরিণত হবে তা নির্ণয় করে।",
            subjectCode = "232513",
            chapter = "Time Value of Money",
            whenToUseBn = "স্থায়ী আমানত বা এককালীন বিনিয়োগের মেয়াদান্তে প্রাপ্য অর্থ বের করতে।",
            solvedExampleBn = "২০,০০০ টাকা ১২% অর্ধবার্ষিক চক্রবৃদ্ধিতে ৪ বছরে হবে: FV = ২০,০০০ × (১.০৬)⁸ = ৩১,৮৭৬.৯৬ টাকা।",
            calculatorType = MathCalculatorType.FV_LUMP
        ),
        AccountingFormula(
            id = "fm_pva",
            nameEn = "Present Value of Ordinary Annuity",
            nameBn = "সাধারণ বার্ষিক বৃত্তির বর্তমান মূল্য",
            expression = "PVA = A × [(1 - (1 + r)^(-n)) / r]",
            variablesBn = "A = প্রতি কিস্তির পরিমাণ, r = পর্যায়ভিত্তিক সুদের হার, n = মোট কিস্তির সংখ্যা",
            explanationBn = "প্রতি বছর শেষে সমান কিস্তি প্রাপ্তি বা ঋণের কিস্তি পরিশোধের আজকের সমতুল্য মূল্য বের করে।",
            subjectCode = "232513",
            chapter = "Time Value of Money",
            whenToUseBn = "ব্যাংক ঋণের কিস্তি, বন্ড মূল্যায়ন বা সমান বার্ষিক নগদ প্রবাহের বর্তমান মূল্য বের করতে।",
            solvedExampleBn = "প্রতি বছর শেষে ১০,০০০ টাকা করে ৫ বছর ১০% হারে পেলে: PVA = ১০,০০০ × [(১ - ১.১০⁻⁵) / ০.১০] = ৩৭,৯০৭.৮৭ টাকা।",
            calculatorType = MathCalculatorType.PVA
        ),
        AccountingFormula(
            id = "fm_fva",
            nameEn = "Future Value of Annuity",
            nameBn = "বার্ষিক বৃত্তির ভবিষ্যৎ মূল্য",
            expression = "FVA = A × [((1 + r)^n - 1) / r]",
            variablesBn = "A = সমান কিস্তি, r = সুদের হার, n = কিস্তির সংখ্যা",
            explanationBn = "নিয়মিত সমান পরিমাণ সঞ্চয় করলে মেয়াদ শেষে সুদ-আসলে মোট সঞ্চয়ের পরিমাণ নির্ণয় করে।",
            subjectCode = "232513",
            chapter = "Time Value of Money",
            whenToUseBn = "ডিপিএস (DPS), সিঙ্কিং ফান্ড বা পেনশন তহবিলের ভবিষ্যৎ সঞ্চয় নির্ণয়ে।",
            solvedExampleBn = "প্রতি বছর ৫,০০০ টাকা ৮% সুদে ৪ বছর জমালে: FVA = ৫,০০০ × [(১.০৮⁴ - ১) / ০.০৮] = ২২,৫৩০.৫৬ টাকা।",
            calculatorType = MathCalculatorType.FVA
        ),
        AccountingFormula(
            id = "fm_npv",
            nameEn = "Net Present Value (NPV)",
            nameBn = "নিট বর্তমান মূল্য (NPV)",
            expression = "NPV = Σ [CFₜ / (1 + k)ᵗ] - NCO",
            variablesBn = "CFₜ = t-তম বছরের নগদ আন্তঃপ্রবাহ, k = মূলধন ব্যয়/বাট্টার হার, NCO = প্রাথমিক বিনিয়োগ",
            explanationBn = "প্রকল্পের সব ভবিষ্যৎ নগদ প্রবাহের বর্তমান মূল্য থেকে প্রাথমিক বিনিয়োগ বাদ দিলে NPV পাওয়া যায়। NPV ≥ 0 হলে প্রকল্প গ্রহণযোগ্য।",
            subjectCode = "232513",
            chapter = "Capital Budgeting",
            whenToUseBn = "দীর্ঘমেয়াদি বিনিয়োগ প্রকল্পের লাভজনকতা ও গ্রহণযোগ্যতা যাচাই করতে।",
            solvedExampleBn = "বিনিয়োগ ১,০০,০০০ টাকা, বাট্টার হার ১০%, ৩ বছরে নগদ প্রবাহ ৪০,০০০ / ৫০,০০০ / ৪০,০০০ টাকা হলে NPV = ৭,১৩৭.৪৯ টাকা (গ্রহণযোগ্য)।",
            calculatorType = MathCalculatorType.NPV_IRR
        ),
        AccountingFormula(
            id = "fm_irr",
            nameEn = "Internal Rate of Return (IRR)",
            nameBn = "অভ্যন্তরীণ আয়ের হার (IRR)",
            expression = "IRR = L + [NPV_L / (NPV_L - NPV_H)] × (H - L)",
            variablesBn = "L = নিম্ন বাট্টার হার (ধনাত্মক NPV), H = উচ্চ বাট্টার হার (ঋণাত্মক NPV)",
            explanationBn = "যে বাট্টার হারে প্রকল্পের NPV ঠিক শূন্য হয়, তাকে IRR বলে। IRR > মূলধন ব্যয় হলে প্রকল্প গ্রহণযোগ্য।",
            subjectCode = "232513",
            chapter = "Capital Budgeting",
            whenToUseBn = "প্রকল্পের প্রকৃত শতকরা আয়ের হার নির্ণয় করে মূলধন ব্যয়ের সাথে তুলনা করতে।",
            solvedExampleBn = "L = ১২%-এ NPV = ৪,২০০ এবং H = ১৫%-এ NPV = -১,৮০০ হলে IRR = ১২ + [৪,২০০ / (৪,২০০ + ১,৮০০)] × ৩ = ১৪.১%।",
            calculatorType = MathCalculatorType.NPV_IRR
        ),
        AccountingFormula(
            id = "fm_wacc",
            nameEn = "Weighted Average Cost of Capital (WACC)",
            nameBn = "ভারযুক্ত গড় মূলধন ব্যয় (WACC)",
            expression = "WACC = (w_d × K_d(1-T)) + (w_p × K_p) + (w_e × K_e)",
            variablesBn = "w = মূলধন কাঠামোর ভার, K_d = কর-পূর্ব ঋণ ব্যয়, T = কর হার, K_p = অগ্রাধিকার শেয়ার ব্যয়, K_e = সাধারণ শেয়ার ব্যয়",
            explanationBn = "প্রতিষ্ঠানের সব ধরনের মূলধন উৎসের ভারযুক্ত গড় খরচ নির্ণয় করে, যা বিনিয়োগ সিদ্ধান্তের ন্যূনতম কাট-অফ হার।",
            subjectCode = "232513",
            chapter = "Cost of Capital",
            whenToUseBn = "মূলধন কাঠামোর সামগ্রিক খরচ ও বাট্টার হার (k) নির্ণয় করতে।",
            solvedExampleBn = "ঋণ ৪০% (কর-পরবর্তী ব্যয় ৬%) ও ইক্যুইটি ৬০% (ব্যয় ১৪%) হলে WACC = (০.৪×৬%) + (০.৬×১৪%) = ১০.৮%।"
        ),
        AccountingFormula(
            id = "fm_capm",
            nameEn = "CAPM Required Return",
            nameBn = "CAPM অনুযায়ী প্রত্যাশিত আয়",
            expression = "K_e = R_f + β × (R_m - R_f)",
            variablesBn = "R_f = ঝুঁকিমুক্ত আয়ের হার, β = বাজার সংবেদনশীলতা (Beta), R_m = বাজার আয়ের হার",
            explanationBn = "পদ্ধতিগত ঝুঁকি (Beta) বিবেচনায় একটি শেয়ারের ন্যূনতম প্রয়োজনীয় আয়ের হার নির্ণয় করে।",
            subjectCode = "232513",
            chapter = "Risk and Return",
            whenToUseBn = "সাধারণ শেয়ারের মূলধন ব্যয় (K_e) বা বিনিয়োগের প্রত্যাশিত আয় বের করতে।",
            solvedExampleBn = "R_f = ৬%, R_m = ১৪%, β = ১.২৫ হলে K_e = ৬ + ১.২৫ × (১৪ - ৬) = ১৬%।"
        ),
        AccountingFormula(
            id = "fm_stddev",
            nameEn = "Standard Deviation & CV of Returns",
            nameBn = "আয়ের আদর্শ বিচ্যুতি ও বিভেদাঙ্ক",
            expression = "σ = √[Σ(Rᵢ - E(R))² × Pᵢ]  |  CV = σ / E(R)",
            variablesBn = "Rᵢ = সম্ভাব্য আয়, E(R) = প্রত্যাশিত আয়, Pᵢ = সম্ভাবনা",
            explanationBn = "আদর্শ বিচ্যুতি (σ) মোট ঝুঁকি ও CV প্রতি ১% আয়ের বিপরীতে ঝুঁকি নির্দেশ করে।",
            subjectCode = "232513",
            chapter = "Risk and Return",
            whenToUseBn = "একাধিক শেয়ার বা প্রকল্পের ঝুঁকি তুলনা করতে।",
            solvedExampleBn = "E(R) = ১৫% এবং σ = ৪.৫% হলে CV = ৪.৫ / ১৫ = ০.৩০।",
            calculatorType = MathCalculatorType.PORTFOLIO_RISK
        ),
        AccountingFormula(
            id = "fm_correlation",
            nameEn = "Correlation Coefficient (r)",
            nameBn = "সহসম্বন্ধ গুণাঙ্ক",
            expression = "r = Cov(X,Y) / (σ_X × σ_Y)",
            variablesBn = "Cov(X,Y) = সহভেদাঙ্ক, σ_X ও σ_Y = দুটি সিকিউরিটির আদর্শ বিচ্যুতি",
            explanationBn = "দুটি সম্পদের আয়ের পরস্পর সম্পর্ক (-1 থেকে +1) নির্দেশ করে।",
            subjectCode = "232513",
            chapter = "Portfolio Theory",
            whenToUseBn = "দুটি শেয়ার দিয়ে পোর্টফোলিও গঠন করলে ঝুঁকি কতটা কমবে তা বুঝতে।",
            solvedExampleBn = "Cov(X,Y) = -১৮, σ_X = ৬, σ_Y = ৫ হলে r = -১৮ / ৩০ = -০.৬০।",
            calculatorType = MathCalculatorType.CORRELATION
        ),
        // 232507 - Management Accounting
        AccountingFormula(
            id = "ma_bep_units",
            nameEn = "Break-Even Point (Units & Taka)",
            nameBn = "সমচ্ছেদ বিন্দু (একক ও টাকায়)",
            expression = "BEP (Units) = FC / (SP - VC)  |  BEP (Tk) = FC / P/V Ratio",
            variablesBn = "FC = মোট স্থায়ী ব্যয়, SP = একক বিক্রয়মূল্য, VC = একক পরিবর্তনশীল ব্যয়, P/V Ratio = CM / SP",
            explanationBn = "যে বিক্রয় স্তরে প্রতিষ্ঠান না লাভ করে, না ক্ষতি করে।",
            subjectCode = "232507",
            chapter = "Cost-Volume-Profit (CVP) Analysis",
            whenToUseBn = "ন্যূনতম কত একক বা কত টাকার পণ্য বিক্রি করলে ক্ষতি হবে না তা বের করতে।",
            solvedExampleBn = "FC = ৬০,০০০ টাকা, SP = ৫০ টাকা, VC = ৩০ টাকা হলে CM = ২০ টাকা, BEP = ৬০,০০০ / ২০ = ৩,০০০ একক (১,৫০,০০০ টাকা)।",
            calculatorType = MathCalculatorType.BEP
        ),
        AccountingFormula(
            id = "ma_mos",
            nameEn = "Margin of Safety (MOS)",
            nameBn = "নিরাপত্তা প্রান্ত",
            expression = "MOS = Actual Sales - Break-Even Sales  |  MOS Ratio = (MOS / Actual Sales) × 100",
            variablesBn = "Actual Sales = প্রকৃত/বাজেটকৃত বিক্রয়, BE Sales = সমচ্ছেদ বিক্রয়",
            explanationBn = "সমচ্ছেদ বিন্দুর চেয়ে বিক্রয় কতটুকু বেশি আছে তা নির্দেশ করে; বিক্রয় কত শতাংশ কমলেও ক্ষতি হবে না তা বোঝায়।",
            subjectCode = "232507",
            chapter = "Cost-Volume-Profit (CVP) Analysis",
            whenToUseBn = "প্রতিষ্ঠানের বিক্রয় ঝুঁকির নিরাপত্তা যাচাই করতে।",
            solvedExampleBn = "প্রকৃত বিক্রয় ২,০০,০০০ টাকা ও BEP ১,৫০,০০০ টাকা হলে MOS = ৫০,০০০ টাকা (২৫%)।",
            calculatorType = MathCalculatorType.BEP
        ),
        AccountingFormula(
            id = "ma_target_profit",
            nameEn = "Sales for Target Profit",
            nameBn = "প্রত্যাশিত মুনাফা অর্জনের বিক্রয়",
            expression = "Required Units = (FC + Target Profit) / CM per unit",
            variablesBn = "FC = স্থায়ী ব্যয়, Target Profit = কর-পূর্ব প্রত্যাশিত মুনাফা, CM = একক প্রতি দত্তাংশ",
            explanationBn = "নির্দিষ্ট পরিমাণ মুনাফা অর্জন করতে মোট কত একক বিক্রি করতে হবে তা নির্ণয় করে।",
            subjectCode = "232507",
            chapter = "Cost-Volume-Profit (CVP) Analysis",
            whenToUseBn = "লক্ষ্যমাত্রা মুনাফার জন্য প্রয়োজনীয় বিক্রয় একক বা টাকা নির্ণয়ে।",
            solvedExampleBn = "FC = ৬০,০০০, Target Profit = ৪০,০০০, CM = ২০ হলে প্রয়োজনীয় বিক্রয় = ১,০০,০০০ / ২০ = ৫,০০০ একক।"
        ),
        AccountingFormula(
            id = "ma_current_ratio",
            nameEn = "Current Ratio & Quick Ratio",
            nameBn = "চলতি অনুপাত ও ত্বরিত অনুপাত",
            expression = "Current Ratio = CA / CL  |  Quick Ratio = (CA - Inventory - Prepaid) / CL",
            variablesBn = "CA = চলতি সম্পদ, CL = চলতি দায়",
            explanationBn = "স্বল্পমেয়াদি দায় পরিশোধের সক্ষমতা পরিমাপ করে (আদর্শ মান: চলতি ২:১ এবং ত্বরিত ১:১)।",
            subjectCode = "232507",
            chapter = "Ratio Analysis",
            whenToUseBn = "প্রতিষ্ঠানের স্বল্পমেয়াদি তারল্য (Liquidity) বিশ্লেষণে।",
            solvedExampleBn = "CA = ৩,০০,০০০, মজুত ১,০০,০০০, CL = ১,৫০,০০০ হলে Current = ২:১ এবং Quick = ১.৩৩:১।"
        ),
        AccountingFormula(
            id = "ma_dol",
            nameEn = "Degree of Operating Leverage (DOL)",
            nameBn = "পরিচালন লিভারেজের মাত্রা",
            expression = "DOL = Contribution Margin / EBIT",
            variablesBn = "Contribution Margin = বিক্রয় - পরিবর্তনশীল ব্যয়, EBIT = সুদ ও কর-পূর্ব মুনাফা",
            explanationBn = "বিক্রয় ১% পরিবর্তিত হলে পরিচালন মুনাফা (EBIT) কত শতাংশ পরিবর্তিত হবে তা নির্দেশ করে।",
            subjectCode = "232507",
            chapter = "Marginal Costing & Leverage",
            whenToUseBn = "ব্যবসায়িক ঝুঁকি ও স্থায়ী ব্যয়ের প্রভাব নির্ণয় করতে।",
            solvedExampleBn = "CM = ১,২০,০০০ টাকা এবং EBIT = ৪০,০০০ টাকা হলে DOL = ৩ গুণ।"
        ),
        // 232505 - Cost Accounting
        AccountingFormula(
            id = "ca_eoq",
            nameEn = "Economic Order Quantity (EOQ)",
            nameBn = "মিতব্যয়ী ফরমায়েশ পরিমাণ",
            expression = "EOQ = √[(2 × A × O) / C]",
            variablesBn = "A = বার্ষিক কাঁচামালের চাহিদা, O = প্রতি ফরমায়েশ ব্যয়, C = প্রতি একক বার্ষিক বহন ব্যয়",
            explanationBn = "কাঁচামালের ফরমায়েশ ব্যয় ও গুদামজাতকরণ ব্যয়ের সমষ্টি সর্বনিম্ন রাখার আদর্শ ক্রয় পরিমাণ।",
            subjectCode = "232505",
            chapter = "Materials Control",
            whenToUseBn = "একবারে কত একক কাঁচামাল অর্ডার করা সবচেয়ে সাশ্রয়ী তা বের করতে।",
            solvedExampleBn = "A = ১০,০০০ একক, O = ২০০ টাকা, C = ৪ টাকা হলে EOQ = √[(২×১০,০০০×২০০)/৪] = ১,০০০ একক।",
            calculatorType = MathCalculatorType.EOQ
        ),
        AccountingFormula(
            id = "ca_reorder",
            nameEn = "Re-order Level & Stock Levels",
            nameBn = "পুনঃফরমায়েশ স্তর",
            expression = "ROL = Maximum Usage × Maximum Lead Time",
            variablesBn = "Maximum Usage = সর্বোচ্চ দৈনিক/সাপ্তাহিক ব্যবহার, Maximum Lead Time = ফরমায়েশ পেতে সর্বোচ্চ সময়",
            explanationBn = "মজুত যে স্তরে নেমে এলে নতুন করে কাঁচামাল ক্রয়ের অর্ডার দিতে হয়।",
            subjectCode = "232505",
            chapter = "Materials Control",
            whenToUseBn = "কাঁচামাল মজুত নিয়ন্ত্রণে কখন নতুন অর্ডার দিতে হবে তা নির্ধারণে।",
            solvedExampleBn = "সর্বোচ্চ ব্যবহার ৫০০ একক/সপ্তাহ ও সর্বোচ্চ লিড টাইম ৪ সপ্তাহ হলে ROL = ২,০০০ একক।"
        ),
        AccountingFormula(
            id = "ca_mcv",
            nameEn = "Material Cost, Price & Usage Variance",
            nameBn = "কাঁচামাল ব্যয়, মূল্য ও ব্যবহার বিচ্যুতি",
            expression = "MCV = (SQ×SP) - (AQ×AP) | MPV = (SP-AP)×AQ | MUV = (SQ-AQ)×SP",
            variablesBn = "SQ = প্রমিত পরিমাণ, SP = প্রমিত দর, AQ = প্রকৃত পরিমাণ, AP = প্রকৃত দর",
            explanationBn = "প্রমিত ব্যয় ও প্রকৃত ব্যয়ের পার্থক্যকে দাম ও পরিমাণের কারণে বিভক্ত করে বিশ্লেষণ করে।",
            subjectCode = "232505",
            chapter = "Standard Costing & Variance Analysis",
            whenToUseBn = "উৎপাদন ব্যয় নিয়ন্ত্রণ ও বিচ্যুতির কারণ চিহ্নিত করতে।",
            solvedExampleBn = "SQ=১০০, SP=১০, AQ=১১০, AP=৯ হলে MPV=১১০(F), MUV=১০০(A), MCV=১০(F)।",
            calculatorType = MathCalculatorType.VARIANCE_MATERIAL
        ),
        AccountingFormula(
            id = "ca_lcv",
            nameEn = "Labor Rate & Efficiency Variance",
            nameBn = "শ্রম হার ও দক্ষতা বিচ্যুতি",
            expression = "LCV = (SH×SR) - (AH×AR) | LRV = (SR-AR)×AH | LEV = (SH-AH)×SR",
            variablesBn = "SH = প্রমিত ঘণ্টা, SR = প্রমিত মজুরি হার, AH = প্রকৃত ঘণ্টা, AR = প্রকৃত মজুরি হার",
            explanationBn = "শ্রমিকের মজুরি হার ও কর্মদক্ষতার কারণে ব্যয়ের পার্থক্য নির্ণয় করে।",
            subjectCode = "232505",
            chapter = "Standard Costing & Variance Analysis",
            whenToUseBn = "প্রত্যক্ষ শ্রম ব্যয়ের বিচ্যুতি বিশ্লেষণে।",
            solvedExampleBn = "SH=৫০০, SR=২০, AH=৪৮০, AR=২১ হলে LRV = -৪৮০(A) ও LEV = +৪০০(F)।"
        ),
        AccountingFormula(
            id = "ca_cost_sheet",
            nameEn = "Total Cost & Cost of Goods Sold",
            nameBn = "উৎপাদন ব্যয় বিবরণী সমীকরণ",
            expression = "Prime Cost = DM + DL + DE  |  Works Cost = Prime Cost + Factory OH",
            variablesBn = "DM = ব্যবহৃত প্রত্যক্ষ কাঁচামাল, DL = প্রত্যক্ষ মজুরি, DE = প্রত্যক্ষ খরচ, OH = উপরিব্যয়",
            explanationBn = "Cost Sheet-এ মুখ্য ব্যয় থেকে কারখানা ব্যয়, উৎপাদন ব্যয় ও বিক্রীত পণ্যের ব্যয় ধাপে ধাপে বের করা হয়।",
            subjectCode = "232505",
            chapter = "Cost Sheet",
            whenToUseBn = "উৎপাদিত পণ্যের মোট ব্যয় ও একক প্রতি ব্যয় নির্ণয়ে।",
            solvedExampleBn = "DM=৫০,০০০, DL=৩০,০০০ হলে Prime Cost = ৮০,০০০; কারখানা উপরিব্যয় ২০,০০০ যোগে Works Cost = ১,০০,০০০ টাকা।"
        ),
        // 232503 - Advanced Accounting-I
        AccountingFormula(
            id = "aa_slm_dep",
            nameEn = "Straight-Line & Reducing Balance Depreciation",
            nameBn = "সরলরৈখিক ও ক্রমহ্রাসমান অবচয়",
            expression = "SLM = (Cost - Salvage) / Life  |  DBM = Book Value × Rate",
            variablesBn = "Cost = ক্রয় ও সংস্থাপন ব্যয়, Salvage = ভগ্নাবশেষ মূল্য, Life = আয়ুষ্কাল",
            explanationBn = "স্থায়ী সম্পত্তির বার্ষিক অবচয় খরচ হিসাবভুক্ত করার দুটি প্রধান পদ্ধতি।",
            subjectCode = "232503",
            chapter = "Depreciation & Plant Assets",
            whenToUseBn = "আর্থিক বিবরণীতে অবচয় সমন্বয় জাবেদা ও সম্পত্তির বইমূল্য নির্ণয়ে।",
            solvedExampleBn = "ক্রয়মূল্য ১,১০,০০০, ভগ্নাবশেষ ১০,০০০, আয়ুষ্কাল ৫ বছর হলে SLM = ২০,০০০ টাকা/বছর।",
            calculatorType = MathCalculatorType.DEPRECIATION
        ),
        AccountingFormula(
            id = "aa_goodwill_super",
            nameEn = "Goodwill (Super Profit Method)",
            nameBn = "অধি-মুনাফা পদ্ধতিতে সুনাম",
            expression = "Super Profit = Average Profit - Normal Profit  |  Goodwill = Super Profit × Years' Purchase",
            variablesBn = "Normal Profit = Capital Employed × Normal Rate of Return",
            explanationBn = "স্বাভাবিক মুনাফার চেয়ে অতিরিক্ত অর্জিত মুনাফার ভিত্তিতে প্রতিষ্ঠানের সুনাম মূল্যায়ন করা হয়।",
            subjectCode = "232503",
            chapter = "Valuation of Goodwill / Partnership",
            whenToUseBn = "নতুন অংশীদার প্রবেশ, অবসর বা কোম্পানি মূল্যায়নের সময়।",
            solvedExampleBn = "গড় মুনাফা ৮০,০০০, স্বাভাবিক মুনাফা ৫০,০০০ ও ক্রয় বছর ৩ হলে সুনাম = ৩০,০০০ × ৩ = ৯০,০০০ টাকা।"
        ),
        AccountingFormula(
            id = "aa_eps",
            nameEn = "Earnings Per Share (EPS) & ROE",
            nameBn = "শেয়ার প্রতি আয় (EPS) ও মূলধনের ওপর আয় (ROE)",
            expression = "EPS = (Net Income - Pref. Dividend) / Weighted Avg. Common Shares",
            variablesBn = "Net Income = কর-পরবর্তী নিট লাভ, Pref. Dividend = অগ্রাধিকার শেয়ারের লভ্যাংশ",
            explanationBn = "প্রতিটি সাধারণ শেয়ারের বিপরীতে কোম্পানির নিট মুনাফা কত টাকা তা পরিমাপ করে।",
            subjectCode = "232503",
            chapter = "Company Financial Statements",
            whenToUseBn = "কোম্পানির আর্থিক বিবরণী ও শেয়ারহোল্ডারদের আয় বিশ্লেষণে।",
            solvedExampleBn = "নিট মুনাফা ৫,৫০,০০০, অগ্রাধিকার লভ্যাংশ ৫০,০০০ ও শেয়ার ১,০০,০০০ হলে EPS = ৫.০০ টাকা।"
        ),
        // 232515 - Banking and Insurance
        AccountingFormula(
            id = "bi_rebate",
            nameEn = "Rebate on Bills Discounted",
            nameBn = "বাট্টাকৃত বিলের অনার্জিত বাট্টা",
            expression = "Rebate = Bill Amount × Discount Rate × (Unexpired Days / 365)",
            variablesBn = "Unexpired Days = হিসাব সমাপনী তারিখের পর মেয়াদ পূর্তি পর্যন্ত বাকি দিন",
            explanationBn = "ব্যাংকের হিসাব বর্ষ শেষে যেসব বাট্টাকৃত বিলের মেয়াদ পরবর্তী বছরে পড়ে, সেগুলোর আনুপাতিক বাট্টা দায় হিসেবে আলাদা করতে হয়।",
            subjectCode = "232515",
            chapter = "Bank Accounting & Financial Statements",
            whenToUseBn = "ব্যাংকের লাভ-ক্ষতি হিসাব থেকে অনার্জিত বাট্টা বাদ দিয়ে উদ্বৃত্তপত্রে দেখাতে।",
            solvedExampleBn = "১,০০,০০০ টাকার বিলের ৭৩ দিন বাকি থাকলে ১২% হারে Rebate = ১,০০,০০০ × ০.১২ × (৭৩/৩৬৫) = ২,৪০০ টাকা।"
        ),
        AccountingFormula(
            id = "bi_unexpired_risk",
            nameEn = "Reserve for Unexpired Risk (General Insurance)",
            nameBn = "সাধারণ বীমার অতিক্রান্ত না হওয়া ঝুঁকির সঞ্চিতি",
            expression = "Fire/Misc Reserve = 50% (or 40%) of Net Premium  |  Marine = 100% of Net Premium",
            variablesBn = "Net Premium = Gross Premium + Re-insurance Accepted - Re-insurance Ceded",
            explanationBn = "সাধারণ বীমা কোম্পানির রাজস্ব হিসাবে পরবর্তী বছরের ঝুঁকি মোকাবেলার জন্য বিধি মোতাবেক সঞ্চিতি সংরক্ষণ।",
            subjectCode = "232515",
            chapter = "Insurance Accounting",
            whenToUseBn = "অগ্নি, নৌ ও বিবিধ বীমার Revenue Account প্রস্তুতকালে।",
            solvedExampleBn = "অগ্নি বীমার নিট প্রিমিয়াম ১০,০০,০০০ টাকা হলে ৫০% হারে রিজার্ভ = ৫,০০,০০০ টাকা।"
        ),
        AccountingFormula(
            id = "bi_credit_multiplier",
            nameEn = "Credit Creation Multiplier (Banking)",
            nameBn = "বাণিজ্যিক ব্যাংকের ঋণ সৃষ্টি গুণক",
            expression = "Credit Multiplier = 1 / CRR  |  Total Deposit Created = Initial Deposit × (1 / CRR)",
            variablesBn = "CRR = নগদ রিজার্ভ অনুপাত (Cash Reserve Ratio)",
            explanationBn = "কেন্দ্রীয় ব্যাংক কর্তৃক নির্ধারিত নগদ জমার হারের বিপরীতে বাণিজ্যিক ব্যাংকগুলো কত গুণ আমানত সৃষ্টি করতে পারে তা দেখায়।",
            subjectCode = "232515",
            chapter = "Commercial Banking & Credit Creation",
            whenToUseBn = "ব্যাংকিং ব্যবস্থায় অর্থ সরবরাহ ও ঋণ সৃষ্টির গাণিতিক সমস্যায়।",
            solvedExampleBn = "প্রাথমিক আমানত ১০,০০০ টাকা ও CRR = ১০% (০.১০) হলে মোট সৃষ্ট আমানত = ১০,০০০ × ১০ = ১,০০,০০০ টাকা।"
        ),
        // 232501 - Audit and Assurance
        AccountingFormula(
            id = "au_audit_risk",
            nameEn = "Audit Risk Model (ISA 200 / 315)",
            nameBn = "নিরীক্ষা ঝুঁকি মডেল",
            expression = "AR = IR × CR × DR  ⇒  DR = AR / (IR × CR)",
            variablesBn = "AR = Audit Risk, IR = Inherent Risk, CR = Control Risk, DR = Detection Risk",
            explanationBn = "নিরীক্ষক গ্রহণযোগ্য নিরীক্ষা ঝুঁকি নির্ধারণ করে অন্তর্নিহিত ও নিয়ন্ত্রণ ঝুঁকির ভিত্তিতে শনাক্তকরণ ঝুঁকি (DR) ঠিক করেন।",
            subjectCode = "232501",
            chapter = "Audit Planning & Risk Assessment",
            whenToUseBn = "নিরীক্ষা পরিকল্পনায় নমুনা পরীক্ষার পরিমাণ (Substantive Testing) নির্ধারণে।",
            solvedExampleBn = "AR = ৫%, IR = ৫০%, CR = ৫০% হলে DR = ০.০৫ / (০.৫ × ০.৫) = ০.২০ বা ২০%।"
        )
    )
}
