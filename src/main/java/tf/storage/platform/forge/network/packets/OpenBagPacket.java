package tf.storage.platform.forge.network.packets;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import tf.storage.core.util.NBTHelper;
import tf.storage.platform.forge.TFStorageMod;
import tf.storage.platform.forge.item.TFBagItem;
import tf.storage.platform.forge.menu.provider.BagMenuProvider;

public class OpenBagPacket implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<OpenBagPacket> TYPE =
        new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(TFStorageMod.MOD_ID, "open_bag"));

    public static final StreamCodec<FriendlyByteBuf, OpenBagPacket> STREAM_CODEC = StreamCodec.of(
        (buf, pkt) -> {},
        buf -> new OpenBagPacket()
    );

    public OpenBagPacket() {}

    public static void handle(OpenBagPacket pkt, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            ServerPlayer player = (ServerPlayer) ctx.player();
            if (player == null) {
                TFStorageMod.LOGGER.error("OpenBagPacket: player is null");
                return;
            }

            ItemStack bagStack = TFBagItem.getOpenableBag(player);

            if (!bagStack.isEmpty()) {
                NBTHelper.getUUIDFromItemStack(bagStack, "UUID", true);

                if (player.containerMenu != null) {
                    player.containerMenu.broadcastChanges();
                }

                player.openMenu(new BagMenuProvider(bagStack), buf -> {
                    ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, bagStack);
                });

                TFStorageMod.LOGGER.debug("OpenBagPacket: Opening bag GUI for player {}", player.getName().getString());
            }
        });
    }

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
