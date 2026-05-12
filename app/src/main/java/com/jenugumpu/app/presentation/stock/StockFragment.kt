package com.jenugumpu.app.presentation.stock

import android.os.Bundle
import android.view.*
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.jenugumpu.app.R
import com.jenugumpu.app.databinding.FragmentStockBinding
import com.jenugumpu.app.databinding.DialogAddMemberBinding
import com.jenugumpu.app.domain.model.Member
import com.jenugumpu.app.domain.model.MemberRole
import com.jenugumpu.app.presentation.main.MainActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class StockFragment : Fragment() {

    private var _binding: FragmentStockBinding? = null
    private val binding get() = _binding!!

    private val viewModel: StockViewModel by viewModels()
    private lateinit var adapter: MemberAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStockBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        observeState()
        binding.fabAddMember.setOnClickListener { showAddMemberDialog() }
    }

    private fun setupRecyclerView() {
        adapter = MemberAdapter(
            onEdit = { member -> showEditMemberDialog(member) },
            onDelete = { member -> viewModel.deleteMember(member) }
        )
        binding.recyclerMembers.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerMembers.adapter = adapter
    }

    private fun observeState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.uiState.collectLatest { state ->
                binding.progressBar.isVisible = state.isLoading
                binding.tvTotalStock.text = String.format("%.1f kg", state.totalStock)
                binding.tvHunterCount.text = "${state.hunterCount}"
                binding.tvLeaderCount.text = "${state.leaderCount}"
                binding.tvMemberCount.text = "${state.members.size}"
                binding.tvEmpty.isVisible = state.members.isEmpty() && !state.isLoading
                adapter.submitList(state.members)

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

    private fun showAddMemberDialog() {
        val dialogBinding = DialogAddMemberBinding.inflate(layoutInflater)
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.add_member)
            .setView(dialogBinding.root)
            .setPositiveButton(R.string.save) { _, _ ->
                val name = dialogBinding.etName.text.toString()
                val phone = dialogBinding.etPhone.text.toString()
                val role = if (dialogBinding.radioLeader.isChecked)
                    MemberRole.GROUP_LEADER else MemberRole.HUNTER
                viewModel.addMember(name, phone, role)
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun showEditMemberDialog(member: Member) {
        val dialogBinding = DialogAddMemberBinding.inflate(layoutInflater)
        dialogBinding.etName.setText(member.name)
        dialogBinding.etPhone.setText(member.phone)
        if (member.role == MemberRole.GROUP_LEADER) dialogBinding.radioLeader.isChecked = true
        else dialogBinding.radioHunter.isChecked = true
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.edit_member)
            .setView(dialogBinding.root)
            .setPositiveButton(R.string.save) { _, _ ->
                val role = if (dialogBinding.radioLeader.isChecked)
                    MemberRole.GROUP_LEADER else MemberRole.HUNTER
                viewModel.updateMember(
                    member.copy(
                        name = dialogBinding.etName.text.toString(),
                        phone = dialogBinding.etPhone.text.toString(),
                        role = role
                    )
                )
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
