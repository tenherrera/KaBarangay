package com.example.kabarangay.ui

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.kabarangay.R
import com.example.kabarangay.data.SharedViewModel
import com.example.kabarangay.databinding.FragmentRequestDocumentBinding

class RequestDocumentFragment : Fragment(R.layout.fragment_request_document) {

    private var _binding: FragmentRequestDocumentBinding? = null
    private val binding get() = _binding!!

    private val sharedViewModel: SharedViewModel by activityViewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentRequestDocumentBinding.bind(view)

        setupToolbarRevealOnScroll()
        setupDropdown()
        setupBackButton()
        setupSubmitButton()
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

    private fun setupDropdown() {
        val documentTypes = resources.getStringArray(R.array.document_types)
        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_dropdown_item_1line,
            documentTypes
        )
        binding.autocompleteDocumentType.setAdapter(adapter)
    }

    private fun setupBackButton() {
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun setupSubmitButton() {
        binding.btnSubmit.setOnClickListener {
            handleSubmitRequest()
        }
    }

    private fun handleSubmitRequest() {
        val documentType = binding.autocompleteDocumentType.text.toString().trim()
        val firstName = binding.firstNameEditText.text.toString().trim()
        val lastName = binding.lastNameEditText.text.toString().trim()
        val purpose = binding.purposeEditText.text.toString().trim()
        val address = binding.addressEditText.text.toString().trim()
        val contactNumber = binding.contactNumberEditText.text.toString().trim()
        val emailAdd = binding.emailAddEditText.text.toString().trim()

        binding.tilDocumentType.error = null
        binding.tilFirstName.error = null
        binding.tilLastName.error = null
        binding.tilPurpose.error = null
        binding.tilCompleteAddress.error = null
        binding.tilContactNumber.error = null
        binding.tilEmailAdd.error = null

        var isValid = true

        if (documentType.isEmpty()) {
            binding.tilDocumentType.error = "Please select a document type"
            isValid = false
        }
        if (firstName.isEmpty()) {
            binding.tilFirstName.error = "First name is required"
            isValid = false
        }
        if (lastName.isEmpty()) {
            binding.tilLastName.error = "Last name is required"
            isValid = false
        }
        if (purpose.isEmpty()) {
            binding.tilPurpose.error = "Purpose is required"
            isValid = false
        }
        if (address.isEmpty()) {
            binding.tilCompleteAddress.error = "Address is required"
            isValid = false
        }
        if (contactNumber.isEmpty()) {
            binding.tilContactNumber.error = "Contact number is required"
            isValid = false
        } else if (!isValidPhone(contactNumber)) {
            binding.tilContactNumber.error = "Enter a valid contact number"
            isValid = false
        }
        if (emailAdd.isEmpty()) {
            binding.tilEmailAdd.error = "Email is required"
            isValid = false
        } else if (!isValidEmail(emailAdd)) {
            binding.tilEmailAdd.error = "Enter a valid email address"
            isValid = false
        }

        if (!isValid) return

        // Call the updated ViewModel method to save to Firestore
        sharedViewModel.addRequest(
            documentType,
            firstName,
            lastName,
            purpose,
            address,
            contactNumber,
            emailAdd
        )

        Toast.makeText(
            requireContext(),
            "Request for '$documentType' submitted!",
            Toast.LENGTH_LONG
        ).show()

        findNavController().navigate(R.id.action_requestDocumentFragment_to_requestStatusFragment)
    }

    private fun isValidPhone(phone: String): Boolean {
        return android.util.Patterns.PHONE.matcher(phone).matches()
    }

    private fun isValidEmail(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
