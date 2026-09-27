package ezalex.manhunt_tools;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;

import java.util.HashMap;
import java.util.Map;

public class Config {
    public String challenge = "classic";
    public int compassUpdateInterval = 20;
    public boolean showTeamColors = true;
    public boolean giveHuntersCompass = true;
    public boolean hunterFriendlyFire = true;
    public Long timerLength = 7200L;
    public boolean keepInventory = false;
    public int worldBoarderSize = 999999999;
    public boolean allowHuntersLocatorBar = false;
    public Map<String, Boolean> keepInventoryOverrides = new HashMap<>();

    public void write(RegistryFriendlyByteBuf buf) {
        buf.writeUtf(challenge);
        buf.writeInt(compassUpdateInterval);
        buf.writeBoolean(showTeamColors);
        buf.writeBoolean(giveHuntersCompass);
        buf.writeBoolean(hunterFriendlyFire);
        buf.writeLong(timerLength);
        buf.writeBoolean(keepInventory);
        buf.writeInt(worldBoarderSize);
        buf.writeBoolean(allowHuntersLocatorBar);
        buf.writeInt(keepInventoryOverrides.size());
        for (Map.Entry<String, Boolean> entry : keepInventoryOverrides.entrySet()) {
            buf.writeUtf(entry.getKey());
            buf.writeBoolean(entry.getValue());
        }
    }

    public static Config read(RegistryFriendlyByteBuf buf) {
        Config config = new Config();

        config.challenge = buf.readUtf();
        config.compassUpdateInterval = buf.readInt();
        config.showTeamColors = buf.readBoolean();
        config.giveHuntersCompass = buf.readBoolean();
        config.hunterFriendlyFire = buf.readBoolean();
        config.timerLength = buf.readLong();
        config.keepInventory = buf.readBoolean();
        config.worldBoarderSize = buf.readInt();
        config.allowHuntersLocatorBar = buf.readBoolean();
        int overrideCount = buf.readInt();
        Map<String, Boolean> overrides = new HashMap<>();
        for (int i = 0; i < overrideCount; i++) {
            String uuid = buf.readUtf();
            boolean value = buf.readBoolean();
            overrides.put(uuid, value);
        }
        config.keepInventoryOverrides = overrides;

        return config;
    }
}
