package net.nilas.testmod.item;

import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.nilas.testmod.NilasTestMod;
import net.nilas.testmod.item.custom.SolariumExtractorItem;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, NilasTestMod.MOD_ID);

    public static final RegistryObject<Item> BELLA = ITEMS.register("bella",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> PIZZA = ITEMS.register("pizza",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> SOLARIUM_INGOT = ITEMS.register("solarium_ingot",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> RAW_SOLARIUM = ITEMS.register("raw_solarium",
            () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> SOLARIUM_EXTRACTOR =
            ITEMS.register("solarium_extractor",
                    () -> new SolariumExtractorItem(
                            new Item.Properties().durability(512)
                    ));


    public static void register(IEventBus eventBus)
    {
        ITEMS.register(eventBus);
    }
}
