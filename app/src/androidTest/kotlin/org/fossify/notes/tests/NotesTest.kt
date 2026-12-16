package org.fossify.notes.tests

import android.view.accessibility.AccessibilityEvent
import org.fossify.notes.screens.NotesScreen
import androidx.test.ext.junit.rules.activityScenarioRule
import androidx.test.platform.app.InstrumentationRegistry
import com.kaspersky.kaspresso.testcases.api.testcase.TestCase
import io.qameta.allure.kotlin.Description
import org.junit.Assert.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.fossify.notes.R
import org.fossify.notes.activities.MainActivity
import org.fossify.notes.databases.NotesDatabase
import org.fossify.notes.screens.NewNoteDialogScreen
import org.fossify.notes.screens.NoteEditorScreen
import org.fossify.notes.screens.OpenNoteDialogScreen
import org.fossify.notes.screens.RenameNoteTitleDialogScreen
import org.fossify.notes.utils.TestData
import org.junit.Rule
import org.junit.Test


class NotesTest : TestCase() {  // доступ к фреймворку Kaspresso через наследование

    @get:Rule   // activity должно быть установлено до выполнения тестов
    val activityRule = activityScenarioRule<MainActivity>()

    // предусловие для тестов, где само по себе создание заметки НЕ проверяется
    private fun createTextNote(title: String) {
        NotesScreen {
            appBar.newNoteAction.click()
        }
        NewNoteDialogScreen {
            titleField.replaceText(title)
            textNoteType.click()
            confirmButton.click()
        }
        NoteEditorScreen {
            noteText.isDisplayed()
        }
        testLogger.i("Заметка создана: $title")
    }

    // удаление заметок, если существуют
    private fun deleteTestNoteIfExists(title: String) {

        // контекст для обращения к базе данных
        val context = InstrumentationRegistry.getInstrumentation().targetContext

        runBlocking(Dispatchers.IO) {
            val dao = NotesDatabase.getInstance(context) // получаем синглтон БД
                .NotesDao()
            val noteId = dao.getNoteIdWithTitle(title) ?: run {
                testLogger.i("Заметка отсутствует в БД: $title")
                return@runBlocking  // если ничего не найдено - досрочно выходим
            }
            val note = dao.getNoteWithId(noteId) ?: run {
                testLogger.i("Заметка с ID $noteId не найдена")
                return@runBlocking
            }
            dao.deleteNote(note)
            check(dao.getNoteIdWithTitle(title) == null) {
                "Не удалось удалить тестовую заметку: $title"
            }

            testLogger.i("Тестовая заметка успешно удалена: $title")
        }
    }

    @Test
    fun shouldOpenNotesScreen() {
        run {
            step("Проверить открытие главного экрана") {
                NotesScreen {
                    appBar.newNoteAction.isDisplayed()
                }
                testLogger.i("Главный экран Notes открыт")
                device.screenshots.take("notes_main_screen")
            }
        }
    }

    @Test
    @Description("Проверка открытия редактора текстовой заметки через кнопку создания в AppBar")
    fun shouldOpenNoteEditorFromAppBar() {
        val noteTitle = TestData.uniqueNoteTitle()

        before {
        }.after {
            deleteTestNoteIfExists(noteTitle)
        }.run {
            step("Открыть создание заметки через AppBar") {
                NotesScreen {
                    appBar.newNoteAction.isDisplayed()
                    appBar.newNoteAction.click()
                }
            }

            step("Выбрать текстовую заметку") {
                NewNoteDialogScreen {
                    titleField.replaceText(noteTitle)
                    textNoteType.click()
                    confirmButton.click()
                }
            }

            step("Проверить открытие редактора") {
                NoteEditorScreen {
                    noteText {
                        isDisplayed()
                        isEnabled()
                    }
                }
                testLogger.i("Редактор заметки открыт: $noteTitle")
                device.screenshots.take("note_editor_opened")
            }
        }
    }

