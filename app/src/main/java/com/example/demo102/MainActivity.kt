package com.example.demo102


import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue

import androidx.compose.ui.tooling.preview.Preview
import com.example.demo102.ui.theme.Demo102Theme

import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

import androidx.room.Room

//Events = what happened
//ViewModel = what to do about it
//State = what the UI looks like right now
class MainActivity : ComponentActivity() {

    private val db by lazy {
        Room.databaseBuilder(
            applicationContext,
            TaskDatabase::class.java,
            "tasks.db"
        ).build()
    }
    private val viewModel: TaskView by viewModels {
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(TaskView::class.java)) {
                    @Suppress("UNCHECKED_CAST")
                    return TaskView(db.taskDao()) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class")
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Demo102Theme {
                val state by viewModel.state.collectAsState()
                Scaffold( modifier = Modifier.fillMaxSize() ) { innerPadding ->
                    TodoScreen(
                        state =state,
                        onEvent = viewModel::onEvent,
                        modifier=Modifier.padding(innerPadding))
                }
            }        }    }
}



@Preview(showBackground = true)
@Composable
fun TodoPreview() {
    Demo102Theme {
        TodoScreen(state = TaskState(), onEvent = {}, modifier = Modifier)
    }

}