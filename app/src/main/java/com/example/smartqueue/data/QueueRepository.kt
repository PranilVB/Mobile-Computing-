package com.example.smartqueue.data

import androidx.annotation.StringRes
import com.example.smartqueue.R

enum class Role { CUSTOMER, STAFF }

enum class TokenStatus(@StringRes val label: Int) {
    WAITING(R.string.waiting),
    CALLED(R.string.called),
    COMPLETED(R.string.completed),
    SKIPPED(R.string.skipped),
    CANCELLED(R.string.cancelled);

    val isActive: Boolean get() = this == WAITING || this == CALLED
}

data class PreviewAccount(val name: String, val email: String, val role: Role)

data class QueueService(
    val id: String,
    val prefix: String,
    val name: String,
    val description: String,
    val averageMinutes: Int,
    val open: Boolean = true,
)

data class QueueToken(
    val sequence: Int,
    val serviceId: String,
    val ownedByCustomer: Boolean,
    val issuedAt: Long,
    val status: TokenStatus = TokenStatus.WAITING,
) {
    fun displayNumber(service: QueueService) = "${service.prefix}-${sequence.toString().padStart(3, '0')}"
}

/** In-memory data for a single-device preview session. */
class QueueRepository {
    val services = listOf(
        QueueService("enquiry", "A", "General Enquiry", "Questions and general assistance", 5),
        QueueService("payment", "B", "Fee Payment", "Pay college fees and collect receipts", 7),
        QueueService("documents", "C", "Document Verification", "Have your documents checked", 6),
        QueueService("registration", "D", "Registration", "Student registration and enrolment", 8, open = false),
    )

    private val createdAt = System.currentTimeMillis()
    private val entries = mutableListOf(
        QueueToken(14, "enquiry", false, createdAt - 12 * 60_000, TokenStatus.CALLED),
        QueueToken(15, "enquiry", false, createdAt - 8 * 60_000),
        QueueToken(16, "enquiry", false, createdAt - 3 * 60_000),
        QueueToken(7, "payment", false, createdAt - 5 * 60_000),
    )

    var updatedAt = createdAt
        private set

    val customerToken get() = entries.lastOrNull { it.ownedByCustomer }

    fun service(id: String) = services.firstOrNull { it.id == id }

    fun waitingCount(serviceId: String) =
        entries.count { it.serviceId == serviceId && it.status == TokenStatus.WAITING }

    fun activeQueue(serviceId: String) = entries.filter { it.serviceId == serviceId && it.status.isActive }

    fun nowServing(serviceId: String) = activeQueue(serviceId).firstOrNull { it.status == TokenStatus.CALLED }

    fun peopleAhead(token: QueueToken) =
        if (token.status == TokenStatus.WAITING) {
            activeQueue(token.serviceId).count { it.sequence < token.sequence }
        } else {
            0
        }

    fun join(serviceId: String): Boolean {
        if (service(serviceId)?.open != true || customerToken?.status?.isActive == true) return false
        val lastSequence = entries.filter { it.serviceId == serviceId }.maxOfOrNull { it.sequence } ?: 0
        updatedAt = System.currentTimeMillis()
        entries.add(QueueToken(lastSequence + 1, serviceId, true, updatedAt))
        return true
    }

    fun cancelCustomerToken(): Boolean {
        val token = customerToken?.takeIf { it.status == TokenStatus.WAITING } ?: return false
        return update(token, TokenStatus.CANCELLED)
    }

    fun canCallNext(serviceId: String) =
        service(serviceId)?.open == true && nowServing(serviceId) == null && waitingCount(serviceId) > 0

    fun callNext(serviceId: String): Boolean {
        if (!canCallNext(serviceId)) return false
        val next = activeQueue(serviceId).firstOrNull { it.status == TokenStatus.WAITING } ?: return false
        return update(next, TokenStatus.CALLED)
    }

    fun staffAction(token: QueueToken, status: TokenStatus): Boolean {
        val allowed = when (status) {
            TokenStatus.COMPLETED -> token.status == TokenStatus.CALLED
            TokenStatus.SKIPPED, TokenStatus.CANCELLED -> token.status.isActive
            else -> false
        }
        return allowed && update(token, status)
    }

    private fun update(token: QueueToken, status: TokenStatus): Boolean {
        val index = entries.indexOf(token)
        if (index < 0) return false
        entries[index] = token.copy(status = status)
        updatedAt = System.currentTimeMillis()
        return true
    }
}
