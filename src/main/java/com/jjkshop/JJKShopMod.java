package com.jjkshop;

import com.jjkshop.economy.ICoinHolder;
import com.jjkshop.network.NetworkHandler;
import com.mojang.logging.LogUtils;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(JJKShopMod.MODID)
public class JJKShopMod {

    public static final String MODID = "jjkshop";
    public static final Logger LOGGER = LogUtils.getLogger();

    public JJKShopMod() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        modBus.addListener(this::commonSetup);
        modBus.addListener(JJKShopMod::registerCapabilities);

        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, Config.SPEC, "jjkshop-common.toml");

        MinecraftForge.EVENT_BUS.register(new ModEvents());
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(NetworkHandler::register);
    }

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.register(ICoinHolder.class);
    }
}
