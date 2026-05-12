package com.jenugumpu.app.presentation.batch

import android.content.Intent
import android.os.Bundle
import android.view.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.jenugumpu.app.databinding.FragmentBatchBinding
import com.jenugumpu.app.presentation.main.MainActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class BatchFragment : Fragment() {

    private var _binding: FragmentBatchBinding? = null
    private val binding get() = _binding!!

    private val viewModel: BatchViewModel by viewModels()
    private lateinit var adapter: BatchAdapter

    private val scanQrLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            val code = result.data?.getStringExtra(QrScanActivity.EXTRA_BATCH_CODE)
            if (!code.isNullOrBlank()) {
                viewModel.lookupBatchByQr(code)
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBatchBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        observeState()
        binding.fabScanQr.setOnClickListener {
            val intent = Intent(requireContext(), QrScanActivity::class.java)
            scanQrLauncher.launch(intent)
        }
    }

    private fun setupRecyclerView() {
        adapter = BatchAdapter(
            onDelete = { batch -> viewModel.deleteBatch(batch) }
        )
        binding.recyclerBatches.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerBatches.adapter = adapter
    }

    private fun observeState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.uiState.collectLatest { state ->
                binding.progressBar.isVisible = state.isLoading
                binding.tvEmpty.isVisible = state.batches.isEmpty() && !state.isLoading
                adapter.submitList(state.batches)

                state.scannedBatch?.let { batch ->
                    showScannedBatchDialog(batch)
                    viewModel.clearMessages()
                }

                state.errorMessage?.let { msg ->
                    (activity as? MainActivity)?.showSnackbar(msg)
                    viewModel.clearMessages()
                }
                state.successMessage?.let { msg ->
                    (activity as? MainActivity)?.showSnackbar(msg)
                    viewModel.clearMessages()
                }
            }
        }
    }

    private fun showScannedBatchDialog(batch: com.jenugumpu.app.domain.model.HoneyBatch) {
        val message = buildString {
            appendLine("Batch: ${batch.batchCode}")
            appendLine("Grade: ${batch.grade}")
            appendLine("Color: ${batch.colorName}")
            appendLine("Moisture: ${String.format("%.1f", batch.moisturePct)}%")
            if (batch.advice.isNotBlank()) {
                appendLine("Advice: ${batch.advice}")
            }
        }
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Batch Found")
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
