package com.codepapu.jmixpilot.view.note;

import com.codepapu.jmixpilot.entity.Note;
import com.codepapu.jmixpilot.entity.NoteStatus;
import com.codepapu.jmixpilot.view.main.MainView;
import com.vaadin.flow.router.Route;
import io.jmix.flowui.view.EditedEntityContainer;
import io.jmix.flowui.view.StandardDetailView;
import io.jmix.flowui.view.Subscribe;
import io.jmix.flowui.view.ViewController;
import io.jmix.flowui.view.ViewDescriptor;

import java.time.LocalDateTime;

/**
 * Create / edit a Note.
 *
 * @author code.papu
 */
@Route(value = "notes/:id", layout = MainView.class)
@ViewController(id = "jpilot_Note.detail")
@ViewDescriptor(path = "note-detail-view.xml")
@EditedEntityContainer("noteDc")
public class NoteDetailView extends StandardDetailView<Note> {

    @Subscribe
    public void onInitEntity(InitEntityEvent<Note> event) {
        Note note = event.getEntity();
        note.setStatus(NoteStatus.DRAFT);
        note.setCreatedAt(LocalDateTime.now());
    }
}
