package ir.sarvak.app.util

import ir.sarvak.app.data.model.NoteWithMeta

/** بخش یادداشت‌ها فقط برای خود کاربر است؛ نوشته‌های هر فرد در صفحه‌ی همان فرد می‌مانند. */
object NoteScope {
    const val STANDALONE = "standalone-notes"
    private val OWN = setOf("", STANDALONE, "apple-notes-import", "google-keep-import")

    fun isOwn(contactUuid: String): Boolean = contactUuid in OWN

    /** «یادداشت‌های اپل» و «گوگل کیپ» آدم نیستند؛ یادداشت‌هایشان در بخش یادداشت‌هاست. */
    fun isPerson(contactUuid: String): Boolean = contactUuid !in OWN

    /** نوشته‌ای که فردش دیگر وجود ندارد هم اینجا می‌ماند تا گم نشود. */
    fun isOwn(note: NoteWithMeta): Boolean = isOwn(note.entry.contactUuid) || note.contactName.isBlank()

    /** متن‌های باز هر فرد، تا جست‌وجوی «آدم‌ها» داخلشان هم بگردد. */
    fun searchTexts(notes: List<NoteWithMeta>): Map<String, String> =
        notes.filter { !isOwn(it) && !it.entry.isLocked }.groupBy({ it.entry.contactUuid }, { "${it.entry.title}\n${it.entry.content}" })
            .mapValues { it.value.joinToString("\n").lowercase() }
}
