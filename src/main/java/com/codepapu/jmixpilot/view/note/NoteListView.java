package com.codepapu.jmixpilot.view.note;

import com.codepapu.jmixpilot.entity.Note;
import com.codepapu.jmixpilot.view.main.MainView;
import com.vaadin.flow.router.Route;
import io.jmix.flowui.view.DialogMode;
import io.jmix.flowui.view.LookupComponent;
import io.jmix.flowui.view.StandardListView;
import io.jmix.flowui.view.ViewController;
import io.jmix.flowui.view.ViewDescriptor;

/**
 * List of domain notes.
 *
 * @author code.papu
 */
@Route(value = "notes", layout = MainView.class)
@ViewController(id = "jpilot_Note.list")
@ViewDescriptor(path = "note-list-view.xml")
@LookupComponent("notesDataGrid")
@DialogMode(width = "64em")
public class NoteListView extends StandardListView<Note> {
}
