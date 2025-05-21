package com.walkearn.data.repository

import com.walkearn.data.pojo.DataWrapper
import com.walkearn.data.pojo.User
import com.walkearn.data.pojo.request.LoginRequest
import com.walkearn.data.pojo.request.SignUpRequest

interface UserRepository {

    suspend fun getKeysList(): DataWrapper<Any>
    suspend fun login(request: LoginRequest): DataWrapper<User>
    suspend fun signUp(request: SignUpRequest): DataWrapper<User>
    suspend fun checkDuplication(request: SignUpRequest): DataWrapper<Any>
    suspend fun sendOtp(request: SignUpRequest): DataWrapper<Any>

}