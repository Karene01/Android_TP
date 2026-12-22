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
fun App() {
    val context = LocalContext.current
    // on créé notre historique de navigation avec la liste comme écran initial
    val backStack = rememberNavBackStack(ListNavScreen)

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Mes tâches") },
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
            entryProvider = entryProvider {
                entry<ListNavScreen> {
                    ListScreen(
                        onClickItem = { task ->
                            // Pour naviguer vers l'écran détail, on l'ajoute à l'historique:
                            backStack.add(DetailNavScreen(task))
                        }
                    )
                }
                entry<DetailNavScreen> { key ->
                    DetailScreen(
                        task = key.task,
                        onOkClick = {
                            backStack.removeLastOrNull()
                        }
                    )
                }
            }
        )
    }
}