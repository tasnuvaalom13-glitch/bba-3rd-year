package com.example.ui.screens

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.example.math.AccountingMathEngine
import com.example.math.MathCalculatorType
import com.example.math.MathVerificationResult
import com.example.model.SourceMode
import com.example.ui.components.AiStreamResponseCard
import com.example.ui.components.SectionCard
import com.example.ui.components.SourceModeSelector
import com.example.ui.components.SubjectPickerRow
import com.example.ui.theme.MonoMathFamily
import com.example.viewmodel.MathSolverState
import java.io.File

private fun createTempCameraUri(context: Context): Uri {
    val dir = File(context.cacheDir, "camera").apply { mkdirs() }
    val file = File(dir, "math_capture_${System.currentTimeMillis()}.jpg")
    return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
}

@Composable
fun MathSolverScreen(
    state: MathSolverState,
    onUpdateInput: (String, String, SourceMode, MathCalculatorType) -> Unit,
    onExtractImage: (Uri) -> Unit,
    onRunKotlinCalculator: (() -> MathVerificationResult) -> Unit,
    onSolveWithAi: (String?) -> Unit,
    onSaveSolution: (String, String, String) -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onExtractImage(uri)
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && pendingCameraUri != null) {
            onExtractImage(pendingCameraUri!!)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "অ্যাডভান্সড অ্যাকাউন্টিং ম্যাথ ও ফটো সলভার",
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = "জাবেদা, খতিয়ান, অবচয়, Cost Sheet, BEP, Variance, TVM, NPV/IRR, Risk ও Banking হিসাব — ৮ ধাপে নিখুঁত সমাধান।",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("প্রশ্ন ও ফটো সলভার") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("নির্ভুল ক্যালকুলেটর (Kotlin)") }
                )
            }
        }

        if (selectedTab == 0) {
            item {
                SectionCard(
                    title = "সমস্যা লিখুন অথবা ছবি আপলোড করুন",
                    subtitle = "হাতে লেখা অঙ্ক, বইয়ের ছবি বা প্রশ্নপত্র থেকে OCR করে আগে সংখ্যাগুলো যাচাই করে নিন"
                ) {
                    SubjectPickerRow(
                        selectedCode = state.selectedSubjectCode,
                        onSelect = { subj ->
                            onUpdateInput(subj.code, state.problemInput, state.sourceMode, state.calculatorType)
                        }
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("ছবি আপলোড")
                        }
                        OutlinedButton(
                            onClick = {
                                val uri = createTempCameraUri(context)
                                pendingCameraUri = uri
                                cameraLauncher.launch(uri)
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("ক্যামেরা")
                        }
                    }

                    if (state.isExtractingImage) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            Text("ছবি থেকে প্রশ্ন ও সংখ্যা পড়া হচ্ছে...", style = MaterialTheme.typography.bodySmall)
                        }
                    }

                    if (!state.ocrError.isNullOrBlank()) {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = state.ocrError,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    state.ocrResult?.let { ocr ->
                        val isLow = ocr.confidence != "HIGH"
                        Surface(
                            color = if (isLow) MaterialTheme.colorScheme.tertiaryContainer
                            else MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = if (isLow) Icons.Filled.Warning else Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Column {
                                    Text(
                                        text = if (isLow) "অস্পষ্ট অংশ যাচাই করুন (Confidence: ${ocr.confidence})"
                                        else "ছবি থেকে প্রশ্ন সঠিকভাবে উদ্ধার হয়েছে (${ocr.confidence})",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                    if (ocr.unclearWarningBn.isNotBlank()) {
                                        Text(ocr.unclearWarningBn, style = MaterialTheme.typography.bodySmall)
                                    }
                                    Text(
                                        text = "সমাধানের আগে নিচের বক্সে প্রদত্ত সংখ্যাগুলো মিলিয়ে নিন।",
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = state.problemInput,
                        onValueChange = { txt ->
                            onUpdateInput(state.selectedSubjectCode, txt, state.sourceMode, state.calculatorType)
                        },
                        label = { Text("গাণিতিক সমস্যা (Manual / Pasted / OCR Text)") },
                        placeholder = { Text("যেমন: Initial Investment 100,000 Tk, Discount rate 10%, Cash inflows Year 1-3: 40,000, 50,000, 40,000 Tk. Calculate NPV and IRR.") },
                        minLines = 4,
                        maxLines = 10,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("math_problem_input")
                    )

                    SourceModeSelector(
                        selectedMode = state.sourceMode,
                        onSelect = { mode ->
                            onUpdateInput(state.selectedSubjectCode, state.problemInput, mode, state.calculatorType)
                        }
                    )

                    Button(
                        onClick = { onSolveWithAi(null) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("solve_math_button")
                    ) {
                        Icon(Icons.Filled.Calculate, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("৮-ধাপে সমাধান করুন (Solve Step-by-Step)")
                    }
                }
            }

            item {
                AiStreamResponseCard(
                    state = state.streamState,
                    sourceMode = state.sourceMode,
                    onRetry = { onSolveWithAi(null) },
                    onSave = { text, cites ->
                        onSaveSolution(
                            state.problemInput.take(120).ifBlank { "Accounting Math Solution" },
                            text,
                            cites
                        )
                    }
                )
            }
        } else {
            item {
                DeterministicCalculatorPanel(
                    state = state,
                    onSelectType = { type ->
                        onUpdateInput(state.selectedSubjectCode, state.problemInput, state.sourceMode, type)
                    },
                    onCalculate = onRunKotlinCalculator,
                    onExpandWithAi = { res ->
                        val problemDesc = "${res.title}\n${res.givenBn}\n${res.requiredBn}"
                        onUpdateInput(res.let { state.calculatorType.subjectCode }, problemDesc, state.sourceMode, state.calculatorType)
                        selectedTab = 0
                        onSolveWithAi("${res.title}\n${res.finalAnswerText}\n${res.verificationText}")
                    }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun DeterministicCalculatorPanel(
    state: MathSolverState,
    onSelectType: (MathCalculatorType) -> Unit,
    onCalculate: (() -> MathVerificationResult) -> Unit,
    onExpandWithAi: (MathVerificationResult) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionCard(
            title = "নির্ভুল গাণিতিক ইঞ্জিন (Deterministic Backend Verification)",
            subtitle = "ভাষা মডেলের ওপর নির্ভর না করে সরাসরি গাণিতিক সূত্রে ১০০% নির্ভুল উত্তর ও যাচাই পান"
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MathCalculatorType.entries.forEach { calcType ->
                    FilterChip(
                        selected = calcType == state.calculatorType,
                        onClick = { onSelectType(calcType) },
                        label = { Text(calcType.titleEn) }
                    )
                }
            }

            var f1 by remember(state.calculatorType) { mutableStateOf("") }
            var f2 by remember(state.calculatorType) { mutableStateOf("") }
            var f3 by remember(state.calculatorType) { mutableStateOf("") }
            var f4 by remember(state.calculatorType) { mutableStateOf("") }

            Text(
                text = "${state.calculatorType.titleBn} (${state.calculatorType.titleEn})",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )

            when (state.calculatorType) {
                MathCalculatorType.PV_LUMP, MathCalculatorType.FV_LUMP -> {
                    NumberField(f1, { f1 = it }, if (state.calculatorType == MathCalculatorType.PV_LUMP) "Future Value (FV)" else "Present Value (PV)")
                    NumberField(f2, { f2 = it }, "Annual Interest Rate r (%)")
                    NumberField(f3, { f3 = it }, "Years (n)")
                    NumberField(f4, { f4 = it }, "Compounding/Year m (default 1)")
                }
                MathCalculatorType.PVA, MathCalculatorType.FVA -> {
                    NumberField(f1, { f1 = it }, "Installment / PMT (A)")
                    NumberField(f2, { f2 = it }, "Interest Rate per period (%)")
                    NumberField(f3, { f3 = it }, "Number of periods (n)")
                    NumberField(f4, { f4 = it }, "Annuity Due? (0 = Ordinary, 1 = Due)")
                }
                MathCalculatorType.NPV_IRR -> {
                    NumberField(f1, { f1 = it }, "Initial Investment (NCO)")
                    NumberField(f2, { f2 = it }, "Discount Rate k (%)")
                    TextInputField(f3, { f3 = it }, "Cash Inflows (comma-separated, e.g. 40000, 50000, 40000)")
                }
                MathCalculatorType.BEP -> {
                    NumberField(f1, { f1 = it }, "Total Fixed Cost (FC)")
                    NumberField(f2, { f2 = it }, "Selling Price / unit (SP)")
                    NumberField(f3, { f3 = it }, "Variable Cost / unit (VC)")
                    NumberField(f4, { f4 = it }, "Actual Sales Units (Optional)")
                }
                MathCalculatorType.DEPRECIATION -> {
                    NumberField(f1, { f1 = it }, "Asset Cost")
                    NumberField(f2, { f2 = it }, "Salvage Value")
                    NumberField(f3, { f3 = it }, "Useful Life (Years)")
                    NumberField(f4, { f4 = it }, "DBM Rate % (e.g. 20)")
                }
                MathCalculatorType.PORTFOLIO_RISK -> {
                    TextInputField(f1, { f1 = it }, "Returns % (comma-separated, e.g. 12, 18, 6)")
                    TextInputField(f2, { f2 = it }, "Probabilities (optional, e.g. 0.3, 0.4, 0.3)")
                }
                MathCalculatorType.CORRELATION -> {
                    TextInputField(f1, { f1 = it }, "Series X (comma-separated, e.g. 10, 14, 18)")
                    TextInputField(f2, { f2 = it }, "Series Y (comma-separated, e.g. 20, 16, 12)")
                }
                MathCalculatorType.VARIANCE_MATERIAL -> {
                    NumberField(f1, { f1 = it }, "Standard Quantity (SQ)")
                    NumberField(f2, { f2 = it }, "Standard Price (SP)")
                    NumberField(f3, { f3 = it }, "Actual Quantity (AQ)")
                    NumberField(f4, { f4 = it }, "Actual Price (AP)")
                }
                MathCalculatorType.EOQ -> {
                    NumberField(f1, { f1 = it }, "Annual Demand (A)")
                    NumberField(f2, { f2 = it }, "Ordering Cost per order (O)")
                    NumberField(f3, { f3 = it }, "Carrying Cost per unit/yr (C)")
                }
            }

            if (!state.kotlinCalcError.isNullOrBlank()) {
                Text(
                    text = state.kotlinCalcError,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Button(
                onClick = {
                    onCalculate {
                        fun parseList(s: String): List<Double> =
                            s.split(",", " ").mapNotNull { it.trim().toDoubleOrNull() }

                        when (state.calculatorType) {
                            MathCalculatorType.PV_LUMP -> AccountingMathEngine.computePresentValue(
                                f1.toDouble(), f2.toDouble(), f3.toDouble(), f4.toIntOrNull() ?: 1
                            )
                            MathCalculatorType.FV_LUMP -> AccountingMathEngine.computeFutureValue(
                                f1.toDouble(), f2.toDouble(), f3.toDouble(), f4.toIntOrNull() ?: 1
                            )
                            MathCalculatorType.PVA -> AccountingMathEngine.computeAnnuityPV(
                                f1.toDouble(), f2.toDouble(), f3.toInt(), (f4.toIntOrNull() ?: 0) == 1
                            )
                            MathCalculatorType.FVA -> AccountingMathEngine.computeAnnuityFV(
                                f1.toDouble(), f2.toDouble(), f3.toInt(), (f4.toIntOrNull() ?: 0) == 1
                            )
                            MathCalculatorType.NPV_IRR -> AccountingMathEngine.computeNpvAndIrr(
                                f1.toDouble(), f2.toDouble(), parseList(f3)
                            )
                            MathCalculatorType.BEP -> AccountingMathEngine.computeBreakEven(
                                f1.toDouble(), f2.toDouble(), f3.toDouble(), f4.toDoubleOrNull()
                            )
                            MathCalculatorType.DEPRECIATION -> AccountingMathEngine.computeDepreciation(
                                f1.toDouble(), f2.toDouble(), f3.toInt(), f4.toDoubleOrNull() ?: 20.0
                            )
                            MathCalculatorType.PORTFOLIO_RISK -> AccountingMathEngine.computeRiskAndReturn(
                                parseList(f1), parseList(f2).takeIf { it.isNotEmpty() }
                            )
                            MathCalculatorType.CORRELATION -> AccountingMathEngine.computeCorrelation(
                                parseList(f1), parseList(f2)
                            )
                            MathCalculatorType.VARIANCE_MATERIAL -> AccountingMathEngine.computeMaterialVariance(
                                f1.toDouble(), f2.toDouble(), f3.toDouble(), f4.toDouble()
                            )
                            MathCalculatorType.EOQ -> AccountingMathEngine.computeEoq(
                                f1.toDouble(), f2.toDouble(), f3.toDouble()
                            )
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().testTag("run_kotlin_calc_button")
            ) {
                Icon(Icons.Filled.Functions, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("হিসাব ও যাচাই করুন")
            }
        }

        state.kotlinResult?.let { res ->
            SectionCard(title = "যাচাইকৃত গাণিতিক সমাধান: ${res.title}") {
                CalcBlock("১. প্রদত্ত তথ্য (Given Information)", res.givenBn)
                CalcBlock("২. নির্ণেয় (Required)", res.requiredBn)
                CalcBlock("৩. প্রয়োজনীয় সূত্র (Formula)", res.formulaText, isMono = true)
                CalcBlock("৪. সূত্রের ব্যাখ্যা", res.explanationBn)
                CalcBlock("৫. মান বসানো (Substitution)", res.substitutionText, isMono = true)
                CalcBlock("৬. ধাপে ধাপে হিসাব", res.stepsText)
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "৭. চূড়ান্ত উত্তর (Final Answer)",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = res.finalAnswerText,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
                CalcBlock("৮. যাচাই (Verification)", res.verificationText)

                OutlinedButton(
                    onClick = { onExpandWithAi(res) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("এই যাচাইকৃত ফলাফল দিয়ে পূর্ণাঙ্গ পরীক্ষার সমাধান লিখুন (AI)")
                }
            }
        }
    }
}

@Composable
private fun CalcBlock(heading: String, body: String, isMono: Boolean = false) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(heading, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
        Text(
            text = body,
            style = if (isMono) MaterialTheme.typography.bodyMedium.copy(fontFamily = MonoMathFamily) else MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun NumberField(value: String, onChange: (String) -> Unit, label: String) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun TextInputField(value: String, onChange: (String) -> Unit, label: String) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
}
