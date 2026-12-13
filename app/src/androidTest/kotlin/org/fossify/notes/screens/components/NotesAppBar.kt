package org.fossify.notes.screens.components

import androidx.test.espresso.Espresso.openActionBarOverflowOrOptionsMenu
import androidx.test.platform.app.InstrumentationRegistry
import io.github.kakaocup.kakao.common.views.KView
import org.fossify.notes.R

object NotesAppBar {
    val newNoteAction = KView {
        withId(R.id.new_note)
    }

    val openNoteAction = KView {
        withId(R.id.open_note)
    }

    fun openMenu() {
        openActionBarOverflowOrOptionsMenu(
            InstrumentationRegistry.getInstrumentation().targetContext
        )
    }
    val renameNoteAction = KView {
        withText(R.string.rename_note)   // поиск по тексту, тк внутри меню (три точки)
    }
}
