package com.vibe.dialer.data

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.provider.CallLog
import android.provider.ContactsContract
import androidx.core.content.ContextCompat

data class ContactItem(
    val id: String,
    val name: String,
    val number: String,
    val isFavorite: Boolean = false
)

enum class CallDirection {
    INCOMING, OUTGOING, MISSED
}

data class CallLogEntry(
    val id: String,
    val name: String?,
    val number: String,
    val direction: CallDirection,
    val dateFormatted: String
)

object DialerRepository {

    fun loadContacts(context: Context): List<ContactItem> {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            return emptyList()
        }
        val result = mutableListOf<ContactItem>()
        val seen = mutableSetOf<String>()
        val cursor = context.contentResolver.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            arrayOf(
                ContactsContract.CommonDataKinds.Phone.CONTACT_ID,
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                ContactsContract.CommonDataKinds.Phone.NUMBER,
                ContactsContract.CommonDataKinds.Phone.STARRED
            ),
            null,
            null,
            "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} ASC"
        )
        cursor?.use {
            val idIdx = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.CONTACT_ID)
            val nameIdx = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
            val numIdx = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
            val starIdx = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.STARRED)
            while (it.moveToNext()) {
                val id = it.getString(idIdx) ?: continue
                val name = it.getString(nameIdx) ?: "Без имени"
                val num = it.getString(numIdx) ?: continue
                val key = "$name|$num"
                if (seen.add(key)) {
                    result.add(
                        ContactItem(
                            id = id,
                            name = name,
                            number = num,
                            isFavorite = it.getInt(starIdx) == 1
                        )
                    )
                }
            }
        }
        return result
    }

    fun loadCallLogs(context: Context): List<CallLogEntry> {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CALL_LOG)
            != PackageManager.PERMISSION_GRANTED
        ) {
            return emptyList()
        }
        val result = mutableListOf<CallLogEntry>()
        val cursor = context.contentResolver.query(
            CallLog.Calls.CONTENT_URI,
            arrayOf(
                CallLog.Calls._ID,
                CallLog.Calls.CACHED_NAME,
                CallLog.Calls.NUMBER,
                CallLog.Calls.TYPE,
                CallLog.Calls.DATE
            ),
            null,
            null,
            "${CallLog.Calls.DATE} DESC"
        )
        val sdf = java.text.SimpleDateFormat("dd MMM, HH:mm", java.util.Locale.getDefault())
        cursor?.use {
            val idIdx = it.getColumnIndex(CallLog.Calls._ID)
            val nameIdx = it.getColumnIndex(CallLog.Calls.CACHED_NAME)
            val numIdx = it.getColumnIndex(CallLog.Calls.NUMBER)
            val typeIdx = it.getColumnIndex(CallLog.Calls.TYPE)
            val dateIdx = it.getColumnIndex(CallLog.Calls.DATE)
            var count = 0
            while (it.moveToNext() && count < 100) {
                val id = it.getString(idIdx) ?: continue
                val name = it.getString(nameIdx)
                val number = it.getString(numIdx) ?: "Скрытый номер"
                val type = it.getInt(typeIdx)
                val dateMillis = it.getLong(dateIdx)
                val direction = when (type) {
                    CallLog.Calls.INCOMING_TYPE -> CallDirection.INCOMING
                    CallLog.Calls.OUTGOING_TYPE -> CallDirection.OUTGOING
                    else -> CallDirection.MISSED
                }
                result.add(
                    CallLogEntry(
                        id = id,
                        name = name,
                        number = number,
                        direction = direction,
                        dateFormatted = sdf.format(java.util.Date(dateMillis))
                    )
                )
                count++
            }
        }
        return result
    }
}
