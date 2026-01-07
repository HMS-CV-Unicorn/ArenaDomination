package org.battleplugins.arena.domination;

import org.battleplugins.arena.config.ArenaOption;
import org.bukkit.DyeColor;

import java.time.Duration;

public class DominationConfig {

    @ArenaOption(name = "capture-time", description = "How long it takes to capture a point.", required = true)
    private Duration captureTime;

    @ArenaOption(name = "score-interval", description = "How often score is awarded for captured points.", required = true)
    private Duration scoreInterval;

    @ArenaOption(name = "score-per-point", description = "How much score is awarded per captured point.", required = true)
    private int scorePerPoint;

    @ArenaOption(name = "neutral-banner-color", description = "The color of the banner when the point is neutral.")
    private DyeColor neutralBannerColor = DyeColor.WHITE;

    @ArenaOption(name = "capture-speed-multiplier", description = "Speed multiplier bonus per extra player (0.5 = +50%).")
    private double captureSpeedMultiplier = 0.5;

    public Duration getCaptureTime() {
        return this.captureTime;
    }

    public Duration getScoreInterval() {
        return this.scoreInterval;
    }

    public int getScorePerPoint() {
        return this.scorePerPoint;
    }

    public DyeColor getNeutralBannerColor() {
        return this.neutralBannerColor;
    }

    public double getCaptureSpeedMultiplier() {
        return this.captureSpeedMultiplier;
    }
}
