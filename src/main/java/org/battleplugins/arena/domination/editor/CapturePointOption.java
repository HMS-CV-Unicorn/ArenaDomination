package org.battleplugins.arena.domination.editor;

import org.battleplugins.arena.editor.type.EditorKey;

public enum CapturePointOption implements EditorKey {
    POINT_POSITION("pointPosition"),
    POINT_RADIUS("pointRadius");

    private final String key;

    CapturePointOption(String key) {
        this.key = key;
    }

    @Override
    public String getKey() {
        return this.key;
    }
}
