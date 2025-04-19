package com.walkearn.data.repository

import com.walkearn.data.pojo.DataWrapper
import com.walkearn.data.pojo.User
import com.walkearn.data.pojo.request.LoginRequest

interface UserRepository {

    suspend fun login(request: LoginRequest): DataWrapper<User>

}