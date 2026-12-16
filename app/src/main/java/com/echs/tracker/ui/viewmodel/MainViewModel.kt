package com.echs.tracker.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.echs.tracker.EchsApp
import com.echs.tracker.data.CaptchaSession
import com.echs.tracker.data.EchsPortalClient
import com.echs.tracker.data.EchsRepository
import com.echs.tracker.data.LiveClaimLookupResult
import com.echs.tracker.model.BeneficiaryProfile
import com.echs.tracker.model.ClaimCategory
import com.echs.tracker.model.ClaimFilter
import com.echs.tracker.model.ClaimStage
import com.echs.tracker.model.EchsClaim
import com.echs.tracker.ui.components.AppSheet
import com.echs.tracker.ui.components.SheetController
import com.echs.tracker.ui.theme.CuratedPalettes
import com.echs.tracker.ui.theme.SurfaceMode
import com.echs.tracker.ui.theme.ThemeConfig
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class EchsTab(val label: String) {
    CLAIMS("Claims"),
    SETTINGS("Settings")
}

sealed interface CaptchaTrackUiState {
    data object Idle : CaptchaTrackUiState
    data class LoadingCaptcha(val claimId: String, val serviceNo: String) : CaptchaTrackUiState
    data class AwaitingUserCaptcha(
        val claimId: String,
        val serviceNo: String,
        val session: CaptchaSession,
        val errorBanner: String? = null
    ) : CaptchaTrackUiState
    data class Submitting(
        val claimId: String,
        val serviceNo: String,
        val session: CaptchaSession
    ) : CaptchaTrackUiState
    data class Completed(
        val claim: EchsClaim,
        val result: LiveClaimLookupResult
    ) : CaptchaTrackUiState
    data class Failed(
        val claimId: String,
        val serviceNo: String,
        val message: String
    ) : CaptchaTrackUiState
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as EchsApp
    private val repo: EchsRepository = app.repository
    private val portalClient: EchsPortalClient = app.portalClient

    val themeConfig: StateFlow<ThemeConfig> = repo.themeConfig
    val profile: StateFlow<BeneficiaryProfile> = repo.profile
    val claims: StateFlow<List<EchsClaim>> = repo.claims

    val sheetController = SheetController()

    private val _activeTab = MutableStateFlow(EchsTab.CLAIMS)
    val activeTab: StateFlow<EchsTab> = _activeTab.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _claimFilter = MutableStateFlow(ClaimFilter.ALL)
    val claimFilter: StateFlow<ClaimFilter> = _claimFilter.asStateFlow()

    private val _claimIdInput = MutableStateFlow("")
    val claimIdInput: StateFlow<String> = _claimIdInput.asStateFlow()

    private val _selectedProcessClaimId = MutableStateFlow<String?>(null)
    val selectedProcessClaimId: StateFlow<String?> = _selectedProcessClaimId.asStateFlow()

    private val _captchaTrackState = MutableStateFlow<CaptchaTrackUiState>(CaptchaTrackUiState.Idle)
    val captchaTrackState: StateFlow<CaptchaTrackUiState> = _captchaTrackState.asStateFlow()

    private val _toastMessages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toastMessages: SharedFlow<String> = _toastMessages.asSharedFlow()

    fun selectTab(tab: EchsTab) {
        _selectedProcessClaimId.value = null
        _activeTab.value = tab
    }

    fun openProcessDetail(claim: EchsClaim) {
        _selectedProcessClaimId.value = claim.id
    }

