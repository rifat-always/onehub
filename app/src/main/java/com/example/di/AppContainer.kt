package com.example.di

import android.content.Context
import com.example.core.database.OneHubDatabase
import com.example.core.datastore.OneHubPreferencesManager
import com.example.data.repository.OneHubRepositoryImpl
import com.example.domain.repository.OneHubRepository

class AppContainer(context: Context) {
    private val database: OneHubDatabase = OneHubDatabase.getInstance(context)
    private val preferencesManager: OneHubPreferencesManager = OneHubPreferencesManager(context)
    val repository: OneHubRepository = OneHubRepositoryImpl(database, preferencesManager)
}
