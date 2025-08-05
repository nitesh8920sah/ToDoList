package com.example.todolist.model

data class Task(
    val title: String,
    val isDone: Boolean = false,
    val dueDate: String = "",
    val priority: String = "Medium"
)
