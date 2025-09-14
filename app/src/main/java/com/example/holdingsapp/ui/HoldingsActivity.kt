package com.example.holdingsapp.ui

import android.animation.ValueAnimator
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.domain.model.PortfolioData
import com.example.holdingsapp.R
import com.example.holdingsapp.databinding.ActivityHoldingsBinding
import com.example.holdingsapp.databinding.IncludeSummaryRowBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.text.DecimalFormat

/**
 * The main and only activity in the application, responsible for displaying the user's holdings.
 */
@AndroidEntryPoint
class HoldingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHoldingsBinding
    private val viewModel: HoldingsViewModel by viewModels()
    private lateinit var holdingsAdapter: HoldingsAdapter

    private var isSummaryExpanded = false
    private val decimalFormat = DecimalFormat("₹ #,##0.00")
    private val percentageFormat = DecimalFormat("0.00'%'")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityHoldingsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.root)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupToolbar()
        setupRecyclerView()
        setupClickListeners()
        observeUiState()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
    }

    private fun setupRecyclerView() {
        holdingsAdapter = HoldingsAdapter()
        binding.rvHoldings.adapter = holdingsAdapter
    }

    private fun setupClickListeners() {
        binding.summaryHeader.setOnClickListener {
            toggleSummaryPanel()
        }
    }

    private fun observeUiState() {
        lifecycleScope.launch {
            viewModel.uiState.collect { state ->
                when (state) {
                    is HoldingsUiState.Loading -> {
                        binding.progressBar.visibility = View.VISIBLE
                        binding.rvHoldings.visibility = View.GONE
                        binding.tvError.visibility = View.GONE
                        binding.summaryContainer.visibility = View.GONE
                    }
                    is HoldingsUiState.Success -> {
                        binding.progressBar.visibility = View.GONE
                        binding.rvHoldings.visibility = View.VISIBLE
                        binding.tvError.visibility = View.GONE
                        binding.summaryContainer.visibility = View.VISIBLE
                        holdingsAdapter.submitList(state.portfolioData.holdings)
                        updateSummary(state.portfolioData)
                    }
                    is HoldingsUiState.Error -> {
                        binding.progressBar.visibility = View.GONE
                        binding.rvHoldings.visibility = View.GONE
                        binding.tvError.visibility = View.VISIBLE
                        binding.tvError.text = state.message
                        binding.summaryContainer.visibility = View.GONE
                    }
                }
            }
        }
    }

    private fun updateSummary(data: PortfolioData) {
        // Update expanded summary rows
        setupSummaryRow(binding.summaryCurrentValue, getString(R.string.current_value_label), data.currentValue)
        setupSummaryRow(binding.summaryTotalInvestment, getString(R.string.total_investment_label), data.totalInvestment)
        setupSummaryRow(binding.summaryTodaysPnl, getString(R.string.todays_pnl_label), data.todaysPandL)

        // Update collapsed summary header
        binding.tvTotalPnlValue.text = buildPnlString(data.totalPandL, data.totalInvestment)
        val pnlColor = if (data.totalPandL >= 0) R.color.green_profit else R.color.red_loss
        binding.tvTotalPnlValue.setTextColor(ContextCompat.getColor(this, pnlColor))
    }

    private fun setupSummaryRow(rowBinding: IncludeSummaryRowBinding, label: String, value: Double) {
        rowBinding.tvLabel.text = label
        rowBinding.tvValue.text = decimalFormat.format(value)
        val valueColor = if (value >= 0) R.color.dark_gray else R.color.red_loss
        rowBinding.tvValue.setTextColor(ContextCompat.getColor(this, valueColor))
    }

    private fun buildPnlString(pnl: Double, totalInvestment: Double): String {
        val pnlText = decimalFormat.format(pnl)
        val percentage = if (totalInvestment != 0.0) (pnl / totalInvestment) * 100 else 0.0
        val percentageText = percentageFormat.format(percentage)
        return "$pnlText ($percentageText)"
    }

    /**
     * Toggles the visibility of the summary panel with an animation.
     */
    private fun toggleSummaryPanel() {
        isSummaryExpanded = !isSummaryExpanded

        binding.ivExpandArrow.animate()
            .rotation(if (isSummaryExpanded) 180f else 0f) // 0f = up, 180f = down
            .setDuration(300)
            .start()

        val targetView = binding.summaryExpandedContent
        val valueAnimator: ValueAnimator

        if (isSummaryExpanded) {
            // To expand: Animate the height from 0 to its full measured height.
            targetView.measure(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            val targetHeight = targetView.measuredHeight
            targetView.layoutParams.height = 0
            targetView.visibility = View.VISIBLE
            valueAnimator = ValueAnimator.ofInt(0, targetHeight)
            valueAnimator.addUpdateListener {
                targetView.layoutParams.height = it.animatedValue as Int
                targetView.requestLayout()
            }
        } else {
            // To collapse: Animate the height from its current height down to 0.
            val initialHeight = targetView.height
            valueAnimator = ValueAnimator.ofInt(initialHeight, 0)
            valueAnimator.addUpdateListener {
                targetView.layoutParams.height = it.animatedValue as Int
                targetView.requestLayout()
            }
            // Set visibility to GONE after the animation finishes to prevent it from
            // still occupying space.
            valueAnimator.addListener(object : android.animation.AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: android.animation.Animator) {
                    targetView.visibility = View.GONE
                }
            })
        }
        valueAnimator.duration = 300
        valueAnimator.start()
    }
}
