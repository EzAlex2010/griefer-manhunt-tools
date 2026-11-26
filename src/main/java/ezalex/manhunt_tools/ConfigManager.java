package ezalex.manhunt_tools;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.gamerules.GameRules;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

import static ezalex.manhunt_tools.Manager.server;

public class ConfigManager {
    private static final Path CONFIG_PATH = Path.of("config", "griefer-manhunt-tools.json");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Config config = new Config();

    public static Config get() {
        return config;
    }

    public static void load() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());

            if (!Files.exists(CONFIG_PATH)) {
                save();
                return;
            }

            try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
                config = GSON.fromJson(reader, Config.class);

                if (config == null) {
                    config = new Config();
                }
            }

        } catch (Exception e) {
            GrieferManhuntTools.LOGGER.error("Failed to load config", e);
            config = new Config();
        }
    }

    public static void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());

            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
                GSON.toJson(config, writer);
            }

        } catch (Exception e) {
            GrieferManhuntTools.LOGGER.error("Failed to save config", e);
        }
    }

    public static void set(Config newConfig) {
        config = newConfig;
        setRules();
        save();
    }

    public static void setRules() {
        TeamManager.updateTeamConfigs();
        server.overworld().getWorldBorder().setSize(config.worldBoarderSize);
        GameRules gamerules = server.getGameRules();
        gamerules.set(GameRules.KEEP_INVENTORY, config.keepInventory, server);
        gamerules.set(GameRules.LOCATOR_BAR, config.allowHuntersLocatorBar, server);
        if (config.allowHuntersLocatorBar) {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                if (TeamManager.isRunner(player)) {
                    AttributeInstance waypointrange = player.getAttribute(Attributes.WAYPOINT_RECEIVE_RANGE);
                    if (waypointrange != null) {
                        waypointrange.setBaseValue(0);
                    }
                }
            }
        } else {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                if (TeamManager.isRunner(player)) {
                    AttributeInstance waypointrange = player.getAttribute(Attributes.WAYPOINT_RECEIVE_RANGE);
                    if (waypointrange != null) {
                        waypointrange.setBaseValue(Attributes.WAYPOINT_RECEIVE_RANGE.value().getDefaultValue());
                    }
                }
            }
        }
    }

    public static boolean getKeepInventoryOverride(UUID uuid) {
        return config.keepInventoryOverrides.getOrDefault(
                uuid.toString(),
                config.keepInventory
        );
    }

    public static void setKeepInventoryOverride(UUID uuid, boolean value) {
        if (value == config.keepInventory) {
            config.keepInventoryOverrides.remove(uuid.toString());
        } else {
            config.keepInventoryOverrides.put(uuid.toString(), value);
        }
        save();
    }

    public static boolean toggleKeepInventoryOverride(UUID uuid) {
        boolean newValue = !getKeepInventoryOverride(uuid);
        setKeepInventoryOverride(uuid, newValue);
        return newValue;
    }
}
