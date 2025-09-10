package net.yiran.effectlib.effects.getter;

import net.minecraft.ChatFormatting;
import net.yiran.effectlib.effects.core.RankEffect;
import se.mickelus.tetra.gui.stats.getter.ILabelGetter;

public class RankLabelGetter implements ILabelGetter {
    public static String increaseColorFont;
    public static String decreaseColorFont;
    public static String changeColorFont;

    static {
        increaseColorFont = ChatFormatting.GREEN.toString();
        decreaseColorFont = ChatFormatting.RED.toString();
        changeColorFont = ChatFormatting.GOLD.toString();
    }

    @Override
    public String getLabel(double value, double diffValue, boolean flipped) {
        if (value == diffValue) {
            return RankEffect.getRankDisplayName(value);
        }
        var originStage = RankEffect.getRankStage(value);
        var newStage = RankEffect.getRankStage(diffValue);
        if (originStage == newStage) {
            return changeColorFont + RankEffect.getRankDisplayName(value);
        }
        return getColor(originStage, newStage) + getDisplayInfo(RankEffect.getRankDisplayName(value), RankEffect.getRankDisplayName(diffValue), flipped);
        /*
        if (originStage == 0) {
            return increaseColorFont + RankEffect.getRankDisplayName(value) + "->" + RankEffect.getRankDisplayName(diffValue);
        }
        if (originStage > 0)
            if (newStage > originStage)
                return increaseColorFont + RankEffect.getRankDisplayName(value) + "->" + RankEffect.getRankDisplayName(diffValue);
            else
                return decreaseColorFont + RankEffect.getRankDisplayName(value) + "->" + RankEffect.getRankDisplayName(diffValue);
        if (newStage < originStage)
            return increaseColorFont + RankEffect.getRankDisplayName(value) + "->" + RankEffect.getRankDisplayName(diffValue);
        else
            return decreaseColorFont + RankEffect.getRankDisplayName(value) + "->" + RankEffect.getRankDisplayName(diffValue);*/
    }

    public String getColor(int oldStage, int newStage) {
        if (oldStage == 0) {
            return increaseColorFont;
        }
        if (oldStage > 0)
            if (newStage > oldStage)
                return increaseColorFont;
            else
                return decreaseColorFont;
        if (newStage < oldStage)
            return increaseColorFont;
        else
            return decreaseColorFont;
    }

    public String getDisplayInfo(String oldValue, String newValue, boolean flipped) {
        if (flipped)
            return newValue + " -> " + oldValue;
        return oldValue + " -> " + newValue;
    }

    @Override
    public String getLabelMerged(double value, double diffValue) {
        return "diffvalue";
    }
}
