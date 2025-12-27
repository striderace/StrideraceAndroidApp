package com.walkearn.ui.auth.viewmodel

import androidx.lifecycle.viewModelScope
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
import com.walkearn.ui.base.APILiveData
import com.walkearn.ui.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(private val userRepository: UserRepository) :
    BaseViewModel() {

    val getKeysListLiveData = APILiveData<GetKeysResponse>()
    fun getKeysList() {
        viewModelScope.launch {
            val result = userRepository.getKeysList()
            getKeysListLiveData.value = result
        }
    }

    val getFaqLiveData = APILiveData<ArrayList<FaqResponse>>()
    fun getFaq() {
        viewModelScope.launch {
            val result = userRepository.getFaq()
            getFaqLiveData.value = result
        }
    }

    val getNotificationLiveData = APILiveData<ArrayList<PushNotificationResponse>>()
    fun getNotification(request: SignUpRequest) {
        viewModelScope.launch {
            val result = userRepository.getNotification(request)
            getNotificationLiveData.value = result
        }
    }

    val loginLiveData = APILiveData<User>()
    fun login(request: LoginRequest) {
        viewModelScope.launch {
            val result = userRepository.login(request)
            loginLiveData.value = result
        }
    }

    val signUpLiveData = APILiveData<User>()
    fun signUp(request: SignUpRequest) {
        viewModelScope.launch {
            val result = userRepository.signUp(request)
            signUpLiveData.value = result
        }
    }

    val checkDuplicationLiveData = APILiveData<Any>()
    fun checkDuplication(request: SignUpRequest) {
        viewModelScope.launch {
            val result = userRepository.checkDuplication(request)
            checkDuplicationLiveData.value = result
        }
    }

    val sendEmailLiveData = APILiveData<OTPSuccessResponse>()
    fun sendEmail(request: SignUpRequest) {
        viewModelScope.launch {
            val result = userRepository.sendEmail(request)
            sendEmailLiveData.value = result
        }
    }

    val forgotPasswordLiveData = APILiveData<ForgotPasswordResponse>()
    fun forgotPassword(request: SignUpRequest) {
        viewModelScope.launch {
            val result = userRepository.forgotPassword(request)
            forgotPasswordLiveData.value = result
        }
    }

    val resetPasswordLiveData = APILiveData<Any>()
    fun resetPassword(request: SignUpRequest) {
        viewModelScope.launch {
            val result = userRepository.resetPassword(request)
            resetPasswordLiveData.value = result
        }
    }

    val contactUsLiveData = APILiveData<Any>()
    fun contactUs(request: SignUpRequest) {
        viewModelScope.launch {
            val result = userRepository.contactUs(request)
            contactUsLiveData.value = result
        }
    }

    val changePasswordLiveData = APILiveData<Any>()
    fun changePassword(request: SignUpRequest) {
        viewModelScope.launch {
            val result = userRepository.changePassword(request)
            changePasswordLiveData.value = result
        }
    }

    val addStepsLiveData = APILiveData<Any>()
    fun addSteps(request: AddStepRequest) {
        viewModelScope.launch {
            val result = userRepository.addSteps(request)
            addStepsLiveData.value = result
        }
    }

    val logoutLiveData = APILiveData<Any>()
    fun logout() {
        viewModelScope.launch {
            val result = userRepository.logout()
            logoutLiveData.value = result
        }
    }

    val deleteAccountLiveData = APILiveData<Any>()
    fun deleteAccount() {
        viewModelScope.launch {
            val result = userRepository.deleteAccount()
            deleteAccountLiveData.value = result
        }
    }

    val editProfileLiveData = APILiveData<User>()
    fun editProfile(request: SignUpRequest) {
        viewModelScope.launch {
            val result = userRepository.editProfile(request)
            editProfileLiveData.value = result
        }
    }

    val getUserDetailsLiveData = APILiveData<User>()
    fun getUserDetails() {
        viewModelScope.launch {
            val result = userRepository.getUserDetails()
            getUserDetailsLiveData.value = result
        }
    }

    val addUpdateBankLiveData = APILiveData<Any>()
    fun addUpdateBank(request: SignUpRequest) {
        viewModelScope.launch {
            val result = userRepository.addUpdateBank(request)
            addUpdateBankLiveData.value = result
        }
    }

    val getTotalStepEarnLiveData = APILiveData<TotalStepEarnResponse>()
    fun getTotalStepEarn() {
        viewModelScope.launch {
            val result = userRepository.getTotalStepEarn()
            getTotalStepEarnLiveData.value = result
        }
    }

    val getAdminBankDetailsLiveData = APILiveData<AdminBankDetailsResponse>()
    fun getAdminBankDetails() {
        viewModelScope.launch {
            val result = userRepository.getAdminBankDetails()
            getAdminBankDetailsLiveData.value = result
        }
    }

    val doKycLiveData = APILiveData<Any>()
    fun doKyc(request: SignUpRequest) {
        viewModelScope.launch {
            val result = userRepository.doKyc(request)
            doKycLiveData.value = result
        }
    }

    val sendWithDrawRequestLiveData = APILiveData<Any>()
    fun sendWithDrawRequest(request: SignUpRequest) {
        viewModelScope.launch {
            val result = userRepository.sendWithDrawRequest(request)
            sendWithDrawRequestLiveData.value = result
        }
    }

    val addPaymentOptionLiveData = APILiveData<Any>()
    fun addPaymentOption(request: SignUpRequest) {
        viewModelScope.launch {
            val result = userRepository.addPaymentOption(request)
            addPaymentOptionLiveData.value = result
        }
    }

    val getWithDrawLogLiveData = APILiveData<ArrayList<WithDrawListResponse>>()
    fun getWithDrawLog(request: SignUpRequest) {
        viewModelScope.launch {
            val result = userRepository.getWithdrawLog(request)
            getWithDrawLogLiveData.value = result
        }
    }

    val getReferralLogLiveData = APILiveData<ArrayList<ReferralLogListResponse>>()
    fun getReferralLog(request: SignUpRequest) {
        viewModelScope.launch {
            val result = userRepository.getReferralLog(request)
            getReferralLogLiveData.value = result
        }
    }

    val getUserSubDetailsLiveData = APILiveData<ArrayList<GetUserSubscriptionDetailsResponse>>()
    fun getUserSubDetails(request: SignUpRequest) {
        viewModelScope.launch {
            val result = userRepository.getUserSubDetails(request)
            getUserSubDetailsLiveData.value = result
        }
    }

    val getSubscriptionLiveData = APILiveData<ArrayList<GetSubscriptionListResponse>>()
    fun getSubscription() {
        viewModelScope.launch {
            val result = userRepository.getSubscription()
            getSubscriptionLiveData.value = result
        }
    }

    val addSubscriptionLiveData = APILiveData<Any>()
    fun addSubscription(request: SignUpRequest) {
        viewModelScope.launch {
            val result = userRepository.addSubscription(request)
            addSubscriptionLiveData.value = result
        }
    }

    val getUserStepsLiveData = APILiveData<ArrayList<GetUserStepsHistoryResponse>>()
    fun getUserStep(request: SignUpRequest) {
        viewModelScope.launch {
            val result = userRepository.getUserStep(request)
            getUserStepsLiveData.value = result
        }
    }

    val getSubByAmountLiveData = APILiveData<GetSubByAmountResponse>()
    fun getSubByAmount(request: SignUpRequest) {
        viewModelScope.launch {
            val result = userRepository.getSubByAmount(request)
            getSubByAmountLiveData.value = result
        }
    }
}