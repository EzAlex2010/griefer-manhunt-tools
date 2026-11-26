package ezalex.manhunt_tools.client.screens;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import ezalex.manhunt_tools.Config;
import ezalex.manhunt_tools.client.ServerConfigCopy;
import ezalex.manhunt_tools.client.widgets.ConfigButton;
import ezalex.manhunt_tools.client.widgets.ConfigCheckbox;
import ezalex.manhunt_tools.networking.SaveConfigPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;


public class KeepInventoryScreen extends Screen {
    private final Screen parent;

    private final Config config = ServerConfigCopy.get();

    private final List<ConfigCheckbox> playerCheckboxes = new ArrayList<>();
    private final Map<UUID, ConfigCheckbox> playerSettings = new HashMap<>();

    private ConfigButton saveButton;
    private ConfigButton backButton;
    private ConfigButton globalKeepInventoryButton;

    private int scrollOffset = 0;

    public KeepInventoryScreen(Screen parent) {
        super(Component.literal("Keep Inventory"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        super.init();

        playerCheckboxes.clear();
        playerSettings.clear();

        int y = 80;
        int rowSpacing = 30;

        // Get all online players
        var connection = Minecraft.getInstance().getConnection();

        if (connection != null) {
            for (PlayerInfo player : connection.getOnlinePlayers()) {
                UUID uuid = player.getProfile().id();
                String name = player.getProfile().name();

                // Get the player's current setting
                boolean enabled = config.keepInventoryOverrides.getOrDefault(
                        uuid.toString(),
                        config.keepInventory
                );

                // Create checkbox
                ConfigCheckbox checkbox = new ConfigCheckbox(
                        this.width / 2 + 50,
                        y,
                        80,
                        20,
                        enabled,
                        Component.literal(name)
                );

                playerCheckboxes.add(checkbox);
                playerSettings.put(uuid, checkbox);

                this.addRenderableWidget(checkbox);

                y += rowSpacing;
            }
        }

        // Global Check Box
        globalKeepInventoryButton = new ConfigButton(
                this.width / 2 - 70,
                45,
                140,
                20,
                Component.literal(
                        "Global: " + (config.keepInventory ? "ON" : "OFF")
                ),
                this::toggleGlobalKeepInventory
        );

        // Save button
        saveButton = new ConfigButton(
                this.width / 2 - 140,
                this.height - 30,
                120,
                20,
                Component.literal("Save"),
                this::save
        );

        // Back button
        backButton = new ConfigButton(
                this.width / 2 + 20,
                this.height - 30,
                120,
                20,
                Component.literal("Back"),
                this::onClose
        );

        this.addRenderableWidget(saveButton);
        this.addRenderableWidget(backButton);
        this.addRenderableWidget(globalKeepInventoryButton);

        updatePlayerPositions();
    }

    private void updatePlayerPositions() {
        int y = 80 - scrollOffset;

        for (ConfigCheckbox checkbox : playerCheckboxes) {
            checkbox.setY(y);
            y += 30;
        }
    }

    private void save() {
        for (Map.Entry<UUID, ConfigCheckbox> entry : playerSettings.entrySet()) {
            UUID uuid = entry.getKey();
            boolean enabled = entry.getValue().isToggled();

            // Remove redundant overrides
            if (enabled == config.keepInventory) {
                config.keepInventoryOverrides.remove(uuid.toString());
            } else {
                config.keepInventoryOverrides.put(
                        uuid.toString(),
                        enabled
                );
            }
        }

        ClientPlayNetworking.send(new SaveConfigPayload(config));
    }

    private void toggleGlobalKeepInventory() {
        config.keepInventory = !config.keepInventory;

        // Update the button text
        globalKeepInventoryButton.setMessage(
                Component.literal(
                        "Global: " + (config.keepInventory ? "ON" : "OFF")
                )
        );

        // Update players who inherit the global setting
        for (Map.Entry<UUID, ConfigCheckbox> entry : playerSettings.entrySet()) {
            UUID uuid = entry.getKey();

            if (!config.keepInventoryOverrides.containsKey(uuid.toString())) {
                ConfigCheckbox checkbox = entry.getValue();

                // Set checkbox to match the new global default
                checkbox.setToggled(config.keepInventory);
            }
        }
    }

    @Override
    public void onClose() {
        save();
        Minecraft.getInstance().setScreenAndShow(parent);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        scrollOffset -= (int) (verticalAmount * 20);

        int maxScroll = Math.max(
                0,
                playerCheckboxes.size() * 30 - (this.height - 130)
        );

        scrollOffset = Math.clamp(scrollOffset, 0, maxScroll);

        updatePlayerPositions();

        return true;
    }

    @Override
    public void extractRenderState(
            GuiGraphicsExtractor graphics,
            int mouseX,
            int mouseY,
            float delta
    ) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);

        graphics.centeredText(
                this.font,
                "Keep Inventory Overrides",
                this.width / 2,
                20,
                0xFFFFFFFF
        );

        graphics.centeredText(
                this.font,
                "Global default: " + (config.keepInventory ? "ON" : "OFF"),
                this.width / 2,
                35,
                0xFFAAAAAA
        );
    }
}
