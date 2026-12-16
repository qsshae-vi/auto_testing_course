package org.fossify.notes.screens

import androidx.test.espresso.matcher.ViewMatchers.hasFocus
import com.kaspersky.kaspresso.screens.KScreen
import io.github.kakaocup.kakao.common.views.KView
import io.github.kakaocup.kakao.edit.KEditText
import org.fossify.notes.activities.MainActivity
import org.fossify.notes.R
import org.fossify.notes.screens.components.NotesAppBar

object NotesScreen : KScreen<NotesScreen>() {

    override val layoutId: Int? = R.layout.activity_main

    override val viewClass: Class<*>? = MainActivity::class.java

    val root = KView {
        withId(R.id.main_coordinator)
    }
    val appBar = NotesAppBar
}
