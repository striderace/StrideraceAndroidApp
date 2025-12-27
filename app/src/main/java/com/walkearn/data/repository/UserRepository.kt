package com.walkearn.data.repository

import com.walkearn.data.pojo.DataWrapper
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

interface UserRepository {

    suspend fun getKeysList(): DataWrapper<GetKeysResponse>
    suspend fun getFaq(): DataWrapper<ArrayList<FaqResponse>>
    suspend fun getNotification(request: SignUpRequest): DataWrapper<ArrayList<PushNotificationResponse>>
    suspend fun login(request: LoginRequest): DataWrapper<User>
    suspend fun signUp(request: SignUpRequest): DataWrapper<User>
    suspend fun checkDuplication(request: SignUpRequest): DataWrapper<Any>
    suspend fun sendEmail(request: SignUpRequest): DataWrapper<OTPSuccessResponse>
    suspend fun forgotPassword(request: SignUpRequest): DataWrapper<ForgotPasswordResponse>
    suspend fun resetPassword(request: SignUpRequest): DataWrapper<Any>
    suspend fun contactUs(request: SignUpRequest): DataWrapper<Any>
    suspend fun changePassword(request: SignUpRequest): DataWrapper<Any>
    suspend fun addSteps(request: AddStepRequest): DataWrapper<Any>
    suspend fun logout(): DataWrapper<Any>
    suspend fun deleteAccount(): DataWrapper<Any>
    suspend fun editProfile(request: SignUpRequest): DataWrapper<User>
    suspend fun getUserDetails(): DataWrapper<User>
    suspend fun addUpdateBank(request: SignUpRequest): DataWrapper<Any>
    suspend fun getTotalStepEarn(): DataWrapper<TotalStepEarnResponse>
    suspend fun getAdminBankDetails(): DataWrapper<AdminBankDetailsResponse>
    suspend fun doKyc(request: SignUpRequest): DataWrapper<Any>
    suspend fun sendWithDrawRequest(request: SignUpRequest): DataWrapper<Any>
    suspend fun addPaymentOption(request: SignUpRequest): DataWrapper<Any>
    suspend fun getWithdrawLog(request: SignUpRequest): DataWrapper<ArrayList<WithDrawListResponse>>
    suspend fun getReferralLog(request: SignUpRequest): DataWrapper<ArrayList<ReferralLogListResponse>>
    suspend fun getUserSubDetails(request: SignUpRequest): DataWrapper<ArrayList<GetUserSubscriptionDetailsResponse>>
    suspend fun getSubscription(): DataWrapper<ArrayList<GetSubscriptionListResponse>>
    suspend fun addSubscription(request: SignUpRequest): DataWrapper<Any>
    suspend fun getUserStep(request: SignUpRequest): DataWrapper<ArrayList<GetUserStepsHistoryResponse>>
    suspend fun getSubByAmount(request: SignUpRequest): DataWrapper<GetSubByAmountResponse>

}