package ezalex.manhunt_tools.networking;

import java.util.UUID;

public class PlayerListPayload {
    public record PlayerEntry(UUID uuid, String name) {}
}
