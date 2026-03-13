package tf.storage.platform.forge.event;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.bus.api.SubscribeEvent;
import tf.storage.platform.forge.TFStorageMod;
import tf.storage.platform.forge.client.screen.BagScreen;

/**
 * PotionEffectHudHandler - 处理HUD药水效果显示
 * 当TFbag界面打开时隐藏原生的药水效果HUD
 */
@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(modid = TFStorageMod.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public class PotionEffectHudHandler {

    /**
     * 在TFbag界面打开时隐藏原生药水效果HUD
     */
    @SubscribeEvent
    public static void onRenderGuiOverlayPre(RenderGuiLayerEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        Screen currentScreen = mc.screen;
        
        // 检查是否是TFbag界面
        if (currentScreen instanceof BagScreen) {
            // 取消渲染药水效果HUD
            if (event.getName().equals(VanillaGuiLayers.EFFECTS)) {
                event.setCanceled(true);
            }
        }
    }
}
