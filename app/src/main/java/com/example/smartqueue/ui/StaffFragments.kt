package com.example.smartqueue.ui

import android.widget.LinearLayout
import androidx.annotation.StringRes
import com.example.smartqueue.R
import com.example.smartqueue.data.QueueService
import com.example.smartqueue.data.QueueToken
import com.example.smartqueue.data.TokenStatus
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class StaffQueuesFragment : QueueScreenFragment() {
    override fun render(content: LinearLayout) = with(content) {
        val queue = model.queue
        queue.services.forEach { service ->
            row(
                service.name,
                getString(R.string.waiting_count, queue.waitingCount(service.id)),
                getString(if (service.open) R.string.open else R.string.closed),
            ) {
                host.openService(R.id.staff_queue, service.id)
            }
        }
    }
}

class StaffQueueFragment : QueueScreenFragment() {
    override fun render(content: LinearLayout) {
        val queue = model.queue
        val service = queue.service(serviceId) ?: return
        with(content) {
            val status = getString(if (service.open) R.string.open else R.string.closed)
            label(getString(R.string.queue_status, status), R.layout.item_section)
            card {
                label(getString(R.string.people_waiting, queue.waitingCount(service.id)))
                queue.nowServing(service.id)?.let {
                    label(getString(R.string.now_serving, it.displayNumber(service)))
                }
            }
            action(getString(R.string.call_next), enabled = queue.canCallNext(service.id)) {
                if (!model.callNext(service.id)) showUnavailable()
            }
            label(getString(R.string.queue_tokens), R.layout.item_section)
            val tokens = queue.activeQueue(service.id)
            if (tokens.isEmpty()) label(getString(R.string.no_tokens), R.layout.item_supporting)
            tokens.forEach { token ->
                row(
                    token.displayNumber(service),
                    getString(R.string.issued_at, formatTime(token.issuedAt)),
                    getString(token.status.label),
                ) {
                    showActions(token, service)
                }
            }
        }
    }

    private fun showActions(token: QueueToken, service: QueueService) {
        val number = token.displayNumber(service)
        val actions = buildList {
            if (token.status == TokenStatus.CALLED) add(StaffAction(R.string.complete, TokenStatus.COMPLETED))
            add(StaffAction(R.string.skip, TokenStatus.SKIPPED, R.string.skip_question))
            add(StaffAction(R.string.cancel_token, TokenStatus.CANCELLED, R.string.cancel_question))
        }
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(getString(R.string.token_actions, number))
            .setItems(actions.map { getString(it.label) }.toTypedArray()) { _, index ->
                val action = actions[index]
                val prompt = action.confirmation
                if (prompt == null) {
                    if (!model.staffAction(token, action.status)) showUnavailable()
                } else {
                    confirm(getString(prompt, number), getString(action.label), getString(R.string.keep_token)) {
                        model.staffAction(token, action.status)
                    }
                }
            }
            .setNegativeButton(R.string.dismiss, null)
            .show()
    }

    private data class StaffAction(
        @StringRes val label: Int,
        val status: TokenStatus,
        @StringRes val confirmation: Int? = null,
    )
}
