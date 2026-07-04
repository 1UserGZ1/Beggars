package com.dyxiaojiazi.beggars;

import com.dyxiaojiazi.beggars.effects.ModEffects;
import com.dyxiaojiazi.beggars.events.*;
import com.dyxiaojiazi.beggars.items.ModItems;
import com.dyxiaojiazi.beggars.network.Networking;
import com.dyxiaojiazi.beggars.rewards.RewardManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(BeggarsMod.MODID)
public class BeggarsMod {
    public static final String MODID = "beggars";
    public static final Logger LOGGER = LogManager.getLogger();

    public BeggarsMod() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModItems.register(modEventBus);
        ModEffects.EFFECTS.register(modEventBus);
        modEventBus.addListener(this::commonSetup);

        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, Config.SPEC, "beggars-common.toml");

        // 注册事件处理器
        MinecraftForge.EVENT_BUS.register(new ItemLockHandler());
        // 工具禁用已移除，允许玩家使用工具
        MinecraftForge.EVENT_BUS.register(new CraftingDisableHandler()); // 禁止工作台
        MinecraftForge.EVENT_BUS.register(new MobProtectionHandler());
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            Networking.registerMessages();
            RewardManager.loadDefaults();
            LOGGER.info("Beggars mod initialized.");
        });
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MODID, path);
    }
}