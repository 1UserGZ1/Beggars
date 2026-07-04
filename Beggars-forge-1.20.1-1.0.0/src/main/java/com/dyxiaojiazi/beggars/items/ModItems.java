package com.dyxiaojiazi.beggars.items;

import com.dyxiaojiazi.beggars.BeggarsMod;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, BeggarsMod.MODID);

    public static final RegistryObject<Item> BEGGING_BOWL = ITEMS.register("begging_bowl",
            () -> new BeggingBowlItem(new Item.Properties().stacksTo(1)));

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
    }
}