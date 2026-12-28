package com.app.todotahiana

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.app.todotahiana.list.Task
import com.app.todotahiana.ui.theme.TodoTahianaTheme

@Composable
fun DetailScreen(
    task: Task,
    modifier: Modifier = Modifier,
    onOkClick: () -> Unit = {}
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = task.title,
            style = MaterialTheme.typography.headlineMedium
        )
        Text(
            text = task.description,
            style = MaterialTheme.typography.bodyLarge
        )
        Button(onClick = onOkClick) {
            Text("OK")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DetailPreview() {
    TodoTahianaTheme {
        DetailScreen(
            task = Task(
                id = "1",
                title = "Task 1",
                description = "Description de la tâche"
            )
        )
    }
}