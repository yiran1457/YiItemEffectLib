package net.yiran.effectlib.effects.core;

import net.minecraft.client.resources.language.I18n;
import net.yiran.effectlib.effects.getter.RankGetter;
import net.yiran.effectlib.effects.getter.RankLabelGetter;
import net.yiran.effectlib.effects.getter.RankTooltipGetter;
import org.yiran.effecthelper.api.register.IEffectRegister;
import org.yiran.effecthelper.api.register.YiEffectRegister;
import se.mickelus.tetra.effect.ItemEffect;
import se.mickelus.tetra.gui.stats.bar.GuiStatBar;
import se.mickelus.tetra.gui.stats.getter.IStatGetter;
import se.mickelus.tetra.gui.stats.getter.LabelGetterBasic;
import se.mickelus.tetra.gui.stats.getter.StatGetterEffectLevel;

@YiEffectRegister
public class RankEffect implements IEffectRegister {
    public static final ItemEffect Angel = ItemEffect.get("yi:angel");
    public static final ItemEffect Devil = ItemEffect.get("yi:devil");
    public static final IStatGetter AngelLevelGetter = new StatGetterEffectLevel(Angel);
    public static final IStatGetter DevilLevelGetter = new StatGetterEffectLevel(Devil);
    public static final IStatGetter RankLevelGetter = new RankGetter();

    @Override
    public GuiStatBar getBar() {
        return new GuiStatBar(
                0, 0, 59, "tetra.stats.yi:rank",
                -100, 100, false, true, false,
                RankLevelGetter, new RankLabelGetter(),
                new RankTooltipGetter()
        );
    }

    public static int getRankStage(double progress) {
        if (progress < 0) {
            return -(int) (-progress / 20);
        }
        return (int) progress / 20;
    }
    public static String getRankDisplayName(double progress) {
        var stage = getRankStage(progress);
        if(stage>0){
            return I18n.get("tetra.stats.yi:rank.angel" + stage);
        }
        if(stage<0){
            return I18n.get("tetra.stats.yi:rank.devil" + -stage );
        }
        return I18n.get("tetra.stats.yi:rank.none");
    }
    public static String getRankDisplayTooltip(double progress) {
        var stage = getRankStage(progress);
        if(stage>0){
            return I18n.get("tetra.stats.yi:rank.angel" + stage + ".tooltip");
        }
        if(stage<0){
            return I18n.get("tetra.stats.yi:rank.devil" + -stage + ".tooltip");
        }
        return I18n.get("tetra.stats.yi:rank.none.tooltip");
    }
}
