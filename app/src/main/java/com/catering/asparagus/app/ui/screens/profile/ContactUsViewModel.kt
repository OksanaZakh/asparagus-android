package com.catering.asparagus.app.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.catering.asparagus.app.domain.usecases.GetSchoolInfoUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ContactUsViewModel @Inject constructor(
    private val getSchoolInfoUseCase: GetSchoolInfoUseCase
) : ViewModel() {

    private val _schoolPhone = MutableStateFlow<String?>(null)
    val schoolPhone: StateFlow<String?> = _schoolPhone.asStateFlow()

    fun loadSchoolPhone() {
        viewModelScope.launch {
            getSchoolInfoUseCase()
                .onSuccess { school ->
                    _schoolPhone.value = school.data?.phone
                }
                .onFailure { _schoolPhone.value = null }
        }
    }
}
