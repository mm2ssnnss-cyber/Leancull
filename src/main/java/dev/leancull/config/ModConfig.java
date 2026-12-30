package dev.leancull.config;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Plain data, serialised with Gson. Only touched from the client/render thread. */
public final class ModConfig {
    public static final int UNLIMITED = -1;

    public boolean cullEntities = true;
    public boolean cullBlockEntities = true;
    /** Extra degrees around the screen's corner angle. Higher = less pop-in, less culling. */
    public double marginDegrees = 15;
    /** Nothing closer than this is ever culled by the view cone. */
    public double safeDistance = 8;

    /** Players rendered per chunk column. -1 = unlimited, 0 = priority players only. */
    public int globalPlayerCap = UNLIMITED;
    public Map<String, Integer> serverCaps = new LinkedHashMap<>();
    /** Names that are always rendered. Edit in the JSON file. */
    public List<String> priorityPlayers = new ArrayList<>();

    /** 0 = leave the render distance alone. */
    public int renderDistanceCap = 0;

    public static String normalizeAddress(String address) {
        String a = address.trim().toLowerCase(Locale.ROOT);
        if (a.endsWith(":25565")) a = a.substring(0, a.length() - 6);
        if (a.endsWith(".")) a = a.substring(0, a.length() - 1);
        return a;
    }

    /** Repairs hand-edited or partial files. */
    void sanitize() {
        marginDegrees = Double.isFinite(marginDegrees) ? Math.max(0, Math.min(90, marginDegrees)) : 15;
        safeDistance = Double.isFinite(safeDistance) ? Math.max(0, Math.min(128, safeDistance)) : 8;
        globalPlayerCap = Math.max(UNLIMITED, globalPlayerCap);
        renderDistanceCap = renderDistanceCap <= 0 ? 0 : Math.max(2, Math.min(32, renderDistanceCap));
        Map<String, Integer> clean = new LinkedHashMap<>();
        if (serverCaps != null) {
            serverCaps.forEach((k, v) -> {
                if (v != null) clean.put(normalizeAddress(k), Math.max(UNLIMITED, v));
            });
        }
        serverCaps = clean;
        if (priorityPlayers == null) priorityPlayers = new ArrayList<>();
        priorityPlayers.removeIf(n -> n == null);
    }
}
