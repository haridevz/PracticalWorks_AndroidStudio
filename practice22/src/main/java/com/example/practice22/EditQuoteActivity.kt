package com.example.practice22

import android.os.Bundle
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.example.practice22.api.QuotesApi
import com.example.practice22.data.QuotesRepository
import com.example.practice22.databinding.ActivityEditQuoteBinding
import com.example.practice22.model.QuoteUpdate
import com.example.practice22.ui.SessionActivity
import java.io.IOException
import kotlinx.coroutines.launch
import retrofit2.HttpException

class EditQuoteActivity : SessionActivity() {
    private lateinit var binding: ActivityEditQuoteBinding
    private lateinit var quoteId: String
    private val repository by lazy { QuotesRepository(apiClient.create(QuotesApi::class.java)) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val id = intent.getStringExtra(QUOTE_ID)
        if (id.isNullOrBlank()) {
            finish()
            return
        }
        quoteId = id
        binding = ActivityEditQuoteBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.backButton.setOnClickListener { finish() }
        binding.retryButton.setOnClickListener { loadQuote() }
        binding.saveButton.setOnClickListener { saveQuote() }

        if (savedInstanceState?.getBoolean(FORM_LOADED) == true) {
            binding.editor.isVisible = true
        } else {
            loadQuote()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(FORM_LOADED, ::binding.isInitialized && binding.editor.isVisible)
    }

    private fun loadQuote() {
        binding.retryButton.isVisible = false
        binding.messageTextView.isVisible = false
        binding.progressBar.isVisible = true
        lifecycleScope.launch {
            try {
                val quote = repository.getQuote(quoteId)
                binding.authorEditText.setText(quote.author)
                binding.quoteEditText.setText(quote.quote)
                binding.editor.isVisible = true
            } catch (error: HttpException) {
                if (error.code() == 401) returnToSignIn()
                else showLoadError(getString(R.string.error_server, error.code()))
            } catch (error: IOException) {
                showLoadError(getString(R.string.error_no_connection))
            } finally {
                binding.progressBar.isVisible = false
            }
        }
    }

    private fun saveQuote() {
        val author = binding.authorEditText.text.toString().trim()
        val quote = binding.quoteEditText.text.toString().trim()
        if (author.isEmpty() || quote.isEmpty()) {
            val emptyField = if (author.isEmpty()) binding.authorEditText else binding.quoteEditText
            emptyField.error = getString(R.string.field_required)
            emptyField.requestFocus()
            return
        }

        lifecycleScope.launch {
            setSaving(true)
            try {
                repository.updateQuote(quoteId, QuoteUpdate(author = author, quote = quote))
                setResult(RESULT_OK)
                finish()
            } catch (error: HttpException) {
                if (error.code() == 401) returnToSignIn()
                else showSaveError(getString(R.string.error_server, error.code()))
            } catch (error: IOException) {
                showSaveError(getString(R.string.error_no_connection))
            } finally {
                setSaving(false)
            }
        }
    }

    private fun setSaving(saving: Boolean) {
        binding.saveButton.isEnabled = !saving
        binding.authorEditText.isEnabled = !saving
        binding.quoteEditText.isEnabled = !saving
        binding.savingProgress.isVisible = saving
    }

    private fun showLoadError(message: String) {
        binding.messageTextView.text = message
        binding.messageTextView.isVisible = true
        binding.retryButton.isVisible = true
    }

    private fun showSaveError(message: String) {
        Toast.makeText(this, getString(R.string.error_save_quote, message), Toast.LENGTH_LONG).show()
    }

    companion object {
        const val QUOTE_ID = "quote_id"
        private const val FORM_LOADED = "form_loaded"
    }
}
