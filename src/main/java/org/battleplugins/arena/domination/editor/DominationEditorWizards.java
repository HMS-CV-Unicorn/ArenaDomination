package org.battleplugins.arena.domination.editor;

import org.battleplugins.arena.BattleArena;
import org.battleplugins.arena.competition.map.options.Bounds;
import org.battleplugins.arena.config.ParseException;
import org.battleplugins.arena.domination.DominationMessages;
import org.battleplugins.arena.domination.arena.DominationMap;
import org.battleplugins.arena.editor.ArenaEditorWizard;
import org.battleplugins.arena.editor.ArenaEditorWizards;
import org.battleplugins.arena.editor.stage.SpawnInputStage;
import org.battleplugins.arena.editor.stage.TextInputStage;
import org.battleplugins.arena.messages.Messages;
import org.battleplugins.arena.util.PositionWithRotation;

import java.io.IOException;

public final class DominationEditorWizards {
        public static final ArenaEditorWizard<CapturePointContext> ADD_POINT = ArenaEditorWizards
                        .createWizard(CapturePointContext::new)
                        .addStage(CapturePointOption.POINT_POSITION,
                                        new SpawnInputStage<>(DominationMessages.POINT_SET_POSITION, "point",
                                                        ctx -> ctx::setPointPosition))
                        .addStage(CapturePointOption.POINT_RADIUS,
                                        new TextInputStage<>(
                                                        DominationMessages.POINT_SET_RADIUS,
                                                        DominationMessages.INVALID_RADIUS,
                                                        (ctx, input) -> {
                                                                try {
                                                                        int val = Integer.parseInt(input);
                                                                        return val > 0 && val <= 50;
                                                                } catch (NumberFormatException e) {
                                                                        return false;
                                                                }
                                                        },
                                                        ctx -> input -> ctx.setRadius(Integer.parseInt(input))))
                        .onCreationComplete(ctx -> {
                                PositionWithRotation pos = ctx.getPointPosition();
                                int radius = ctx.getRadius();
                                int x = (int) pos.getX();
                                int y = (int) pos.getY();
                                int z = (int) pos.getZ();

                                // Create bounds centered on position with given radius
                                // Y range: -2 to +3 blocks for player height
                                Bounds bounds = new Bounds(
                                                x - radius, y - 2, z - radius,
                                                x + radius, y + 3, z + radius);

                                DominationMap map = ctx.getMap();
                                DominationMap.CapturePoint point = new DominationMap.CapturePoint(pos, bounds);

                                map.setPoint(ctx.getPointName(), point);

                                try {
                                        map.save();
                                } catch (ParseException | IOException e) {
                                        BattleArena.getInstance().error("Failed to save map file for arena {}",
                                                        ctx.getArena().getName(),
                                                        e);
                                        Messages.MAP_FAILED_TO_SAVE.send(ctx.getPlayer(), map.getName());
                                        return;
                                }

                                DominationMessages.POINT_SET.send(ctx.getPlayer());
                        });
}
