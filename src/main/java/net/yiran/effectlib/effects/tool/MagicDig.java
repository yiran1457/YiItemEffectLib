package net.yiran.effectlib.effects.tool;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.yiran.effecthelper.api.GuiStatBarBuilder;
import org.yiran.effecthelper.api.MyUtil;
import org.yiran.effecthelper.api.register.IEffectRegister;
import org.yiran.effecthelper.api.register.YiEffectRegister;
import se.mickelus.tetra.effect.ItemEffect;
import se.mickelus.tetra.gui.stats.StatsHelper;
import se.mickelus.tetra.gui.stats.bar.GuiStatBar;
import se.mickelus.tetra.gui.stats.getter.IStatGetter;
import se.mickelus.tetra.gui.stats.getter.StatFormat;
import se.mickelus.tetra.gui.stats.getter.StatGetterEffectLevel;

@YiEffectRegister
public class MagicDig implements IEffectRegister {
    public static final ItemEffect INSTANCE = ItemEffect.get("yi:magic_dig");
    public static final IStatGetter levelGetter = new StatGetterEffectLevel(INSTANCE, 0.5);
    public static final IStatGetter MagicGetter = new IStatGetter() {
        @Override
        public double getValue(Player player, ItemStack itemStack) {
            return getMagicPoint(itemStack);
        }

        @Override
        public double getValue(Player player, ItemStack itemStack, String s) {
            var item = MyUtil.cast(itemStack.getItem());
            if (item == null) return 0;
            return item.getModuleFromSlot(itemStack, s).getMagicCapacity(itemStack);
        }

        @Override
        public double getValue(Player player, ItemStack itemStack, String s, String s1) {
            return 0;
        }
    };
    public static final IStatGetter MagicBoundsGetter = new IStatGetter() {
        @Override
        public double getValue(Player player, ItemStack itemStack) {
            return MagicGetter.getValue(player, itemStack)*levelGetter.getValue(player, itemStack);
        }

        @Override
        public double getValue(Player player, ItemStack itemStack, String s) {
            return MagicGetter.getValue(player, itemStack, s)*levelGetter.getValue(player, itemStack,s);
        }

        @Override
        public double getValue(Player player, ItemStack itemStack, String s, String s1) {
            return MagicGetter.getValue(player, itemStack, s, s1)*levelGetter.getValue(player, itemStack,s,s1) ;
        }
    };

    @Override
    public GuiStatBar getBar() {
        return new GuiStatBarBuilder(INSTANCE)
                .setMax(20)
                .setSegmented(true)
                .setTooltipGetterMulti(
                        StatsHelper.withStats(levelGetter, MagicGetter,MagicBoundsGetter),
                        StatsHelper.withFormat(StatFormat.oneDecimal, StatFormat.noDecimal,StatFormat.oneDecimal)
                )
                .build();
    }

    public static int getMagicPoint(ItemStack stack) {
        var item = MyUtil.cast(stack.getItem());
        if (item == null) return 0;
        return item.getAllModules(stack)
                .stream()
                .mapToInt(module -> module.getMagicCapacity(stack))
                .sum();
    }

    @SubscribeEvent
    public void onBreak(PlayerEvent.BreakSpeed event) {
        var player = event.getEntity();
        var stack = player.getMainHandItem();
        var item = MyUtil.cast(stack.getItem());
        if (item == null) return;
        var level = item.getEffectLevel(stack, INSTANCE);
        if (level <= 0) return;
        var magic = getMagicPoint(stack);
        event.setNewSpeed(event.getNewSpeed() * (1 + magic * level * 0.005f));
    }
}
