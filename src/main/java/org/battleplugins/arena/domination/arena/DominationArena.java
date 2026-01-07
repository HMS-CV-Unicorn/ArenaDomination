package org.battleplugins.arena.domination.arena;

import org.battleplugins.arena.Arena;
import org.battleplugins.arena.command.ArenaCommandExecutor;
import org.battleplugins.arena.competition.map.MapFactory;
import org.battleplugins.arena.competition.phase.CompetitionPhaseType;
import org.battleplugins.arena.domination.DominationExecutor;
import org.battleplugins.arena.event.ArenaEventHandler;
import org.battleplugins.arena.event.arena.ArenaPhaseCompleteEvent;
import org.battleplugins.arena.event.arena.ArenaPhaseStartEvent;

public class DominationArena extends Arena {

    @Override
    public ArenaCommandExecutor createCommandExecutor() {
        return new DominationExecutor(this);
    }

    @Override
    public MapFactory getMapFactory() {
        return DominationMap.FACTORY;
    }

    @ArenaEventHandler
    public void onPhaseStart(ArenaPhaseStartEvent event) {
        if (!CompetitionPhaseType.INGAME.equals(event.getPhase().getType())) {
            return;
        }

        if (event.getCompetition() instanceof DominationCompetition domCompetition) {
            domCompetition.startTickingPoints();
        }
    }

    @ArenaEventHandler
    public void onPhaseComplete(ArenaPhaseCompleteEvent event) {
        if (!CompetitionPhaseType.INGAME.equals(event.getPhase().getType())) {
            return;
        }

        if (event.getCompetition() instanceof DominationCompetition domCompetition) {
            domCompetition.stopTickingPoints();
        }
    }
}
