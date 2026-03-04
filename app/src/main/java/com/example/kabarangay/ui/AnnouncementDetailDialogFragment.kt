package com.example.kabarangay.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.fragment.app.DialogFragment
import com.example.kabarangay.R // 1. (Recommendation) Import R for styling
import com.example.kabarangay.databinding.DialogAnnouncementDetailBinding

class AnnouncementDetailDialogFragment : DialogFragment(R.layout.dialog_announcement_detail) {
    private var _binding: DialogAnnouncementDetailBinding? = null
    private val binding get() = _binding!!

    companion object {
        private const val ARG_IMAGE_RES_ID = "image_res_id"
        private const val ARG_TITLE = "title"
        private const val ARG_DATE = "date"
        private const val ARG_SUMMARY = "summary"

        fun newInstance(imageResId: Int, title: String, date: String, summary: String): AnnouncementDetailDialogFragment {
            val fragment = AnnouncementDetailDialogFragment()
            val args = Bundle().apply {
                putInt(ARG_IMAGE_RES_ID, imageResId)
                putString(ARG_TITLE, title)
                putString(ARG_DATE, date)
                putString(ARG_SUMMARY, summary)
            }
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.Theme_KaBarangay_Dialog_Transparent)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogAnnouncementDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.WRAP_CONTENT
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        _binding = DialogAnnouncementDetailBinding.bind(view)

        val args = requireArguments()
        val imageResId = args.getInt(ARG_IMAGE_RES_ID)
        val title = args.getString(ARG_TITLE)
        val date = args.getString(ARG_DATE)
        val summary = args.getString(ARG_SUMMARY)

        binding.dialogAnnouncementImage.setImageResource(imageResId)
        binding.dialogAnnouncementTitle.text = title
        binding.dialogAnnouncementDate.text = date
        binding.dialogAnnouncementSummary.text = summary

        binding.buttonClose.setOnClickListener {
            dismiss()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null // Avoid memory leaks
    }
}
