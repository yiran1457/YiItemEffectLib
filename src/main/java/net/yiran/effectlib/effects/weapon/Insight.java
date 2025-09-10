package net.yiran.effectlib.effects.weapon;

import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.yiran.effecthelper.api.GuiStatBarBuilder;
import org.yiran.effecthelper.api.MyUtil;
import org.yiran.effecthelper.api.register.IEffectRegister;
import org.yiran.effecthelper.api.register.YiEffectRegister;
import se.mickelus.tetra.effect.ItemEffect;
import se.mickelus.tetra.gui.stats.bar.GuiStatBar;

@SuppressWarnings("all")
@YiEffectRegister
public class Insight implements IEffectRegister {
    public static final ItemEffect INSTANCE = ItemEffect.get("yi:insight");

    @Override
    public GuiStatBar getBar() {
        return new GuiStatBarBuilder(INSTANCE).build();
    }

    @SubscribeEvent
    public void onDamage(LivingDamageEvent event) {
        var attacker = event.getSource().getEntity();
        if (!(attacker instanceof LivingEntity livingAttacker)) return;
        var stack = livingAttacker.getMainHandItem();
        var item = MyUtil.cast(stack.getItem());
        if (item == null) return;
        var level = item.getEffectLevel(stack, INSTANCE);
        if (level <= 0) return;
        var hurtEntity = event.getEntity();
        var originTime = hurtEntity.invulnerableTime;
        hurtEntity.invulnerableTime = Math.max((int) (originTime * (1 - level / 100f)), 0);
    }
}
