package ir.sarvak.app.data.repo

import ir.sarvak.app.data.model.ContactEntity
import ir.sarvak.app.data.model.EntryEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class SyncMergeTest {
    private val local = EntryEntity(
        uuid = "e1", contactUuid = "c1", content = "متن", reminderAt = 5_000L, priority = 3,
        repeatRule = "weekly", subtasksJson = "[1]", mediaUuid = "m1", mediaLocalPath = "/a.jpg",
        mediaUploaded = false, updatedAt = 100L, needsSync = false
    )
    private val bare = EntryEntity(uuid = "e1", contactUuid = "c1", content = "متن", mediaUuid = "m1", updatedAt = 100L)

    @Test
    fun serverWithoutActionFieldsKeepsLocalOnes() {
        val merged = SyncMerge.entry(local, bare, remoteHasActionFields = false)!!
        assertEquals(5_000L, merged.reminderAt)
        assertEquals(3, merged.priority)
        assertEquals("weekly", merged.repeatRule)
        assertEquals("[1]", merged.subtasksJson)
    }

    @Test
    fun serverWithActionFieldsCanClearThem() {
        val merged = SyncMerge.entry(local, bare, remoteHasActionFields = true)!!
        assertNull(merged.reminderAt)
        assertNull(merged.subtasksJson)
    }

    @Test
    fun failedMediaUploadStaysPending() {
        val merged = SyncMerge.entry(local, bare, remoteHasActionFields = true)!!
        assertFalse(merged.mediaUploaded)
        assertEquals("/a.jpg", merged.mediaLocalPath)
    }

    @Test
    fun newerUnsentLocalEditWins() {
        assertNull(SyncMerge.entry(local.copy(needsSync = true, updatedAt = 200L), bare, true))
    }

    @Test
    fun contactCategoryAndPhotoSurvive() {
        val mine = ContactEntity(uuid = "c1", name = "الف", category = "employee", avatarUri = "content://p", needsSync = false)
        val merged = SyncMerge.contact(mine, ContactEntity(uuid = "c1", name = "الف"), remoteHasCategory = false)!!
        assertEquals("employee", merged.category)
        assertEquals("content://p", merged.avatarUri)
    }
}
