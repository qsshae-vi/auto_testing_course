package org.fossify.notes.screens

import com.kaspersky.kaspresso.screens.KScreen
import io.github.kakaocup.kakao.edit.KEditText
import io.github.kakaocup.kakao.common.views.KView
import io.github.kakaocup.kakao.text.KButton
import org.fossify.notes.R

object NewNoteDialogScreen : KScreen<NewNoteDialogScreen>() {

    override val layoutId: Int? = R.layout.dialog_new_note
    override val viewClass: Class<*>? = null

    val titleField = KEditText {
        withId(R.id.locked_note_title)
    }

    // тип "Текстовая заметка" (еще есть Чеклист - в этой работе не проверяется)
    val textNoteType = KView {
        withId(R.id.type_text_note)
    }

    val confirmButton = KButton {
        withId(android.R.id.button1)
    }

    val cancelButton = KButton {
        withId(android.R.id.button2)
    }
}
