package com.jenugumpu.app.presentation.profit

import android.os.Bundle
import android.view.*
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.github.mikephil.charting.data.*
import com.jenugumpu.app.R
import com.jenugumpu.app.databinding.FragmentProfitBinding
import com.jenugumpu.app.presentation.main.MainActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ProfitFragment : Fragment() {

    private var _binding: FragmentProfitBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ProfitViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfitBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupChart()
        observeState()
        binding.btnCalculate.setOnClickListener { calculate() }
    }

    private fun calculate() {
        val salePrice = binding.etSalePrice.text.toString().toDoubleOrNull() ?: 0.0
        val filtering = binding.etFilteringCost.text.toString().toDoubleOrNull() ?: 0.0
        val packaging = binding.etPackagingCost.text.toString().toDoubleOrNull() ?: 0.0
        val transport = binding.etTransportCost.text.toString().toDoubleOrNull() ?: 0.0
        val quantity = binding.etQuantity.text.toString().toDoubleOrNull() ?: 0.0

        viewModel.calculate(salePrice, filtering, packaging, transport, quantity)
    }

    private fun setupChart() {
        binding.pieChart.apply {
            description.isEnabled = false
            legend.isEnabled = true
            isDrawHoleEnabled = true
            holeRadius = 40f
            setHoleColor(android.graphics.Color.TRANSPARENT)
        }
    }

    private fun observeState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.uiState.collectLatest { state ->
                binding.progressBar.isVisible = state.isLoading

                state.currentCalculation?.let { calc ->
                    binding.cardResult.isVisible = true
                    binding.tvGrossRevenue.text = "₹${String.format("%.2f", calc.grossRevenue)}"
                    binding.tvTotalCost.text = "₹${String.format("%.2f", calc.totalCost)}"
                    binding.tvNetProfit.text = "₹${String.format("%.2f", calc.netProfit)}"
                    binding.tvProfitMargin.text = String.format("%.1f%%", calc.profitMarginPct)

                    // Profit indicator color
                    val profitColor = if (calc.netProfit >= 0)
                        resources.getColor(R.color.profit_positive, null)
                    else
                        resources.getColor(R.color.profit_negative, null)
                    binding.tvNetProfit.setTextColor(profitColor)

                    // Pie chart
                    val entries = listOf(
                        PieEntry(calc.netProfit.coerceAtLeast(0.0).toFloat(), getString(R.string.profit)),
                        PieEntry(calc.totalCost.toFloat(), getString(R.string.costs))
                    )
                    val dataSet = PieDataSet(entries, "").apply {
                        colors = listOf(
                            resources.getColor(R.color.honey_amber, null),
                            resources.getColor(R.color.honey_dark, null)
                        )
                    }
                    binding.pieChart.data = PieData(dataSet)
                    binding.pieChart.invalidate()
                }

                state.errorMessage?.let { msg ->
                    (activity as? MainActivity)?.showSnackbar(msg)
                    viewModel.clearMessages()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
