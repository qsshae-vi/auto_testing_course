package org.fossify.notes.screens

import com.kaspersky.kaspresso.screens.KScreen
import io.github.kakaocup.kakao.common.views.KView
import io.github.kakaocup.kakao.text.KButton
import io.github.kakaocup.kakao.text.KTextView
import org.fossify.notes.R

object OpenNoteDialogScreen : KScreen<OpenNoteDialogScreen>() {

    override val layoutId: Int? = R.layout.dialog_open_note
    override val viewClass: Class<*>? = null

    val notesList = KView {
        withId(R.id.dialog_open_note_list)
    }

    // поиск заметки по названию
    fun noteWithTitle(title: String) = KTextView {
        withId(R.id.open_note_item_title)
        withText(title)
    }

    val cancelButton = KButton {
        withId(android.R.id.button2)
    }

    val newNoteFab = KButton {
        withId(R.id.new_note_fab)
    }
}
