package ir.sarvak.app.util

import ir.sarvak.app.data.model.ContactCategory
import ir.sarvak.app.data.model.EntryEntity
import ir.sarvak.app.data.model.EntryType
import ir.sarvak.app.data.model.OkrData
import ir.sarvak.app.data.model.OkrKeyResult
import org.junit.Assert.assertEquals
import org.junit.Test

class OkrAndBalanceTest {

    @Test
    fun roundTripsOkrDataAndComputesOverallProgress() {
        val okr = OkrData(
            period = "زمستان ۱۴۰۵",
            keyResults = listOf(
                OkrKeyResult(id = "kr1", title = "افزایش فروش فصلی", progress = 80),
                OkrKeyResult(id = "kr2", title = "جذب ۱۰ مشتری جدید", progress = 40)
            )
        )
        assertEquals(60, okr.overallProgress)
        val encoded = OkrCodec.encode(okr)
        val decoded = OkrCodec.decode(encoded)
        assertEquals("زمستان ۱۴۰۵", decoded.period)
        assertEquals(2, decoded.keyResults.size)
        assertEquals(60, decoded.overallProgress)
    }

    @Test
    fun computesReceivablePayableAndNetBalanceAccurately() {
        val entries = listOf(
            EntryEntity(contactUuid = "c1", type = EntryType.DEAL, content = "پرداخت کردم / طلب\nپیش‌پرداخت", amount = 10_000_000L),
            EntryEntity(contactUuid = "c1", type = EntryType.DEAL, content = "دریافت کردم / بدهی\nتسویه قسط اول", amount = 3_500_000L),
            EntryEntity(contactUuid = "c1", type = EntryType.NOTE, content = "یادداشت عادی", amount = 999_999L),
            EntryEntity(contactUuid = "c1", type = EntryType.DEAL, content = "پرداخت کردم", amount = 5_000_000L, isDeleted = true)
        )
        val bal = BalanceCalculator.compute(entries)
        assertEquals(10_000_000L, bal.paidTotal)
        assertEquals(3_500_000L, bal.receivedTotal)
        assertEquals(6_500_000L, bal.netBalance)
        assertEquals(2, bal.dealCount)
    }

    @Test
    fun mapsContactCategorySafely() {
        assertEquals(ContactCategory.EMPLOYEE, ContactCategory.fromKey("employee"))
        assertEquals(ContactCategory.NONE, ContactCategory.fromKey("unknown_key"))
    }
}
