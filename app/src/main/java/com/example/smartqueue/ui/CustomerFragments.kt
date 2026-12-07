package com.example.smartqueue.ui

import android.widget.LinearLayout
import com.example.smartqueue.R
import com.example.smartqueue.data.Role
import com.example.smartqueue.data.TokenStatus

class HomeFragment : QueueScreenFragment() {
    override fun render(content: LinearLayout) = with(content) {
        label(getString(R.string.choose_service), R.layout.item_heading)
        val queue = model.queue
        val token = queue.customerToken
        val service = token?.let { queue.service(it.serviceId) }
        if (token?.status?.isActive == true && service != null) {
            card {
                label(getString(R.string.active_token), R.layout.item_section)
                label(getString(R.string.token_summary, token.displayNumber(service), service.name, getString(token.status.label)))
                action(getString(R.string.view_token), primary = false) { host.openTab(R.id.token) }
            }
        }
        queue.services.forEach { item ->
            row(item.name, item.description, getString(if (item.open) R.string.open else R.string.closed)) {
                host.openService(R.id.service_detail, item.id)
            }
        }
    }
}

class ServiceDetailFragment : QueueScreenFragment() {
    override fun render(content: LinearLayout) {
        val queue = model.queue
        val service = queue.service(serviceId) ?: return
        val hasToken = queue.customerToken?.status?.isActive == true
        with(content) {
            label(service.name, R.layout.item_heading)
            label(service.description)
            card {
                val status = getString(if (service.open) R.string.open else R.string.closed)
                label(getString(R.string.queue_status, status), R.layout.item_section)
                if (service.open) {
                    label(getString(R.string.people_waiting, queue.waitingCount(service.id)))
                    val minutes = queue.activeQueue(service.id).size * service.averageMinutes
                    label(getString(R.string.estimate, minutes))
                    label(getString(R.string.wait_note), R.layout.item_supporting)
                } else {
                    label(getString(R.string.closure), R.layout.item_supporting)
                }
            }
            action(getString(R.string.get_token), enabled = service.open && !hasToken) {
                if (model.join(service.id)) host.openTab(R.id.token) else showUnavailable()
            }
            if (hasToken) {
                label(getString(R.string.active_exists), R.layout.item_supporting)
                action(getString(R.string.view_token), primary = false) { host.openTab(R.id.token) }
            }
        }
    }
}

class TokenFragment : QueueScreenFragment() {
    override fun render(content: LinearLayout) {
        val queue = model.queue
        val token = queue.customerToken
        val service = token?.let { queue.service(it.serviceId) }
        with(content) {
            if (token == null || service == null) {
                label(getString(R.string.empty_token), R.layout.item_heading)
                action(getString(R.string.browse_services)) { host.openTab(R.id.home) }
                return
            }
            val number = token.displayNumber(service)
            label(service.name, R.layout.item_heading)
            label(getString(R.string.centre), R.layout.item_supporting)
            card {
                label(number, R.layout.item_number)
                label(getString(token.status.label), R.layout.item_section)
                when (token.status) {
                    TokenStatus.WAITING -> {
                        val ahead = queue.peopleAhead(token)
                        label(getString(R.string.people_ahead, ahead))
                        label(getString(R.string.estimate, ahead * service.averageMinutes))
                        queue.nowServing(service.id)?.let {
                            label(getString(R.string.now_serving, it.displayNumber(service)), R.layout.item_supporting)
                        }
                    }
                    TokenStatus.CALLED -> label(getString(R.string.called_message))
                    TokenStatus.COMPLETED -> label(getString(R.string.completed_message))
                    TokenStatus.CANCELLED, TokenStatus.SKIPPED -> label(getString(R.string.ended_message))
                }
                label(getString(R.string.preview_updated, formatTime(queue.updatedAt)), R.layout.item_supporting)
            }
            if (token.status == TokenStatus.WAITING) {
                val cancelText = getString(R.string.cancel_token)
                action(cancelText, primary = false, destructive = true) {
                    confirm(getString(R.string.cancel_question, number), cancelText, getString(R.string.keep_token)) {
                        model.cancelCustomerToken()
                    }
                }
            }
            if (!token.status.isActive) {
                action(getString(R.string.browse_services)) { host.openTab(R.id.home) }
            }
        }
    }
}

class ProfileFragment : QueueScreenFragment() {
    override fun render(content: LinearLayout) {
        val account = model.account ?: return
        with(content) {
            card {
                label(account.name, R.layout.item_heading)
                label(account.email)
                val role = getString(if (account.role == Role.STAFF) R.string.staff else R.string.customer)
                label(getString(R.string.account_role, role), R.layout.item_supporting)
            }
            action(getString(R.string.sign_out), primary = false) {
                model.signOut()
                host.replaceSession(R.id.login)
            }
        }
    }
}
