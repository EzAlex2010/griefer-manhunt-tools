package ezalex.manhunt_tools.challenges;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.damagesource.DamageSource;

public interface Challenge {
    void start(MinecraftServer server);
    void tick(MinecraftServer server);
    void preChallengeTick(MinecraftServer server);
    void timerDone(MinecraftServer server);
    void onRunnerDeath(MinecraftServer server, DamageSource damageSource);
}
