package com.example.kindred.presentation.chat

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kindred.domain.repository.ChatRepository
import com.example.kindred.domain.usecase.AnonIdentityGenerator
import com.example.kindred.domain.usecase.auth.GetCurrentUserId
import com.example.kindred.domain.usecase.hotspot.GetMemberProfile
import com.example.kindred.domain.usecase.hotspot.JoinHotspotUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch
import org.orbitmvi.orbit.ContainerHost
import org.orbitmvi.orbit.viewmodel.container
import javax.inject.Inject


@HiltViewModel
class ChatViewModel @Inject constructor(
    private val chatRepository: ChatRepository,
    private val anonIdentityGenerator: AnonIdentityGenerator,
    private val joinHotspotUseCase: JoinHotspotUseCase,
    private val getCurrentUserId: GetCurrentUserId,
    private val getMemberProfile: GetMemberProfile,
    savedStateHandle: SavedStateHandle
) : ContainerHost<ChatUiState, ChatSideEffect>, ViewModel() {

    override val container= container<ChatUiState, ChatSideEffect>(ChatUiState())
    private val hotspotId: String = checkNotNull(savedStateHandle["hotspotId"])
    private val messageLimit = MutableStateFlow(50L)
    private var typingJob: Job? = null
    private var isCurrentlyTyping = false


    init {
        intent {
            val uid = getCurrentUserId() ?: return@intent
            val existingProfileResult = getMemberProfile(hotspotId, uid)

            val profileToUse = if (existingProfileResult.isSuccess && existingProfileResult.getOrNull() != null) {
                existingProfileResult.getOrNull()!!
            } else {
                val newProfile = anonIdentityGenerator.generate()
                joinHotspotUseCase(hotspotId, newProfile)
                newProfile
            }
            reduce {
                state.copy(
                    hotspotId = hotspotId,
                    anonProfile = profileToUse
                )
            }
        }

        observeMessages()
        observeTypingMembers()
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun observeMessages()=intent{
        messageLimit
            .flatMapLatest { limit ->
                chatRepository.observeMessages(hotspotId, limit)
            }
            .catch { e ->
                postSideEffect(ChatSideEffect.ShowError(e.message ?: "Failed to load messages"))
            }
            .collect { newMessages ->
                reduce {
                    state.copy(messages = newMessages)
                }
                postSideEffect(ChatSideEffect.ScrollToBottom)
            }
    }

    fun onMessageChanged(text: String) = intent {
        reduce { state.copy(currentMessage = text) }

        val uid = getCurrentUserId() ?: return@intent

        if (text.isNotBlank()) {
            if (!isCurrentlyTyping) {
                isCurrentlyTyping = true
                chatRepository.updateTypingStatus(hotspotId, uid, true)
            }

            typingJob?.cancel()
            typingJob = viewModelScope.launch {
                kotlinx.coroutines.delay(2000)
                isCurrentlyTyping = false
                chatRepository.updateTypingStatus(hotspotId, uid, false)
            }
        }  else {
            typingJob?.cancel()
            if (isCurrentlyTyping) {
                isCurrentlyTyping = false
                chatRepository.updateTypingStatus(hotspotId, uid, false)
            }
        }
    }

    private fun observeTypingMembers() = intent {
        chatRepository.observeTypingMembers(hotspotId)
            .collect { typists ->
                val currentName = state.anonProfile?.displayName
                val otherTypists = typists.filter { it != currentName }

                reduce {
                    state.copy(typingMembers = otherTypists)
                }
            }
    }

    fun sendMessage()=intent{
        val text = state.currentMessage
        if (text.isBlank()) return@intent
        reduce { state.copy(isSending = true) }

        try {
            val currentProfile = state.anonProfile 
            if (currentProfile != null) {
                chatRepository.sendMessage(hotspotId, text, currentProfile)
                reduce { state.copy(currentMessage = "", isSending = false) }
                typingJob?.cancel()

                if (isCurrentlyTyping ) {
                    isCurrentlyTyping = false
                    val uid = getCurrentUserId()
                    if (uid != null)
                        chatRepository.updateTypingStatus(hotspotId, uid, false)
                }
                postSideEffect(ChatSideEffect.ScrollToBottom)
            } else {
                reduce { state.copy(isSending = false) }
                postSideEffect(ChatSideEffect.ShowError("Profile not loaded yet. Try again in a moment."))
            }

        }catch (e: Exception) {
            reduce { state.copy(isSending = false) }
            postSideEffect(ChatSideEffect.ShowError(e.message ?: "Failed to send"))
        }
    }

    fun sendImage(imageBytes: ByteArray)=intent{
        reduce { state.copy(isSending = true) }

        try{
            val currentProfile = state.anonProfile
            if (currentProfile != null) {
                chatRepository.sendImage(hotspotId, imageBytes, currentProfile)

                reduce { state.copy(isSending = false) }
                postSideEffect(ChatSideEffect.ScrollToBottom)
            }else {
                reduce { state.copy(isSending = false) }
                postSideEffect(ChatSideEffect.ShowError("Profile not loaded yet."))
            }
        }catch(e: Exception){
            reduce { state.copy(isSending = false) }
            postSideEffect(ChatSideEffect.ShowError(e.message ?: "Failed to upload image"))
        }
    }

    fun loadMore() = intent {
        messageLimit.value += 50L
    }
}