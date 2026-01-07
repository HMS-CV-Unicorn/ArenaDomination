package org.battleplugins.arena.domination.arena;

import org.battleplugins.arena.Arena;
import org.battleplugins.arena.competition.LiveCompetition;
import org.battleplugins.arena.competition.map.LiveCompetitionMap;
import org.battleplugins.arena.competition.map.MapFactory;
import org.battleplugins.arena.competition.map.MapType;
import org.battleplugins.arena.competition.map.options.Bounds;
import org.battleplugins.arena.competition.map.options.Spawns;
import org.battleplugins.arena.config.ArenaOption;
import io.papermc.paper.math.Position;
import org.battleplugins.arena.util.PositionWithRotation;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

public class DominationMap extends LiveCompetitionMap {
    static final MapFactory FACTORY = MapFactory.create(DominationMap.class, DominationMap::new);

    @ArenaOption(name = "points", description = "The capture points for this Domination map.")
    private Map<String, CapturePoint> points = new HashMap<>();

    public DominationMap() {
    }

    public DominationMap(String name, Arena arena, MapType type, String world, @Nullable Bounds bounds,
            @Nullable Spawns spawns) {
        super(name, arena, type, world, bounds, spawns);
    }

    public void setPoint(String name, CapturePoint point) {
        if (this.points == null) {
            this.points = new HashMap<>();
        }
        this.points.put(name, point);
    }

    public Map<String, CapturePoint> getPoints() {
        return Map.copyOf(this.points);
    }

    @Nullable
    public CapturePoint getPoint(String name) {
        return this.points.get(name);
    }

    public void removePoint(String name) {
        this.points.remove(name);
    }

    @Override
    public LiveCompetition<DominationCompetition> createCompetition(Arena arena) {
        if (!(arena instanceof DominationArena domArena)) {
            throw new IllegalArgumentException("Arena must be a Domination arena!");
        }

        return new DominationCompetition(domArena, arena.getType(), this);
    }

    public static class CapturePoint {
        @ArenaOption(name = "position", description = "The position of the capture point banner.", required = true)
        private PositionWithRotation position;

        @ArenaOption(name = "capture-region", description = "The capture region of the point.", required = true)
        private Bounds captureRegion;

        public CapturePoint() {
        }

        public CapturePoint(PositionWithRotation position, Bounds captureRegion) {
            this.position = position;
            this.captureRegion = captureRegion;
        }

        public PositionWithRotation getPosition() {
            return this.position;
        }

        public Bounds getCaptureRegion() {
            return this.captureRegion;
        }
    }
}
