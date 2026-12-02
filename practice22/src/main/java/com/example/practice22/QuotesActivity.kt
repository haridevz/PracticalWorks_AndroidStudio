package com.example.practice22

import android.content.Intent
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import com.example.practice22.api.QuotesApi
import com.example.practice22.data.QuotesRepository
import com.example.practice22.databinding.ActivityQuotesBinding
import com.example.practice22.ui.QuotesAdapter
import com.example.practice22.ui.SessionActivity
import java.io.IOException
import kotlinx.coroutines.launch
import retrofit2.HttpException

class QuotesActivity : SessionActivity() {
    private lateinit var binding: ActivityQuotesBinding
    private val repository by lazy { QuotesRepository(apiClient.create(QuotesApi::class.java)) }
    private val openEditor = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) loadQuotes()
    }
    private val adapter = QuotesAdapter { quote ->
        openEditor.launch(Intent(this, EditQuoteActivity::class.java).putExtra(EditQuoteActivity.QUOTE_ID, quote.id))
    }.apply {
        stateRestorationPolicy = RecyclerView.Adapter.StateRestorationPolicy.PREVENT_WHEN_EMPTY
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityQuotesBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.quotesRecyclerView.adapter = adapter
        binding.retryButton.setOnClickListener { loadQuotes() }
        loadQuotes()
    }

    private fun loadQuotes() {
        if (binding.progressBar.isVisible) return
        binding.progressBar.isVisible = true
        binding.quotesRecyclerView.isVisible = false
        binding.messageTextView.isVisible = false
        binding.retryButton.isVisible = false
        lifecycleScope.launch {
            try {
                val quotes = repository.getQuotes()
                adapter.submitList(quotes)
                binding.quotesRecyclerView.isVisible = quotes.isNotEmpty()
                binding.messageTextView.setText(R.string.empty_quotes)
                binding.messageTextView.isVisible = quotes.isEmpty()
            } catch (error: HttpException) {
                if (error.code() == 401) returnToSignIn()
                else showError(getString(R.string.error_server, error.code()))
            } catch (error: IOException) {
                showError(getString(R.string.error_no_connection))
            } finally {
                binding.progressBar.isVisible = false
            }
        }
    }

    private fun showError(message: String) {
        binding.messageTextView.text = message
        binding.messageTextView.isVisible = true
        binding.retryButton.isVisible = true
    }
}
