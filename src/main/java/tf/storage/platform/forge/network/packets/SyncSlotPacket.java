package tf.storage.platform.forge.network.packets;

import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import tf.storage.core.util.NBTHelper;
import tf.storage.platform.forge.TFStorageMod;
import tf.storage.platform.forge.menu.BaseMenu;

public class SyncSlotPacket implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<SyncSlotPacket> TYPE =
        new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(TFStorageMod.MOD_ID, "sync_slot"));

    public static final StreamCodec<FriendlyByteBuf, SyncSlotPacket> STREAM_CODEC = StreamCodec.of(
        (buf, pkt) -> {
            buf.writeInt(pkt.containerId);
            buf.writeShort(pkt.slotNum);
            if (pkt.stack.isEmpty()) {
                buf.writeNbt(null);
            } else {
                buf.writeNbt(NBTHelper.storeItemStackInTag(pkt.stack, new CompoundTag()));
            }
        },
        buf -> {
            int containerId = buf.readInt();
            int slotNum = buf.readShort();
            CompoundTag tag = buf.readNbt();
            ItemStack stack = tag != null ? NBTHelper.loadItemStackFromTag(tag) : ItemStack.EMPTY;
            return new SyncSlotPacket(containerId, slotNum, stack);
        }
    );

    private final int containerId;
    private final int slotNum;
    private final ItemStack stack;

    public SyncSlotPacket(int containerId, int slotNum, ItemStack stack) {
        this.containerId = containerId;
        this.slotNum = slotNum;
        this.stack = stack;
    }

    public static void handle(SyncSlotPacket pkt, IPayloadContext ctx) {
        ctx.enqueueWork(pkt::handleClient);
    }

    @OnlyIn(Dist.CLIENT)
    private void handleClient() {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;

        if (player == null) {
            TFStorageMod.LOGGER.error("SyncSlotPacket: player is null");
            return;
        }

        if (player.containerMenu instanceof BaseMenu menu && containerId == menu.containerId) {
            menu.syncStackInSlot(slotNum, stack);
        }
    }

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
