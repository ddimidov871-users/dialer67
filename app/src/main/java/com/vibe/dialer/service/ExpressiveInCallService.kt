package com.vibe.dialer.data

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.provider.CallLog
import android.provider.ContactsContract
import android.telephony.PhoneNumberUtils
import androidx.core.content.ContextCompat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ContactItem(
    val id: String,
    val name: String,
    val number: String,
    val isFavorite: Boolean = false
)

enum class CallDirection {
    INCOMING, OUTGOING, MISSED
}

data class CallLogItem(
    val id: String,
    val name: String,
    val number: String,
    val time: String,
    val direction: CallDirection
)

object PhoneRepository {

    fun formatPhoneNumber(raw: String): String {
        if (raw.isBlank()) return ""
        return PhoneNumberUtils.formatNumber(raw, Locale.getDefault().country) ?: raw
    }

    fun loadContacts(context: Context): List<ContactItem> {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            return emptyList()
        }

        val list = mutableListOf<ContactItem>()
        val seen = mutableSetOf<String>()
        val projection = arrayOf(
            ContactsContract.CommonDataKinds.Phone.CONTACT_ID,
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
            ContactsContract.CommonDataKinds.Phone.NUMBER,
            ContactsContract.CommonDataKinds.Phone.STARRED
        )

        context.contentResolver.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            projection,
            null,
            null,
            "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} ASC"
        )?.use { cursor ->
            val idIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.CONTACT_ID)
            val nameIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
            val numIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
            val starIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.STARRED)

            while (cursor.moveToNext()) {
                val id = if (idIdx >= 0) cursor.getString(idIdx) ?: "" else ""
                val name = if (nameIdx >= 0) cursor.getString(nameIdx) ?: "Без имени" else "Без имени"
                val number = if (numIdx >= 0) cursor.getString(numIdx) ?: "" else ""
                val starred = if (starIdx >= 0) cursor.getInt(starIdx) == 1 else false
                val key = "$name|$number"
                if (number.isNotBlank() && seen.add(key)) {
                    list.add(ContactItem(id, name, number, starred))
                }
            }
        }
        return list
    }

    fun loadCallLogs(context: Context): List<CallLogItem> {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CALL_LOG)
            != PackageManager.PERMISSION_GRANTED
        ) {
            return emptyList()
        }

        val list = mutableListOf<CallLogItem>()
        val projection = arrayOf(
            CallLog.Calls._ID,
            CallLog.Calls.CACHED_NAME,
            CallLog.Calls.NUMBER,
            CallLog.Calls.DATE,
            CallLog.Calls.TYPE
        )
        val formatter = SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault())

        context.contentResolver.query(
            CallLog.Calls.CONTENT_URI,
            projection,
            null,
            null,
            "${CallLog.Calls.DATE} DESC"
        )?.use { cursor ->
            val idIdx = cursor.getColumnIndex(CallLog.Calls._ID)
            val nameIdx = cursor.getColumnIndex(CallLog.Calls.CACHED_NAME)
            val numIdx = cursor.getColumnIndex(CallLog.Calls.NUMBER)
            val dateIdx = cursor.getColumnIndex(CallLog.Calls.DATE)
            val typeIdx = cursor.getColumnIndex(CallLog.Calls.TYPE)

            var count = 0
            while (cursor.moveToNext() && count < 100) {
                val id = if (idIdx >= 0) cursor.getString(idIdx) ?: "$count" else "$count"
                val number = if (numIdx >= 0) cursor.getString(numIdx) ?: "" else ""
                val cachedName = if (nameIdx >= 0) cursor.getString(nameIdx) else null
                val name = cachedName?.takeIf { it.isNotBlank() } ?: number.ifBlank { "Неизвестный" }
                val dateMillis = if (dateIdx >= 0) cursor.getLong(dateIdx) else 0L
                val type = if (typeIdx >= 0) cursor.getInt(typeIdx) else CallLog.Calls.OUTGOING_TYPE

                val direction = when (type) {
                    CallLog.Calls.INCOMING_TYPE -> CallDirection.INCOMING
                    CallLog.Calls.MISSED_TYPE, CallLog.Calls.REJECTED_TYPE -> CallDirection.MISSED
                    else -> CallDirection.OUTGOING
                }

                list.add(
                    CallLogItem(
                        id = id,
                        name = name,
                        number = number,
                        time = formatter.format(Date(dateMillis)),
                        direction = direction
                    )
                )
                count++
            }
        }
        return list
    }
} 
