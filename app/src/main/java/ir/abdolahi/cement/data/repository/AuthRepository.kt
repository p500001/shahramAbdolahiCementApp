package ir.abdolahi.cement.data.repository

import ir.abdolahi.cement.data.local.TokenStore
import ir.abdolahi.cement.data.remote.AbdolahiBackendApi
import ir.abdolahi.cement.data.remote.LoginRequest
import kotlinx.coroutines.flow.Flow

class AuthRepository(
    private val api: AbdolahiBackendApi,
    private val tokenStore: TokenStore
) {
    val token: Flow<String?> = tokenStore.token

    suspend fun login(usernameOrPhone: String, password: String) {
        val token = api.login(LoginRequest(usernameOrPhone, password))
        tokenStore.saveToken(token.token)
    }

    suspend fun logout() = tokenStore.clear()
}
