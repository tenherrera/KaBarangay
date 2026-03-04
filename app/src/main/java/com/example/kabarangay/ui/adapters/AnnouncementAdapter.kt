package com.example.kabarangay.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.kabarangay.data.Announcement
import com.example.kabarangay.databinding.ItemAnnouncementBinding // 1. IMPORT the generated binding class

enum class SortType {
    DATE, PRIORITY, DEFAULT
}

class AnnouncementAdapter(private var items: List<Announcement>) :
    RecyclerView.Adapter<AnnouncementAdapter.AnnouncementViewHolder>() {

    private val originalItems: List<Announcement> = ArrayList(items)
    var onItemClick: ((Announcement) -> Unit)? = null



    inner class AnnouncementViewHolder(private val binding: ItemAnnouncementBinding) : // 2. Use the binding class here
        RecyclerView.ViewHolder(binding.root) {


         init {
            binding.root.setOnClickListener {
                // Use bindingAdapterPosition for the most up-to-date position.
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    onItemClick?.invoke(items[position])
                }
            }
        }

        fun bind(item: Announcement) {
            binding.ivAnnouncementImage.setImageResource(item.imageResId)
            binding.tvTitle.text = item.title
            binding.tvDate.text = item.date
            binding.tvPriority.text = item.priority
            binding.tvSummary.text = item.summary
        }
    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AnnouncementViewHolder {
        val binding = ItemAnnouncementBinding.inflate( // 4. Inflate using the binding class
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return AnnouncementViewHolder(binding)
    }


    override fun onBindViewHolder(holder: AnnouncementViewHolder, position: Int) {
        holder.bind(items[position]) // 5. The click listener is no longer set here.
    }

    override fun getItemCount(): Int = items.size

    fun filter(query: String?) {
        // If the query is empty, show the original full list
        if (query.isNullOrBlank()) {
            items = originalItems
        } else {
            // Otherwise, filter the original list
            val filteredList = originalItems.filter { announcement ->
                // Check if the title or summary contains the query (case-insensitive)
                announcement.title.contains(query, ignoreCase = true) ||
                        announcement.summary.contains(query, ignoreCase = true)
            }
            items = filteredList
        }
        notifyDataSetChanged()
    }
    fun sortData(sortType: SortType) {
        // Create a mutable copy of the *currently displayed* list to sort it
        val currentList = ArrayList(items)

        when (sortType) {
            SortType.DATE -> {
                // This is a simple reversal. For true date sorting, your Announcement data class
                // should store a proper Date object, not just a String.
                items = currentList.reversed()
            }
            SortType.PRIORITY -> {
                // Define a custom order for priorities to sort them correctly
                val priorityOrder = mapOf("High Priority" to 1, "Medium Priority" to 2, "Low Priority" to 3)
                // Sort the current list based on the defined order
                items = currentList.sortedBy { announcement -> priorityOrder[announcement.priority] ?: 4 }
            }
            SortType.DEFAULT -> {
                // To reset to the default order, we just re-run the filter on the master list.
                // This correctly handles cases where a search is active.
                // For simplicity, we assume the last query is handled by the fragment.
                // The easiest way to reset is often to have the fragment re-supply the original list.
                // For now, let's just reset to the full original list.
                items = originalItems
            }
        }
        // Notify the adapter that the data has changed, so it redraws the list
        notifyDataSetChanged()
    }
}
