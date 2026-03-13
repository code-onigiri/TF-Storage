package tf.storage.platform.forge.network.packets;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import tf.storage.platform.forge.TFStorageMod;
import tf.storage.platform.forge.block.TFChestBlockEntity;
import tf.storage.platform.forge.item.TFBagItem;
import tf.storage.platform.forge.menu.BagMenu;
import tf.storage.platform.forge.network.GuiActions;
import tf.storage.platform.forge.network.ModNetworking;

public class ActionPacket implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<ActionPacket> TYPE =
        new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(TFStorageMod.MOD_ID, "action"));

    public static final StreamCodec<FriendlyByteBuf, ActionPacket> STREAM_CODEC = StreamCodec.of(
        (buf, pkt) -> {
            buf.writeInt(pkt.guiType);
            buf.writeInt(pkt.action);
            buf.writeInt(pkt.elementId);
            buf.writeBlockPos(pkt.pos);
        },
        buf -> new ActionPacket(buf.readInt(), buf.readInt(), buf.readInt(), buf.readBlockPos())
    );

    private final int guiType;
    private final int action;
    private final int elementId;
    private final BlockPos pos;

    public ActionPacket(int guiType, int action, int elementId, BlockPos pos) {
        this.guiType = guiType;
        this.action = action;
        this.elementId = elementId;
        this.pos = pos;
    }

    public static ActionPacket forBag(int action, int elementId) {
        return new ActionPacket(GuiActions.GuiType.BAG, action, elementId, BlockPos.ZERO);
    }

    public static ActionPacket forChest(int action, int elementId, BlockPos pos) {
        return new ActionPacket(GuiActions.GuiType.CHEST, action, elementId, pos);
    }

    public static void handle(ActionPacket pkt, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            ServerPlayer player = (ServerPlayer) ctx.player();
            if (player == null) {
                TFStorageMod.LOGGER.error("ActionPacket: player is null");
                return;
            }

            ServerLevel level = player.serverLevel();

            switch (pkt.guiType) {
                case GuiActions.GuiType.CHEST -> {
                    if (level.isLoaded(pkt.pos)) {
                        BlockEntity be = level.getBlockEntity(pkt.pos);
                        if (be instanceof TFChestBlockEntity chest) {
                            chest.performGuiAction(player, pkt.action, pkt.elementId);
                            if (player.containerMenu instanceof tf.storage.platform.forge.menu.ChestMenu menu) {
                                menu.broadcastChanges();
                            }
                        }
                    }
                }
                case GuiActions.GuiType.BAG -> {
                    TFBagItem.performGuiAction(player, pkt.action, pkt.elementId);
                    if (player.containerMenu instanceof BagMenu bagMenu) {
                        bagMenu.refreshAfterAction();
                        bagMenu.broadcastChanges();
                        int slotIndex = bagMenu.getBagMenuSlotIndex();
                        if (slotIndex >= 0) {
                            ModNetworking.sendToPlayer(new SyncSlotPacket(bagMenu.containerId, slotIndex, bagMenu.getContainerItem()), player);
                        }
                    }
                }
            }
        });
    }

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
