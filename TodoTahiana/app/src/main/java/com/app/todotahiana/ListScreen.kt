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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.app.todotahiana.list.Task
import com.app.todotahiana.ui.theme.TodoTahianaTheme
import kotlinx.coroutines.launch
import java.util.UUID

@Composable
fun ListScreen(
    modifier: Modifier = Modifier,
    onClickItem: (Task) -> Unit = {}
) {
    var items by remember {
        mutableStateOf(
            List(100) { index ->
                Task(id = "id_$index", title = "Task $index")
            }
        )
    }
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    val newItem = Task(
                        id = UUID.randomUUID().toString(),
                        title = "Item #${items.size}"
                    )
                    items = items + newItem
                    coroutineScope.launch {
                        listState.animateScrollToItem(items.size - 1)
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
                    onDelete = { items = items - task }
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
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick(item) },
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.title,
                fontSize = 18.sp,
                color = Color.Blue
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
fun ListPreview() {
    TodoTahianaTheme {
        ListScreen()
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