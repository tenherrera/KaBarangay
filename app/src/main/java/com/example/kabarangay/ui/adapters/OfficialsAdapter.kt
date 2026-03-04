package com.example.kabarangay.ui.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.kabarangay.R
import com.example.kabarangay.databinding.ItemOfficialCardBinding
import com.example.kabarangay.room.officials.OfficialsEntity

class OfficialsAdapter(
    private var officials: List<OfficialsEntity>,
    private val isAdmin: Boolean,
    private val onEditClick: (OfficialsEntity) -> Unit,
    private val onDeleteClick: (OfficialsEntity) -> Unit
) : RecyclerView.Adapter<OfficialsAdapter.OfficialViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OfficialViewHolder {
        val binding = ItemOfficialCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return OfficialViewHolder(binding)
    }

    override fun onBindViewHolder(holder: OfficialViewHolder, position: Int) {
        holder.bind(officials[position])
    }

    override fun getItemCount() = officials.size

    fun updateData(newOfficials: List<OfficialsEntity>) {
        this.officials = newOfficials
        notifyDataSetChanged()
    }

    inner class OfficialViewHolder(private val binding: ItemOfficialCardBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(official: OfficialsEntity) {
            binding.textName.text = official.name
            binding.textPosition.text = official.position
            binding.textContact.text = official.contact
            binding.textEmail.text = official.email
            binding.textAddress.text = official.address

            // Load image: Prioritize photoUri (user-provided), fallback to imageResId (pre-populated)
            val imageSource = when {
                !official.photoUri.isNullOrEmpty() -> official.photoUri
                official.imageResId != null && official.imageResId != 0 -> official.imageResId
                else -> R.drawable.ic_person_placeholder
            }

            Glide.with(itemView.context)
                .load(imageSource)
                .placeholder(R.drawable.ic_person_placeholder)
                .error(R.drawable.ic_person_placeholder)
                .into(binding.imageProfile)

            // Handle Admin Visibility
            if (isAdmin) {
                binding.adminActionsLayout.visibility = View.VISIBLE
                binding.buttonEditOfficial.setOnClickListener { onEditClick(official) }
                binding.buttonDeleteOfficial.setOnClickListener { onDeleteClick(official) }
            } else {
                binding.adminActionsLayout.visibility = View.GONE
            }
        }
    }
}
