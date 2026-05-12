package com.jenugumpu.app.presentation.price

import android.os.Bundle
import android.view.*
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.google.android.material.chip.Chip
import com.jenugumpu.app.R
import com.jenugumpu.app.databinding.FragmentPriceBinding
import com.jenugumpu.app.domain.model.PriceRecord
import com.jenugumpu.app.presentation.main.MainActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@AndroidEntryPoint
class PriceFragment : Fragment() {

    private var _binding: FragmentPriceBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PriceViewModel by viewModels()

    private val floralSources = listOf("All", "Forest", "Litchi", "Sunflower", "Mustard", "Rubber")

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPriceBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupFilterChips()
        setupChart()
        observeState()
        binding.swipeRefresh.setOnRefreshListener { viewModel.refreshPrices() }
    }

    private fun setupFilterChips() {
        floralSources.forEach { source ->
            val chip = Chip(requireContext()).apply {
                text = source
                isCheckable = true
                isChecked = source == "All"
                setOnCheckedChangeListener { _, checked ->
                    if (checked) {
                        viewModel.applyFilter(
                            if (source == "All") "" else source,
                            ""
                        )
                    }
                }
            }
            binding.chipGroup.addView(chip)
        }
    }

    private fun setupChart() {
        binding.lineChart.apply {
            description.isEnabled = false
            legend.isEnabled = true
            setTouchEnabled(true)
            isDragEnabled = true
            setScaleEnabled(true)
            xAxis.position = XAxis.XAxisPosition.BOTTOM
            xAxis.granularity = 1f
            axisRight.isEnabled = false
        }
    }

    private fun observeState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.uiState.collectLatest { state ->
                binding.progressBar.isVisible = state.isLoading
                binding.swipeRefresh.isRefreshing = state.isRefreshing
                binding.cardSurgeAlert.isVisible = state.hasSurgeAlert

                updatePriceList(state.prices)
                updateChart(state.trendPrices)

                state.errorMessage?.let { msg ->
                    (activity as? MainActivity)?.showSnackbar(msg)
                    viewModel.clearError()
                }
            }
        }
    }

    private fun updatePriceList(prices: List<PriceRecord>) {
        if (prices.isEmpty()) {
            binding.tvNoPrices.isVisible = true
            binding.priceContainer.isVisible = false
            return
        }
        binding.tvNoPrices.isVisible = false
        binding.priceContainer.isVisible = true

        val latest = prices.firstOrNull()
        latest?.let {
            binding.tvRetailPrice.text = "₹${String.format("%.2f", it.retailPrice)}/kg"
            binding.tvWholesalePrice.text = "₹${String.format("%.2f", it.wholesalePrice)}/kg"
            binding.tvPriceSource.text = "${it.floralSource} | ${it.city}"
            binding.tvLastUpdated.text = SimpleDateFormat(
                "dd MMM HH:mm", Locale.getDefault()
            ).format(it.fetchedAt)
        }
    }

    private fun updateChart(trendPrices: List<PriceRecord>) {
        if (trendPrices.isEmpty()) return
        val dateFormat = SimpleDateFormat("dd/MM", Locale.getDefault())
        val labels = trendPrices.map { dateFormat.format(it.fetchedAt) }

        val retailEntries = trendPrices.mapIndexed { i, p ->
            Entry(i.toFloat(), p.retailPrice.toFloat())
        }
        val wholesaleEntries = trendPrices.mapIndexed { i, p ->
            Entry(i.toFloat(), p.wholesalePrice.toFloat())
        }

        val retailDataSet = LineDataSet(retailEntries, getString(R.string.retail_price)).apply {
            color = resources.getColor(R.color.honey_amber, null)
            setCircleColor(resources.getColor(R.color.honey_amber, null))
            lineWidth = 2f
            circleRadius = 4f
        }
        val wholesaleDataSet = LineDataSet(wholesaleEntries, getString(R.string.wholesale_price)).apply {
            color = resources.getColor(R.color.honey_dark, null)
            setCircleColor(resources.getColor(R.color.honey_dark, null))
            lineWidth = 2f
            circleRadius = 4f
        }

        binding.lineChart.data = LineData(retailDataSet, wholesaleDataSet)
        binding.lineChart.xAxis.valueFormatter = IndexAxisValueFormatter(labels)
        binding.lineChart.invalidate()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
