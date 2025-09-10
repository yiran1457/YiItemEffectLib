package net.yiran.effectlib.effects.weapon;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.yiran.effecthelper.api.GuiStatBarBuilder;
import org.yiran.effecthelper.api.MyUtil;
import org.yiran.effecthelper.api.register.IEffectRegister;
import org.yiran.effecthelper.api.register.YiEffectRegister;
import se.mickelus.tetra.effect.ItemEffect;
import se.mickelus.tetra.gui.stats.bar.GuiStatBar;

@YiEffectRegister
public class Harmony implements IEffectRegister {
    public static final ItemEffect INSTANCE = ItemEffect.get("yi:harmony");

    @Override
    public GuiStatBar getBar() {
        return new GuiStatBarBuilder(INSTANCE)
                .setTooltipGetterMulti()
                .build();
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onHurt(LivingAttackEvent event) {
        var hurtEntity = event.getEntity();
        var stack = hurtEntity.getMainHandItem();
        var item = MyUtil.cast(stack.getItem());
        if (item == null) return;
        if (!(hurtEntity.level() instanceof ServerLevel serverLevel)) return;
        var level = item.getEffectLevel(stack, INSTANCE);
        var efficiency = item.getEffectEfficiency(stack, INSTANCE);
        if (level <= 0 || efficiency <= 0) return;
        if (hurtEntity.hasEffect(MobEffects.INVISIBILITY)) {
            efficiency *= 2;
        }
        /*
        var a = serverLevel.getLightEmission(hurtEntity.blockPosition());
        var b = serverLevel.getBrightness(LightLayer.BLOCK, hurtEntity.blockPosition());
        var c = serverLevel.getBrightness(LightLayer.SKY, hurtEntity.blockPosition());
        var d = serverLevel.getSkyDarken();
        var e = serverLevel.getMaxLocalRawBrightness(hurtEntity.blockPosition(), 0);
        var light = serverLevel.getLightEngine().getRawBrightness(hurtEntity.blockPosition(), 0);
         */
        var light =getLight(serverLevel,hurtEntity.blockPosition());
        var change = Math.min(level, efficiency * light);
        if (hurtEntity.getRandom().nextInt(100) < change) {
            stack.hurt(Math.min(stack.getMaxDamage() / 100,1), hurtEntity.getRandom(), null);
            event.setCanceled(true);
        }
    }

    public int getLight(Level level, BlockPos pos) {
        return Math.max(level.getBrightness(LightLayer.BLOCK, pos), level.getBrightness(LightLayer.SKY, pos) - level.getSkyDarken());
    }
}
