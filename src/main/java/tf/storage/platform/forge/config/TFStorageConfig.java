package tf.storage.platform.forge.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class TFStorageConfig {
    public static final ModConfigSpec CLIENT_SPEC;
    public static final Client CLIENT;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        CLIENT = new Client(builder);
        CLIENT_SPEC = builder.build();
    }

    private TFStorageConfig() {
    }

    public static final class Client {
        public final ModConfigSpec.BooleanValue tfBagOpenRequiresSneak;

        private Client(ModConfigSpec.Builder builder) {
            builder.push("client");
            tfBagOpenRequiresSneak = builder
                .comment("Invert the sneak behavior when opening TF Bag instead of the vanilla inventory")
                .define("tfBagOpenRequiresSneak", false);
            builder.pop();
        }
    }
}
