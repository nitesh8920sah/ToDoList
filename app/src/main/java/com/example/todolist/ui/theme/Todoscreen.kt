package com.example.todolist.ui

import android.app.DatePickerDialog
import android.content.Context
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.example.todolist.model.Task
import java.util.*

@Composable
fun TodoScreen(modifier: Modifier = Modifier) {
    var taskText by remember { mutableStateOf(TextFieldValue("")) }
    val tasks = remember { mutableStateListOf<Task>() }

    var selectedPriority by remember { mutableStateOf("Medium") }
    var selectedDueDate by remember { mutableStateOf("") }

    var isEditDialogOpen by remember { mutableStateOf(false) }
    var editTaskIndex by remember { mutableStateOf(-1) }
    var editedText by remember { mutableStateOf(TextFieldValue("")) }
    var editedPriority by remember { mutableStateOf("Medium") }
    var editedDueDate by remember { mutableStateOf("") }

    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Input Field
        OutlinedTextField(
            value = taskText,
            onValueChange = { taskText = it },
            label = { Text("Enter Task") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Priority Dropdown
        PriorityDropdown(
            selectedPriority = selectedPriority,
            onPrioritySelected = { selectedPriority = it }
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Due Date Picker
        Button(
            onClick = {
                showDatePicker(context) { date ->
                    selectedDueDate = date
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (selectedDueDate.isEmpty()) "Select Due Date" else "Due: $selectedDueDate")
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Add Button
        Button(
            onClick = {
                if (taskText.text.isNotBlank()) {
                    tasks.add(Task(taskText.text, false, selectedDueDate, selectedPriority))
                    taskText = TextFieldValue("")
                    selectedDueDate = ""
                    selectedPriority = "Medium"
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Add Task")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Task List
        LazyColumn {
            itemsIndexed(tasks) { index, task ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = when (task.priority) {
                            "High" -> MaterialTheme.colorScheme.errorContainer
                            "Low" -> MaterialTheme.colorScheme.tertiaryContainer
                            else -> MaterialTheme.colorScheme.secondaryContainer
                        }
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (task.isDone) "✅ ${task.title}" else task.title,
                                modifier = Modifier.clickable {
                                    tasks[index] = task.copy(isDone = !task.isDone)
                                },
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text("Due: ${task.dueDate}")
                            Text("Priority: ${task.priority}", style = MaterialTheme.typography.labelSmall)

                            Text(
                                text = "✏️ Edit",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.clickable {
                                    editedText = TextFieldValue(task.title)
                                    editedDueDate = task.dueDate
                                    editedPriority = task.priority
                                    editTaskIndex = index
                                    isEditDialogOpen = true
                                }
                            )
                        }

                        Button(
                            onClick = { tasks.removeAt(index) },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                        ) {
                            Text("Delete")
                        }
                    }
                }
            }
        }

        // Edit Dialog
        if (isEditDialogOpen) {
            EditTaskDialog(
                editedText = editedText,
                onTextChange = { editedText = it },
                currentPriority = editedPriority,
                currentDate = editedDueDate,
                onPriorityChange = { editedPriority = it },
                onDatePick = { showDatePicker(context) { editedDueDate = it } },
                onDismiss = { isEditDialogOpen = false },
                onSave = {
                    if (editTaskIndex != -1 && editedText.text.isNotBlank()) {
                        tasks[editTaskIndex] = tasks[editTaskIndex].copy(
                            title = editedText.text,
                            dueDate = editedDueDate,
                            priority = editedPriority
                        )
                        isEditDialogOpen = false
                    }
                }
            )
        }
    }
}

// Priority Dropdown
@Composable
fun PriorityDropdown(selectedPriority: String, onPrioritySelected: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val priorities = listOf("High", "Medium", "Low")

    Box {
        OutlinedButton(onClick = { expanded = true }) {
            Text("Priority: $selectedPriority")
        }

        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            priorities.forEach { priority ->
                DropdownMenuItem(
                    text = { Text(priority) },
                    onClick = {
                        onPrioritySelected(priority)
                        expanded = false
                    }
                )
            }
        }
    }
}

// Edit Dialog
@Composable
fun EditTaskDialog(
    editedText: TextFieldValue,
    onTextChange: (TextFieldValue) -> Unit,
    currentPriority: String,
    currentDate: String,
    onPriorityChange: (String) -> Unit,
    onDatePick: () -> Unit,
    onDismiss: () -> Unit,
    onSave: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Task") },
        text = {
            Column {
                OutlinedTextField(
                    value = editedText,
                    onValueChange = onTextChange,
                    label = { Text("Task") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                PriorityDropdown(currentPriority, onPriorityChange)

                Spacer(modifier = Modifier.height(8.dp))

                Button(onClick = onDatePick) {
                    Text(if (currentDate.isEmpty()) "Select Due Date" else "Due: $currentDate")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onSave) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

// Date Picker
fun showDatePicker(context: Context, onDateSelected: (String) -> Unit) {
    val calendar = Calendar.getInstance()
    DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            onDateSelected("$dayOfMonth/${month + 1}/$year")
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    ).show()
}
