package com.post8.myapplication

data class Task(
    var id: String = "",
    var title: String = "",
    var description: String = "",
    var deadline: String = "",
    var isDone: Boolean = false
)
