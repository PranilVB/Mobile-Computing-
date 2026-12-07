package com.example.smartqueue.ui

import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.view.inputmethod.InputMethodManager
import androidx.core.content.getSystemService
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.smartqueue.MainActivity
import com.example.smartqueue.QueueViewModel
import com.example.smartqueue.R
import com.example.smartqueue.databinding.FragmentLoginBinding
import com.example.smartqueue.databinding.FragmentRegisterBinding

class LoginFragment : Fragment(R.layout.fragment_login) {
    private val model: QueueViewModel by activityViewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val binding = FragmentLoginBinding.bind(view)
        binding.signIn.setOnClickListener {
            val email = binding.emailInput.text.toString().trim()
            val password = binding.passwordInput.text.toString()
            val validEmail = Patterns.EMAIL_ADDRESS.matcher(email).matches()
            binding.emailField.error = if (validEmail) null else getString(R.string.email_error)
            binding.passwordField.error = when {
                password.length < 8 -> getString(R.string.password_error)
                validEmail && (!email.equals(QueueViewModel.SAMPLE_EMAIL, ignoreCase = true) ||
                    password != QueueViewModel.SAMPLE_PASSWORD) -> getString(R.string.sample_login_error)
                else -> null
            }
            if (validEmail && binding.passwordField.error == null) openCustomer()
        }
        binding.customerPreview.setOnClickListener { openCustomer() }
        binding.staffPreview.setOnClickListener {
            model.openStaff()
            openSession(R.id.staff_queues)
        }
        binding.register.setOnClickListener {
            dismissKeyboard()
            findNavController().navigate(R.id.register)
        }
    }

    private fun openCustomer() {
        model.openCustomer()
        openSession(R.id.home)
    }
}

class RegisterFragment : Fragment(R.layout.fragment_register) {
    private val model: QueueViewModel by activityViewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val binding = FragmentRegisterBinding.bind(view)
        binding.register.setOnClickListener {
            val name = binding.nameInput.text.toString().trim()
            val email = binding.emailInput.text.toString().trim()
            val password = binding.passwordInput.text.toString()
            val confirmation = binding.confirmInput.text.toString()
            binding.nameField.error = if (name.isBlank()) getString(R.string.name_error) else null
            binding.emailField.error = if (Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                null
            } else {
                getString(R.string.email_error)
            }
            binding.passwordField.error = if (password.length < 8) getString(R.string.password_error) else null
            binding.confirmField.error = if (confirmation != password) getString(R.string.mismatch_error) else null
            val fields = listOf(binding.nameField, binding.emailField, binding.passwordField, binding.confirmField)
            if (fields.all { it.error == null }) {
                model.openCustomer(name, email)
                openSession(R.id.home)
            }
        }
    }
}

private fun Fragment.openSession(destination: Int) {
    dismissKeyboard()
    (requireActivity() as MainActivity).replaceSession(destination)
}

private fun Fragment.dismissKeyboard() {
    val token = requireView().windowToken
    requireContext().getSystemService<InputMethodManager>()?.hideSoftInputFromWindow(token, 0)
}
