package net.yiran.effectlib.effects.tool;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.yiran.effecthelper.api.GuiStatBarBuilder;
import org.yiran.effecthelper.api.MyUtil;
import org.yiran.effecthelper.api.register.IEffectRegister;
import org.yiran.effecthelper.api.register.YiEffectRegister;
import se.mickelus.tetra.effect.ItemEffect;
import se.mickelus.tetra.gui.stats.StatsHelper;
import se.mickelus.tetra.gui.stats.bar.GuiStatBar;
import se.mickelus.tetra.gui.stats.getter.*;

@YiEffectRegister
public class MinerBlessing implements IEffectRegister {
    public static final ItemEffect INSTANCE = ItemEffect.get("yi:miner_blessing");
    public static IStatGetter LevelGetter = new StatGetterEffectLevel(INSTANCE);
    public static IStatGetter EfficiencyGetter = new StatGetterEffectEfficiency(INSTANCE, 10);

    @Override
    public GuiStatBar getBar() {
        return new GuiStatBarBuilder(INSTANCE)
                .setTooltipGetterMulti(
                        StatsHelper.withStats(LevelGetter, EfficiencyGetter),
                        StatsHelper.withFormat(StatFormat.noDecimal, StatFormat.noDecimal)
                )
                .build();
    }

    @SubscribeEvent
    public void onBroken(PlayerEvent.BreakSpeed event) {
        var stack = event.getEntity().getMainHandItem();
        var item = MyUtil.cast(stack.getItem());
        if (item == null) return;
        var level = item.getEffectLevel(stack, INSTANCE);
        if (level <= 0) return;
        if (event.getPosition().isEmpty()) return;
        var pos = event.getPosition().get();
        var hardness = event.getState().getDestroySpeed(event.getEntity().level(), pos);
        if (hardness <= 0 || level < hardness) return;
        var efficiency = item.getEffectEfficiency(stack, INSTANCE) + 1;
        var speed = event.getNewSpeed();
        event.setNewSpeed(efficiency * speed * 0.1f * hardness);

    }

}
