package net.yiran.effectlib.effects.weapon;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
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
import se.mickelus.tetra.gui.stats.getter.*;

@YiEffectRegister
public class Combo implements IEffectRegister {
    public static final ItemEffect INSTANCE = ItemEffect.get("yi:combo");
    public static IStatGetter LevelGetter = new StatGetterEffectLevel(INSTANCE,10);
    public static IStatGetter EfficiencyGetter = new StatGetterEffectEfficiency(INSTANCE);
    public static String ComboNbtKey = "Combo";
    public static Codec<ComboData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                    Codec.STRING.optionalFieldOf("UUID", "").forGetter(ComboData::uuid),
                    Codec.FLOAT.optionalFieldOf("bounds", 0f).forGetter(ComboData::bounds)
            ).apply(instance, ComboData::new)
    );

    @Override
    public GuiStatBar getBar() {
        return new GuiStatBarBuilder(INSTANCE)
                .setTooltipGetterMulti(
                        StatsHelper.withStats(LevelGetter, EfficiencyGetter),
                        StatsHelper.withFormat(StatFormat.noDecimal, StatFormat.noDecimal)
                )
                .build();
        /*
        return new GuiStatBar(
                0, 0, StatsHelper.barLength,
                MyUtil.getNameKey(INSTANCE),
                0, 100, false, LevelGetter,
                LabelGetterBasic.integerLabel, new TooltipGetterMultiValue(MyUtil.getTooltipKey(INSTANCE),
                StatsHelper.withStats(LevelGetter, EfficiencyGetter),
                StatsHelper.withFormat(StatFormat.noDecimal, StatFormat.noDecimal)
        ));
         */
    }

    @SubscribeEvent
    public void onHurt(LivingHurtEvent event) {
        var attacker = event.getSource().getEntity();
        if (!(attacker instanceof LivingEntity livingAttacker)) return;
        var stack = livingAttacker.getMainHandItem();
        var item = MyUtil.cast(stack.getItem());
        if (item == null) return;
        var level = item.getEffectLevel(stack, INSTANCE);
        var efficiency = item.getEffectEfficiency(stack, INSTANCE);
        if (level <= 0 || efficiency <= 0) return;
        var tag = MyUtil.getNbtData(stack, ComboNbtKey);
        var comboData = CODEC.parse(NbtOps.INSTANCE, tag).result().get();
        var entityUUID = event.getEntity().getStringUUID();
        if (entityUUID.equals(comboData.uuid)) {
            event.setAmount(event.getAmount() * (1+comboData.bounds));
            CODEC.encodeStart(NbtOps.INSTANCE,comboData.addBounds(efficiency/100f,level/10f)).result().ifPresent(nbt->{
                tag.merge((CompoundTag) nbt);
            });
        } else {
            CODEC.encodeStart(NbtOps.INSTANCE,comboData.setUUID(entityUUID).addBounds(efficiency/100f,level/10f)).result().ifPresent(nbt->{
                var NBT = (CompoundTag)nbt;
                tag.put("UUID", NBT.get("UUID"));
                tag.putFloat("bounds", NBT.getFloat("bounds"));
            });
        }
    }


    public record ComboData(String uuid, float bounds) {
        public ComboData setUUID(String uuid) {
            return new ComboData(uuid, 0f);
        }

        public ComboData addBounds(float pBounds, float max) {
            return new ComboData(uuid, Math.min(bounds + pBounds, max));
        }
    }
}
