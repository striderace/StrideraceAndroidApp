package com.walkearn.data.service

import com.walkearn.data.URLFactory
import com.walkearn.data.pojo.ResponseBody
import com.walkearn.data.pojo.User
import com.walkearn.data.pojo.request.AddStepRequest
import com.walkearn.data.pojo.request.LoginRequest
import com.walkearn.data.pojo.request.SignUpRequest
import com.walkearn.data.pojo.response.AdminBankDetailsResponse
import com.walkearn.data.pojo.response.ForgotPasswordResponse
import com.walkearn.data.pojo.response.GetKeysResponse
import com.walkearn.data.pojo.response.GetSubscriptionListResponse
import com.walkearn.data.pojo.response.GetUserStepsHistoryResponse
import com.walkearn.data.pojo.response.GetUserSubscriptionDetailsResponse
import com.walkearn.data.pojo.response.ReferralLogListResponse
import com.walkearn.data.pojo.response.TotalStepEarnResponse
import com.walkearn.data.pojo.response.WithDrawListResponse
import com.walkearn.data.response.FaqResponse
import com.walkearn.data.response.GetSubByAmountResponse
import com.walkearn.data.response.OTPSuccessResponse
import com.walkearn.data.response.PushNotificationResponse
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthenticationService {

    @POST(URLFactory.Method.GET_KEYS_LIST)
    suspend fun getKeysList(): ResponseBody<GetKeysResponse>

    @POST(URLFactory.Method.GET_FAQ)
    suspend fun getFaq(): ResponseBody<ArrayList<FaqResponse>>

    @POST(URLFactory.Method.GET_NOTIFICATION_LIST)
    suspend fun getNotification(@Body request: SignUpRequest): ResponseBody<ArrayList<PushNotificationResponse>>

    @POST(URLFactory.Method.LOGIN)
    suspend fun login(@Body request: LoginRequest): ResponseBody<User>

    @POST(URLFactory.Method.SIGN_UP)
    suspend fun signUp(@Body request: SignUpRequest): ResponseBody<User>

    @POST(URLFactory.Method.CHECK_DUPLICATION)
    suspend fun checkDuplication(@Body request: SignUpRequest): ResponseBody<Any>

    @POST(URLFactory.Method.SEND_EMAIL)
    suspend fun sendEmail(@Body request: SignUpRequest): ResponseBody<OTPSuccessResponse>

    @POST(URLFactory.Method.FORGOT_PASSWORD)
    suspend fun forgotPassword(@Body request: SignUpRequest): ResponseBody<ForgotPasswordResponse>

    @POST(URLFactory.Method.RESET_PASSWORD)
    suspend fun resetPassword(@Body request: SignUpRequest): ResponseBody<Any>

    @POST(URLFactory.Method.CONTACT_US)
    suspend fun contactUs(@Body request: SignUpRequest): ResponseBody<Any>

    @POST(URLFactory.Method.CHANGE_PASSWORD)
    suspend fun changePassword(@Body request: SignUpRequest): ResponseBody<Any>

    @POST(URLFactory.Method.ADD_STEPS)
    suspend fun addSteps(@Body request: AddStepRequest): ResponseBody<Any>

    @POST(URLFactory.Method.LOGOUT)
    suspend fun logout(): ResponseBody<Any>

    @POST(URLFactory.Method.DELETE_ACCOUNT)
    suspend fun deleteAccount(): ResponseBody<Any>

    @POST(URLFactory.Method.EDIT_PROFILE)
    suspend fun editProfile(@Body request: SignUpRequest): ResponseBody<User>

    @POST(URLFactory.Method.GET_USER_DETAILS)
    suspend fun getUserDetails(): ResponseBody<User>

    @POST(URLFactory.Method.ADD_UPDATE_BANK)
    suspend fun addUpdateBank(@Body request: SignUpRequest): ResponseBody<Any>

    @POST(URLFactory.Method.GET_TOTAL_STEP_EARN)
    suspend fun getTotalStepEarn(): ResponseBody<TotalStepEarnResponse>

    @POST(URLFactory.Method.GET_ADMIN_BANK_DETAILS)
    suspend fun getAdminBankDetails(): ResponseBody<AdminBankDetailsResponse>

    @POST(URLFactory.Method.DO_KYC)
    suspend fun doKyc(@Body request: SignUpRequest): ResponseBody<Any>

    @POST(URLFactory.Method.SEND_WITHDRAW_REQUEST)
    suspend fun sendWithDrawRequest(@Body request: SignUpRequest): ResponseBody<Any>

    @POST(URLFactory.Method.ADD_PAYMENT_OPTION)
    suspend fun addPaymentOption(@Body request: SignUpRequest): ResponseBody<Any>

    @POST(URLFactory.Method.GET_WITHDRAW_LOG)
    suspend fun getWithdrawLog(@Body request: SignUpRequest): ResponseBody<ArrayList<WithDrawListResponse>>

    @POST(URLFactory.Method.GET_REFERRAL_LOG)
    suspend fun getReferralLog(@Body request: SignUpRequest): ResponseBody<ArrayList<ReferralLogListResponse>>

    @POST(URLFactory.Method.GET_USER_SUBSCRIPTION_DETAILS)
    suspend fun getUserSubDetails(@Body request: SignUpRequest): ResponseBody<ArrayList<GetUserSubscriptionDetailsResponse>>

    @POST(URLFactory.Method.GET_SUBSCRIPTION)
    suspend fun getSubscription(): ResponseBody<ArrayList<GetSubscriptionListResponse>>

    @POST(URLFactory.Method.ADD_SUBSCRIPTION)
    suspend fun addSubscription(@Body request: SignUpRequest): ResponseBody<Any>

    @POST(URLFactory.Method.GET_USER_STEP_LIST)
    suspend fun getUserStep(@Body request: SignUpRequest): ResponseBody<ArrayList<GetUserStepsHistoryResponse>>

    @POST(URLFactory.Method.GET_SUB_BY_AMOUNT)
    suspend fun getSubByAmount(@Body request: SignUpRequest): ResponseBody<GetSubByAmountResponse>
}