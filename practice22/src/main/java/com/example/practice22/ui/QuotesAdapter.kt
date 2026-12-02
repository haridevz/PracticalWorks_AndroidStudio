package com.example.practice22.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.practice22.databinding.ItemQuoteBinding
import com.example.practice22.model.Quote

class QuotesAdapter(private val onQuoteClick: (Quote) -> Unit) : ListAdapter<Quote, QuotesAdapter.QuoteViewHolder>(QuoteDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): QuoteViewHolder {
        val binding = ItemQuoteBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return QuoteViewHolder(binding)
    }

    override fun onBindViewHolder(holder: QuoteViewHolder, position: Int) {
        holder.bind(getItem(position), onQuoteClick)
    }

    class QuoteViewHolder(private val binding: ItemQuoteBinding) : RecyclerView.ViewHolder(binding.root) {

        fun bind(quote: Quote, onQuoteClick: (Quote) -> Unit) {
            binding.root.setOnClickListener { onQuoteClick(quote) }
            binding.authorTextView.text = quote.author
            binding.quoteTextView.text = quote.quote
        }
    }

    private class QuoteDiffCallback : DiffUtil.ItemCallback<Quote>() {

        override fun areItemsTheSame(oldItem: Quote, newItem: Quote): Boolean = oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: Quote, newItem: Quote): Boolean = oldItem == newItem
    }
}
