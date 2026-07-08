package ir.abdolahi.cement.di

import android.content.Context
import ir.abdolahi.cement.data.local.AppDatabase
import ir.abdolahi.cement.data.local.TokenStore
import ir.abdolahi.cement.data.remote.MockBackendApi
import ir.abdolahi.cement.data.repository.AuthRepository
import ir.abdolahi.cement.data.repository.ContentRepository

class AppContainer(context: Context) {
    private val database = AppDatabase.create(context)
    private val api = MockBackendApi()
    private val tokenStore = TokenStore(context)

    val authRepository = AuthRepository(api, tokenStore)
    val contentRepository = ContentRepository(api, database.generatedPostDao())
}
