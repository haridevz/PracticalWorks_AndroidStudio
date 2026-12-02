package com.example.practice23.ui.login

import android.content.Intent
import android.os.Bundle
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import com.example.practice23.Practice23Application
import com.example.practice23.R
import com.example.practice23.databinding.ActivityLoginBinding
import com.example.practice23.ui.profile.ProfileActivity
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class LoginActivity : ComponentActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val services get() = application as Practice23Application
    private var passwordVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)


        lifecycleScope.launch {
            if (!services.tokenStorage.getToken().isNullOrEmpty()) {
                openProfile()
                return@launch
            }
            showLoginForm()
        }
    }

    private fun showLoginForm() {
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.loginButton.setOnClickListener { attemptLogin() }
        binding.togglePasswordImageView.setOnClickListener { togglePasswordVisibility() }
        binding.passwordEditText.setOnEditorActionListener { _, actionId, event ->
            val enterPressed = event != null && event.keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_DOWN
            if (actionId == EditorInfo.IME_ACTION_DONE || enterPressed) {
                attemptLogin()
                true
            } else {
                false
            }
        }
    }

    private fun attemptLogin() {
        if (!binding.loginButton.isEnabled) return
        val email = binding.emailEditText.text.toString().trim()
        val password = binding.passwordEditText.text.toString()
        if (email.isEmpty() || password.isEmpty()) {
            showMessage(getString(R.string.error_empty_fields))
            return
        }

        lifecycleScope.launch {
            setLoading(true)
            try {
                services.authRepository.login(email, password)
                openProfile()
            } catch (e: HttpException) {
                val message = if (e.code() in 400..404) {
                    getString(R.string.error_invalid_credentials)
                } else {
                    getString(R.string.error_server, e.code())
                }
                showMessage(message)
                setLoading(false)
            } catch (e: IOException) {

                showMessage(getString(R.string.error_no_connection))
                setLoading(false)
            }
        }
    }

    private fun togglePasswordVisibility() {
        passwordVisible = !passwordVisible
        val editText = binding.passwordEditText
        val selection = editText.selectionEnd
        editText.transformationMethod = if (passwordVisible) {
            HideReturnsTransformationMethod.getInstance()
        } else {
            PasswordTransformationMethod.getInstance()
        }
        editText.setSelection(selection)
        binding.togglePasswordImageView.setImageResource(
            if (passwordVisible) R.drawable.ic_eye else R.drawable.ic_eye_off
        )
    }

    private fun setLoading(loading: Boolean) {
        binding.loginButton.isEnabled = !loading
        binding.loginButton.text = if (loading) "" else getString(R.string.login_button)
        binding.loginProgressBar.visibility = if (loading) View.VISIBLE else View.GONE
    }

    private fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    private fun openProfile() {
        startActivity(Intent(this, ProfileActivity::class.java))
        finish()
    }
}
