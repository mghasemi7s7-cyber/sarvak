package ir.sarvak.app.data.contacts

import android.content.Context
import android.provider.ContactsContract
import ir.sarvak.app.util.PhoneUtils

data class DeviceContact(
    val name: String,
    val phone: String,
    val phoneNormalized: String
)

object PhoneContactsReader {

    fun readPhoneContacts(context: Context): List<DeviceContact> {
        val result = linkedMapOf<String, DeviceContact>()
        val projection = arrayOf(
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
            ContactsContract.CommonDataKinds.Phone.NUMBER
        )
        context.contentResolver.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            projection,
            null,
            null,
            "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} ASC"
        )?.use { cursor ->
            val nameIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
            val numIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
            while (cursor.moveToNext()) {
                val name = if (nameIdx >= 0) cursor.getString(nameIdx)?.trim().orEmpty() else ""
                val rawNum = if (numIdx >= 0) cursor.getString(numIdx)?.trim().orEmpty() else ""
                if (rawNum.isEmpty()) continue
                val norm = PhoneUtils.normalizePhone(rawNum)
                if (norm.length < 4) continue
                if (!result.containsKey(norm)) {
                    result[norm] = DeviceContact(
                        name = name.ifEmpty { rawNum },
                        phone = rawNum,
                        phoneNormalized = norm
                    )
                }
            }
        }
        return result.values.toList()
    }
}
