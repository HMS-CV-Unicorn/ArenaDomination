package org.battleplugins.arena.domination.arena;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.battleplugins.arena.ArenaPlayer;
import org.battleplugins.arena.competition.CompetitionType;
import org.battleplugins.arena.competition.LiveCompetition;
import org.battleplugins.arena.competition.PlayerRole;
import org.battleplugins.arena.domination.ArenaDomination;
import org.battleplugins.arena.domination.DominationConfig;
import org.battleplugins.arena.domination.DominationMessages;
import org.battleplugins.arena.domination.DominationUtil;
import org.battleplugins.arena.domination.event.ArenaCapturePointEvent;
import org.battleplugins.arena.resolver.Resolver;
import org.battleplugins.arena.resolver.ResolverKey;
import org.battleplugins.arena.resolver.ResolverProvider;
import org.battleplugins.arena.team.ArenaTeam;
import org.battleplugins.arena.util.ItemColor;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.DyeColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.Rotatable;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.TextDisplay;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DominationCompetition extends LiveCompetition<DominationCompetition> {

    private final DominationArena arena;
    private final DominationMap map;

    private final List<ActiveCapturePoint> points = new ArrayList<>();
    private BukkitTask tickTask;
    private long lastScoreTime = 0;

    public DominationCompetition(DominationArena arena, CompetitionType type, DominationMap map) {
        super(arena, type, map);
        this.arena = arena;
        this.map = map;
    }

    public void startTickingPoints() {
        if (this.tickTask != null) {
            return;
        }

        // Clear any existing points (for match restart)
        removePoints();

        // Reset team scores for new match
        for (ArenaTeam team : this.getTeamManager().getTeams()) {
            this.getTeamManager().getStats(team).computeStat(ArenaDomination.DOMINATION_SCORE, old -> 0);
        }

        for (Map.Entry<String, DominationMap.CapturePoint> entry : map.getPoints().entrySet()) {
            ActiveCapturePoint point = new ActiveCapturePoint(entry.getKey(), entry.getValue());
            point.spawnDisplay();
            this.points.add(point);
        }

        this.tickTask = Bukkit.getScheduler().runTaskTimer(this.arena.getPlugin(), this::tickPoints, 0, 1);
        this.lastScoreTime = System.currentTimeMillis();
    }

    public void stopTickingPoints() {
        if (this.tickTask != null) {
            this.tickTask.cancel();
            this.tickTask = null;
        }
        removePoints();
    }

    public void removePoints() {
        // Defensive copy to avoid ConcurrentModificationException
        List<ActiveCapturePoint> toRemove = new ArrayList<>(this.points);
        for (ActiveCapturePoint point : toRemove) {
            point.remove();
        }
        this.points.clear();
    }

    private void tickPoints() {
        // Check if task should stop
        if (this.tickTask == null) {
            return;
        }

        DominationConfig config = ArenaDomination.getInstance().getMainConfig();

        long now = System.currentTimeMillis();
        if (now - this.lastScoreTime >= config.getScoreInterval().toMillis()) {
            this.lastScoreTime = now;
            distributeScores(config);
        }

        // Defensive copy for iteration
        List<ActiveCapturePoint> pointsCopy = new ArrayList<>(this.points);
        for (ActiveCapturePoint point : pointsCopy) {
            point.tick();
        }
    }

    /**
     * Distribute scores: only for fully captured points (owner != null)
     */
    private void distributeScores(DominationConfig config) {
        // Defensive copy to avoid ConcurrentModificationException
        List<ActiveCapturePoint> pointsCopy = new ArrayList<>(this.points);
        for (ActiveCapturePoint point : pointsCopy) {
            if (point.owner != null) {
                this.getTeamManager().getStats(point.owner).computeStat(ArenaDomination.DOMINATION_SCORE,
                        old -> (old == null ? 0 : old) + config.getScorePerPoint());
            }
        }
    }

    @Override
    public Resolver resolve() {
        Resolver.Builder builder = super.resolve().toBuilder();

        // Defensive copy
        List<ActiveCapturePoint> pointsCopy = new ArrayList<>(this.points);
        for (ActiveCapturePoint point : pointsCopy) {
            String statusText;
            String colorCode;

            if (point.owner != null) {
                statusText = point.owner.getName();
                colorCode = point.owner.getColor().toString();

                // Add under attack indicator
                if (point.progress < 1.0) {
                    statusText += " ⚔"; // Sword emoji for under attack
                }
            } else if (point.contestingTeam != null) {
                statusText = "Capturing...";
                colorCode = point.contestingTeam.getColor().toString();
            } else {
                statusText = "Neutral";
                colorCode = "WHITE";
            }

            builder.define(ResolverKey.create("point_" + point.name + "_status", Component.class),
                    ResolverProvider.simple(Component.text(statusText),
                            s -> LegacyComponentSerializer.legacySection().serialize(s),
                            s -> s));

            builder.define(ResolverKey.create("point_" + point.name + "_color", String.class),
                    ResolverProvider.simple(colorCode, s -> s));
        }

        for (ArenaTeam team : this.getTeamManager().getTeams()) {
            builder.define(ResolverKey.create("score_" + team.getName(), Integer.class),
                    ResolverProvider.simple(
                            this.getTeamManager().getStats(team).stat(ArenaDomination.DOMINATION_SCORE).orElse(0),
                            String::valueOf));
        }

        return builder.build();
    }

    public class ActiveCapturePoint {
        private final String name;
        private final DominationMap.CapturePoint configPoint;

        private ArenaTeam owner = null;
        private ArenaTeam contestingTeam = null;
        private double progress = 0.0;

        private BlockDisplay displayEntity;
        private TextDisplay nameDisplay;

        // Sound timing
        private int tickSoundCounter = 0;

        public ActiveCapturePoint(String name, DominationMap.CapturePoint point) {
            this.name = name;
            this.configPoint = point;
        }

        public void spawnDisplay() {
            Location loc = configPoint.getPosition().toLocation(map.getWorld());
            if (loc.getWorld() == null)
                return;

            loc.setYaw(0);
            loc.setPitch(0);

            // Spawn banner display
            this.displayEntity = (BlockDisplay) loc.getWorld().spawnEntity(loc, EntityType.BLOCK_DISPLAY);
            org.bukkit.util.Transformation transform = this.displayEntity.getTransformation();
            this.displayEntity.setTransformation(new org.bukkit.util.Transformation(
                    transform.getTranslation(),
                    new org.joml.AxisAngle4f(0, 0, 1, 0),
                    transform.getScale(),
                    new org.joml.AxisAngle4f(0, 0, 1, 0)));

            // Spawn name display above the banner
            Location nameLoc = loc.clone().add(0.5, 2.5, 0.5);
            this.nameDisplay = (TextDisplay) loc.getWorld().spawnEntity(nameLoc, EntityType.TEXT_DISPLAY);
            this.nameDisplay.setBillboard(TextDisplay.Billboard.CENTER);
            this.nameDisplay.setAlignment(TextDisplay.TextAlignment.CENTER);
            this.nameDisplay.setSeeThrough(true);
            this.nameDisplay.setShadowed(true);

            this.updateAppearance();
        }

        public void remove() {
            if (this.displayEntity != null) {
                this.displayEntity.remove();
                this.displayEntity = null;
            }
            if (this.nameDisplay != null) {
                this.nameDisplay.remove();
                this.nameDisplay = null;
            }
        }

        public void updateAppearance() {
            if (this.displayEntity == null)
                return;

            DyeColor dyeColor = ArenaDomination.getInstance().getMainConfig().getNeutralBannerColor();
            Color glowColor = Color.WHITE;
            NamedTextColor textColor = NamedTextColor.WHITE;

            if (this.owner != null) {
                java.awt.Color awtColor = this.owner.getColor();
                glowColor = DominationUtil.toBukkitColor(awtColor);
                textColor = getNamedTextColor(awtColor);

                double minDistance = Double.MAX_VALUE;
                for (DyeColor dc : DyeColor.values()) {
                    Color c = dc.getColor();
                    double d = Math.pow(c.getRed() - awtColor.getRed(), 2)
                            + Math.pow(c.getGreen() - awtColor.getGreen(), 2)
                            + Math.pow(c.getBlue() - awtColor.getBlue(), 2);
                    if (d < minDistance) {
                        minDistance = d;
                        dyeColor = dc;
                    }
                }
            }

            Material bannerMat = ItemColor.get(dyeColor, ItemColor.Category.BANNER);
            if (bannerMat != null) {
                Rotatable data = (Rotatable) bannerMat.createBlockData();
                data.setRotation(BlockFace.SOUTH);
                this.displayEntity.setBlock(data);
            }

            this.displayEntity.setGlowing(true);
            this.displayEntity.setGlowColorOverride(glowColor);

            // Update name display
            if (this.nameDisplay != null) {
                Component nameComponent = Component.text(this.name, textColor);
                this.nameDisplay.text(nameComponent);
            }
        }

        private NamedTextColor getNamedTextColor(java.awt.Color color) {
            // Simple approximation
            if (color.getRed() > 200 && color.getGreen() < 100 && color.getBlue() < 100)
                return NamedTextColor.RED;
            if (color.getBlue() > 200 && color.getRed() < 100 && color.getGreen() < 100)
                return NamedTextColor.BLUE;
            if (color.getGreen() > 200 && color.getRed() < 100 && color.getBlue() < 100)
                return NamedTextColor.GREEN;
            if (color.getRed() > 200 && color.getGreen() > 200 && color.getBlue() < 100)
                return NamedTextColor.YELLOW;
            return NamedTextColor.WHITE;
        }

        public void tick() {
            DominationConfig config = ArenaDomination.getInstance().getMainConfig();
            double baseProgressChange = 50.0 / config.getCaptureTime().toMillis();

            Map<ArenaTeam, Integer> teamCounts = new HashMap<>();
            for (ArenaPlayer player : getPlayers()) {
                if (player.getRole() != PlayerRole.PLAYING || player.getPlayer().isDead())
                    continue;
                if (!configPoint.getCaptureRegion().isInside(player.getPlayer().getLocation().toBlockLocation()))
                    continue;

                ArenaTeam t = player.getTeam();
                if (t != null) {
                    teamCounts.put(t, teamCounts.getOrDefault(t, 0) + 1);
                }
            }

            ArenaTeam dominantTeam = null;
            int maxCount = 0;
            int secondMaxCount = 0;

            for (Map.Entry<ArenaTeam, Integer> entry : teamCounts.entrySet()) {
                int count = entry.getValue();
                if (count > maxCount) {
                    secondMaxCount = maxCount;
                    maxCount = count;
                    dominantTeam = entry.getKey();
                } else if (count > secondMaxCount) {
                    secondMaxCount = count;
                }
            }

            boolean contested = (dominantTeam != null && maxCount == secondMaxCount && secondMaxCount > 0);
            double speed = 1.0 + (maxCount - 1) * config.getCaptureSpeedMultiplier();
            double progressChange = speed * baseProgressChange;

            if (this.owner == null) {
                handleNeutralPoint(teamCounts, dominantTeam, contested, progressChange, baseProgressChange);
            } else {
                handleOwnedPoint(teamCounts, dominantTeam, contested, progressChange);
            }
        }

        private void handleNeutralPoint(Map<ArenaTeam, Integer> teamCounts, ArenaTeam dominantTeam,
                boolean contested, double progressChange, double baseProgressChange) {
            if (teamCounts.isEmpty()) {
                if (this.contestingTeam != null && this.progress > 0) {
                    this.progress = Math.max(0.0, this.progress - baseProgressChange * 0.5);
                    if (this.progress <= 0) {
                        this.contestingTeam = null;
                    }
                }
                return;
            }

            if (contested) {
                showContested();
                return;
            }

            if (dominantTeam == null)
                return;

            if (this.contestingTeam == null) {
                this.contestingTeam = dominantTeam;
                this.progress = 0.0;
            }

            if (this.contestingTeam.equals(dominantTeam)) {
                this.progress = Math.min(1.0, this.progress + progressChange);
                sendProgressBar(dominantTeam, this.progress);
                playCaptureTick();

                if (this.progress >= 1.0) {
                    this.owner = dominantTeam;
                    this.contestingTeam = null;
                    this.progress = 1.0;
                    this.updateAppearance();
                    playCaptureComplete();
                    broadcast(DominationMessages.POINT_CAPTURED, Component.text(this.name),
                            this.owner.getFormattedName());
                    getArena().getEventManager().callEvent(
                            new ArenaCapturePointEvent(getArena(), DominationCompetition.this, this.name, this.owner));
                }
            } else {
                this.progress = Math.max(0.0, this.progress - progressChange);
                sendProgressBar(dominantTeam, 1.0 - this.progress);
                playCaptureTick();

                if (this.progress <= 0) {
                    this.contestingTeam = dominantTeam;
                }
            }
        }

        private void handleOwnedPoint(Map<ArenaTeam, Integer> teamCounts, ArenaTeam dominantTeam,
                boolean contested, double progressChange) {
            if (teamCounts.isEmpty()) {
                return;
            }

            if (contested) {
                showContested();
                return;
            }

            if (dominantTeam == null)
                return;

            if (dominantTeam.equals(this.owner)) {
                if (this.progress < 1.0) {
                    this.progress = Math.min(1.0, this.progress + progressChange);
                    sendProgressBar(dominantTeam, this.progress);
                }
                return;
            }

            // Enemy capturing
            this.progress = Math.max(0.0, this.progress - progressChange);
            sendProgressBar(dominantTeam, 1.0 - this.progress);
            playCaptureTick();

            if (this.progress <= 0) {
                ArenaTeam oldOwner = this.owner;
                broadcast(DominationMessages.POINT_LOST, Component.text(this.name), oldOwner.getFormattedName());

                this.owner = dominantTeam;
                this.progress = 1.0;
                this.updateAppearance();
                playCaptureComplete();

                broadcast(DominationMessages.POINT_CAPTURED, Component.text(this.name), this.owner.getFormattedName());
                getArena().getEventManager().callEvent(
                        new ArenaCapturePointEvent(getArena(), DominationCompetition.this, this.name, this.owner));
            }
        }

        private void playCaptureTick() {
            this.tickSoundCounter++;
            if (this.tickSoundCounter >= 10) { // Every 0.5 seconds
                this.tickSoundCounter = 0;
                Location loc = configPoint.getPosition().toLocation(map.getWorld());
                if (loc.getWorld() != null) {
                    loc.getWorld().playSound(loc, Sound.BLOCK_NOTE_BLOCK_HAT, 0.5f, 1.0f);
                }
            }
        }

        private void playCaptureComplete() {
            Location loc = configPoint.getPosition().toLocation(map.getWorld());
            if (loc.getWorld() != null) {
                loc.getWorld().playSound(loc, Sound.BLOCK_ANVIL_LAND, 1.0f, 1.5f);
            }
        }

        private void showContested() {
            for (ArenaPlayer p : getPlayers()) {
                if (configPoint.getCaptureRegion().isInside(p.getPlayer().getLocation().toBlockLocation())) {
                    p.getPlayer().sendActionBar(Component.text("§eContested!"));
                }
            }
        }

        private void sendProgressBar(ArenaTeam team, double pct) {
            Component bar = DominationUtil.getProgressBar('■', (float) pct);
            Component msg = DominationMessages.CAPTURE_PROGRESS.toComponent(bar,
                    Component.text(String.format("%.0f", pct * 100)));

            for (ArenaPlayer p : getPlayers()) {
                if (team.equals(p.getTeam())
                        && configPoint.getCaptureRegion().isInside(p.getPlayer().getLocation().toBlockLocation())) {
                    p.getPlayer().sendActionBar(msg);
                }
            }
        }

        private void broadcast(org.battleplugins.arena.messages.Message message, Component... components) {
            for (ArenaPlayer p : getPlayers()) {
                message.send(p.getPlayer(), components);
            }
            for (ArenaPlayer p : getSpectators()) {
                message.send(p.getPlayer(), components);
            }
        }
    }
}
