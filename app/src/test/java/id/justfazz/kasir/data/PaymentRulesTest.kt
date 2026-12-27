package id.justfazz.kasir.data

import id.justfazz.kasir.data.local.PaymentMethods
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class PaymentRulesTest {
    @Test
    fun singleTenderMustMatchTotal() {
        PaymentRules.validate(
            25_000L,
            PaymentMethods.CASH,
            listOf(PaymentPart(PaymentMethods.CASH, 25_000L))
        )
    }

    @Test
    fun mixedTenderMustSumExactlyAndUseDifferentMethods() {
        PaymentRules.validate(
            50_000L,
            PaymentMethods.MIXED,
            listOf(
                PaymentPart(PaymentMethods.CASH, 20_000L),
                PaymentPart(PaymentMethods.QRIS_1, 30_000L)
            )
        )
    }

    @Test
    fun rejectsAllocationMismatch() {
        assertThrows(IllegalArgumentException::class.java) {
            PaymentRules.validate(
                50_000L,
                PaymentMethods.MIXED,
                listOf(
                    PaymentPart(PaymentMethods.CASH, 20_000L),
                    PaymentPart(PaymentMethods.QRIS_1, 29_999L)
                )
            )
        }
    }

    @Test
    fun rejectsMixedWithOnlyOneTenderType() {
        assertThrows(IllegalArgumentException::class.java) {
            PaymentRules.validate(
                50_000L,
                PaymentMethods.MIXED,
                listOf(
                    PaymentPart(PaymentMethods.CASH, 20_000L),
                    PaymentPart(PaymentMethods.CASH, 30_000L)
                )
            )
        }
    }

    @Test
    fun outTransactionHasNoTender() {
        PaymentRules.validate(12_000L, PaymentMethods.OUT, emptyList())
    }

    @Test
    fun rejectsTenderForOutTransaction() {
        assertThrows(IllegalArgumentException::class.java) {
            PaymentRules.validate(
                12_000L,
                PaymentMethods.OUT,
                listOf(PaymentPart(PaymentMethods.CASH, 12_000L))
            )
        }
    }

    @Test
    fun allocationOverflowIsRejected() {
        assertThrows(ArithmeticException::class.java) {
            PaymentRules.validate(
                Long.MAX_VALUE,
                PaymentMethods.MIXED,
                listOf(
                    PaymentPart(PaymentMethods.CASH, Long.MAX_VALUE),
                    PaymentPart(PaymentMethods.QRIS_1, 1L)
                )
            )
        }
    }

    @Test
    fun zeroAmountIsRejected() {
        assertThrows(IllegalArgumentException::class.java) {
            PaymentRules.validate(0L, PaymentMethods.CASH, listOf(PaymentPart(PaymentMethods.CASH, 0L)))
        }
    }
}
