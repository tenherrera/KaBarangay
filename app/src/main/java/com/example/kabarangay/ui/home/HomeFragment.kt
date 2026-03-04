package com.example.kabarangay.ui.home
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.kabarangay.R
import com.example.kabarangay.data.Announcement
import com.example.kabarangay.databinding.FragmentHomeBinding
import com.example.kabarangay.remote.FirebaseManager
import com.example.kabarangay.ui.AnnouncementDetailDialogFragment
import com.example.kabarangay.ui.adapters.AnnouncementAdapter


class HomeFragment : Fragment(R.layout.fragment_home) {


    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        _binding = FragmentHomeBinding.bind(view)

        setupRecyclerView()
        setupToolbarAnimation()
        setupNavigation()
        setupMapClickListener()
        setupLogoutClickListener()
    }

    private fun setupMapClickListener() {
        binding.imageViewMap.setOnClickListener {
            val latitude = 14.5176
            val longitude = 121.0509
            val mapLabel = "North Signal Village Barangay Hall"

            val gmmIntentUri = Uri.parse("geo:$latitude,$longitude?q=$latitude,$longitude($mapLabel)")
            val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
            mapIntent.setPackage("com.google.android.apps.maps")

            if (mapIntent.resolveActivity(requireActivity().packageManager) != null) {
                startActivity(mapIntent)
            } else {
                Toast.makeText(requireContext(), "Google Maps is not installed.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupLogoutClickListener() {
        binding.buttonLogout.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Confirm Logout")
                .setMessage("Are you sure you want to log out?")
                .setPositiveButton("Logout") { _, _ ->
                    // Sign out from Firebase
                    FirebaseManager.auth.signOut()

                    // Clear local preferences
                    val sharedPref = requireActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
                    sharedPref.edit().remove("user_role").apply()

                    // Navigate back to login
                    findNavController().navigate(R.id.action_homeFragment_to_loginFragment)
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }

    private fun setupNavigation() {
        val navController = findNavController()

        binding.btnGoAnnouncements.setOnClickListener {
            navController.navigate(R.id.action_homeFragment_to_announcementsFragment)
        }

        binding.btnRequestDoc.setOnClickListener {
            navController.navigate(R.id.action_homeFragment_to_requestDocumentFragment)
        }

        binding.btnTrack.setOnClickListener {
            navController.navigate(R.id.action_homeFragment_to_requestStatusFragment)
        }

        binding.btnOfficials.setOnClickListener {
            navController.navigate(R.id.action_homeFragment_to_officialsFragment)
        }
        binding.tvSeeAllAnnouncements.setOnClickListener {
            navController.navigate(R.id.action_homeFragment_to_announcementsFragment)
        }
    }

    private fun setupRecyclerView() {
        val announcementList = listOf(
            Announcement(R.drawable.com_pantry, "Community Pantry Schedule", "October 11, 2025", "High", "The weekly pantry is open Sat 8AM-12PM."),
            Announcement(R.drawable.bball_tourn, "Basketball Tournament Registration", "September 11, 2025", "Medium Priority", "Register at Barangay Hall until Sept 20."),
            Announcement(R.drawable.power_interrupt, "Power Interruption Notice", "September 10, 2025", "High Priority", "Meralco maintenance on Sept 12."),
            Announcement(R.drawable.com_pantry, "Road Closure on Main St.", "October 8, 2025", "Low", "Main St. closed for repairs 9AM-4PM."),
            Announcement(R.drawable.com_pantry, "Basketball Tournament Sign-ups", "October 7, 2025", "Low", "Annual inter-purok sign ups open.")
        )

        val limitedList = announcementList.take(3)

        val announcementAdapter = AnnouncementAdapter(limitedList).apply {
            onItemClick = { announcement ->
                AnnouncementDetailDialogFragment.newInstance(
                    announcement.imageResId,
                    announcement.title,
                    announcement.date,
                    announcement.summary
                ).show(parentFragmentManager, "AnnouncementDetailDialog")
            }
        }

        binding.announcementsRecyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = announcementAdapter
            isNestedScrollingEnabled = false
        }
    }

    private fun setupToolbarAnimation() {
        val appBarLayout = binding.appBarLayout
        val toolbarContent = binding.toolbarContentContainer

        toolbarContent.alpha = 0f
        toolbarContent.visibility = View.GONE

        appBarLayout.addOnOffsetChangedListener { appBar, verticalOffset ->
            val scrollRange = appBar.totalScrollRange
            if (scrollRange == 0) return@addOnOffsetChangedListener

            val scrollPercentage = (Math.abs(verticalOffset).toFloat() / scrollRange.toFloat())
            val fadeInStartPercentage = 0.8f

            if (scrollPercentage >= fadeInStartPercentage) {
                if (toolbarContent.visibility != View.VISIBLE) toolbarContent.visibility = View.VISIBLE
                val fadePercentage = (scrollPercentage - fadeInStartPercentage) / (1 - fadeInStartPercentage)
                toolbarContent.alpha = fadePercentage
            } else {
                if (toolbarContent.visibility == View.VISIBLE) {
                    toolbarContent.alpha = 0f
                    toolbarContent.visibility = View.GONE
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
