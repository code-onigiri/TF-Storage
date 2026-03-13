package tf.storage.platform.forge;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import tf.storage.core.util.CardHelper;
import tf.storage.platform.forge.client.screen.BagScreen;
import tf.storage.platform.forge.client.screen.ChestScreen;
import tf.storage.platform.forge.config.TFStorageConfig;
import tf.storage.platform.forge.network.ModNetworking;


/**
 * TF Storage - 主模组类
 * 
 * @author TinyFish3714
 * @version 1.21.1-1.0.0
 */
@Mod(TFStorageMod.MOD_ID)
public class TFStorageMod {

    public static final String MOD_ID = "tfstorage";
    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

    public TFStorageMod(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.CLIENT, TFStorageConfig.CLIENT_SPEC);

        ModRegistry.register(modEventBus);
        modEventBus.register(ModNetworking.class);

        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::registerMenuScreens);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(() -> CardHelper.setMemoryCardId(MOD_ID + ":tfunit_6b"));
    }

    private void registerMenuScreens(final RegisterMenuScreensEvent event) {
        event.register(ModRegistry.TF_CHEST_MENU.get(), ChestScreen::new);
        event.register(ModRegistry.TF_BAG_MENU.get(), BagScreen::new);
    }
}