    @Test
    @Description("Проверка ввода и отображения текста в редакторе заметки")
    fun shouldEnterTextIntoNote() {
        val noteTitle = TestData.uniqueNoteTitle()
        val noteContent = "Текст полезной заметки"

        before {
        }.after {
            deleteTestNoteIfExists(noteTitle)
        }.run {
            step("Открыть редактор текстовой заметки") {
                NotesScreen {
                    appBar.newNoteAction.click()
                }

                NewNoteDialogScreen {
                    titleField.replaceText(noteTitle)
                    textNoteType.click()
                    confirmButton.click()
                }
            }

            step("Ввести текст в редактор") {
                NoteEditorScreen {
                    noteText {
                        isDisplayed()
                        isEnabled()
                        replaceText(noteContent)
                    }
                }
                testLogger.i("Введён текст в заметку: $noteContent")
            }

            step("Проверить введённый текст") {
                NoteEditorScreen {
                    noteText.hasText(noteContent)
                }
                device.screenshots.take("note_text_entered")
            }
        }
    }

    @Test
    @Description("Создание и отображение заметки в списке")
    fun shouldDisplayCreatedNoteInList() {
        val noteTitle = TestData.uniqueNoteTitle()
        val noteContent = "Текст полезной заметки"

        before {
        }.after {
            deleteTestNoteIfExists(noteTitle)
        }.run {
            step("Создать текстовую заметку") {
                NotesScreen {
                    appBar.newNoteAction.click()
                }

                NewNoteDialogScreen {
                    titleField.replaceText(noteTitle)
                    textNoteType.click()
                    confirmButton.click()
                }
            }

            step("Ввести текст заметки") {
                NoteEditorScreen {
                    noteText {
                        isDisplayed()
                        replaceText(noteContent)
                        hasText(noteContent)
                    }
                }
                testLogger.i("Введён текст в заметку: $noteContent")
            }

            step("Открыть список заметок") {
                NotesScreen {
                    appBar.openNoteAction.click()
                }
            }

            step("Проверить наличие созданной заметки") {
                OpenNoteDialogScreen {
                    noteWithTitle(noteTitle).isDisplayed()
                }
                testLogger.i("Заметка обнаружена в списке: $noteTitle")
                device.screenshots.take("note_found_in_list")
                OpenNoteDialogScreen {
                    cancelButton.click()
                }
            }
        }
    }

    @Test
    @Description("Проверка создания заметки из списка заметок")
    fun shouldCreateNoteFromFab() {
        val initialTitle = TestData.uniqueNoteTitle()
        val fabTitle = TestData.uniqueNoteTitle()

        before {
            // создаём заметку, так как список всех становится доступен только после создания хотябы одной
            createTextNote(initialTitle)
        }.after {
            // удаляем созданные заметки
            deleteTestNoteIfExists(fabTitle)
            deleteTestNoteIfExists(initialTitle)
        }.run {
            step("Открыть список заметок") {
                NotesScreen {
                    appBar.openNoteAction.click()
                }

                OpenNoteDialogScreen {
                    notesList.isDisplayed()
                }
            }

            step("Нажать кнопку создания заметки") {
                OpenNoteDialogScreen {
                    newNoteFab.click()
                }
            }

            step("Создать текстовую заметку") {
                NewNoteDialogScreen {
                    titleField.replaceText(fabTitle)
                    textNoteType.click()
                    confirmButton.click()
                }
            }

            step("Проверить наличие заметки в списке") {
                NotesScreen {
                    appBar.openNoteAction.click()
                }

                OpenNoteDialogScreen {
                    noteWithTitle(fabTitle).isDisplayed()
                }
                testLogger.i("Заметка создана из списка заметок: $fabTitle")
                device.screenshots.take("note_created_from_fab")
                OpenNoteDialogScreen {
                    cancelButton.click()
                }
            }
        }
    }

