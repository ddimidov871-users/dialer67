package com.vibe.dialer.telecom

import android.content.Intent
import android.telecom.Call
import android.telecom.CallAudioState
import android.telecom.InCallService
import com.vibe.dialer.InCallActivity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object CallHolder {
    private val _calls = MutableStateFlow<List<Call>>(emptyList())
    val calls: StateFlow<List<Call>> = _calls.asStateFlow()

    private val _isMuted = MutableStateFlow(false)
    val isMuted: StateFlow<Boolean> = _isMuted.asStateFlow()

    private val _audioState = MutableStateFlow<CallAudioState?>(null)
    val audioState: StateFlow<CallAudioState?> = _audioState.asStateFlow()

    var service: ExpressiveInCallService? = null

    fun updateCalls(list: List<Call>) {
        _calls.value = list
    }

    fun updateAudioState(state: CallAudioState?) {
        _audioState.value = state
        _isMuted.value = state?.isMuted ?: false
    }

    fun forCall(call: Call?): Call? = call ?: _calls.value.firstOrNull()
}

class ExpressiveInCallService : InCallService() {

    private val callback = object : Call.Callback() {
        override fun onStateChanged(call: Call, state: Int) {
            CallHolder.updateCalls(calls.toList())
            if (calls.isEmpty()) {
                CallHolder.service = null
            }
        }
    }

    override fun onCallAdded(call: Call) {
        super.onCallAdded(call)
        CallHolder.service = this
        call.registerCallback(callback)
        CallHolder.updateCalls(calls.toList())
        val intent = Intent(this, InCallActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        startActivity(intent)
    }

    override fun onCallRemoved(call: Call) {
        super.onCallRemoved(call)
        call.unregisterCallback(callback)
        CallHolder.updateCalls(calls.toList())
        if (calls.isEmpty()) {
            CallHolder.service = null
        }
    }

    override fun onCallAudioStateChanged(audioState: CallAudioState?) {
        super.onCallAudioStateChanged(audioState)
        CallHolder.updateAudioState(audioState)
    }

    companion object {
        fun answer() {
            CallHolder.calls.value.firstOrNull()?.answer(0)
        }

        fun reject() {
            CallHolder.calls.value.firstOrNull()?.reject(false, null)
        }
    }
} 
