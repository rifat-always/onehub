package com.example.di

import android.content.Context
import com.example.core.database.OneHubDatabase
import com.example.core.database.ParallelDao
import com.example.core.datastore.OneHubPreferencesManager

class AppContainer(context: Context) {
    private val database: OneHubDatabase = OneHubDatabase.getInstance(context)
    val parallelDao: ParallelDao = database.parallelDao()
    val preferencesManager: OneHubPreferencesManager = OneHubPreferencesManager(context)
}
