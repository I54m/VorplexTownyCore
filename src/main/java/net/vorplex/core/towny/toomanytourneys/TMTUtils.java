package net.vorplex.core.towny.toomanytourneys;

import com.comphenix.protocol.ProtocolLibrary;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.vorplex.core.towny.VorplexTownyCore;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class TMTUtils {

    private static final VorplexTownyCore mainPlugin = VorplexTownyCore.getInstance();
    private static final NamespacedKey HIDE_KEY = new NamespacedKey(mainPlugin, "hide_tourney");
    // key used by the standalone TooManyTourneys plugin, only used to migrate old toggles
    private static final NamespacedKey LEGACY_HIDE_KEY = new NamespacedKey("toomanytourneys", "hide_tourney");

    private static volatile String MARKER = "[TMT]";
    private static boolean enabled = false;

    // read from the ProtocolLib packet thread so this has to be a concurrent set
    public static final Set<UUID> shouldHide = ConcurrentHashMap.newKeySet();

    public static boolean isEnabled() {
        return enabled;
    }

    public static String getMarker() {
        return MARKER;
    }

    // Only call this once ProtocolLib has been detected, it is the only place ProtocolLib classes get touched
    public static void setup() {
        loadConfig();

        TMTListeners listeners = new TMTListeners();
        mainPlugin.getServer().getPluginManager().registerEvents(listeners, mainPlugin);
        ProtocolLibrary.getProtocolManager().addPacketListener(listeners);

        // covers /reload or plugman, players already online won't fire a join event
        Bukkit.getOnlinePlayers().forEach(TMTUtils::loadPlayer);

        enabled = true;
        mainPlugin.getComponentLogger().info(Component.text("TooManyTourneys enabled! Marker: " + MARKER).color(NamedTextColor.GREEN));
    }

    public static void loadConfig() {
        MARKER = mainPlugin.getConfig().getString("too_many_tourneys.marker", "[TMT]");
        if (MARKER.isEmpty())
            mainPlugin.getComponentLogger().warn("too_many_tourneys.marker is empty! Tournament messages will not be toggleable.");
    }

    public static void loadPlayer(Player player) {
        PersistentDataContainer pdc = player.getPersistentDataContainer();

        // move toggles over from the standalone plugin so players don't have to toggle again
        if (pdc.has(LEGACY_HIDE_KEY, PersistentDataType.BOOLEAN)) {
            pdc.set(HIDE_KEY, PersistentDataType.BOOLEAN, pdc.getOrDefault(LEGACY_HIDE_KEY, PersistentDataType.BOOLEAN, false));
            pdc.remove(LEGACY_HIDE_KEY);
        }

        if (pdc.getOrDefault(HIDE_KEY, PersistentDataType.BOOLEAN, false))
            shouldHide.add(player.getUniqueId());
    }

    public static void unloadPlayer(Player player) {
        shouldHide.remove(player.getUniqueId());
    }

    public static boolean isHidden(Player player) {
        return shouldHide.contains(player.getUniqueId());
    }

    // returns the new state, true = messages are now hidden
    public static boolean toggle(Player player) {
        PersistentDataContainer pdc = player.getPersistentDataContainer();
        boolean hide = !pdc.getOrDefault(HIDE_KEY, PersistentDataType.BOOLEAN, false);

        pdc.set(HIDE_KEY, PersistentDataType.BOOLEAN, hide);
        if (hide) shouldHide.add(player.getUniqueId());
        else shouldHide.remove(player.getUniqueId());

        return hide;
    }
}