package com.example.kabarangay.ui

import android.app.AlertDialog
import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.launch
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.observe
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.example.kabarangay.R
import com.example.kabarangay.databinding.DialogAddEditOfficialBinding
import com.example.kabarangay.databinding.FragmentOfficialsBinding
import com.example.kabarangay.room.officials.OfficialsEntity
import com.example.kabarangay.ui.adapters.OfficialsAdapter
import com.example.kabarangay.viewmodel.OfficialsViewModel
import com.google.android.material.snackbar.Snackbar

class OfficialsFragment : Fragment(R.layout.fragment_officials) {

    private var _binding: FragmentOfficialsBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: OfficialsAdapter
    private val officialsViewModel: OfficialsViewModel by viewModels()

    // Holds the URI for the image selected in the currently active dialog.
    private var dialogImageUri: Uri? = null
    // The dialog's binding needs to be accessible to the launcher's callback.
    private var currentDialogBinding: DialogAddEditOfficialBinding? = null


    // --- CORRECT: Launcher is registered at the top level of the Fragment ---
    private val imagePickerLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            // URI is received. Store it and update the dialog's ImageView.
            dialogImageUri = it
            currentDialogBinding?.let { dialogBinding ->
                Glide.with(this)
                    .load(it)
                    .into(dialogBinding.imageOfficialPhoto)
            }
        }
    }

    // TODO: Replace this with your actual logic to determine if the user is an admin
    // This will now be dynamically set ---
    private var isUserAdmin: Boolean = true

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentOfficialsBinding.bind(view)


        // --- Determine user role here ---
        val sharedPref = requireActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
        val userRole = sharedPref.getString("user_role", "RESIDENT") // Default to RESIDENT if not found
        isUserAdmin = (userRole == "ADMIN")

        setupRecyclerView()
        setupAdminControls()
        observeOfficials()
        setupToolbarRevealOnScroll()

    }

    private fun setupRecyclerView() {
        adapter = OfficialsAdapter(
            officials = emptyList(), // Start with an empty list, LiveData will update it
            isAdmin = isUserAdmin,
            onEditClick = { official -> showAddEditDialog(official) },
            onDeleteClick = { official -> showDeleteConfirmationDialog(official) }
        )
        binding.recyclerOfficials.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerOfficials.adapter = adapter
    }

    private fun setupAdminControls() {
        if (isUserAdmin) {
            // Make admin-specific buttons visible
            binding.buttonManageOfficialsTop.visibility = View.VISIBLE // This is now the "Add" button in toolbar
            binding.buttonManageOfficialsBottom.visibility = View.VISIBLE // This is the "Add New Official" button at the bottom

            // Set click listeners for BOTH "Add" buttons
            binding.buttonManageOfficialsTop.setOnClickListener {
                showAddEditDialog(null) // Pass null to indicate adding a new official
            }
            binding.buttonManageOfficialsBottom.setOnClickListener {
                showAddEditDialog(null) // Pass null to indicate adding a new official
            }

        } else {
            // Hide admin-specific buttons for regular users
            binding.buttonManageOfficialsTop.visibility = View.GONE
            binding.buttonManageOfficialsBottom.visibility = View.GONE
        }
    }

    private fun observeOfficials() {
        officialsViewModel.allOfficials.observe(viewLifecycleOwner) { officialsList ->
            // Update the adapter with the latest list of officials from the database
            officialsList?.let {
                adapter.updateData(it)
            }
        }
    }

    private fun showAddEditDialog(official: OfficialsEntity?) {
        val dialogBinding = DialogAddEditOfficialBinding.inflate(LayoutInflater.from(requireContext()))
        val dialogTitle = if (official == null) "Add New Official" else "Edit Official"

        // Store the dialog's binding so the launcher callback can access it.
        currentDialogBinding = dialogBinding
        // Reset the URI holder for this new dialog instance.
        dialogImageUri = null

        // Set the click listener on the dialog's image view.
        dialogBinding.imageUploadContainer.setOnClickListener {
            // Launch the single, top-level launcher.
            imagePickerLauncher.launch("image/*")
        }

        // Pre-fill data if editing an existing official
        official?.let {
            dialogBinding.editTextName.setText(it.name)
            dialogBinding.editTextPosition.setText(it.position)
            dialogBinding.editTextContact.setText(it.contact)
            dialogBinding.editTextEmail.setText(it.email)
            dialogBinding.editTextAddress.setText(it.address)
            dialogBinding.editTextResponsibilities.setText(it.responsibilities)
            // Glide.with(requireContext()).load(it.imageResId).into(dialogBinding.imageOfficialPhoto)

            // Load existing image
            Glide.with(requireContext())
                .load(it.photoUri)
                .placeholder(R.drawable.ic_person_placeholder)
                .into(dialogBinding.imageOfficialPhoto)

        }

        val dialog = AlertDialog.Builder(requireContext())
            .setTitle(dialogTitle)
            .setView(dialogBinding.root)
            .setPositiveButton("Save") { dialog, _ ->
                val name = dialogBinding.editTextName.text.toString().trim()
                val position = dialogBinding.editTextPosition.text.toString().trim()
                val contact = dialogBinding.editTextContact.text.toString().trim()
                val email = dialogBinding.editTextEmail.text.toString().trim()
                val address = dialogBinding.editTextAddress.text.toString().trim()
                val responsibilities = dialogBinding.editTextResponsibilities.text.toString().trim()

                if (name.isNotEmpty() && position.isNotEmpty()) {
                    if (official == null) { // If official is null, it's an 'Add' operation
                        // Create a new OfficialsEntity with collected data and default values for others
                        officialsViewModel.insert(
                            OfficialsEntity(
                                name = name,
                                position = position,
                                contact = contact,
                                email = email,
                                address = address,
                                responsibilities = responsibilities,
                                // Save the selected image URI, or null if none was selected
                                    photoUri = dialogImageUri?.toString()
                            )
                        )
                        Snackbar.make(binding.root, "$name added.", Snackbar.LENGTH_SHORT).show()
                    } else { // Update existing official
                        // Create a copy of the existing official with updated details
                        val updatedOfficial = official.copy(
                            name = name,
                            position = position,
                            contact = contact,
                            email = email,
                            address = address,
                            responsibilities = responsibilities,
                            // If a new image was selected, use its URI. Otherwise, keep the old one.
                            photoUri = dialogImageUri?.toString() ?: official.photoUri
                        )
                        officialsViewModel.update(updatedOfficial)
                        Snackbar.make(binding.root, "$name updated.", Snackbar.LENGTH_SHORT).show()
                    }
                    dialog.dismiss() // Dismiss the dialog after saving
                } else {
                    Snackbar.make(binding.root, "Name and Position cannot be empty.", Snackbar.LENGTH_LONG).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .setOnDismissListener {
                // IMPORTANT: Clean up the dialog binding reference when the dialog is dismissed.
                currentDialogBinding = null
            }
            .create()

        dialog.show()
    }

    private fun showDeleteConfirmationDialog(official: OfficialsEntity) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Official")
            .setMessage("Are you sure you want to delete ${official.name} from the list?")
            .setIcon(R.drawable.ic_delete) // Make sure you have an ic_delete drawable
            .setPositiveButton("Delete") { dialog, _ ->
                officialsViewModel.delete(official)
                Snackbar.make(binding.root, "${official.name} deleted.", Snackbar.LENGTH_LONG).show()
                dialog.dismiss() // Dismiss the dialog after deletion
            }
            .setNegativeButton("Cancel") { dialog, _ ->
                dialog.dismiss() // Dismiss the dialog on cancel
            }
            .show()
    }


    private fun setupToolbarRevealOnScroll() {
        val scrollView = binding.nestedScrollView
        val toolbarContent = binding.toolbarContentContainer

        toolbarContent.alpha = 0f
        var isShown = false
        val thresholdPx = 48

        scrollView.setOnScrollChangeListener { _, _, scrollY, _, _ ->
            if (scrollY > thresholdPx && !isShown) {
                toolbarContent.animate().alpha(1f).setDuration(250).start()
                isShown = true
            } else if (scrollY <= thresholdPx && isShown) {
                toolbarContent.animate().alpha(0f).setDuration(200).start()
                isShown = false
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}