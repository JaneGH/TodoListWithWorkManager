package com.example.todolistwithworkmanager.presentation

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import com.example.todolistwithworkmanager.data.background.workerutils.WorkerHelper
import com.example.todolistwithworkmanager.data.model.ToDoItem
import com.example.todolistwithworkmanager.domain.ToDoIntent
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.MutableStateFlow

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {

                val ctx = LocalContext.current

                LaunchedEffect(Unit) {
                    WorkerHelper.schedulePeriodicSync(ctx)
                    WorkerHelper.scheduleOneTimeSync(ctx)
                }

                ToDoScreen(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun ToDoScreen(viewModel: MainViewModel) {
    val state by viewModel.state.collectAsState()

    val ctx = LocalContext.current

    val event by viewModel.events.collectAsState()
     LaunchedEffect(event) {
        when (event) {
            MainEvent.SyncOnce -> WorkerHelper.scheduleOneTimeSync(ctx)
            null -> Unit
        }
    }

    Column(modifier = Modifier.padding(16.dp)) {

        Row {
            TextField(
                value = state.input,
                onValueChange = { t ->
                    viewModel.dispatch(ToDoIntent.EnterText(t))
                },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Enter task...") }
            )
            Spacer(Modifier.width(8.dp))

            Button(onClick = { viewModel.dispatch(ToDoIntent.AddItem) }) {
                Text("Add")
            }
        }

        Spacer(Modifier.height(16.dp))

        LazyColumn {
            items(state.items) { item ->
                ToDoItemView(
                    item = item,
                    onToggle = { viewModel.dispatch(ToDoIntent.Toggle(item)) },
                    onDelete = { viewModel.dispatch(ToDoIntent.Delete(item)) },
                    onSync = { viewModel.dispatch(ToDoIntent.SyncNow(item)) }
                )
            }
        }
    }
}

@Composable
fun ToDoItemView(
    item: ToDoItem,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
    onSync: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {

        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
                checked = item.isCompleted,
                onCheckedChange = { onToggle() }
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = item.title,
                style = MaterialTheme.typography.bodyLarge
            )
        }

        Row {

            Button(
                onClick = onSync,
                colors = ButtonDefaults.buttonColors(MaterialTheme.colorScheme.primary),
                modifier = Modifier.padding(end = 8.dp)
            ) {
                Text("Sync")
            }

            Button(
                onClick = onDelete,
                colors = ButtonDefaults.buttonColors(MaterialTheme.colorScheme.error)
            ) {
                Text("Delete")
            }
        }
    }
}
class PreviewToDoViewModel : ViewModel() {
    val state = MutableStateFlow(
        ToDoUiState(
            items = listOf(
                ToDoItem(title = "Buy milk"),
                ToDoItem(title = "By bread", isCompleted = true)
            )
        )
    )

    fun dispatch(intent: ToDoIntent) {}
}

@SuppressLint("ViewModelConstructorInComposable")
@Preview(showBackground = true)
@Composable
fun PreviewToDoScreen() {
    val vm = PreviewToDoViewModel()
    ToDoScreen(viewModel = vm as MainViewModel)
}