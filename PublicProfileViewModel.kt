package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.GalleryPhotoEntity
import com.example.data.local.PublicMasonInfo
import com.example.data.repository.TileMistriRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Isolated ViewModel for the Public Customer Profile Website.
 * It NEVER accesses rates, bills, customers, or private mason data.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class PublicProfileViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = TileMistriRepository(AppDatabase.getInstance(application))

    private val _selectedSlug = MutableStateFlow<String?>(null)

    val masonDirectory: StateFlow<List<PublicMasonInfo>> = repository.observePublicMasonDirectory()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val publicMason: StateFlow<PublicMasonInfo?> = _selectedSlug
        .flatMapLatest { slug ->
            if (slug.isNullOrBlank()) flowOf(null) else repository.observePublicMasonBySlug(slug)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val publicPhotos: StateFlow<List<GalleryPhotoEntity>> = publicMason
        .flatMapLatest { info ->
            if (info == null) flowOf(emptyList()) else repository.observePublicGallery(info.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _enquiryFeedback = MutableStateFlow<String?>(null)
    val enquiryFeedback: StateFlow<String?> = _enquiryFeedback.asStateFlow()

    fun loadMasonBySlug(slug: String?) {
        viewModelScope.launch {
            repository.ensureSeeded()
            _selectedSlug.value = slug?.ifBlank { null } ?: repository.getDefaultPublicSlug()
        }
    }

    fun selectMasonSlug(slug: String) {
        _selectedSlug.value = slug
    }

    fun clearFeedback() {
        _enquiryFeedback.value = null
    }

    fun submitEnquiry(
        masonId: Long,
        customerName: String,
        customerPhone: String,
        location: String,
        workType: String,
        approxArea: String,
        message: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            repository.submitCustomerEnquiry(
                masonId = masonId,
                customerName = customerName,
                customerPhone = customerPhone,
                location = location,
                workType = workType,
                approxArea = approxArea,
                message = message
            ).onSuccess {
                _enquiryFeedback.value = "आपकी पूछताछ मिस्त्री जी को भेज दी गई है! (Enquiry sent!)"
                onSuccess()
            }.onFailure {
                _enquiryFeedback.value = it.message ?: "Error sending enquiry"
            }
        }
    }
}
