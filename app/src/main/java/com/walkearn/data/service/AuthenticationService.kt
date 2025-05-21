package com.walkearn.data.service

import com.walkearn.data.URLFactory
import com.walkearn.data.pojo.ResponseBody
import com.walkearn.data.pojo.User
import com.walkearn.data.pojo.request.LoginRequest
import com.walkearn.data.pojo.request.SignUpRequest
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthenticationService {

    @POST(URLFactory.Method.GET_KEYS_LIST)
    suspend fun getKeysList(): ResponseBody<Any>

    @POST(URLFactory.Method.LOGIN)
    suspend fun login(@Body request: LoginRequest): ResponseBody<User>

    @POST(URLFactory.Method.SIGN_UP)
    suspend fun signUp(@Body request: SignUpRequest): ResponseBody<User>

    @POST(URLFactory.Method.CHECK_DUPLICATION)
    suspend fun checkDuplication(@Body request: SignUpRequest): ResponseBody<Any>

    @POST(URLFactory.Method.SEND_OTP)
    suspend fun sendOtp(@Body request: SignUpRequest): ResponseBody<Any>

}