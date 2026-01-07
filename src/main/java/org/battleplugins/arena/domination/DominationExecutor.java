package org.battleplugins.arena.domination;

import org.battleplugins.arena.Arena;
import org.battleplugins.arena.command.ArenaCommand;
import org.battleplugins.arena.command.ArenaCommandExecutor;
import org.battleplugins.arena.competition.map.CompetitionMap;
import org.battleplugins.arena.domination.arena.DominationMap;
import org.battleplugins.arena.domination.editor.DominationEditorWizards;
import org.bukkit.entity.Player;

public class DominationExecutor extends ArenaCommandExecutor {

    public DominationExecutor(Arena arena) {
        super(arena);
    }

    @ArenaCommand(commands = "point", subCommands = "set", description = "Sets a capture point for the map.", permissionNode = "point.set")
    public void setPoint(Player player, CompetitionMap map, String pointName) {
        if (!(map instanceof DominationMap domMap)) {
            return;
        }

        DominationEditorWizards.ADD_POINT.openWizard(player, this.arena, ctx -> {
            ctx.setMap(domMap);
            ctx.setPointName(pointName);
        });
    }

    @ArenaCommand(commands = "point", subCommands = "remove", description = "Removes a capture point from the map.", permissionNode = "point.remove")
    public void removePoint(Player player, CompetitionMap map, String pointName) {
        if (!(map instanceof DominationMap domMap)) {
            return;
        }

        domMap.removePoint(pointName);
        player.sendMessage("Removed point " + pointName);
        // Save map? Ideally yes.
        try {
            domMap.save();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
