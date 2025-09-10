package net.yiran.effectlib.effects.tool;

import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.yiran.effecthelper.api.GuiStatBarBuilder;
import org.yiran.effecthelper.api.MyUtil;
import org.yiran.effecthelper.api.register.IEffectRegister;
import org.yiran.effecthelper.api.register.YiEffectRegister;
import se.mickelus.tetra.effect.ItemEffect;
import se.mickelus.tetra.gui.stats.bar.GuiStatBar;
import se.mickelus.tetra.items.modular.IModularItem;
import se.mickelus.tetra.items.modular.ModularItem;

@YiEffectRegister(requireMod = "tetra")
public class ExpDig implements IEffectRegister {
    public static final ItemEffect INSTANCE = ItemEffect.get("yi:exp_dig");

    @Override
    public GuiStatBar getBar() {
        return new GuiStatBarBuilder(INSTANCE)
                .setMax(25)
                .build();
    }

    @SubscribeEvent
    public void onBreak(BlockEvent.BreakEvent event) {
        var stack = event.getPlayer().getMainHandItem();
        var item = MyUtil.cast(stack.getItem());
        if (item == null) return;
        var level = item.getEffectLevel(stack, INSTANCE);
        if (level <= 0) return;
        var originExp = event.getExpToDrop();
        event.setExpToDrop(originExp+level);
    }
}
