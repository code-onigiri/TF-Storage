package tf.storage.platform.forge.network;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.bus.api.SubscribeEvent;
import tf.storage.platform.forge.TFStorageMod;
import tf.storage.platform.forge.network.packets.ActionPacket;
import tf.storage.platform.forge.network.packets.OpenBagPacket;
import tf.storage.platform.forge.network.packets.SyncSlotPacket;
import tf.storage.platform.forge.network.packets.SyncMultipleSlotsPacket;

/**
 * Network handler for TF Storage mod.
 * Uses NeoForge 1.21.1 IPayload-based packet registration.
 */
public class ModNetworking {

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(TFStorageMod.MOD_ID);

        // Server-bound packets (client -> server)
        registrar.playToServer(
            ActionPacket.TYPE,
            ActionPacket.STREAM_CODEC,
            ActionPacket::handle
        );

        registrar.playToServer(
            OpenBagPacket.TYPE,
            OpenBagPacket.STREAM_CODEC,
            OpenBagPacket::handle
        );

        // Client-bound packets (server -> client)
        registrar.playToClient(
            SyncSlotPacket.TYPE,
            SyncSlotPacket.STREAM_CODEC,
            SyncSlotPacket::handle
        );

        registrar.playToClient(
            SyncMultipleSlotsPacket.TYPE,
            SyncMultipleSlotsPacket.STREAM_CODEC,
            SyncMultipleSlotsPacket::handle
        );

        TFStorageMod.LOGGER.info("TF Storage network packets registered");
    }

    /**
     * Send a packet to a specific player.
     */
    public static <MSG extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> void sendToPlayer(MSG message, ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, message);
    }

    /**
     * Send a packet to the server.
     */
    public static <MSG extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> void sendToServer(MSG message) {
        PacketDistributor.sendToServer(message);
    }

    /**
     * Send a packet to all players.
     */
    public static <MSG extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> void sendToAll(MSG message) {
        PacketDistributor.sendToAllPlayers(message);
    }
}
