package com.app.todotahiana

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.app.todotahiana.list.Task
import com.app.todotahiana.ui.theme.TodoTahianaTheme
import kotlinx.serialization.Serializable
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.sp
import com.app.todotahiana.data.Api
import com.app.todotahiana.data.User
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import com.app.todotahiana.list.TaskListViewModel

class ComposeActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TodoTahianaTheme {
                App()
            }
        }
    }
}

@Serializable
data object ListNavScreen : NavKey

@Serializable
data class DetailNavScreen(val task: Task) : NavKey

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    // on créé notre historique de navigation avec la liste comme écran initial
    val backStack = rememberNavBackStack(ListNavScreen)
    val taskListViewModel: TaskListViewModel = viewModel()

    var user: User? by remember { mutableStateOf(null) }
    LaunchedEffect(Unit) { // ici on est dans un scope "suspend"
        // Ici on ne va pas gérer les cas d'erreur donc on force le crash avec "!!"
        user = Api.userWebService.fetchUser().body()!!
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Mes tâches")
                        Text(
                            text = user?.name ?: "Chargement...",
                            fontSize = 14.sp
                        )
                    }
                },
                actions = {
                    IconButton(onClick = {
                        val intent = Intent(context, MainActivity::class.java)
                        context.startActivity(intent)
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "go to classic app"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        NavDisplay(
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding),
            backStack = backStack,
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator()
            ),
            entryProvider = entryProvider {
                entry<ListNavScreen> {
                    ListScreen(
                        viewModel = taskListViewModel,
                        onClickItem = { task ->
                            backStack.add(DetailNavScreen(task))
                        }
                    )
                }
                entry<DetailNavScreen> { key ->
                    DetailScreen(
                        task = key.task,
                        onOkClick = { updatedTask ->
                            if (updatedTask != key.task) {
                                taskListViewModel.update(updatedTask)
                            }
                            backStack.removeLastOrNull()
                        }
                    )
                }
            }
        )

    }
}