package com.example.kabarangay.ui

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.DialogFragment
import com.example.kabarangay.R
import com.example.kabarangay.data.RequestStatus
import com.example.kabarangay.databinding.DialogRequestDetailBinding

class RequestDetailDialogFragment : DialogFragment(R.layout.dialog_request_detail) {

    private var _binding: DialogRequestDetailBinding? = null
    private val binding get() = _binding!!

    override fun onStart() {
        super.onStart()
        dialog?.window?.let {
            it.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            it.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = DialogRequestDetailBinding.bind(view)

        val documentName = arguments?.getString(ARG_DOC_NAME)
        val trackingId = arguments?.getString(ARG_TRACKING_ID)
        val status = arguments?.getSerializable(ARG_STATUS) as? RequestStatus
        val reason = arguments?.getString(ARG_REASON)
        val note = arguments?.getString(ARG_NOTE)

        binding.dialogDocumentName.text = documentName
        binding.dialogTrackingId.text = "Tracking ID: $trackingId"

        status?.let {
            val statusText = it.name.lowercase().replaceFirstChar { char -> char.uppercase() }
            binding.dialogStatus.text = statusText

            val statusColorRes = when (it) {
                RequestStatus.PENDING -> R.color.gov_status_text_pending
                RequestStatus.APPROVED -> R.color.gov_status_text_green
                RequestStatus.REJECTED -> R.color.gov_status_text_red
                RequestStatus.COMPLETED -> R.color.gov_status_text_blue
            }
            binding.dialogStatus.setTextColor(ContextCompat.getColor(requireContext(), statusColorRes))

            when (it) {
                RequestStatus.APPROVED -> {
                    binding.dialogDetailsTitle.text = "Requirements for Pickup"
                    binding.dialogDetailsText.text = note ?: "Please proceed to the barangay hall."
                }
                RequestStatus.REJECTED -> {
                    binding.dialogDetailsTitle.text = "Reason for Rejection"
                    binding.dialogDetailsText.text = reason ?: "No reason provided."
                }
                RequestStatus.COMPLETED -> {
                    binding.dialogDetailsTitle.text = "Note"
                    binding.dialogDetailsText.text = note ?: "This request has been completed."
                }
                RequestStatus.PENDING -> {
                    binding.dialogDetailsTitle.visibility = View.GONE
                    binding.dialogDetailsText.visibility = View.GONE
                }
            }
        }

        binding.buttonClose.setOnClickListener {
            dismiss()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_DOC_NAME = "doc_name"
        private const val ARG_TRACKING_ID = "tracking_id"
        private const val ARG_STATUS = "status"
        private const val ARG_REASON = "reason"
        private const val ARG_NOTE = "note"

        fun newInstance(
            docName: String,
            trackingId: String,
            status: RequestStatus,
            reason: String?,
            note: String?
        ): RequestDetailDialogFragment {
            val fragment = RequestDetailDialogFragment()
            val args = Bundle().apply {
                putString(ARG_DOC_NAME, docName)
                putString(ARG_TRACKING_ID, trackingId)
                putSerializable(ARG_STATUS, status)
                putString(ARG_REASON, reason)
                putString(ARG_NOTE, note)
            }
            fragment.arguments = args
            return fragment
        }
    }
}