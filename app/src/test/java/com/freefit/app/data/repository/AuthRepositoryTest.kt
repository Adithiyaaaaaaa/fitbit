package com.freefit.app.data.repository

import com.freefit.app.data.local.TokenManager
import com.freefit.app.data.remote.FreeFitApi
import com.freefit.app.data.remote.dto.TokenDto
import com.freefit.app.domain.manager.SessionManager
import com.freefit.app.util.Resource
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito.`when`
import org.mockito.MockitoAnnotations

class AuthRepositoryTest {

    @Mock
    lateinit var api: FreeFitApi
    @Mock
    lateinit var tokenManager: TokenManager
    @Mock
    lateinit var sessionManager: SessionManager

    lateinit var repository: AuthRepositoryImpl

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        repository = AuthRepositoryImpl(api, tokenManager, sessionManager)
    }

    @Test
    fun `login success emits Success resource`() = runBlocking {
        val email = "test@example.com"
        val password = "password"
        val tokenDto = TokenDto("access", "refresh", "bearer")
        
        `when`(api.login(email, password)).thenReturn(tokenDto)

        val results = repository.login(email, password).toList()

        assert(results[0] is Resource.Loading)
        assert(results[1] is Resource.Success)
    }
}
