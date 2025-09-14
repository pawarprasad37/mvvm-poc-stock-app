package com.example.holdingsapp.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.domain.model.HoldingItem
import com.example.holdingsapp.R
import com.example.holdingsapp.databinding.ItemHoldingBinding
import java.text.DecimalFormat

/**
 * Adapter for the RecyclerView that displays the list of stock holdings.
 */
class HoldingsAdapter : ListAdapter<HoldingItem, HoldingsAdapter.HoldingViewHolder>(HoldingDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HoldingViewHolder {
        // Inflate the item layout using ViewBinding
        val binding = ItemHoldingBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return HoldingViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HoldingViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class HoldingViewHolder(private val binding: ItemHoldingBinding) : RecyclerView.ViewHolder(binding.root) {
        // A formatter to ensure currency values are displayed consistently.
        private val decimalFormat = DecimalFormat("₹ #,##0.00")

        fun bind(item: HoldingItem) {
            binding.tvSymbol.text = item.holding.symbol
            binding.tvQuantityValue.text = item.holding.quantity.toString()
            binding.tvLtpValue.text = decimalFormat.format(item.holding.ltp)

            val pnl = item.profitAndLoss
            binding.tvPlValue.text = decimalFormat.format(pnl)

            // Dynamically set the text color based on whether the P&L is positive or negative.
            val pnlColor = if (pnl >= 0) {
                ContextCompat.getColor(binding.root.context, R.color.green_profit)
            } else {
                ContextCompat.getColor(binding.root.context, R.color.red_loss)
            }
            binding.tvPlValue.setTextColor(pnlColor)
        }
    }

    class HoldingDiffCallback : DiffUtil.ItemCallback<HoldingItem>() {
        override fun areItemsTheSame(oldItem: HoldingItem, newItem: HoldingItem): Boolean {
            return oldItem.holding.symbol == newItem.holding.symbol
        }

        override fun areContentsTheSame(oldItem: HoldingItem, newItem: HoldingItem): Boolean {
            return oldItem == newItem
        }
    }
}
