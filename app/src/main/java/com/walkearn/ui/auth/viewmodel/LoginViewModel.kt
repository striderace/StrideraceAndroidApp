package com.walkearn.ui.auth.viewmodel

import androidx.lifecycle.viewModelScope
import com.walkearn.data.pojo.User
import com.walkearn.data.pojo.request.LoginRequest
import com.walkearn.data.repository.UserRepository
import com.walkearn.ui.base.APILiveData
import com.walkearn.ui.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(private val userRepository: UserRepository) :
    BaseViewModel() {

    val loginLiveData = APILiveData<User>()

    fun login(request: LoginRequest) {
        viewModelScope.launch {
            val result = userRepository.login(request)
            loginLiveData.value = result
        }
    }
}