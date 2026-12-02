package com.app.todotahiana.detail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.app.todotahiana.databinding.FragmentDetailBinding
import com.app.todotahiana.list.Task
import java.util.UUID

class DetailFragment(
    private val taskId: String? = null,
    private val initialTitle: String? = null,
    private val initialDescription: String? = null
) : Fragment() {
    private var _binding: FragmentDetailBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initialTitle?.let { binding.editTitle.setText(it) }
        initialDescription?.let { binding.editDescription.setText(it) }

        binding.validateButton.setOnClickListener {
            val title = binding.editTitle.text.toString().trim()
            val description = binding.editDescription.text.toString().trim()

            if (title.isEmpty()) {
                binding.editTitle.error = "Le titre est obligatoire"
                return@setOnClickListener
            }

            val task = Task(
                id = taskId ?: UUID.randomUUID().toString(),
                title = title,
                description = description
            )

            parentFragmentManager.setFragmentResult(
                REQUEST_KEY,
                Bundle().apply {
                    putSerializable(RESULT_KEY, task)
                }
            )
            parentFragmentManager.popBackStack()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val REQUEST_KEY = "request_key"
        const val RESULT_KEY = "result_key"
    }
}