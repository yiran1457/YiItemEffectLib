package net.yiran.effectlib;

import com.mojang.logging.LogUtils;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;


@Mod(YiItemEffectLib.MODID)
@SuppressWarnings({"removal"})
public class YiItemEffectLib {
    public static final String MODID = "yi_item_effect_lib";
    private static final Logger LOGGER = LogUtils.getLogger();

    public YiItemEffectLib() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
    }
}
