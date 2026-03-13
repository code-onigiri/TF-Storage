package tf.storage.platform.forge.crafting;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.level.Level;
import tf.storage.platform.forge.ModRegistry;
import tf.storage.platform.forge.item.TFUnitItem;

public class PreserveNbtRecipe extends ShapedRecipe {

    private final ShapedRecipePattern patternData;
    private final ItemStack resultData;
    private final boolean showNotificationData;

    public PreserveNbtRecipe(String group, CraftingBookCategory category, ShapedRecipePattern pattern, ItemStack result, boolean showNotification) {
        super(group, category, pattern, result, showNotification);
        this.patternData = pattern;
        this.resultData = result;
        this.showNotificationData = showNotification;
    }

    public PreserveNbtRecipe(String group, CraftingBookCategory category, ShapedRecipePattern pattern, ItemStack result) {
        super(group, category, pattern, result);
        this.patternData = pattern;
        this.resultData = result;
        this.showNotificationData = true;
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        ItemStack result = super.assemble(input, registries);
        if (result.isEmpty()) {
            return result;
        }

        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            // 检查输入物品和输出物品是否都是TFUnitItem类型，并且输入物品有Component数据
            // 这样可以支持TFUnitItem在不同等级之间升级时继承Component数据
            if (!stack.isEmpty() && stack.get(DataComponents.CUSTOM_DATA) != null && stack.getItem() instanceof TFUnitItem && result.getItem() instanceof TFUnitItem) {
                CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
                if (customData != null) {
                    result.set(DataComponents.CUSTOM_DATA, CustomData.of(customData.copyTag()));
                }
                break;
            }
        }

        return result;
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return super.matches(input, level);
    }

    public ShapedRecipePattern getPatternData() {
        return this.patternData;
    }

    public ItemStack getResultData() {
        return this.resultData;
    }

    @Override
    public boolean showNotification() {
        return this.showNotificationData;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRegistry.PRESERVE_NBT_RECIPE.get();
    }

    @Override
    public RecipeType<?> getType() {
        return RecipeType.CRAFTING;
    }
}
