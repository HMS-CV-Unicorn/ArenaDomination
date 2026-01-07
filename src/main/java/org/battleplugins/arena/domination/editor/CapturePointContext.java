package org.battleplugins.arena.domination.editor;

import org.battleplugins.arena.Arena;
import org.battleplugins.arena.domination.arena.DominationMap;
import org.battleplugins.arena.editor.ArenaEditorWizard;
import org.battleplugins.arena.editor.EditorContext;
import org.battleplugins.arena.util.PositionWithRotation;
import org.bukkit.Location;
import org.bukkit.entity.Player;

public class CapturePointContext extends EditorContext<CapturePointContext> {
    private DominationMap map;
    private String pointName;
    private PositionWithRotation pointPosition;
    private int radius = 5; // Default radius

    public CapturePointContext(ArenaEditorWizard<CapturePointContext> wizard, Arena arena, Player player) {
        super(wizard, arena, player);
    }

    public DominationMap getMap() {
        return this.map;
    }

    public void setMap(DominationMap map) {
        this.map = map;
    }

    public String getPointName() {
        return this.pointName;
    }

    public void setPointName(String pointName) {
        this.pointName = pointName;
    }

    public PositionWithRotation getPointPosition() {
        return this.pointPosition;
    }

    public void setPointPosition(Location pointPosition) {
        this.pointPosition = new PositionWithRotation(pointPosition);
    }

    public void setPointPosition(PositionWithRotation pointPosition) {
        this.pointPosition = pointPosition;
    }

    public int getRadius() {
        return this.radius;
    }

    public void setRadius(int radius) {
        this.radius = radius;
    }

    @Override
    public boolean isComplete() {
        return this.map != null && this.pointName != null && this.pointPosition != null && this.radius > 0;
    }
}
