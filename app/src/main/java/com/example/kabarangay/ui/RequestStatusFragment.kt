package com.example.kabarangay.ui

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.kabarangay.R
import com.example.kabarangay.data.Request
import com.example.kabarangay.data.RequestStatus
import com.example.kabarangay.data.SharedViewModel
import com.example.kabarangay.databinding.FragmentRequestStatusBinding
import com.google.android.material.appbar.AppBarLayout

class RequestStatusFragment : Fragment(R.layout.fragment_request_status) {

    private var _binding: FragmentRequestStatusBinding? = null
    private val binding get() = _binding!!

    private val sharedViewModel: SharedViewModel by activityViewModels()
    private lateinit var requestAdapter: RequestAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentRequestStatusBinding.bind(view)

        setupToolbar()
        setupRecyclerView()
        setupFilterDropdown()
        setupAppBar()

        // Explicitly ensure listener is started when track page is opened
        sharedViewModel.startListeningToRequests()

        sharedViewModel.requests.observe(viewLifecycleOwner) { requestsList ->
            Log.d("RequestStatusFragment", "Observed ${requestsList.size} requests")
            requestAdapter.updateRequests(requestsList)

            // Show empty state if needed
            if (requestsList.isEmpty()) {
                binding.requestsRecyclerView.visibility = View.GONE
                // You could add an empty state view here
            } else {
                binding.requestsRecyclerView.visibility = View.VISIBLE
            }
        }
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun setupRecyclerView() {
        requestAdapter = RequestAdapter(emptyList())

        requestAdapter.onItemClick = { clickedRequest ->
            RequestDetailDialogFragment.newInstance(
                clickedRequest.documentName,
                clickedRequest.trackingId,
                clickedRequest.status,
                clickedRequest.reason,
                clickedRequest.note
            ).show(parentFragmentManager, "RequestDetailDialog")
        }

        binding.requestsRecyclerView.apply {
            adapter = requestAdapter
            layoutManager = LinearLayoutManager(context)
            isNestedScrollingEnabled = false
        }
    }

    private fun setupFilterDropdown() {
        val statusOptions = listOf("All") + RequestStatus.values().map { it.name.lowercase().replaceFirstChar { char -> char.uppercase() } }
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, statusOptions)
        binding.filterDropdown.setAdapter(adapter)

        binding.filterDropdown.setOnItemClickListener { _, _, position, _ ->
            val selectedStatus = statusOptions[position]
            val masterList = sharedViewModel.requests.value ?: emptyList()

            val filteredList = if (selectedStatus == "All") {
                masterList
            } else {
                masterList.filter { it.status.name.equals(selectedStatus, ignoreCase = true) }
            }
            requestAdapter.updateRequests(filteredList)
        }
        binding.filterDropdown.setText(statusOptions[0], false)
    }

    private fun setupAppBar() {
        var isToolbarTitleVisible = false
        binding.appBarLayout.addOnOffsetChangedListener(AppBarLayout.OnOffsetChangedListener { appBarLayout, verticalOffset ->
            val totalScrollRange = appBarLayout.totalScrollRange
            if (totalScrollRange == 0) return@OnOffsetChangedListener

            val percentage = (Math.abs(verticalOffset).toFloat() / totalScrollRange.toFloat())

            binding.headerTitle.alpha = 1 - (percentage * 2)
            binding.headerSubtitle.alpha = 1 - (percentage * 2)

            if (percentage >= 0.9f && !isToolbarTitleVisible) {
                binding.toolbarContentContainer.animate().alpha(1f).duration = 200
                isToolbarTitleVisible = true
            } else if (percentage < 0.9f && isToolbarTitleVisible) {
                binding.toolbarContentContainer.animate().alpha(0f).duration = 200
                isToolbarTitleVisible = false
            }
        })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

class RequestAdapter(private var requests: List<Request>) : RecyclerView.Adapter<RequestAdapter.RequestViewHolder>() {

    var onItemClick: ((Request) -> Unit)? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RequestViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.list_item_request, parent, false)
        return RequestViewHolder(view)
    }

    override fun onBindViewHolder(holder: RequestViewHolder, position: Int) {
        holder.bind(requests[position])
    }

    override fun getItemCount() = requests.size

    fun updateRequests(newRequests: List<Request>) {
        requests = newRequests
        notifyDataSetChanged()
    }

    inner class RequestViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val documentName: TextView = itemView.findViewById(R.id.document_name)
        private val requestDate: TextView = itemView.findViewById(R.id.request_date)
        private val requestStatus: TextView = itemView.findViewById(R.id.request_status)
        private val cardView: CardView = itemView.findViewById(R.id.request_card)

        init {
            itemView.setOnClickListener {
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    onItemClick?.invoke(requests[position])
                }
            }
        }

        fun bind(request: Request) {
            documentName.text = request.documentName
            requestDate.text = "Requested: ${android.text.format.DateFormat.format("yyyy-MM-dd", request.date)}"

            val prefix = "Status: "
            val statusWord = request.status.name.lowercase().replaceFirstChar { it.uppercase() }
            val fullText = prefix + statusWord
            val spannableString = android.text.SpannableString(fullText)

            val statusTextColor = when (request.status) {
                RequestStatus.PENDING -> R.color.gov_status_text_pending
                RequestStatus.APPROVED -> R.color.gov_status_text_green
                RequestStatus.REJECTED -> R.color.gov_status_text_red
                RequestStatus.COMPLETED -> R.color.gov_status_text_blue
            }
            val color = ContextCompat.getColor(itemView.context, statusTextColor)

            spannableString.setSpan(
                android.text.style.ForegroundColorSpan(color),
                prefix.length,
                fullText.length,
                android.text.Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            )
            spannableString.setSpan(
                android.text.style.StyleSpan(android.graphics.Typeface.BOLD),
                prefix.length,
                fullText.length,
                android.text.Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            )
            requestStatus.text = spannableString

            cardView.setCardBackgroundColor(ContextCompat.getColor(itemView.context, R.color.white))
        }
    }
}
