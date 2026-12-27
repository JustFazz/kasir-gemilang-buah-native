package id.justfazz.kasir.data

import id.justfazz.kasir.data.local.PaymentMethods

data class PaymentPart(
    val paymentMethod: String,
    val amountRupiah: Long
)

object PaymentRules {
    private val tenderMethods = setOf(
        PaymentMethods.CASH,
        PaymentMethods.QRIS_1,
        PaymentMethods.QRIS_2,
        PaymentMethods.BANK
    )

    /**
     * OUT has no tender allocation. Other transactions require allocations whose
     * exact sum matches the transaction total. MIXED requires at least two tenders.
     */
    fun validate(totalRupiah: Long, paymentMethod: String, parts: List<PaymentPart>) {
        require(totalRupiah > 0L) { "Transaction amount must be greater than zero" }
        require(paymentMethod in tenderMethods + setOf(PaymentMethods.MIXED, PaymentMethods.OUT)) {
            "Unsupported payment method: $paymentMethod"
        }
        if (paymentMethod == PaymentMethods.OUT) {
            require(parts.isEmpty()) { "OUT transactions cannot have payment allocations" }
            return
        }
        require(parts.isNotEmpty()) { "At least one payment allocation is required" }
        require(parts.all { it.paymentMethod in tenderMethods }) {
            "Allocations must use a concrete tender method"
        }
        require(parts.all { it.amountRupiah > 0L }) {
            "Each payment allocation must be greater than zero"
        }
        val allocationTotal = parts.fold(0L) { sum, part -> Math.addExact(sum, part.amountRupiah) }
        require(allocationTotal == totalRupiah) {
            "Payment allocations must equal the transaction amount"
        }
        if (paymentMethod == PaymentMethods.MIXED) {
            require(parts.map { it.paymentMethod }.distinct().size >= 2) {
                "MIXED requires at least two different tender methods"
            }
        } else {
            require(parts.all { it.paymentMethod == paymentMethod }) {
                "Allocation method must match transaction payment method"
            }
        }
    }
}
