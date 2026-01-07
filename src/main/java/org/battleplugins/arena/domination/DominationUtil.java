package org.battleplugins.arena.domination;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Color;

public final class DominationUtil {

    public static Component getProgressBar(char character, float percentage) {
        int progress = (int) (percentage * 15);
        StringBuilder progressFull = new StringBuilder();
        StringBuilder progressRemaining = new StringBuilder();
        for (int i = 0; i < 15; i++) {
            if (i < progress) {
                progressFull.append(character);
            } else {
                progressRemaining.append(character);
            }
        }

        return Component.text(progressFull.toString(), NamedTextColor.GREEN)
                .append(Component.text(progressRemaining.toString(), NamedTextColor.GRAY));
    }

    public static Color toBukkitColor(java.awt.Color color) {
        return Color.fromRGB(color.getRed(), color.getGreen(), color.getBlue());
    }
}
