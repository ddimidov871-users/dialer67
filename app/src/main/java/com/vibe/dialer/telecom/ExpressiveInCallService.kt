package com.vibe.dialer.telecom

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.telecom.Call
import android.telecom.InCallService
import android.telecom.VideoProfile
import androidx.core.app.NotificationCompat
import com.vibe.dialer.InCallActivity
import com.vibe.dialer.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * System-bound call controller. Android binds this service only when the app
 * has been selected as the default dialer / in-call UI provider.
 */
class ExpressiveInCallService : InCallService() {
    override fun onCallAdded(call: Call) {
        super.onCallAdded(call)
        activeService = this
        activeCall = call
        publish(call)
        call.registerCallback(callback)
        showCallNotification(call)
        val intent = Intent(this, InCallActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        try { startActivity(intent) } catch (_: Exception) { /* notification remains available */ }
    }

    override fun onCallRemoved(call: Call) {
        call.unregisterCallback(callback)
        if (activeCall === call) {
            activeCall = null
            _call.value = CallUiState()
            cancelCallNotification()
        }
        if (activeCall == null) activeService = null
        super.onCallRemoved(call)
    }

    private val callback = object : Call.Callback() {
        override fun onStateChanged(call: Call, state: Int) = publish(call)
        override fun onDetailsChanged(call: Call, details: Call.Details) = publish(call)
        override fun onParentChanged(call: Call, parent: Call?) = publish(call)
    }

    private fun publish(call: Call) {
        val details = call.details
        val number = details.handle?.schemeSpecificPart.orEmpty()
        _call.value = CallUiState(
            visible = true,
            number = number,
            state = call.state,
            incoming = call.state == Call.STATE_RINGING,
            canHold = call.details.can(Call.Details.CAPABILITY_HOLD),
            held = call.state == Call.STATE_HOLDING,
            muted = activeService?.isMuted ?: false,
            speaker = activeService?.audioState?.route == android.telecom.CallAudioState.ROUTE_SPEAKER
        )
        showCallNotification(call)
    }

    private fun showCallNotification(call: Call) {
        val nm = getSystemService(NotificationManager::class.java)
        val channelId = "expressive_calls"
        if (Build.VERSION.SDK_INT >= 26) {
            nm.createNotificationChannel(NotificationChannel(channelId, "Звонки", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "Уведомления о входящих и текущих звонках"
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            })
        }
        val open = PendingIntent.getActivity(
            this, 20, Intent(this, InCallActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val title = call.details.handle?.schemeSpecificPart ?: "Неизвестный номер"
        val builder = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(if (call.state == Call.STATE_RINGING) "Входящий звонок" else "Текущий звонок")
            .setContentText(title)
            .setCategory(NotificationCompat.CATEGORY_CALL)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setOngoing(call.state != Call.STATE_DISCONNECTED)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setContentIntent(open)
        if (Build.VERSION.SDK_INT >= 31) {
            builder.setStyle(NotificationCompat.CallStyle.forCall(
                androidx.core.app.Person.Builder().setName(title).build(),
                actionPendingIntent("Отклонить", 22, ACTION_REJECT),
                actionPendingIntent("Ответить", 21, ACTION_ANSWER)
            ))
        }
        nm.notify(NOTIFICATION_ID, builder.build())
    }

    private fun actionPendingIntent(label: String, request: Int, action: String): PendingIntent {
        val i = Intent(this, CallActionReceiver::class.java).setAction(action)
        return PendingIntent.getBroadcast(this, request, i, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    }

    private fun cancelCallNotification() {
        getSystemService(NotificationManager::class.java).cancel(NOTIFICATION_ID)
    }

    companion object {
        const val NOTIFICATION_ID = 601
        const val ACTION_ANSWER = "com.vibe.dialer.ANSWER"
        const val ACTION_REJECT = "com.vibe.dialer.REJECT"
        private val _call = MutableStateFlow(CallUiState())
        val call = _call.asStateFlow()
        @Volatile private var activeCall: Call? = null
        @Volatile private var activeService: ExpressiveInCallService? = null

        fun answer() { activeCall?.answer(VideoProfile.STATE_AUDIO_ONLY) }
        fun reject() { activeCall?.reject(false, null) }
        fun disconnect() { activeCall?.disconnect() }
        fun hold() {
            val c = activeCall ?: return
            if (c.state == Call.STATE_HOLDING) c.unhold() else c.hold()
        }
        fun setMuted(value: Boolean) { activeService?.setMuted(value); activeCall?.let { activeService?.publishFromAction(it) } }
        fun setSpeaker(value: Boolean) {
            val s = activeService ?: return
            s.setAudioRoute(if (value) android.telecom.CallAudioState.ROUTE_SPEAKER else android.telecom.CallAudioState.ROUTE_EARPIECE)
            activeCall?.let { s.publishFromAction(it) }
        }
        private fun ExpressiveInCallService.publishFromAction(call: Call) = publish(call)
    }
}

data class CallUiState(
    val visible: Boolean = false,
    val number: String = "",
    val state: Int = Call.STATE_DISCONNECTED,
    val incoming: Boolean = false,
    val canHold: Boolean = false,
    val held: Boolean = false,
    val muted: Boolean = false,
    val speaker: Boolean = false
) 
