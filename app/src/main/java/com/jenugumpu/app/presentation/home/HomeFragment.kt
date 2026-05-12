package com.jenugumpu.app.presentation.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.navOptions
import com.jenugumpu.app.R
import com.jenugumpu.app.databinding.FragmentHomeBinding
import com.jenugumpu.app.presentation.harvest.HarvestViewModel
import com.jenugumpu.app.presentation.stock.StockViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@AndroidEntryPoint
class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val harvestViewModel: HarvestViewModel by activityViewModels()
    private val stockViewModel: StockViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupGreeting()
        observeState()
        setupQuickActions()
    }

    private fun setupGreeting() {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val greeting = when {
            hour < 12 -> getString(R.string.good_morning)
            hour < 17 -> getString(R.string.good_afternoon)
            else -> getString(R.string.good_evening)
        }
        binding.tvGreeting.text = greeting
        val date = SimpleDateFormat("EEEE, dd MMM yyyy", Locale.getDefault()).format(Date())
        binding.tvDate.text = date
    }

    private fun observeState() {
        viewLifecycleOwner.lifecycleScope.launch {
            harvestViewModel.uiState.collectLatest { state ->
                binding.tvTotalStock.text = String.format("%.1f kg", state.totalQuantity)
                binding.tvHarvestCount.text = "${state.harvests.size} ${getString(R.string.harvests)}"
            }
        }
        viewLifecycleOwner.lifecycleScope.launch {
            stockViewModel.uiState.collectLatest { state ->
                binding.tvMemberCount.text = "${state.members.size} ${getString(R.string.members)}"
            }
        }
    }

    private fun setupQuickActions() {
        val options = navOptions {
            launchSingleTop = true
            popUpTo(findNavController().graph.startDestinationId) {
                saveState = true
            }
        }
        binding.cardAddHarvest.setOnClickListener {
            findNavController().navigate(R.id.harvestFragment, null, options)
        }
        binding.cardGradeHoney.setOnClickListener {
            findNavController().navigate(R.id.gradingFragment, null, options)
        }
        binding.cardViewPrices.setOnClickListener {
            findNavController().navigate(R.id.priceFragment)
        }
        binding.cardCalculateProfit.setOnClickListener {
            findNavController().navigate(R.id.profitFragment)
        }
        binding.cardBatchTracker.setOnClickListener {
            findNavController().navigate(R.id.batchFragment)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
