package com.codepapu.jmixpilot.entity;

import io.jmix.core.metamodel.datatype.EnumClass;
import org.springframework.lang.Nullable;

/**
 * Lifecycle of a pilot Note — first domain type for AI Tools smoke queries.
 *
 * @author code.papu
 */
public enum NoteStatus implements EnumClass<String> {

    DRAFT("DRAFT"),
    OPEN("OPEN"),
    DONE("DONE");

    private final String id;

    NoteStatus(String id) {
        this.id = id;
    }

    @Override
    public String getId() {
        return id;
    }

    @Nullable
    public static NoteStatus fromId(String id) {
        for (NoteStatus status : NoteStatus.values()) {
            if (status.getId().equals(id)) {
                return status;
            }
        }
        return null;
    }
}
