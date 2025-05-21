package com.walkearn.data.datasource

import com.walkearn.data.pojo.DataWrapper
import com.walkearn.data.pojo.User
import com.walkearn.data.pojo.request.LoginRequest
import com.walkearn.data.pojo.request.SignUpRequest
import com.walkearn.data.repository.UserRepository
import com.walkearn.data.service.AuthenticationService
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserLiveDataSource @Inject constructor(private val authenticationService: AuthenticationService) :
    BaseDataSource(), UserRepository {

    override suspend fun getKeysList(): DataWrapper<Any> {
        return execute { authenticationService.getKeysList() }
    }

    override suspend fun login(request: LoginRequest): DataWrapper<User> {
        return execute { authenticationService.login(request) }
    }

    override suspend fun signUp(request: SignUpRequest): DataWrapper<User> {
        return execute { authenticationService.signUp(request) }
    }

    override suspend fun checkDuplication(request: SignUpRequest): DataWrapper<Any> {
        return execute { authenticationService.checkDuplication(request) }
    }

    override suspend fun sendOtp(request: SignUpRequest): DataWrapper<Any> {
        return execute { authenticationService.sendOtp(request) }
    }
}
