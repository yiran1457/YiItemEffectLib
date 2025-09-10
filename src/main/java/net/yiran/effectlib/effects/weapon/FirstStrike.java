package net.yiran.effectlib.effects.weapon;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.yiran.effecthelper.api.GuiStatBarBuilder;
import org.yiran.effecthelper.api.MyUtil;
import org.yiran.effecthelper.api.register.IEffectRegister;
import org.yiran.effecthelper.api.register.YiEffectRegister;
import se.mickelus.tetra.effect.ItemEffect;
import se.mickelus.tetra.gui.stats.bar.GuiStatBar;
import se.mickelus.tetra.gui.stats.getter.IStatGetter;
import se.mickelus.tetra.gui.stats.getter.StatGetterEffectLevel;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

@YiEffectRegister
public class FirstStrike implements IEffectRegister {
    public static final ItemEffect INSTANCE = ItemEffect.get("yi:first_strike");
    public static final IStatGetter LevelGetter = new StatGetterEffectLevel(INSTANCE, 10);
    public static Cache<String, List<String>> cache = CacheBuilder.newBuilder().maximumSize(500).expireAfterWrite(10, TimeUnit.MINUTES).build();

    @Override
    public GuiStatBar getBar() {
        return new GuiStatBarBuilder(INSTANCE)
                .setMax(10)
                .setTooltipGetterInteger(LevelGetter)
                .build();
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
        level += 10;
        var items = cache.getIfPresent(event.getEntity().getStringUUID());
        var id = stack.getOrCreateTag().getString("id");
        if (items == null) {
            cache.put(event.getEntity().getStringUUID(), new ArrayList<>(List.of(id)));
        } else {
            if (items.contains(id))
                return;
            items.add(id);
        }
        event.setAmount(event.getAmount() * level / 10);
    }

}
