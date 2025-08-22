package com.jayas.dm_assistant.ui.dashboard

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.jayas.dm_assistant.databinding.FragmentDashboardBinding
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.LoadAdError
import com.jayas.dm_assistant.R
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.jayas.dm_assistant.MainActivity


class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!

    private var rewardedAd: RewardedAd? = null
    private val TAG = "DASHBOARD_AD"
    private val adUnitId = "ca-app-pub-3940256099942544/5224354917" // Test Ad Unit ID

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupNavigationListeners()
        loadRewardedAd()
        adaptUiToUserMode()
    }

    private fun loadRewardedAd() {
        val adRequest = AdRequest.Builder().build()
        RewardedAd.load(requireContext(), adUnitId, adRequest, object : RewardedAdLoadCallback() {
            override fun onAdFailedToLoad(adError: LoadAdError) {
                Log.d(TAG, adError.toString())
                rewardedAd = null
            }

            override fun onAdLoaded(ad: RewardedAd) {
                Log.d(TAG, "Ad was loaded.")
                rewardedAd = ad
            }
        })
    }
    private fun adaptUiToUserMode() {
        val isAdvancedMode = (activity as MainActivity).isAdvancedMode()
        val isPlayerMode = (activity as MainActivity).isPlayerMode()

        // Show/hide DM-specific tiles based on Player Mode
        val dmOnlyTiles = listOf(
            binding.tileMonsters,
            binding.tileMagicItems,
            binding.tileArmor,
            binding.tileWeapons,
            binding.tileNpcs,
            binding.tileMapGenerator
        )

        dmOnlyTiles.forEach { tile ->
            tile.visibility = if (isPlayerMode) View.GONE else View.VISIBLE
        }

        // You can also add logic here to only show certain tiles if not in Player Mode.
        // For example, if you want the "Characters" tile to be visible for both DM and Player modes,
        // you would not include it in the dmOnlyTiles list.
    }
    private fun setupNavigationListeners() {
        binding.tileMonsters.setOnClickListener {
            findNavController().navigate(DashboardFragmentDirections.actionDashboardFragmentToMonstersFragment())
        }
        binding.tileSpells.setOnClickListener {
            findNavController().navigate(DashboardFragmentDirections.actionDashboardFragmentToSpellsFragment())
        }
        binding.tileMagicItems.setOnClickListener {
            findNavController().navigate(DashboardFragmentDirections.actionDashboardFragmentToMagicItemsFragment())
        }
        binding.tileArmor.setOnClickListener {
            findNavController().navigate(DashboardFragmentDirections.actionDashboardFragmentToArmorFragment())
        }
        binding.tileWeapons.setOnClickListener {
            findNavController().navigate(DashboardFragmentDirections.actionDashboardFragmentToWeaponsFragment())
        }
        binding.tileNotes.setOnClickListener {
            findNavController().navigate(DashboardFragmentDirections.actionDashboardFragmentToNoteListFragment())
        }
        binding.tileCombatTracker.setOnClickListener {
            findNavController().navigate(DashboardFragmentDirections.actionDashboardFragmentToCombatTrackerFragment())
        }
        binding.tileMapGenerator.setOnClickListener {
            findNavController().navigate(DashboardFragmentDirections.actionDashboardFragmentToMapGeneratorFragment())
        }
        binding.tileNpcs.setOnClickListener {
            findNavController().navigate(DashboardFragmentDirections.actionDashboardFragmentToNpcsFragment())
        }
        binding.tileMapGenerator.setOnClickListener {
            findNavController().navigate(DashboardFragmentDirections.actionDashboardFragmentToMapGeneratorFragment())
        }
        binding.tileCharacters.setOnClickListener {
            findNavController().navigate(R.id.action_dashboardFragment_to_characterSheetFragment)
        }
        binding.tileSupport.setOnClickListener {
            if (rewardedAd != null) {
                rewardedAd?.show(requireActivity()) { rewardItem ->
                    Log.d(TAG, "User earned the reward.")
                    Toast.makeText(context, "Thank you for your support!", Toast.LENGTH_LONG).show()
                }
                // After showing, nullify and reload the ad for next time
                rewardedAd = null
                loadRewardedAd()
            } else {
                Log.d(TAG, "The rewarded ad wasn't ready yet.")
                Toast.makeText(context, "Ad not ready, please try again shortly.", Toast.LENGTH_SHORT).show()
                // Attempt to load an ad if one isn't already loading
                loadRewardedAd()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

}