    @Test
    @Description("Проверка изменения названия существующей заметки")
    fun shouldRenameExistingNote() {
        val oldTitle = TestData.uniqueNoteTitle()
        val newTitle = "Новое_$oldTitle"

        before {
            // создаём заметку, так как список всех становится доступен только после создания хотябы одной
            createTextNote(oldTitle)
        }.after {
            // удаляем заметку в любом случае
            deleteTestNoteIfExists(newTitle)
            deleteTestNoteIfExists(oldTitle)
        }.run {
            step("Открыть диалог переименования") {
                NotesScreen {
                    appBar.openMenu()
                    appBar.renameNoteAction.click()
                }
            }

            step("Изменить название заметки") {
                RenameNoteTitleDialogScreen {
                    titleField {
                        hasText(oldTitle)
                        replaceText(newTitle)
                        hasText(newTitle)
                    }
                    confirmButton.click()
                }
            }

            step("Проверить новое название в списке заметок") {
                NotesScreen {
                    appBar.openNoteAction.click()
                }

                OpenNoteDialogScreen {
                    noteWithTitle(newTitle).isDisplayed()
                    noteWithTitle(oldTitle).doesNotExist()
                }
                testLogger.i("Заметка переименована: $oldTitle -> $newTitle")
                device.screenshots.take("note_renamed")
                OpenNoteDialogScreen {
                    cancelButton.click()
                }
            }
        }
    }


    // НЕГАТИВНЫЙ ТЕСТ
    @Test
    @Description("Проверка невозможности создания заметки с пустым названием")
    fun shouldNotCreateNoteWithoutTitle() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext

        // текст Toast не зависит от языка эмулятора
        val toastText = context.getString(R.string.no_title)

        before {
        }.after {
            NewNoteDialogScreen {
                cancelButton.click()
            }
        }.run {
            step("Открыть диалог создания заметки") {
                NotesScreen {
                    appBar.newNoteAction.click()
                }
            }

            step("Оставить название заметки пустым") {
                NewNoteDialogScreen {
                    titleField {
                        replaceText("")
                        hasText("")
                    }
                    textNoteType.click()
                }
            }

            step("Нажать подтверждение и проверить появление Toast") {
                val automation = InstrumentationRegistry
                    .getInstrumentation()
                    .uiAutomation

                automation.executeAndWaitForEvent(
                    {
                        NewNoteDialogScreen {
                            confirmButton.click()
                        }
                    },
                    { event ->
                        // проверяем тип события, характерный для Toast
                        event.eventType == AccessibilityEvent.TYPE_NOTIFICATION_STATE_CHANGED &&
                            event.text.any { it.toString() == toastText }
                    },
                    3_000L   // максимальное время ожидания события - 3 секунды
                )
                testLogger.i("Получено предупреждение: $toastText")
            }

            step("Проверить, что диалог не закрылся") {
                NewNoteDialogScreen {
                    titleField {
                        isDisplayed()
                        hasText("")
                    }
                    confirmButton.isDisplayed()
                }
                device.screenshots.take("empty_title_rejected")
            }
        }
    }

    // Тест с системным прерыванием (опускание шторки)
    @Test
    @Description("Сохранение текста заметки после системного прерывания")
    fun shouldKeepTextAfterNotificationInterruption() {
        val noteTitle = TestData.uniqueNoteTitle()
        val noteContent = "Ждём, что текст сохраняется после прерывания"

        before {
            createTextNote(noteTitle)
            NoteEditorScreen {
                noteText.replaceText(noteContent)
                noteText.hasText(noteContent)
            }
        }.after {
            deleteTestNoteIfExists(noteTitle)
        }.run {
            step("Открыть шторку уведомлений") {
                testLogger.i("Проверяем системное перекрытие редактора")
                assertTrue("Шторка уведомлений не открылась", device.uiDevice.openNotification())
                device.screenshots.take("notification_interruption")
            }

            step("Закрыть шторку и проверить сохранение текста") {
                assertTrue("Не удалось закрыть шторку", device.uiDevice.pressBack())
                NoteEditorScreen {
                    noteText.hasText(noteContent)
                }
                testLogger.i("После прерывания текст заметки сохранился")
                device.screenshots.take("note_after_interruption")
            }
        }
    }
}



