package com.jenugumpu.app.presentation.grading

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Bundle
import android.view.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.jenugumpu.app.R
import com.jenugumpu.app.databinding.FragmentGradingBinding
import com.jenugumpu.app.presentation.main.MainActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import timber.log.Timber
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

@AndroidEntryPoint
class GradingFragment : Fragment() {

    private var _binding: FragmentGradingBinding? = null
    private val binding get() = _binding!!

    private val viewModel: GradingViewModel by viewModels()
    private lateinit var cameraExecutor: ExecutorService
    private var imageCapture: ImageCapture? = null

    private val cameraPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startCamera()
        else (activity as? MainActivity)?.showSnackbar(getString(R.string.camera_permission_required))
    }

    private val galleryPicker = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val bitmap = try {
                requireContext().contentResolver.openInputStream(it)?.use { inputStream ->
                    BitmapFactory.decodeStream(inputStream)
                }
            } catch (e: Exception) {
                Timber.e(e, "Failed to decode gallery image")
                null
            }
            bitmap?.let { bm ->
                viewModel.setCapturedBitmap(bm)
                binding.ivCaptured.setImageBitmap(bm)
                binding.cameraPreview.isVisible = false
                binding.ivCaptured.isVisible = true
                binding.btnCapture.isVisible = false
                binding.btnUpload.isVisible = false
                binding.btnAnalyze.isVisible = true
                binding.btnRetake.isVisible = true
            } ?: run {
                (activity as? MainActivity)?.showSnackbar("Failed to load image")
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentGradingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        cameraExecutor = Executors.newSingleThreadExecutor()
        observeState()
        setupButtons()

        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA)
            == PackageManager.PERMISSION_GRANTED
        ) {
            startCamera()
        } else {
            cameraPermission.launch(Manifest.permission.CAMERA)
        }
    }

    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(requireContext())
        cameraProviderFuture.addListener({
            try {
                val cameraProvider = cameraProviderFuture.get()

                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(binding.cameraPreview.surfaceProvider)
                }

                imageCapture = ImageCapture.Builder()
                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                    .build()

                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    viewLifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    imageCapture
                )
            } catch (e: Exception) {
                Timber.e(e, "Camera binding failed")
            }
        }, ContextCompat.getMainExecutor(requireContext()))
    }

    private fun setupButtons() {
        binding.btnCapture.setOnClickListener { captureImage() }
        binding.btnUpload.setOnClickListener {
            galleryPicker.launch("image/*")
        }
        binding.btnAnalyze.setOnClickListener {
            val isOnline = isNetworkAvailable()
            viewModel.analyzeImage(isOnline)
        }
        binding.btnRetake.setOnClickListener {
            viewModel.resetState()
            binding.cameraPreview.isVisible = true
            binding.ivCaptured.isVisible = false
            binding.btnCapture.isVisible = true
            binding.btnUpload.isVisible = true
            binding.btnAnalyze.isVisible = false
            binding.btnRetake.isVisible = false
            binding.cardResult.isVisible = false
        }
    }

    private fun captureImage() {
        val imageCapture = imageCapture ?: return
        imageCapture.takePicture(
            ContextCompat.getMainExecutor(requireContext()),
            object : ImageCapture.OnImageCapturedCallback() {
                override fun onCaptureSuccess(image: ImageProxy) {
                    val bitmap = image.toBitmap()
                    image.close()
                    viewModel.setCapturedBitmap(bitmap)
                    binding.ivCaptured.setImageBitmap(bitmap)
                    binding.cameraPreview.isVisible = false
                    binding.ivCaptured.isVisible = true
                    binding.btnCapture.isVisible = false
                    binding.btnUpload.isVisible = false
                    binding.btnAnalyze.isVisible = true
                    binding.btnRetake.isVisible = true
                }

                override fun onError(exception: ImageCaptureException) {
                    Timber.e(exception, "Image capture failed")
                    (activity as? MainActivity)?.showSnackbar("Capture failed: ${exception.message}")
                }
            }
        )
    }

    private fun observeState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.uiState.collectLatest { state ->
                binding.progressBar.isVisible = state.isLoading
                binding.btnAnalyze.isEnabled = !state.isLoading

                state.gradeResult?.let { result ->
                    binding.cardResult.isVisible = true
                    binding.tvGrade.text = result.grade
                    binding.tvColor.text = result.color
                    binding.tvMoisture.text = String.format("%.1f%%", result.moistureEstimate)
                    binding.tvAdvice.text = result.advice
                    binding.tvOfflineWarning.isVisible = result.isOfflineFallback

                    // Grade badge color
                    val badgeColor = when (result.grade) {
                        "A" -> R.color.grade_a
                        "B" -> R.color.grade_b
                        else -> R.color.grade_c
                    }
                    binding.tvGrade.setBackgroundColor(
                        ContextCompat.getColor(requireContext(), badgeColor)
                    )
                }

                state.errorMessage?.let { msg ->
                    (activity as? MainActivity)?.showSnackbar(msg)
                    viewModel.clearError()
                }
            }
        }
    }

    private fun isNetworkAvailable(): Boolean {
        val cm = requireContext().getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        return cm.getNetworkCapabilities(cm.activeNetwork)
            ?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
    }

    override fun onDestroyView() {
        super.onDestroyView()
        cameraExecutor.shutdown()
        _binding = null
    }
}
