package com.jenugumpu.app.presentation.harvest

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.view.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.jenugumpu.app.R
import com.jenugumpu.app.databinding.FragmentHarvestBinding
import com.jenugumpu.app.databinding.DialogAddHarvestBinding
import com.jenugumpu.app.domain.model.HarvestEntry
import com.jenugumpu.app.presentation.main.MainActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.Date

@AndroidEntryPoint
class HarvestFragment : Fragment() {

    private var _binding: FragmentHarvestBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HarvestViewModel by viewModels()
    private lateinit var adapter: HarvestAdapter
    private lateinit var fusedLocationClient: FusedLocationProviderClient

    private var currentLat = 0.0
    private var currentLng = 0.0

    private val locationPermission = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true) {
            fetchLocation()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHarvestBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity())
        setupRecyclerView()
        observeState()
        setupFab()
        requestLocation()
    }

    private fun setupRecyclerView() {
        adapter = HarvestAdapter(
            onEdit = { entry -> showEditDialog(entry) },
            onLocationClick = { entry -> openInGoogleMaps(entry.latitude, entry.longitude) }
        )
        binding.recyclerHarvests.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerHarvests.adapter = adapter

        // Swipe to delete
        val swipeCallback = object : ItemTouchHelper.SimpleCallback(
            0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT
        ) {
            override fun onMove(rv: RecyclerView, vh: RecyclerView.ViewHolder, t: RecyclerView.ViewHolder) = false
            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val entry = adapter.getItemAt(viewHolder.adapterPosition)
                viewModel.deleteHarvest(entry)
                Snackbar.make(binding.root, R.string.harvest_deleted, Snackbar.LENGTH_LONG)
                    .setAction(R.string.undo) { viewModel.undoDelete() }
                    .show()
            }
        }
        ItemTouchHelper(swipeCallback).attachToRecyclerView(binding.recyclerHarvests)
    }

    private fun observeState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.uiState.collectLatest { state ->
                binding.progressBar.isVisible = state.isLoading
                binding.tvEmpty.isVisible = state.harvests.isEmpty() && !state.isLoading
                binding.tvTotalQuantity.text = String.format("%.2f kg", state.totalQuantity)
                adapter.submitList(state.harvests)

                state.errorMessage?.let { msg ->
                    (activity as? MainActivity)?.showSnackbar(msg)
                    viewModel.clearMessages()
                }
            }
        }
    }

    private fun setupFab() {
        binding.fabAddHarvest.setOnClickListener { showAddDialog() }
    }

    private fun openInGoogleMaps(lat: Double, lng: Double) {
        if (lat == 0.0 && lng == 0.0) return
        val uri = "geo:0,0?q=$lat,$lng"
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uri)).apply {
            setPackage("com.google.android.apps.maps")
        }
        runCatching { startActivity(intent) }.onFailure {
            val webUri = "https://maps.google.com/maps?q=$lat,$lng"
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(webUri)))
        }
    }

    private fun setupLocationCard(dialogBinding: DialogAddHarvestBinding, lat: Double, lng: Double) {
        if (lat != 0.0 && lng != 0.0) {
            dialogBinding.tvCurrentLocation.text =
                "${String.format("%.4f", lat)}, ${String.format("%.4f", lng)}"
        }
        dialogBinding.cardCurrentLocation.setOnClickListener {
            openInGoogleMaps(lat, lng)
        }
    }

    private fun showAddDialog() {
        val dialogBinding = DialogAddHarvestBinding.inflate(layoutInflater)
        setupLocationCard(dialogBinding, currentLat, currentLng)
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.add_harvest)
            .setView(dialogBinding.root)
            .setPositiveButton(R.string.save) { _, _ ->
                val qty = dialogBinding.etQuantity.text.toString().toDoubleOrNull() ?: 0.0
                val source = dialogBinding.etFloralSource.text.toString()
                val notes = dialogBinding.etNotes.text.toString()
                viewModel.addHarvest(
                    memberId = 0L,
                    quantityKg = qty,
                    floralSource = source,
                    latitude = currentLat,
                    longitude = currentLng,
                    notes = notes
                )
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun showEditDialog(entry: HarvestEntry) {
        val dialogBinding = DialogAddHarvestBinding.inflate(layoutInflater)
        dialogBinding.etQuantity.setText(entry.quantityKg.toString())
        dialogBinding.etFloralSource.setText(entry.floralSource)
        dialogBinding.etNotes.setText(entry.notes)
        setupLocationCard(dialogBinding, entry.latitude, entry.longitude)
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.edit_harvest)
            .setView(dialogBinding.root)
            .setPositiveButton(R.string.save) { _, _ ->
                val qty = dialogBinding.etQuantity.text.toString().toDoubleOrNull() ?: entry.quantityKg
                val source = dialogBinding.etFloralSource.text.toString().ifBlank { entry.floralSource }
                val notes = dialogBinding.etNotes.text.toString()
                viewModel.updateHarvest(entry.copy(quantityKg = qty, floralSource = source, notes = notes))
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun requestLocation() {
        if (ContextCompat.checkSelfPermission(
                requireContext(), Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            fetchLocation()
        } else {
            locationPermission.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    @Suppress("MissingPermission")
    private fun fetchLocation() {
        fusedLocationClient.getCurrentLocation(
            Priority.PRIORITY_HIGH_ACCURACY,
            CancellationTokenSource().token
        ).addOnSuccessListener { location ->
            location?.let {
                currentLat = it.latitude
                currentLng = it.longitude
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
