package org.fossify.notes.utils

import java.util.UUID

object TestData {

    fun uniqueNoteTitle(): String {
        return "Autotest_${UUID.randomUUID()}"
    }
}
