package net.yiran.effectlib.effects.tool;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.server.ServerLifecycleHooks;
import org.yiran.effecthelper.api.GuiStatBarBuilder;
import org.yiran.effecthelper.api.MyUtil;
import org.yiran.effecthelper.api.event.BlockDropsEvent;
import org.yiran.effecthelper.api.register.IEffectRegister;
import org.yiran.effecthelper.api.register.YiEffectRegister;
import se.mickelus.tetra.effect.ItemEffect;
import se.mickelus.tetra.gui.stats.bar.GuiStatBar;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;


@YiEffectRegister
public class AutoSmelting implements IEffectRegister {
    public static final ItemEffect INSTANCE = ItemEffect.get("yi:auto_smelting");
    public static Map<ItemStack, ItemStack> CACHE = new HashMap<>();

    @Override
    public GuiStatBar getBar() {
        return new GuiStatBarBuilder(INSTANCE).setMax(1).build();
    }

    @SubscribeEvent
    public void onDrop(BlockDropsEvent event) {
        var stack = event.getTool();
        var item = MyUtil.cast(stack.getItem());
        if (item == null) return;
        if (stack.getEnchantmentLevel(Enchantments.SILK_TOUCH) > 0) return;
        if (item.getEffectLevel(stack, INSTANCE) > 0)
            event.setDrops(event.getDrops().stream().map(AutoSmelting::getSmeltingItem).toList());
    }

    public static ItemStack getSmeltingItem(ItemStack stack) {
        var count = stack.getCount();
        stack = AutoSmelting.findSmeltingItem(stack.copyWithCount(1));
        stack.setCount(count);
        return stack;
    }

    public static ItemStack findSmeltingItem(ItemStack itemStack) {
        if (CACHE.containsKey(itemStack)) {
            return CACHE.get(itemStack);
        }
        var server = ServerLifecycleHooks.getCurrentServer();
        Optional<ItemStack> result;
        result = findInRecipe(RecipeType.SMELTING, server, itemStack);
        if (result.isPresent()) {
            CACHE.put(itemStack, result.get());
            return result.get();
        }
        result = findInRecipe(RecipeType.BLASTING, server, itemStack);
        if (result.isPresent()) {
            CACHE.put(itemStack, result.get());
            return result.get();
        }
        result = findInRecipe(RecipeType.SMOKING, server, itemStack);
        if (result.isPresent()) {
            CACHE.put(itemStack, result.get());
            return result.get();
        }
        CACHE.put(itemStack, itemStack);
        return itemStack;
    }

    public static <T extends Recipe<Container>> Optional<ItemStack> findInRecipe(RecipeType<T> recipeType, MinecraftServer server, ItemStack itemStack) {
        return server.getRecipeManager().getAllRecipesFor(recipeType).stream()
                .filter(smeltingRecipe -> smeltingRecipe.getIngredients().get(0).test(itemStack))
                .map(smeltingRecipe -> smeltingRecipe.getResultItem(server.registryAccess()))
                .findFirst();
    }
}
