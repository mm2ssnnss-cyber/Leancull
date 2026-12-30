package dev.leancull.cull;

import dev.leancull.config.ConfigManager;
import dev.leancull.config.ModConfig;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Decides once per tick which players are hidden, so the per-frame check is a set lookup. */
public final class PlayerLimiter {
    private record Candidate(Player player, boolean priority, double score) {}

    private static final IntOpenHashSet HIDDEN = new IntOpenHashSet();
    private static final IntOpenHashSet PREVIOUS = new IntOpenHashSet();
    private static final Long2IntOpenHashMap COUNTS = new Long2IntOpenHashMap();
    private static final List<Candidate> CANDIDATES = new ArrayList<>();
    private static final Comparator<Candidate> ORDER = (a, b) -> a.priority != b.priority
            ? (a.priority ? -1 : 1)
            : Double.compare(a.score, b.score);

    public static boolean isHidden(int entityId) {
        return HIDDEN.contains(entityId);
    }

    /** Server override if there is one, otherwise the global cap. */
    public static int activeCap(Minecraft client) {
        ModConfig config = ConfigManager.get();
        ServerData server = client.getCurrentServer(); // null in singleplayer
        if (server == null) return config.globalPlayerCap;
        return config.serverCaps.getOrDefault(ModConfig.normalizeAddress(server.ip), config.globalPlayerCap);
    }

    public static void tick(Minecraft client) {
        if (client.level == null || client.player == null) {
            // left the world: give the memory back
            HIDDEN.clear(); HIDDEN.trim();
            PREVIOUS.clear(); PREVIOUS.trim();
            COUNTS.clear(); COUNTS.trim();
            return;
        }
        PREVIOUS.clear();
        PREVIOUS.addAll(HIDDEN);
        HIDDEN.clear();
        int cap = activeCap(client);
        if (cap == ModConfig.UNLIMITED) return;

        List<String> friends = ConfigManager.get().priorityPlayers;
        Entity vehicle = client.player.getVehicle();
        for (Player p : client.level.players()) {
            if (p == client.player) continue;
            boolean priority = p.isCurrentlyGlowing()
                    || p == client.crosshairPickEntity
                    || (vehicle != null && p.getVehicle() == vehicle)
                    || p.getVehicle() == client.player
                    || friends.stream().anyMatch(p.getScoreboardName()::equalsIgnoreCase);
            double score = p.distanceToSqr(client.player);
            if (!PREVIOUS.contains(p.getId())) score *= 0.8; // shown last tick: ranks closer, avoids flicker
            CANDIDATES.add(new Candidate(p, priority, score));
        }
        CANDIDATES.sort(ORDER);

        COUNTS.clear();
        for (Candidate c : CANDIDATES) {
            long chunk = ((long) (c.player.getBlockX() >> 4) << 32) | ((c.player.getBlockZ() >> 4) & 0xFFFFFFFFL);
            int shown = COUNTS.get(chunk);
            if (c.priority || shown < cap) COUNTS.put(chunk, shown + 1);
            else HIDDEN.add(c.player.getId());
        }
        CANDIDATES.clear(); // do not keep player references between ticks
    }
}
