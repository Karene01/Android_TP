package com.app.todotahiana.list

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.commit
import androidx.fragment.app.replace
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.app.todotahiana.R
import com.app.todotahiana.databinding.FragmentTaskListBinding
import com.app.todotahiana.detail.DetailFragment
import kotlinx.coroutines.launch

class TaskListFragment : Fragment() {
    private var _binding: FragmentTaskListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: TaskListViewModel by viewModels()
    private var skipNextRefresh = false

    private val adapterListener: TaskListListener = object : TaskListListener {
        override fun onClickDelete(task: Task) {
            viewModel.delete(task)
        }

        override fun onClickEdit(task: Task) {
            parentFragmentManager.commit {
                replace(
                    R.id.fragment_container,
                    DetailFragment(task.id, task.title, task.description)
                )
                addToBackStack(null)
            }
        }

        override fun onClickShare(task: Task) {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, task.title)
                putExtra(Intent.EXTRA_TEXT, "${task.title}\n${task.description}")
            }
            startActivity(Intent.createChooser(shareIntent, "Partager la tâche"))
        }
    }

    private val adapter = TaskListAdapter(adapterListener)

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTaskListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.taskList.adapter = adapter

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.tasksStateFlow.collect { state ->
                when (state) {
                    is TaskListState.Success -> adapter.submitList(state.list)
                    is TaskListState.Error -> {
                        Toast.makeText(requireContext(), state.message, Toast.LENGTH_LONG).show()
                    }
                    is TaskListState.Loading -> Unit
                }
            }
        }

        parentFragmentManager.setFragmentResultListener(
            DetailFragment.REQUEST_KEY,
            viewLifecycleOwner
        ) { _, bundle ->
            val task = bundle.getSerializable(DetailFragment.RESULT_KEY) as? Task
            if (task != null) {
                skipNextRefresh = true
                val currentList = (viewModel.tasksStateFlow.value as? TaskListState.Success)?.list.orEmpty()
                val isExistingTask = currentList.any { it.id == task.id }
                if (isExistingTask) {
                    viewModel.update(task)
                } else {
                    viewModel.create(task)
                }
            }
        }

        binding.addTaskFab.setOnClickListener {
            parentFragmentManager.commit {
                replace<DetailFragment>(R.id.fragment_container)
                addToBackStack(null)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (skipNextRefresh) {
            skipNextRefresh = false
        } else {
            viewModel.refresh()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}