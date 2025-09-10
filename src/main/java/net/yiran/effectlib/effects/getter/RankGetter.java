package net.yiran.effectlib.effects.getter;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.yiran.effectlib.effects.core.RankEffect;
import org.yiran.effecthelper.api.MyUtil;
import se.mickelus.tetra.gui.stats.getter.IStatGetter;

public class RankGetter implements IStatGetter {
    @Override
    public boolean shouldShow(Player player, ItemStack currentStack, ItemStack previewStack) {
        return this.getValue(player, currentStack) != 0 || this.getValue(player, previewStack) != 0;
    }

    public double getExtraRankValue(Player player, ItemStack itemStack) {
        if (MyUtil.hasNbtData(itemStack, "Rank")) {
            var data = MyUtil.getNbtData(itemStack, "Rank");
            if (!data.contains("value") || MyUtil.cast(itemStack.getItem()).isBroken(itemStack)) {
                return 0;
            }
            return data.getDouble("value");
        }
        return 0;
    }

    @Override
    public double getValue(Player player, ItemStack itemStack) {
        return Mth.clamp(
                RankEffect.AngelLevelGetter.getValue(player, itemStack) - RankEffect.DevilLevelGetter.getValue(player, itemStack) + getExtraRankValue(player, itemStack),
                -100, 100
        );
    }

    @Override
    public double getValue(Player player, ItemStack itemStack, String s) {
        return Mth.clamp(
                RankEffect.AngelLevelGetter.getValue(player, itemStack, s) - RankEffect.DevilLevelGetter.getValue(player, itemStack, s) /*+ getExtraRankValue(player, itemStack)*/,
                -100, 100
        );
    }

    @Override
    public double getValue(Player player, ItemStack itemStack, String s, String s1) {
        return Mth.clamp(
                RankEffect.AngelLevelGetter.getValue(player, itemStack, s, s1) - RankEffect.DevilLevelGetter.getValue(player, itemStack, s, s1) /*+ getExtraRankValue(player, itemStack)*/,
                -100, 100
        );
    }
}
