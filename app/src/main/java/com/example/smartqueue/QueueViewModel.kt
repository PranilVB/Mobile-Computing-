package com.example.smartqueue

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.smartqueue.data.PreviewAccount
import com.example.smartqueue.data.QueueRepository
import com.example.smartqueue.data.QueueToken
import com.example.smartqueue.data.Role
import com.example.smartqueue.data.TokenStatus

class QueueViewModel : ViewModel() {
    private val changes = MutableLiveData(Unit)
    val queueChanges: androidx.lifecycle.LiveData<Unit> get() = changes

    var queue = QueueRepository()
        private set

    var account: PreviewAccount? = null
        private set

    fun openCustomer(name: String = "Demo Customer", email: String = SAMPLE_EMAIL) {
        account = PreviewAccount(name, email, Role.CUSTOMER)
    }

    fun openStaff() {
        account = PreviewAccount("Demo Staff", "staff@example.com", Role.STAFF)
    }

    fun signOut() {
        account = null
        queue = QueueRepository()
    }

    fun join(serviceId: String) = applyChange(Role.CUSTOMER) { queue.join(serviceId) }

    fun cancelCustomerToken() = applyChange(Role.CUSTOMER) { queue.cancelCustomerToken() }

    fun callNext(serviceId: String) = applyChange(Role.STAFF) { queue.callNext(serviceId) }

    fun staffAction(token: QueueToken, status: TokenStatus) =
        applyChange(Role.STAFF) { queue.staffAction(token, status) }

    private fun applyChange(role: Role, operation: () -> Boolean): Boolean {
        if (account?.role != role || !operation()) return false
        changes.value = Unit
        return true
    }

    companion object {
        const val SAMPLE_EMAIL = "user@example.com"
        const val SAMPLE_PASSWORD = "sample123"
    }
}
