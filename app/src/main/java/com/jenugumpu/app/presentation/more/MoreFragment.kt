package com.jenugumpu.app.presentation.more

import android.content.res.Configuration
import android.os.Bundle
import android.view.*
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.fragment.app.Fragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.jenugumpu.app.R
import com.jenugumpu.app.databinding.FragmentMoreBinding
import com.jenugumpu.app.presentation.main.MainActivity
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MoreFragment : Fragment() {

    private var _binding: FragmentMoreBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMoreBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupDarkModeSwitch()

        binding.btnKannada.setOnClickListener { switchLanguage("kn") }
        binding.btnEnglish.setOnClickListener { switchLanguage("en") }

        binding.cardAbout.setOnClickListener {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.about_app)
                .setMessage(R.string.about_message)
                .setPositiveButton(android.R.string.ok, null)
                .show()
        }
        binding.cardHelp.setOnClickListener {
            (activity as? MainActivity)?.showSnackbar(getString(R.string.help_coming_soon))
        }
        binding.cardPrivacy.setOnClickListener {
            (activity as? MainActivity)?.showSnackbar(getString(R.string.privacy_coming_soon))
        }
    }

    private fun setupDarkModeSwitch() {
        val nightModeFlags = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
        binding.switchDarkMode.isChecked =
            nightModeFlags == Configuration.UI_MODE_NIGHT_YES
        binding.switchDarkMode.setOnCheckedChangeListener { _, isChecked ->
            AppCompatDelegate.setDefaultNightMode(
                if (isChecked) AppCompatDelegate.MODE_NIGHT_YES
                else AppCompatDelegate.MODE_NIGHT_NO
            )
        }
    }

    private fun switchLanguage(langCode: String) {
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(langCode))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
