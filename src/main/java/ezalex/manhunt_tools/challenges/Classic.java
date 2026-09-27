package ezalex.manhunt_tools.challenges;

import ezalex.manhunt_tools.ConfigManager;
import ezalex.manhunt_tools.GameDisplay;
import ezalex.manhunt_tools.Manager;
import ezalex.manhunt_tools.Timer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;

public class Classic implements Challenge {
    @Override
    public void start(MinecraftServer server) {
        Manager.getTimer().configureStopwatch();
    }

    @Override
    public void tick(MinecraftServer server) {

    }

    @Override
    public void preChallengeTick(MinecraftServer server) {

    }

    @Override
    public void timerDone(MinecraftServer server) {

    }

    @Override
    public void onRunnerDeath(MinecraftServer server, DamageSource damageSource) {
        GameDisplay.hunterWin(server);
    }
}
