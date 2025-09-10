package net.yiran.effectlib.effects.weapon;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.yiran.effecthelper.api.GuiStatBarBuilder;
import org.yiran.effecthelper.api.MyUtil;
import org.yiran.effecthelper.api.register.IEffectRegister;
import org.yiran.effecthelper.api.register.YiEffectRegister;
import se.mickelus.tetra.effect.ItemEffect;
import se.mickelus.tetra.gui.stats.StatsHelper;
import se.mickelus.tetra.gui.stats.bar.GuiStatBar;
import se.mickelus.tetra.gui.stats.getter.IStatGetter;
import se.mickelus.tetra.gui.stats.getter.LabelGetterBasic;
import se.mickelus.tetra.gui.stats.getter.StatGetterEffectLevel;
import se.mickelus.tetra.gui.stats.getter.TooltipGetterInteger;

@YiEffectRegister
public class SneakStrike implements IEffectRegister {
    public static ItemEffect INSTANCE = ItemEffect.get("yi:sneak_strike");
    public static IStatGetter LevelGetter = new StatGetterEffectLevel(INSTANCE);

    @Override
    public GuiStatBar getBar() {
        return new GuiStatBarBuilder(INSTANCE)
                .setMax(150)
                .build();
        /*
        return new GuiStatBar(
                0, 0, StatsHelper.barLength,
                MyUtil.getNameKey(INSTANCE),
                0, 150, false, LevelGetter,
                LabelGetterBasic.integerLabel,
                new TooltipGetterInteger(MyUtil.getTooltipKey(INSTANCE), LevelGetter)
        );
         */
    }

    @SubscribeEvent
    public void onHurt(LivingHurtEvent event) {
        var attacker = event.getSource().getEntity();
        if (!(attacker instanceof LivingEntity livingAttacker) || !livingAttacker.isCrouching()) return;
        var stack = livingAttacker.getMainHandItem();
        var item = MyUtil.cast(stack.getItem());
        if (item == null) return;
        var level = item.getEffectLevel(stack, INSTANCE);
        if (level <= 0) return;
        level+=100;
        var amount = event.getAmount();
        event.setAmount(amount * level * 0.01f);
    }
}
