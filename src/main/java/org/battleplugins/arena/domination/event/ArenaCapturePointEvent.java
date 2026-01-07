package org.battleplugins.arena.domination.event;

import org.battleplugins.arena.Arena;
import org.battleplugins.arena.domination.arena.DominationCompetition;
import org.battleplugins.arena.event.ArenaEvent;
import org.battleplugins.arena.event.EventTrigger;
import org.battleplugins.arena.resolver.Resolver;
import org.battleplugins.arena.resolver.ResolverKey;
import org.battleplugins.arena.resolver.ResolverKeys;
import org.battleplugins.arena.resolver.ResolverProvider;
import org.battleplugins.arena.team.ArenaTeam;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

@EventTrigger("on-capture-point")
public class ArenaCapturePointEvent extends Event implements ArenaEvent {
    private static final HandlerList HANDLERS = new HandlerList();

    private final Arena arena;
    private final DominationCompetition competition;
    private final String pointName;
    private final ArenaTeam team;

    public ArenaCapturePointEvent(Arena arena, DominationCompetition competition, String pointName, ArenaTeam team) {
        this.arena = arena;
        this.competition = competition;
        this.pointName = pointName;
        this.team = team;
    }

    public Arena getArena() {
        return this.arena;
    }

    public DominationCompetition getCompetition() {
        return this.competition;
    }

    public String getPointName() {
        return this.pointName;
    }

    public ArenaTeam getTeam() {
        return this.team;
    }

    @Override
    public Resolver resolve() {
        return this.competition.resolve().toBuilder()
                .define(ResolverKey.create("point_name", String.class), ResolverProvider.simple(this.pointName, s -> s))
                .define(ResolverKeys.TEAM,
                        ResolverProvider.simple(this.team, ArenaTeam::getName, ArenaTeam::getFormattedName))
                .build();
    }

    @NotNull
    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
