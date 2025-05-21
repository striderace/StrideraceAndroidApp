package com.walkearn.ui.auth.viewmodel

import androidx.lifecycle.viewModelScope
import com.walkearn.data.pojo.User
import com.walkearn.data.pojo.request.LoginRequest
import com.walkearn.data.pojo.request.SignUpRequest
import com.walkearn.data.repository.UserRepository
import com.walkearn.ui.base.APILiveData
import com.walkearn.ui.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(private val userRepository: UserRepository) :
    BaseViewModel() {

    val getKeysListLiveData = APILiveData<Any>()
    fun getKeysList() {
        viewModelScope.launch {
            val result = userRepository.getKeysList()
            getKeysListLiveData.value = result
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

    val sendOtpLiveData = APILiveData<Any>()
    fun sendOtp(request: SignUpRequest) {
        viewModelScope.launch {
            val result = userRepository.sendOtp(request)
            sendOtpLiveData.value = result
        }
    }
}