    fun closeProcessDetail() {
        _selectedProcessClaimId.value = null
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateClaimFilter(filter: ClaimFilter) {
        _claimFilter.value = filter
    }

    fun updateClaimIdInput(input: String) {
        _claimIdInput.value = input.filter { it.isLetterOrDigit() || it == '-' }.take(24)
    }

    fun saveAndTrackFromInput() {
        val cleanId = _claimIdInput.value.trim()
        if (cleanId.isBlank()) {
            sheetController.show(AppSheet.AddClaim)
            return
        }
        val serviceNo = profile.value.serviceNumber
        val saved = repo.addOrGetClaim(cleanId, serviceNo)
        _claimIdInput.value = ""
        startLiveTrack(saved)
    }

    fun addClaim(
        claimId: String,
        patientName: String,
        relation: String,
        category: ClaimCategory,
        claimedAmount: String,
        submittedDate: String,
        trackNow: Boolean
    ) {
        val cleanId = claimId.trim()
        if (cleanId.isBlank()) {
            _toastMessages.tryEmit("Enter a Claim ID")
            return
        }
        val saved = repo.addOrGetClaim(
            claimId = cleanId,
            serviceNumber = profile.value.serviceNumber,
            patientName = patientName,
            relation = relation,
            category = category,
            claimedAmount = claimedAmount,
            submittedDate = submittedDate
        )
        _toastMessages.tryEmit("Saved Claim #$cleanId")
        if (trackNow) {
            startLiveTrack(saved)
        }
    }

    fun updateClaimManual(
        claimId: String,
        patientName: String,
        relation: String,
        category: ClaimCategory,
        stage: ClaimStage,
        statusNote: String,
        claimedAmount: String,
        approvedAmount: String,
        submittedDate: String,
        settledDate: String
    ) {
        val updated = repo.updateClaimManual(
            claimId = claimId,
            patientName = patientName,
            relation = relation,
            category = category,
            stage = stage,
            statusNote = statusNote,
            claimedAmount = claimedAmount,
            approvedAmount = approvedAmount,
            submittedDate = submittedDate,
            settledDate = settledDate
        )
        if (updated != null) {
            _toastMessages.tryEmit("Updated Claim #${updated.claimId}")
        }
    }

    fun startLiveTrack(claim: EchsClaim) {
        val serviceNo = claim.serviceNumber.ifBlank { profile.value.serviceNumber }
        sheetController.show(AppSheet.CaptchaTrack(claim.claimId, serviceNo))
        loadCaptchaFor(claim.claimId, serviceNo)
    }

    fun loadCaptchaFor(claimId: String, serviceNo: String) {
        viewModelScope.launch {
            _captchaTrackState.value = CaptchaTrackUiState.LoadingCaptcha(claimId, serviceNo)
            portalClient.startSessionAndLoadCaptcha()
                .onSuccess { session ->
                    _captchaTrackState.value = CaptchaTrackUiState.AwaitingUserCaptcha(
                        claimId = claimId,
                        serviceNo = serviceNo,
                        session = session
                    )
                }
                .onFailure { err ->
                    _captchaTrackState.value = CaptchaTrackUiState.Failed(
                        claimId = claimId,
                        serviceNo = serviceNo,
                        message = err.message ?: "Unable to reach echsbpa.utiitsl.com"
                    )
                }
        }
    }

    fun refreshCaptcha() {
        val state = _captchaTrackState.value
        val (claimId, serviceNo, session) = when (state) {
            is CaptchaTrackUiState.AwaitingUserCaptcha -> Triple(state.claimId, state.serviceNo, state.session)
            is CaptchaTrackUiState.Failed -> {
                loadCaptchaFor(state.claimId, state.serviceNo)
                return
            }
            else -> return
        }
        viewModelScope.launch {
            _captchaTrackState.value = CaptchaTrackUiState.LoadingCaptcha(claimId, serviceNo)
            portalClient.refreshCaptcha(session)
                .onSuccess { next ->
                    _captchaTrackState.value = CaptchaTrackUiState.AwaitingUserCaptcha(claimId, serviceNo, next)
                }
                .onFailure {
                    loadCaptchaFor(claimId, serviceNo)
                }
        }
    }

    fun submitUserCaptcha(captchaText: String) {
        val current = _captchaTrackState.value as? CaptchaTrackUiState.AwaitingUserCaptcha ?: return
        val cleanCaptcha = captchaText.trim()
        if (cleanCaptcha.isBlank()) {
            _captchaTrackState.value = current.copy(errorBanner = "Enter the CAPTCHA characters shown above.")
            return
        }
        viewModelScope.launch {
            _captchaTrackState.value = CaptchaTrackUiState.Submitting(current.claimId, current.serviceNo, current.session)
            portalClient.submitClaimStatusQuery(
                session = current.session,
                serviceNo = current.serviceNo,
                claimId = current.claimId,
                userEnteredCaptcha = cleanCaptcha
            ).onSuccess { result ->
                val updatedClaim = repo.applyLiveLookupResult(current.claimId, result)
                _captchaTrackState.value = CaptchaTrackUiState.Completed(updatedClaim, result)
                _toastMessages.tryEmit("Updated Claim #${updatedClaim.claimId}: ${result.stageLabel}")
            }.onFailure { err ->
                val msg = err.message ?: "Query failed. Try a new CAPTCHA."
                portalClient.refreshCaptcha(current.session)
                    .onSuccess { nextSession ->
                        _captchaTrackState.value = CaptchaTrackUiState.AwaitingUserCaptcha(
                            claimId = current.claimId,
                            serviceNo = current.serviceNo,
                            session = nextSession,
                            errorBanner = msg
                        )
                    }
                    .onFailure {
                        _captchaTrackState.value = CaptchaTrackUiState.Failed(
                            claimId = current.claimId,
                            serviceNo = current.serviceNo,
                            message = msg
                        )
                    }
            }
        }
    }

    fun clearCaptchaState() {
        _captchaTrackState.value = CaptchaTrackUiState.Idle
    }

    fun deleteClaim(claim: EchsClaim) {
        if (_selectedProcessClaimId.value == claim.id) {
            _selectedProcessClaimId.value = null
        }
        repo.deleteClaim(claim.id)
        _toastMessages.tryEmit("Removed Claim #${claim.claimId}")
    }

    fun saveServiceNumber(serviceNo: String) {
        repo.saveServiceNumber(serviceNo)
        _toastMessages.tryEmit("Default Service Number saved: ${profile.value.serviceNumber}")
    }

    fun clearAllClaims() {
        repo.clearAllClaims()
        _toastMessages.tryEmit("Cleared all saved claims")
    }

    fun exportClaimsJson(): String = repo.exportClaimsJson()

    fun showToast(message: String) {
        _toastMessages.tryEmit(message)
    }

    fun cycleNextPalette() {
        val list = CuratedPalettes.all
        val currentIdx = list.indexOfFirst { it.id == themeConfig.value.paletteId }.coerceAtLeast(0)
        val next = list[(currentIdx + 1) % list.size]
        repo.setDynamicColor(false)
        repo.setPalette(next.id)
        _toastMessages.tryEmit("Palette: ${next.name}")
    }

    // Theme & Navigation (live switching without Activity restart)
    fun setSurfaceMode(mode: SurfaceMode) = repo.setSurfaceMode(mode)
    fun setSeedPalette(paletteId: String) = repo.setPalette(paletteId)
    fun setDynamicColor(enabled: Boolean) = repo.setDynamicColor(enabled)
    fun setUseShortNavBar(enabled: Boolean) = repo.setUseShortNavBar(enabled)
    fun setUseMulticolorCards(enabled: Boolean) = repo.setUseMulticolorCards(enabled)
}
