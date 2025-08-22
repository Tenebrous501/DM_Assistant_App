package com.jayas.dm_assistant.ui.settings

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.jayas.dm_assistant.R
import com.google.android.material.switchmaterial.SwitchMaterial

class SettingsFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_settings, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val modeSwitch: SwitchMaterial = view.findViewById(R.id.modeSwitch)
        val playerModeSwitch: SwitchMaterial = view.findViewById(R.id.playerModeSwitch)

        loadUserPreference(modeSwitch, playerModeSwitch)

        modeSwitch.setOnCheckedChangeListener { _, isChecked ->
            saveUserPreference(isChecked, playerModeSwitch.isChecked)
        }

        playerModeSwitch.setOnCheckedChangeListener { _, isChecked ->
            saveUserPreference(modeSwitch.isChecked, isChecked)
        }
    }

    private fun loadUserPreference(modeSwitch: SwitchMaterial, playerModeSwitch: SwitchMaterial) {
        val sharedPref = activity?.getSharedPreferences(
            getString(R.string.preference_file_key), Context.MODE_PRIVATE
        )
        val isAdvancedMode =
            sharedPref?.getBoolean(getString(R.string.advanced_mode_key), false) ?: false
        val isPlayerMode =
            sharedPref?.getBoolean(getString(R.string.player_mode_key), false) ?: false

        modeSwitch.isChecked = isAdvancedMode
        playerModeSwitch.isChecked = isPlayerMode
    }

    private fun saveUserPreference(isAdvancedMode: Boolean, isPlayerMode: Boolean) {
        val sharedPref = activity?.getSharedPreferences(
            getString(R.string.preference_file_key), Context.MODE_PRIVATE
        )
        with(sharedPref?.edit()) {
            this?.putBoolean(getString(R.string.advanced_mode_key), isAdvancedMode)
            this?.putBoolean(getString(R.string.player_mode_key), isPlayerMode)
            this?.apply()
        }
    }
}