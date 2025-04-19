package com.walkearn.data.service

import com.walkearn.data.URLFactory
import com.walkearn.data.pojo.ResponseBody
import com.walkearn.data.pojo.User
import com.walkearn.data.pojo.request.LoginRequest
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthenticationService {

    @POST(URLFactory.Method.LOGIN)
    suspend fun login(@Body request: LoginRequest): ResponseBody<User>

}