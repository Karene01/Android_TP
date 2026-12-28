package com.app.todotahiana

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.app.todotahiana.list.Task
import com.app.todotahiana.list.TaskListViewModel
import com.app.todotahiana.ui.theme.TodoTahianaTheme
import kotlinx.coroutines.launch
import java.util.UUID
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import com.app.todotahiana.list.TaskListState
import androidx.compose.material3.Checkbox
import androidx.compose.ui.text.style.TextDecoration

@Composable
fun ListScreen(
    modifier: Modifier = Modifier,
    viewModel: TaskListViewModel,
    onClickItem: (Task) -> Unit = {},
) {
    val state by viewModel.tasksStateFlow.collectAsStateWithLifecycle()

    when (val currentState = state) {
        is TaskListState.Loading -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        is TaskListState.Error -> {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = currentState.message,
                        color = Color.Red
                    )
                    Button(onClick = { viewModel.refresh() }) {
                        Text("Réessayer")
                    }
                }
            }
        }

        is TaskListState.Success -> {
            TaskList(
                items = currentState.list,
                modifier = modifier,
                onClickItem = onClickItem,
                onDeleteItem = { task -> viewModel.delete(task) },
                onToggleComplete = { task -> viewModel.toggleComplete(task) },
                onAddClick = {
                    val newItem = Task(
                        id = UUID.randomUUID().toString(),
                        title = "Item #${currentState.list.size}"
                    )
                    viewModel.create(newItem)
                }
            )
        }
    }
}

@Composable
fun TaskList(
    items: List<Task>,
    modifier: Modifier = Modifier,
    onClickItem: (Task) -> Unit = {},
    onDeleteItem: (Task) -> Unit = {},
    onToggleComplete: (Task) -> Unit = {},
    onAddClick: () -> Unit = {},
) {
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    onAddClick()
                    if (items.isNotEmpty()) {
                        coroutineScope.launch {
                            listState.animateScrollToItem(items.lastIndex)
                        }
                    }
                }
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Ajouter une tâche"
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(items, key = { it.id }) { task ->
                TaskItem(
                    item = task,
                    onClick = onClickItem,
                    onDelete = { onDeleteItem(task) },
                    onToggleComplete = { onToggleComplete(task) }
                )
            }
        }
    }
}

@Composable
private fun TaskItem(
    modifier: Modifier = Modifier,
    item: Task,
    onClick: (Task) -> Unit,
    onDelete: () -> Unit,
    onToggleComplete: () -> Unit = {},
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick(item) },
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = item.isCompleted,
            onCheckedChange = { onToggleComplete() }
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.title,
                fontSize = 18.sp,
                color = if (item.isCompleted) Color.Gray else Color.Blue,
                textDecoration = if (item.isCompleted) TextDecoration.LineThrough else null
            )
            Text(
                text = item.description,
                fontSize = 14.sp,
                color = Color.Gray
            )
        }
        IconButton(onClick = onDelete) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = "Supprimer"
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TaskListPreview() {
    TodoTahianaTheme {
        TaskList(
            items = List(10) { index ->
                Task(id = "id_$index", title = "Task $index")
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun TaskItemPreview() {
    TodoTahianaTheme {
        TaskItem(
            item = Task(
                id = "1",
                title = "Task 1",
                description = "Description de la tâche"
            ),
            onClick = {},
            onDelete = {}
        )
    }
}