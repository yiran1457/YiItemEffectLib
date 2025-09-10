package net.yiran.effectlib.effects.tool;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.Tags;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.yiran.effecthelper.api.GuiStatBarBuilder;
import org.yiran.effecthelper.api.MyUtil;
import org.yiran.effecthelper.api.event.BlockDropsEvent;
import org.yiran.effecthelper.api.register.IEffectRegister;
import org.yiran.effecthelper.api.register.YiEffectRegister;
import se.mickelus.tetra.effect.ItemEffect;
import se.mickelus.tetra.gui.stats.bar.GuiStatBar;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@YiEffectRegister
public class LuckDig implements IEffectRegister {
    public static final ItemEffect INSTANCE = ItemEffect.get("yi:luck_dig");

    @Override
    public GuiStatBar getBar() {
        return new GuiStatBarBuilder(INSTANCE).build();
    }

    @SubscribeEvent
    public void onDrop(BlockDropsEvent event) {
        if (event.flag != 0) return;
        if (!event.blockState.is(Tags.Blocks.ORES)) return;
        var stack = event.getTool();
        var item = MyUtil.cast(stack.getItem());
        if (item == null) return;
        var level = item.getEffectLevel(stack, INSTANCE);
        if (level <= 0) return;
        List<List<ItemStack>> drops = new ArrayList<>();
        drops.add(event.getDrops());

        while (level >= 100) {
            drops.add(MyUtil.getBlockDropsWithFlag(event.blockState, event.level, event.pos, null, event.entity, event.tool,1));
            //drops.addAll(originGetDrops(event.blockState, event.level, event.pos, null, event.entity, event.tool));
            level -= 100;
        }
        if (event.level.getRandom().nextInt(100) < level)
            drops.add(MyUtil.getBlockDropsWithFlag(event.blockState, event.level, event.pos, null, event.entity, event.tool,1));
        event.setDrops(merge(drops));
    }

    public ArrayList<ItemStack> merge(List<List<ItemStack>> stacks) {
        Map<Item, ItemStack> map = new HashMap<>();
        stacks.stream().flatMap(List::stream)
                .forEach(stack -> {
            if (map.containsKey(stack.getItem())) {
                var sss = map.get(stack.getItem());
                sss.setCount(sss.getCount() + stack.getCount());
            } else {
                map.put(stack.getItem(), stack.copy());
            }
        });
        return new ArrayList<>(map.values());
    }
/*
    public static List<ItemStack> originGetDrops(BlockState state, ServerLevel level, BlockPos pos, @Nullable BlockEntity blockEntity, @Nullable Entity entity, ItemStack tool) {
        LootParams.Builder lootparams$builder = (new LootParams.Builder(level)).withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos)).withParameter(LootContextParams.TOOL, tool).withOptionalParameter(LootContextParams.THIS_ENTITY, entity).withOptionalParameter(LootContextParams.BLOCK_ENTITY, blockEntity);
        var items = state.getDrops(lootparams$builder);
        var event = new BlockDropsGetEvent(state, level, pos, blockEntity, entity, tool, items, 1);
        MinecraftForge.EVENT_BUS.post(event);
        return event.getDrops().stream().filter(drop -> !(drop.getItem() instanceof BlockItem blockItem && state.is(blockItem.getBlock()))).toList();
    }*//*
    @SubscribeEvent(priority = EventPriority.LOW)
    public void onBreak(BlockEvent.BreakEvent event) {
        if (!(event.getLevel() instanceof ServerLevel serverLevel)) return;
        if (!event.getState().is(Tags.Blocks.ORES)) return;
        var player = event.getPlayer();
        if(player.isCreative())return;
        var stack = player.getMainHandItem();
        var item = MyUtil.cast(stack.getItem());
        if (item == null) return;
        var level = item.getEffectLevel(stack, INSTANCE);
        if (level <= 0) return;
        while (level>=100){
            extraDrop(event.getState(), serverLevel, event.getPos(), event.getPlayer(), event.getPlayer().getMainHandItem());
            level-=100;
        }
        if (player.getRandom().nextInt(100) < level)
            extraDrop(event.getState(), serverLevel, event.getPos(), event.getPlayer(), event.getPlayer().getMainHandItem());

    }*/
/*
    public static void extraDrop(BlockState state, ServerLevel serverLevel, BlockPos pos, Player player, ItemStack stack) {
        for (ItemStack drop : Block.getDrops(state, serverLevel, pos, null, player, stack)) {
            if (drop.getItem() instanceof BlockItem blockItem && state.is(blockItem.getBlock())) {
                continue;
            }
            /*
            if (((IModularItem) stack.getItem()).getEffectLevel(stack, AutoSmelting.INSTANCE) > 0) {
                drop = AutoSmelting.getSmeltingItem(drop);
            }*//*
            Block.popResource(serverLevel, pos, drop);
        }
    }*/
}
