package net.yiran.effectlib.effects.weapon;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.yiran.effectlib.effects.getter.TetanusStatGetter;
import org.yiran.effecthelper.api.GuiStatBarBuilder;
import org.yiran.effecthelper.api.MyUtil;
import org.yiran.effecthelper.api.register.IEffectRegister;
import org.yiran.effecthelper.api.register.YiEffectRegister;
import se.mickelus.tetra.effect.ItemEffect;
import se.mickelus.tetra.gui.stats.StatsHelper;
import se.mickelus.tetra.gui.stats.bar.GuiStatBar;
import se.mickelus.tetra.gui.stats.getter.*;

@YiEffectRegister
public class Tetanus implements IEffectRegister {
    public static final ItemEffect INSTANCE = ItemEffect.get("yi:tetanus");
    public static final IStatGetter levelGetter = new StatGetterEffectLevel(INSTANCE);
    public static final IStatGetter tetanusGetter = new TetanusStatGetter();

    @Override
    public GuiStatBar getBar() {
        return new GuiStatBarBuilder(INSTANCE)
                .setTooltipGetterMulti(
                        StatsHelper.withStats(levelGetter,tetanusGetter),
                        StatsHelper.withFormat(StatFormat.noDecimal,StatFormat.noDecimal)
                )
                .setStatGetter(levelGetter)
                .build();
    }

    @SubscribeEvent
    public void onHurt(LivingHurtEvent event) {
        var attacker = event.getSource().getEntity();
        if (!(attacker instanceof LivingEntity entity)) return;
        var stack = entity.getMainHandItem();
        var item = MyUtil.cast(stack.getItem());
        if (item == null) return;
        var level = item.getEffectLevel(stack, INSTANCE);
        if (level <= 0) return;
        level +=100;
        var bounds = TetanusStatGetter.getBounds(stack);
        if (bounds == 0) return;
        event.setAmount(event.getAmount() * bounds * level/100f);
    }
}
