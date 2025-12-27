package com.walkearn.data.datasource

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
import com.walkearn.data.repository.UserRepository
import com.walkearn.data.response.FaqResponse
import com.walkearn.data.response.GetSubByAmountResponse
import com.walkearn.data.response.OTPSuccessResponse
import com.walkearn.data.response.PushNotificationResponse
import com.walkearn.data.service.AuthenticationService
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserLiveDataSource @Inject constructor(private val authenticationService: AuthenticationService) :
    BaseDataSource(), UserRepository {

    override suspend fun getKeysList(): DataWrapper<GetKeysResponse> {
        return execute { authenticationService.getKeysList() }
    }

    override suspend fun getFaq(): DataWrapper<ArrayList<FaqResponse>> {
        return execute { authenticationService.getFaq() }
    }

    override suspend fun getNotification(request: SignUpRequest): DataWrapper<ArrayList<PushNotificationResponse>> {
        return execute { authenticationService.getNotification(request) }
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

    override suspend fun sendEmail(request: SignUpRequest): DataWrapper<OTPSuccessResponse> {
        return execute { authenticationService.sendEmail(request) }
    }

    override suspend fun forgotPassword(request: SignUpRequest): DataWrapper<ForgotPasswordResponse> {
        return execute { authenticationService.forgotPassword(request) }
    }

    override suspend fun resetPassword(request: SignUpRequest): DataWrapper<Any> {
        return execute { authenticationService.resetPassword(request) }
    }

    override suspend fun contactUs(request: SignUpRequest): DataWrapper<Any> {
        return execute { authenticationService.contactUs(request) }
    }

    override suspend fun changePassword(request: SignUpRequest): DataWrapper<Any> {
        return execute { authenticationService.changePassword(request) }
    }

    override suspend fun addSteps(request: AddStepRequest): DataWrapper<Any> {
        return execute { authenticationService.addSteps(request) }
    }

    override suspend fun logout(): DataWrapper<Any> {
        return execute { authenticationService.logout() }
    }

    override suspend fun deleteAccount(): DataWrapper<Any> {
        return execute { authenticationService.deleteAccount() }
    }

    override suspend fun editProfile(request: SignUpRequest): DataWrapper<User> {
        return execute { authenticationService.editProfile(request) }
    }

    override suspend fun getUserDetails(): DataWrapper<User> {
        return execute { authenticationService.getUserDetails() }
    }

    override suspend fun addUpdateBank(request: SignUpRequest): DataWrapper<Any> {
        return execute { authenticationService.addUpdateBank(request) }
    }

    override suspend fun getTotalStepEarn(): DataWrapper<TotalStepEarnResponse> {
        return execute { authenticationService.getTotalStepEarn() }
    }

    override suspend fun getAdminBankDetails(): DataWrapper<AdminBankDetailsResponse> {
        return execute { authenticationService.getAdminBankDetails() }
    }

    override suspend fun doKyc(request: SignUpRequest): DataWrapper<Any> {
        return execute { authenticationService.doKyc(request) }
    }

    override suspend fun sendWithDrawRequest(request: SignUpRequest): DataWrapper<Any> {
        return execute { authenticationService.sendWithDrawRequest(request) }
    }

    override suspend fun addPaymentOption(request: SignUpRequest): DataWrapper<Any> {
        return execute { authenticationService.addPaymentOption(request) }
    }

    override suspend fun getWithdrawLog(request: SignUpRequest): DataWrapper<ArrayList<WithDrawListResponse>> {
        return execute { authenticationService.getWithdrawLog(request) }
    }

    override suspend fun getReferralLog(request: SignUpRequest): DataWrapper<ArrayList<ReferralLogListResponse>> {
        return execute { authenticationService.getReferralLog(request) }
    }

    override suspend fun getUserSubDetails(request: SignUpRequest): DataWrapper<ArrayList<GetUserSubscriptionDetailsResponse>> {
        return execute { authenticationService.getUserSubDetails(request) }
    }

    override suspend fun getSubscription(): DataWrapper<ArrayList<GetSubscriptionListResponse>> {
        return execute { authenticationService.getSubscription() }
    }

    override suspend fun addSubscription(request: SignUpRequest): DataWrapper<Any> {
        return execute { authenticationService.addSubscription(request) }
    }

    override suspend fun getUserStep(request: SignUpRequest): DataWrapper<ArrayList<GetUserStepsHistoryResponse>> {
        return execute { authenticationService.getUserStep(request) }
    }

    override suspend fun getSubByAmount(request: SignUpRequest): DataWrapper<GetSubByAmountResponse> {
        return execute { authenticationService.getSubByAmount(request) }
    }
}
