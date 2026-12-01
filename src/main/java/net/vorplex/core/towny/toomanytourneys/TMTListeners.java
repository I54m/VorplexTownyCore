package net.vorplex.core.towny.toomanytourneys;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.events.ListenerPriority;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.wrappers.WrappedChatComponent;
import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import net.vorplex.core.towny.VorplexTownyCore;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class TMTListeners extends PacketAdapter implements Listener {

    public TMTListeners() {
        super(VorplexTownyCore.getInstance(), ListenerPriority.NORMAL, PacketType.Play.Server.SYSTEM_CHAT);
    }

    @Override
    public void onPacketSending(PacketEvent event) {
        final String marker = TMTUtils.getMarker();
        if (marker.isEmpty()) return;
        if (event.isPlayerTemporary()) return;

        PacketContainer packet = event.getPacket();
        // true = action bar, we only touch chat
        if (packet.getBooleans().read(0)) return;

        WrappedChatComponent chatComponent = packet.getChatComponents().read(0);
        if (chatComponent == null) return;

        Component message = GsonComponentSerializer.gson().deserialize(chatComponent.getJson());
        String plain = PlainTextComponentSerializer.plainText().serialize(message);
        if (!plain.contains(marker)) return;

        // player has tournament messages toggled off
        if (TMTUtils.isHidden(event.getPlayer())) {
            event.setCancelled(true);
            return;
        }

        // strip the marker for everyone that still sees the message
        Component cleaned = message.replaceText(b -> b.matchLiteral(marker).replacement(""));
        PacketContainer copy = packet.deepClone();
        copy.getChatComponents().write(0,
                WrappedChatComponent.fromJson(GsonComponentSerializer.gson().serialize(cleaned)));
        event.setPacket(copy);
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        TMTUtils.loadPlayer(event.getPlayer());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        TMTUtils.unloadPlayer(event.getPlayer());
    }

    // onChat and onCommand stop players from putting the marker in their own messages
    @EventHandler(priority = EventPriority.LOWEST)
    public void onChat(AsyncChatEvent event) {
        final String marker = TMTUtils.getMarker();
        if (marker.isEmpty()) return;
        event.message(event.message().replaceText(b -> b.matchLiteral(marker).replacement("")));
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onCommand(PlayerCommandPreprocessEvent event) {
        final String marker = TMTUtils.getMarker();
        if (marker.isEmpty()) return;
        if (event.getMessage().contains(marker))
            event.setMessage(event.getMessage().replace(marker, ""));
    }
}