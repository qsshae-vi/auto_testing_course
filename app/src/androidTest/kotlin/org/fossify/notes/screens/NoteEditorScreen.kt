package org.fossify.notes.screens

import androidx.test.espresso.matcher.ViewMatchers.hasFocus
import com.kaspersky.kaspresso.screens.KScreen
import io.github.kakaocup.kakao.edit.KEditText
import org.fossify.notes.R
import org.fossify.notes.activities.MainActivity

object NoteEditorScreen : KScreen<NoteEditorScreen>() {

    override val layoutId: Int? = null
    override val viewClass: Class<*>? = MainActivity::class.java

    val noteText = KEditText {
        withId(R.id.text_note_view)
        withMatcher(hasFocus())
    }
}
