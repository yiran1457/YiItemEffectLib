package net.yiran.effectlib.effects.getter;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.yiran.effectlib.effects.weapon.Tetanus;
import se.mickelus.tetra.effect.ItemEffect;
import se.mickelus.tetra.gui.stats.getter.StatGetterEffectLevel;

public class TetanusStatGetter extends StatGetterEffectLevel {
    public TetanusStatGetter(double multiplier, double base) {
        super(Tetanus.INSTANCE, multiplier, base);
    }

    public TetanusStatGetter(double multiplier) {
        super(Tetanus.INSTANCE, multiplier);
    }

    public TetanusStatGetter() {
        super(Tetanus.INSTANCE);
    }
    public static float getBounds(ItemStack stack) {
        var maxDamage = stack.getMaxDamage();
        var damage = stack.getDamageValue();
        var bounds = Mth.clamp((damage - maxDamage * 0.3f) / (maxDamage * 0.6f), 0, 1);
        return bounds;
    }

    @Override
    public double getValue(Player player, ItemStack itemStack) {
        return super.getValue(player, itemStack)*getBounds(itemStack);
    }

    @Override
    public double getValue(Player player, ItemStack itemStack, String slot) {
        return super.getValue(player, itemStack, slot)*getBounds(itemStack);
    }

    @Override
    public double getValue(Player player, ItemStack itemStack, String slot, String improvement) {
        return super.getValue(player, itemStack, slot, improvement)*getBounds(itemStack);
    }
}
