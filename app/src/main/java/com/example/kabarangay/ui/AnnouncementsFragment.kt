package com.example.kabarangay.ui

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Toast
import androidx.appcompat.widget.PopupMenu
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.kabarangay.R
import com.example.kabarangay.data.Announcement
import com.example.kabarangay.databinding.FragmentAnnouncementBinding
import com.example.kabarangay.ui.adapters.AnnouncementAdapter
import com.example.kabarangay.ui.adapters.SortType

class AnnouncementFragment : Fragment(R.layout.fragment_announcement) {

    private var _binding: FragmentAnnouncementBinding? = null
    private val binding get() = _binding!!

    private lateinit var announcementAdapter: AnnouncementAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        _binding = FragmentAnnouncementBinding.bind(view)

        setupRecyclerView()
        setupSearch()
        setupSortMenu()
        setupSwipeRefresh()
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefresh.setOnRefreshListener {
            refreshAnnouncements()
        }

        binding.swipeRefresh.setColorSchemeResources(
            R.color.light_gray,
            R.color.lightly_gray
        )
    }

    private fun refreshAnnouncements() {
        Handler(Looper.getMainLooper()).postDelayed({
            binding.searchAnnouncementsEditText.text?.clear()
            announcementAdapter.sortData(SortType.DEFAULT)

            binding.swipeRefresh.isRefreshing = false

            Toast.makeText(
                requireContext(),
                "Announcements refreshed",
                Toast.LENGTH_SHORT
            ).show()
        }, 1200)
    }

    private fun setupRecyclerView() {
        val sample = listOf(
            Announcement(
                imageResId = R.drawable.com_pantry,
                title = "Community Health Program",
                date = "September 11, 2025",
                priority = "High Priority",
                summary = "Free medical check-up and vaccination on Sept 15 at the Barangay Health Center."
            ),
            Announcement(
                imageResId = R.drawable.bball_tourn,
                title = "Basketball Tournament Registration",
                date = "September 11, 2025",
                priority = "Medium Priority",
                summary = "Registration now open at the Barangay Hall until Sept 20."
            ),
            Announcement(
                imageResId = R.drawable.power_interrupt,
                title = "Power Interruption Notice",
                date = "September 10, 2025",
                priority = "High Priority",
                summary = "Meralco maintenance on Sept 12, 10 AM–2 PM. Please plan accordingly."
            ),
            Announcement(
                imageResId = R.drawable.gar_col,
                title = "Garbage Collection Schedule Update",
                date = "September 9, 2025",
                priority = "Low Priority",
                summary = "New schedule effective this week. Please segregate waste properly."
            ),
            Announcement(
                imageResId = R.drawable.road_close,
                title = "Road Closure on Main St.",
                date = "August 21, 2025",
                priority = "Low Priority",
                summary = "A portion of Main St. will be closed for repairs from 9 AM to 4 PM."
            )
        )

        announcementAdapter = AnnouncementAdapter(sample).apply {
            onItemClick = { announcement ->
                AnnouncementDetailDialogFragment.newInstance(
                    announcement.imageResId,
                    announcement.title,
                    announcement.date,
                    announcement.summary
                ).show(parentFragmentManager, "AnnouncementDetailDialog")
            }
        }

        binding.rvAnnouncements.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = announcementAdapter
            isNestedScrollingEnabled = false
            setHasFixedSize(true)
        }
    }

    private fun setupSearch() {
        binding.searchAnnouncementsEditText.addTextChangedListener { text ->
            announcementAdapter.filter(text.toString())
        }
    }

    private fun setupSortMenu() {
        binding.buttonFilter.setOnClickListener { anchorView ->
            val popupMenu = PopupMenu(requireContext(), anchorView)
            popupMenu.menuInflater.inflate(R.menu.sort_announcements_menu, popupMenu.menu)

            popupMenu.setOnMenuItemClickListener { menuItem ->
                when (menuItem.itemId) {
                    R.id.sort_by_date -> {
                        announcementAdapter.sortData(SortType.DATE)
                        true
                    }
                    R.id.sort_by_priority -> {
                        announcementAdapter.sortData(SortType.PRIORITY)
                        true
                    }
                    R.id.sort_default -> {
                        binding.searchAnnouncementsEditText.text?.clear()
                        announcementAdapter.sortData(SortType.DEFAULT)
                        true
                    }
                    else -> false
                }
            }
            popupMenu.show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}