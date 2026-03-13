package tf.storage.platform.forge.crafting;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipePattern;

public class PreserveNbtRecipeSerializer implements RecipeSerializer<PreserveNbtRecipe> {

    private static final MapCodec<PreserveNbtRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            com.mojang.serialization.Codec.STRING.optionalFieldOf("group", "")
                    .forGetter(PreserveNbtRecipe::getGroup),
            CraftingBookCategory.CODEC.optionalFieldOf("category", CraftingBookCategory.MISC)
                    .forGetter(PreserveNbtRecipe::category),
            ShapedRecipePattern.MAP_CODEC.forGetter(PreserveNbtRecipe::getPatternData),
            ItemStack.STRICT_CODEC.fieldOf("result").forGetter(PreserveNbtRecipe::getResultData),
            com.mojang.serialization.Codec.BOOL.optionalFieldOf("show_notification", true)
                    .forGetter(PreserveNbtRecipe::showNotification)
    ).apply(instance, PreserveNbtRecipe::new));

    private static final StreamCodec<RegistryFriendlyByteBuf, PreserveNbtRecipe> STREAM_CODEC = StreamCodec.of(
            PreserveNbtRecipeSerializer::toNetwork,
            PreserveNbtRecipeSerializer::fromNetwork
    );

    @Override
    public MapCodec<PreserveNbtRecipe> codec() {
        return CODEC;
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, PreserveNbtRecipe> streamCodec() {
        return STREAM_CODEC;
    }

    private static PreserveNbtRecipe fromNetwork(RegistryFriendlyByteBuf buffer) {
        String group = buffer.readUtf();
        CraftingBookCategory category = CraftingBookCategory.STREAM_CODEC.decode(buffer);
        ShapedRecipePattern pattern = ShapedRecipePattern.STREAM_CODEC.decode(buffer);
        ItemStack result = ItemStack.STREAM_CODEC.decode(buffer);
        boolean showNotification = buffer.readBoolean();
        return new PreserveNbtRecipe(group, category, pattern, result, showNotification);
    }

    private static void toNetwork(RegistryFriendlyByteBuf buffer, PreserveNbtRecipe recipe) {
        buffer.writeUtf(recipe.getGroup());
        CraftingBookCategory.STREAM_CODEC.encode(buffer, recipe.category());
        ShapedRecipePattern.STREAM_CODEC.encode(buffer, recipe.getPatternData());
        ItemStack.STREAM_CODEC.encode(buffer, recipe.getResultData());
        buffer.writeBoolean(recipe.showNotification());
    }
}
