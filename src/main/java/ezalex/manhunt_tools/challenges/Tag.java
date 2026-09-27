package ezalex.manhunt_tools.challenges;

import ezalex.manhunt_tools.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.ServerScoreboard;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.PlayerTeam;

import static ezalex.manhunt_tools.TeamManager.*;

public class Tag implements Challenge {

    @Override
    public void start(MinecraftServer server) {
        Manager.getTimer().configureCountdown((ConfigManager.get().timerLength * 20L));
    }

    @Override
    public void tick(MinecraftServer server) {

    }

    @Override
    public void preChallengeTick(MinecraftServer server) {

    }

    @Override
    public void timerDone(MinecraftServer server) {
        GameDisplay.playerWin(server);
    }

    @Override
    public void onRunnerDeath(MinecraftServer server, DamageSource damageSource) {
        ServerPlayer oldRunner = getRunner(server);
        ServerPlayer newRunner = findKiller(server, oldRunner, damageSource);

        if (newRunner == null) {
            newRunner = findClosestPlayer(server, oldRunner);
        }

        if (newRunner != null) {
            makeRunner(server, newRunner);
        } else {
            GrieferManhuntTools.LOGGER.warn("Could not find any player to become the new runner.");
        }
    }

    public static void makeRunner(MinecraftServer server, ServerPlayer newRunner) {
        ServerScoreboard scoreboard = server.getScoreboard();
        PlayerTeam runnerTeam = scoreboard.getPlayerTeam("runner");
        PlayerTeam hunterTeam = scoreboard.getPlayerTeam("hunter");
        if (runnerTeam == null || hunterTeam == null) {
            GrieferManhuntTools.LOGGER.error("Runner/Hunter teams missing, cannot swap runner!");
            return;
        }

        // demote the old runner to hunter, if one exists
        ServerPlayer oldRunner = getRunner(server);
        if (oldRunner != null && !oldRunner.getUUID().equals(newRunner.getUUID())) {
            scoreboard.addPlayerToTeam(oldRunner.getScoreboardName(), hunterTeam);
            addHunter(oldRunner.getUUID());
        }

        // promote the new runner
        scoreboard.addPlayerToTeam(newRunner.getScoreboardName(), runnerTeam);
        addRunner(newRunner.getUUID());

        GrieferManhuntTools.LOGGER.info("{} is now the runner.", newRunner.getScoreboardName());
        server.getPlayerList().broadcastSystemMessage(
                Component.literal(newRunner.getScoreboardName() + " is now the runner!"),
                false
        );
    }

    private ServerPlayer findKiller(MinecraftServer server, ServerPlayer runner, DamageSource source) {
        Entity attacker = source.getEntity();
        if (attacker instanceof ServerPlayer killer && !killer.getUUID().equals(runner.getUUID())) {
            return killer;
        }
        return null;
    }

    private ServerPlayer findClosestPlayer(MinecraftServer server, ServerPlayer runner) {
        Vec3 deathPos = runner.position();
        ServerPlayer closest = null;
        double closestDistSq = Double.MAX_VALUE;

        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (player.getUUID().equals(runner.getUUID())) continue;

            double distSq = player.position().distanceToSqr(deathPos);
            if (distSq < closestDistSq) {
                closestDistSq = distSq;
                closest = player;
            }
        }

        return closest;
    }

}
