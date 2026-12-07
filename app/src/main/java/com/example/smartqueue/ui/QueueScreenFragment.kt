package com.example.smartqueue.ui

import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.LayoutRes
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.smartqueue.MainActivity
import com.example.smartqueue.QueueViewModel
import com.example.smartqueue.R
import com.example.smartqueue.databinding.FragmentScreenBinding
import com.example.smartqueue.databinding.ItemCardBinding
import com.example.smartqueue.databinding.ItemRowBinding
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.text.DateFormat
import java.util.Date

abstract class QueueScreenFragment : Fragment(R.layout.fragment_screen) {
    protected val model: QueueViewModel by activityViewModels()
    protected val host get() = requireActivity() as MainActivity
    protected val serviceId get() = requireArguments().getString("serviceId").orEmpty()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val content = FragmentScreenBinding.bind(view).content
        model.queueChanges.observe(viewLifecycleOwner) {
            content.removeAllViews()
            render(content)
        }
    }

    protected abstract fun render(content: LinearLayout)

    protected fun LinearLayout.label(
        value: CharSequence,
        @LayoutRes layout: Int = R.layout.item_body,
        gap: Int = 8,
    ): TextView {
        val label = layoutInflater.inflate(layout, this, false) as TextView
        label.text = value
        if (layout == R.layout.item_heading || layout == R.layout.item_section) {
            ViewCompat.setAccessibilityHeading(label, true)
        }
        if (layout == R.layout.item_supporting) {
            label.setTextColor(ContextCompat.getColor(context, R.color.text_secondary))
        }
        if (layout == R.layout.item_number) {
            label.setTextColor(ContextCompat.getColor(context, R.color.green))
        }
        addWithSpacing(label, gap)
        return label
    }

    protected fun LinearLayout.card(content: LinearLayout.() -> Unit) {
        val binding = ItemCardBinding.inflate(layoutInflater, this, false)
        binding.cardContent.content()
        addWithSpacing(binding.root, 16)
    }

    protected fun LinearLayout.action(
        title: String,
        primary: Boolean = true,
        enabled: Boolean = true,
        destructive: Boolean = false,
        click: () -> Unit,
    ) {
        val layout = if (primary) R.layout.item_button else R.layout.item_text_button
        val button = layoutInflater.inflate(layout, this, false) as MaterialButton
        button.text = title
        button.isEnabled = enabled
        if (destructive) button.setTextColor(ContextCompat.getColor(context, R.color.error_red))
        button.setOnClickListener { click() }
        addWithSpacing(button, 12)
    }

    protected fun LinearLayout.row(title: String, description: String, status: String, click: () -> Unit) {
        val item = ItemRowBinding.inflate(layoutInflater, this, false)
        item.rowTitle.text = title
        item.rowDetail.text = description
        item.rowState.text = status
        ViewCompat.setScreenReaderFocusable(item.root, true)
        item.root.isFocusable = true
        item.root.setOnClickListener { click() }
        val divider = View(context).apply {
            setBackgroundColor(ContextCompat.getColor(context, R.color.divider))
        }
        addView(divider, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(1)))
        addView(item.root)
    }

    protected fun confirm(title: String, action: String, dismiss: String, operation: () -> Boolean) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(title)
            .setNegativeButton(dismiss, null)
            .setPositiveButton(action) { _, _ -> if (!operation()) showUnavailable() }
            .show()
    }

    protected fun showUnavailable() {
        Toast.makeText(requireContext(), R.string.unavailable, Toast.LENGTH_SHORT).show()
    }

    protected fun formatTime(epochMillis: Long): String =
        DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(epochMillis))

    private fun LinearLayout.addWithSpacing(view: View, gap: Int) {
        val params = view.layoutParams as LinearLayout.LayoutParams
        if (childCount > 0) params.topMargin = dp(gap)
        addView(view, params)
    }

    private fun dp(value: Int): Int = (resources.displayMetrics.density * value + 0.5f).toInt()
}
