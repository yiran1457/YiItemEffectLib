package net.yiran.effectlib.effects.getter;

import net.minecraft.client.resources.language.I18n;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.yiran.effectlib.effects.core.RankEffect;
import se.mickelus.tetra.gui.stats.getter.ITooltipGetter;

public class RankTooltipGetter implements ITooltipGetter {
    @Override
    public String getTooltip(Player player, ItemStack itemStack) {
        return ITooltipGetter.super.getTooltip(player, itemStack);
    }

    @Override
    public String getTooltipExtended(Player player, ItemStack itemStack) {
        return ITooltipGetter.super.getTooltipExtended(player, itemStack);
    }

    @Override
    public String getTooltipBase(Player player, ItemStack itemStack) {
        return RankEffect.getRankDisplayName(RankEffect.RankLevelGetter.getValue(player, itemStack));
        /*
        var stage = RankEffect.getRankStage(RankEffect.RankLevelGetter.getValue(player, itemStack));
        if (stage >= 1) {
            return I18n.get("tetra.stats.yi:rank.angel" + stage + ".tooltip");
        } else if (stage <= -1) {
            stage *= -1;
            return I18n.get("tetra.stats.yi:rank.devil" + stage + ".tooltip");
        }
        return I18n.get("tetra.stats.yi:rank.tooltip");*/
    }

    @Override
    public boolean hasExtendedTooltip(Player player, ItemStack itemStack) {
        return ITooltipGetter.super.hasExtendedTooltip(player, itemStack);
    }

    @Override
    public String getTooltipExtension(Player player, ItemStack itemStack) {
        return ITooltipGetter.super.getTooltipExtension(player, itemStack);
    }
}
