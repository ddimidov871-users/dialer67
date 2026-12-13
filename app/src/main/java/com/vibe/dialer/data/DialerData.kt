package com.vibe.dialer.data

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.CallLog
import android.provider.ContactsContract
import android.telecom.PhoneAccountHandle
import android.telecom.TelecomManager
import android.telephony.SubscriptionManager
import android.telephony.TelephonyManager
import androidx.core.content.ContextCompat
import com.google.i18n.phonenumbers.PhoneNumberUtil
import java.util.Locale

object Perms {
    val ALL = arrayOf(
        Manifest.permission.READ_CONTACTS,
        Manifest.permission.READ_CALL_LOG,
        Manifest.permission.CALL_PHONE,
        Manifest.permission.READ_PHONE_STATE,
    )

    fun has(ctx: Context, p: String) =
        ContextCompat.checkSelfPermission(ctx, p) == PackageManager.PERMISSION_GRANTED

    fun allGranted(ctx: Context) = ALL.all { has(ctx, it) }
}

fun flagEmoji(iso: String): String {
    val u = iso.uppercase()
    if (u.length != 2 || !u.all { it in 'A'..'Z' }) return "🌐"
    val a = Character.toChars(0x1F1E6 + (u[0] - 'A'))
    val b = Character.toChars(0x1F1E6 + (u[1] - 'A'))
    return String(a) + String(b)
}

object PhoneRegion {
    private val util: PhoneNumberUtil.getInstance()

    fun countryName(iso: String): String =
        Locale.Builder().setRegion(iso).build().getDisplayCountry(Locale.getDefault())

    fun regionsFor(input: String, home: String): List<String> {
        val raw = input.trim()
        if (raw.isEmpty()) return emptyList()

        if (!raw.startsWith("+")) {
            val region = regionOf(raw, home)
            return listOf(region ?: home)
        }

        val digits = raw.drop(1).filter { it.isDigit() }
        for (len in 1..3) {
            if (digits.length < len) break
            val cc = digits.substring(0, len).toInt()
            val regs: List<String> = util.getRegionCodesForCountryCode(cc)
            if (regs.isEmpty() || regs[0] == "ZZ") continue

            val exact = regionOf(raw, home)
            if (exact != null) return listOf(exact)

            val main = util.getRegionCodeForCountryCode(cc)
            val ordered = listOf(main) + regs.filter { it != main }
            return if (ordered.size > 3) listOf(main) else ordered
        }
        return emptyList()
    }

    fun regionOf(number: String, home: String): String? {
        if (number.isBlank()) return null
        return try {
            val parsed = util.parse(number, home)
            if (util.isValidNumber(parsed)) util.getRegionCodeForNumber(parsed) else null
        } catch (e: Exception) {
            null
        }
    }

fun format(input: String, home: String): String {
        if (input.any { it == '*' || it == '#' }) return input
        return try {
            val parsed = util.parse(input, home)
            if (util.isValidNumber(parsed)) {
                util.format(parsed, PhoneNumberUtil.PhoneNumberFormat.INTERNATIONAL)
            } else {
                input
            }
        } catch (e: Exception) {
            input
        }
    }     

data class SimInfo(
    val subId: Int,
    val slot: Int,
    val name: String,
    val countryIso: String,
    val handle: PhoneAccountHandle?,
)

object SimRepo {
    @SuppressLint("MissingPermission")
    fun load(ctx: Context): List<SimInfo> {
        if (!Perms.has(ctx, Manifest.permission.READ_PHONE_STATE)) return emptyList()
        return try {
            val sm = ctx.getSystemService(SubscriptionManager::class.java)
            val tm = ctx.getSystemService(TelephonyManager::class.java)
            sm.activeSubscriptionInfoList.orEmpty().map { info ->
                val t = tm.createForSubscriptionId(info.subscriptionId)
                val iso = (info.countryIso ?: t.simCountryIso ?: "").uppercase()
                SimInfo(
                    subId = info.subscriptionId,
                    slot = info.simSlotIndex,
                    name = info.displayName?.toString().orEmpty(),
                    countryIso = iso,
                    handle = t.phoneAccountHandle,
                )
            }.sortedBy { it.slot }
        } catch (e: SecurityException) {
            emptyList()
        }
    }

    fun homeRegion(ctx: Context, sims: List<SimInfo>): String {
        sims.firstOrNull { it.countryIso.length == 2 }?.let { return it.countryIso }
        val tm = ctx.getSystemService(TelephonyManager::class.java)
        val iso = tm?.simCountryIso.orEmpty().uppercase()
        if (iso.length == 2) return iso
        return Locale.getDefault().country.ifBlank { "US" }
    }
}

object CallHelper {
    fun place(ctx: Context, number: String, sim: SimInfo?): Boolean {
        if (number.isBlank()) return false
        return try {
            val tm = ctx.getSystemService(TelecomManager::class.java)
            val extras = Bundle()
            sim?.handle?.let { extras.putParcelable(TelecomManager.EXTRA_PHONE_ACCOUNT_HANDLE, it) }
            @SuppressLint("MissingPermission")
            tm.placeCall(Uri.fromParts("tel", number, null), extras)
            true
        } catch (e: SecurityException) {
            false
        }
    }
}

data class CallEntry(
    val number: String,
    val name: String?,
    val type: Int,
    val date: Long,
)

object CallLogRepo {
    fun load(ctx: Context, limit: Int = 200): List<CallEntry> {
        if (!Perms.has(ctx, Manifest.permission.READ_CALL_LOG)) return emptyList()
        val out = ArrayList<CallEntry>()
        try {
            ctx.contentResolver.query(
                CallLog.Calls.CONTENT_URI,
                arrayOf(
                    CallLog.Calls.NUMBER,
                    CallLog.Calls.CACHED_NAME,
                    CallLog.Calls.TYPE,
                    CallLog.Calls.DATE,
                ),
                null, null, "${CallLog.Calls.DATE} DESC",
            )?.use { c ->
                while (c.moveToNext() && out.size < limit) {
                    out += CallEntry(
                        number = c.getString(0).orEmpty(),
                        name = c.getString(1),
                        type = c.getInt(2),
                        date = c.getLong(3),
                    )
                }
            }
        } catch (e: SecurityException) {
        }
        return out
    }
}

data class ContactEntry(val name: String, val number: String)

object ContactsRepo {
    fun load(ctx: Context): List<ContactEntry> {
        if (!Perms.has(ctx, Manifest.permission.READ_CONTACTS)) return emptyList()
        val out = ArrayList<ContactEntry>()
        try {
            ctx.contentResolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                arrayOf(
                    ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                    ContactsContract.CommonDataKinds.Phone.NUMBER,
                ),
                null, null,
                "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} COLLATE LOCALIZED ASC",
            )?.use { c ->
                while (c.moveToNext()) {
                    val n = c.getString(0).orEmpty()
                    val p = c.getString(1).orEmpty()
                    if (p.isNotBlank()) out += ContactEntry(n, p)
                }
            }
        } catch (e: SecurityException) {
        }
        return out.distinctBy { it.name + it.number.filter { ch -> ch.isDigit() } }
    }
} 
