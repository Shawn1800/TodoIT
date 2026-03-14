package com.example.demo102

import android.R.color.black
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.outlined.Task
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxState
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@Composable
fun TodoScreen(
    state: TaskState,
    onEvent :(TaskEvent)->Unit,
    modifier: Modifier = Modifier) {

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color.Black // Or MaterialTheme.colorScheme.background
    )
    {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(16.dp)
                .background(color = Color.Black),
            ) {
            Text(
                text = "My To-Do List",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            )
            {
                TextField(
                    value = state.CurrentTaskText,
                    onValueChange = { onEvent(TaskEvent.SetTask(it)) },
                    textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Left),
                    modifier = Modifier
                        .weight(1f) // Takes up all available space
                    ,
                    label = { Text(text = "Enter task") },
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Task,
                            contentDescription = "task"
                        )
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Unspecified,
                        imeAction = ImeAction.Next
                    ),
                )
                Spacer(modifier = Modifier.width(8.dp))
                ExpressiveButton(
                    text = "Add",
                    onClick = {
                        onEvent(TaskEvent.SaveTask) // Or whatever your save event is
                    }
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            LazyColumn { // loads items you can c , created a list
                items(
                    items = state.tasks,
                    key = { task ->
                        task.id
                    }
                )
                { task ->
                    SwipeToDeleteContainer(
                        item = task,
                        onDelete = { deletedTask ->
                            onEvent(TaskEvent.DeleteTask(deletedTask))
                        }
                    )
                    { taskItem ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.inversePrimary
                            )
                        )

                        {
                            Text(
                                text = "• ${taskItem.text}",
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.padding(16.dp)
                            )
                        }

                    }

                }
            }

        }
    }
}
// this part id used for swipe to delete
@Composable  //Swipe to delete container
fun<T> SwipeToDeleteContainer(
    item:T,
    onDelete:(T)->Unit,
    animationDuration: Int=500,
    content: @Composable (T)->Unit
){
    var isRemoved by remember  {
        mutableStateOf(false)
    }
    val state = rememberSwipeToDismissBoxState (
        confirmValueChange ={ value->
            if(value== SwipeToDismissBoxValue.EndToStart){
                isRemoved=true
                true            }else{
                false
            }
        }
    )
    LaunchedEffect(key1 = isRemoved) {
        if(isRemoved) {
            // FIX: Use the parameter, not R.attr
            delay(animationDuration.toLong())
            onDelete(item)
        }
    }

    AnimatedVisibility(
        visible = !isRemoved,
        exit = shrinkVertically(
            animationSpec = tween(durationMillis = animationDuration),
            shrinkTowards = Alignment.Top
        ) + fadeOut()
    ) {
        SwipeToDismissBox(
            state = state,
            backgroundContent = {  // FIX: Use backgroundContent not background
                DeleteBackground(swipeDismissState = state)
            },
            content = { content(item) },  // FIX: Use content not dismissContent
            enableDismissFromStartToEnd = false  // FIX: Use this instead of directions
        )
    }
}

@Composable
fun DeleteBackground(
    swipeDismissState: SwipeToDismissBoxState){

    val color = if(swipeDismissState.targetValue== SwipeToDismissBoxValue.EndToStart){
        Color.Red
    } else {
        MaterialTheme.colorScheme.background
    }
    Box(
        modifier=
            Modifier.fillMaxSize()
                .background(color)
                .padding(16.dp),
        contentAlignment= Alignment.CenterEnd
    ){
        Icon(
            imageVector = Icons.Default.Delete,
            contentDescription = "Delete task",
            tint = MaterialTheme.colorScheme.onError
        )
    }
}
@Composable
fun ExpressiveButton(
    onClick: () -> Unit,
    text: String
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    // Scale down slightly when pressed
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "scale"
    )

    Button(
        onClick = onClick,
        interactionSource = interactionSource,
        modifier = Modifier
            .graphicsLayer(scaleX = scale, scaleY = scale) // Apply the scale
            .padding(6.dp)
            .height(40.dp),
        shape = RoundedCornerShape(16.dp), // M3 typically uses rounded corners
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 6.dp,
            pressedElevation = 4.dp
        )
    ) {
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }
  
}
@Composable
fun TimeLeft(
    timeLeft: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = timeLeft,
        style = MaterialTheme.typography.bodyLarge,
        color = Color.White,
        modifier = modifier
    )
}
