package org.battleplugins.arena.domination;

import org.battleplugins.arena.BattleArena;
import org.battleplugins.arena.config.ArenaConfigParser;
import org.battleplugins.arena.config.ParseException;
import org.battleplugins.arena.domination.action.PlaceCapturePointsAction;
import org.battleplugins.arena.domination.action.RemoveCapturePointsAction;
import org.battleplugins.arena.domination.arena.DominationArena;
import org.battleplugins.arena.domination.event.ArenaCapturePointEvent;
import org.battleplugins.arena.event.ArenaEventType;
import org.battleplugins.arena.event.action.EventActionType;
import org.battleplugins.arena.stat.ArenaStat;
import org.battleplugins.arena.stat.ArenaStats;
import org.battleplugins.arena.stat.SimpleArenaStat;
import org.bukkit.configuration.Configuration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

public class ArenaDomination extends JavaPlugin {

    public static final ArenaStat<Integer> DOMINATION_SCORE = ArenaStats
            .register(new SimpleArenaStat<>("domination-score", "Score", 0, Integer.class));

    public static final EventActionType<PlaceCapturePointsAction> PLACE_CAPTURE_POINTS = EventActionType
            .create("place-capture-points", PlaceCapturePointsAction.class, PlaceCapturePointsAction::new);
    public static final EventActionType<RemoveCapturePointsAction> REMOVE_CAPTURE_POINTS = EventActionType
            .create("remove-capture-points", RemoveCapturePointsAction.class, RemoveCapturePointsAction::new);

    public static final ArenaEventType<ArenaCapturePointEvent> CAPTURE_POINT_EVENT = ArenaEventType
            .create("on-capture-point", ArenaCapturePointEvent.class);

    private static ArenaDomination instance;
    private DominationConfig config;

    @Override
    public void onEnable() {
        instance = this;

        this.saveDefaultConfig();

        File configFile = new File(this.getDataFolder(), "config.yml");
        Configuration config = YamlConfiguration.loadConfiguration(configFile);
        try {
            this.config = ArenaConfigParser.newInstance(configFile.toPath(), DominationConfig.class, config);
        } catch (ParseException e) {
            ParseException.handle(e);
            this.getSLF4JLogger().error("Failed to load Domination configuration! Disabling plugin.");
            this.getServer().getPluginManager().disablePlugin(this);
            return;
        }

        DominationMessages.init();

        Path dataFolder = this.getDataFolder().toPath();
        Path arenasPath = dataFolder.resolve("arenas");
        if (Files.notExists(arenasPath)) {
            this.saveResource("arenas/domination.yml", false);
        }

        BattleArena.getInstance().registerArena(this, "Domination", DominationArena.class, DominationArena::new);
    }

    public DominationConfig getMainConfig() {
        return this.config;
    }

    public static ArenaDomination getInstance() {
        return instance;
    }
}
