package com.app.todotahiana.list

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.commit
import androidx.fragment.app.replace
import com.app.todotahiana.R
import com.app.todotahiana.databinding.FragmentTaskListBinding
import com.app.todotahiana.detail.DetailFragment

class TaskListFragment : Fragment() {
    private var _binding: FragmentTaskListBinding? = null
    private val binding get() = _binding!!

    private var taskList = List(100) { index ->
        Task(id = "id_$index", title = "Task $index")
    }

    private val adapterListener: TaskListListener = object : TaskListListener {
        override fun onClickDelete(task: Task) {
            taskList = taskList - task
            refreshAdapter()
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
        val savedTasks = savedInstanceState?.getSerializable(TASK_LIST_KEY) as? List<Task>
        if (savedTasks != null) {
            taskList = savedTasks
        }
        binding.taskList.adapter = adapter
        refreshAdapter()

        parentFragmentManager.setFragmentResultListener(
            DetailFragment.REQUEST_KEY,
            viewLifecycleOwner
        ) { _, bundle ->
            val task = bundle.getSerializable(DetailFragment.RESULT_KEY) as Task?
            if (task != null) {
                val isExistingTask = taskList.any { it.id == task.id }
                if (isExistingTask) {
                    taskList = taskList.map { if (it.id == task.id) task else it }
                    refreshAdapter()
                } else {
                    taskList = taskList + task
                    adapter.submitList(taskList) {
                        binding.taskList.smoothScrollToPosition(taskList.lastIndex)
                    }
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

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun refreshAdapter() {
        adapter.submitList(taskList)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putSerializable(TASK_LIST_KEY, ArrayList(taskList))
    }

    companion object {
        private const val TASK_LIST_KEY = "task_list_key"
    }
}