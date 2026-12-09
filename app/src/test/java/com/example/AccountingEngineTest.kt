package com.example

import com.example.data.BookRetrievalEngine
import com.example.data.FormulaCatalog
import com.example.math.AccountingMathEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AccountingEngineTest {

    @Test
    fun presentValueAndFutureValueAreInverse() {
        val fvRes = AccountingMathEngine.computeFutureValue(pv = 10000.0, annualRatePct = 10.0, years = 3.0, compoundingPerYear = 1)
        val fv = fvRes.numericSummary["FV"] ?: 0.0
        assertEquals(13310.0, fv, 0.01)

        val pvRes = AccountingMathEngine.computePresentValue(fv = fv, annualRatePct = 10.0, years = 3.0, compoundingPerYear = 1)
        val pv = pvRes.numericSummary["PV"] ?: 0.0
        assertEquals(10000.0, pv, 0.01)
    }

    @Test
    fun annuityDueExceedsOrdinaryAnnuityByOnePlusR() {
        val ordPva = AccountingMathEngine.computeAnnuityPV(pmt = 5000.0, ratePct = 10.0, periods = 5, isDue = false)
        val duePva = AccountingMathEngine.computeAnnuityPV(pmt = 5000.0, ratePct = 10.0, periods = 5, isDue = true)
        assertEquals((ordPva.numericSummary["PVA"] ?: 0.0) * 1.10, duePva.numericSummary["PVA"] ?: 0.0, 0.01)

        val ordFva = AccountingMathEngine.computeAnnuityFV(pmt = 5000.0, ratePct = 8.0, periods = 4, isDue = false)
        val dueFva = AccountingMathEngine.computeAnnuityFV(pmt = 5000.0, ratePct = 8.0, periods = 4, isDue = true)
        assertEquals((ordFva.numericSummary["FVA"] ?: 0.0) * 1.08, dueFva.numericSummary["FVA"] ?: 0.0, 0.01)
    }

    @Test
    fun npvPiAndIrrAreComputedAccurately() {
        val result = AccountingMathEngine.computeNpvAndIrr(
            initialInvestment = 100000.0,
            discountRatePct = 10.0,
            cashFlows = listOf(40000.0, 50000.0, 40000.0)
        )
        val totalPv = result.numericSummary["TotalPV"] ?: 0.0
        val npv = result.numericSummary["NPV"] ?: 0.0
        val pi = result.numericSummary["PI"] ?: 0.0
        val irr = result.numericSummary["IRR"]

        assertEquals(107738.54, totalPv, 0.1)
        assertEquals(7738.54, npv, 0.1)
        assertEquals(1.0774, pi, 0.001)
        assertNotNull(irr)
        assertTrue(irr!! in 13.5..14.8)
    }

    @Test
    fun breakEvenAndMarginOfSafetyCalculation() {
        val res = AccountingMathEngine.computeBreakEven(
            fixedCost = 60000.0,
            sellingPrice = 50.0,
            variableCost = 30.0,
            actualSalesUnits = 4000.0
        )
        assertEquals(20.0, res.numericSummary["CM"] ?: 0.0, 0.001)
        assertEquals(40.0, res.numericSummary["PVRatioPct"] ?: 0.0, 0.001)
        assertEquals(3000.0, res.numericSummary["BepUnits"] ?: 0.0, 0.001)
        assertEquals(150000.0, res.numericSummary["BepTaka"] ?: 0.0, 0.001)
    }

    @Test
    fun depreciationRiskCorrelationVarianceAndEoq() {
        val dep = AccountingMathEngine.computeDepreciation(cost = 110000.0, salvage = 10000.0, lifeYears = 5, dbmRatePct = 20.0)
        assertEquals(20000.0, dep.numericSummary["SLM"] ?: 0.0, 0.01)

        val risk = AccountingMathEngine.computeRiskAndReturn(
            returnsPct = listOf(10.0, 20.0),
            probabilities = listOf(0.5, 0.5)
        )
        assertEquals(15.0, risk.numericSummary["ExpectedReturn"] ?: 0.0, 0.01)
        assertEquals(5.0, risk.numericSummary["StdDev"] ?: 0.0, 0.01)

        val corr = AccountingMathEngine.computeCorrelation(
            xs = listOf(1.0, 2.0, 3.0, 4.0),
            ys = listOf(8.0, 6.0, 4.0, 2.0)
        )
        assertEquals(-1.0, corr.numericSummary["r"] ?: 0.0, 0.0001)

        val variance = AccountingMathEngine.computeMaterialVariance(sq = 100.0, sp = 10.0, aq = 110.0, ap = 9.0)
        val mcv = variance.numericSummary["MCV"] ?: 0.0
        val mpv = variance.numericSummary["MPV"] ?: 0.0
        val muv = variance.numericSummary["MUV"] ?: 0.0
        assertEquals(mcv, mpv + muv, 0.001)
        assertEquals(10.0, mcv, 0.001)

        val eoq = AccountingMathEngine.computeEoq(annualDemand = 10000.0, orderingCost = 200.0, carryingCost = 4.0)
        assertEquals(1000.0, eoq.numericSummary["EOQ"] ?: 0.0, 0.01)
    }

    @Test
    fun bookChunkingAndBm25RetrievalPrioritizeMatchingPageAndSubject() {
        val chunk1 = BookRetrievalEngine.chunkPageText(
            userId = "u1",
            bookId = "b1",
            bookTitle = "Financial Management Text",
            subjectCode = "232513",
            chapter = "Capital Budgeting",
            pageNumber = 142,
            pageText = "Net Present Value (NPV) discounts future cash flows by cost of capital k. If NPV >= 0 accept the project.",
            startingChunkIndex = 0
        )
        val chunk2 = BookRetrievalEngine.chunkPageText(
            userId = "u1",
            bookId = "b2",
            bookTitle = "Audit Assurance Guide",
            subjectCode = "232501",
            chapter = "Audit Evidence",
            pageNumber = 24,
            pageText = "Audit evidence must be sufficient and appropriate under ISA 500.",
            startingChunkIndex = 0
        )

        val retrieved = BookRetrievalEngine.retrieveRelevantChunks(
            query = "How to decide NPV accept project cash flows",
            allChunks = chunk1 + chunk2,
            preferredSubjectCode = "232513",
            topK = 3
        )
        assertTrue(retrieved.isNotEmpty())
        assertEquals("Financial Management Text", retrieved.first().chunk.bookTitle)
        assertEquals(142L, retrieved.first().chunk.pageNumber)
    }

    @Test
    fun allCatalogFormulaIdsMatchFirestoreRulesRegex() {
        val regex = Regex("^[a-zA-Z0-9_\\-]+$")
        assertTrue(FormulaCatalog.allFormulas.isNotEmpty())
        FormulaCatalog.allFormulas.forEach { formula ->
            assertTrue("Invalid formula id: ${formula.id}", formula.id.length in 1..128 && regex.matches(formula.id))
        }
    }
}
