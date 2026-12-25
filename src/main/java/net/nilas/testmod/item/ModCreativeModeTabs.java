package net.nilas.testmod.item;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import net.nilas.testmod.NilasTestMod;
import net.nilas.testmod.block.ModBlocks;

public class ModCreativeModeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, NilasTestMod.MOD_ID);

    public static final RegistryObject<CreativeModeTab> NILAS_TEST_MOD_ITEMS_TAB = CREATIVE_MODE_TABS.register("nilastestmod_items_tab",
            () -> CreativeModeTab.builder().icon(() -> new ItemStack(ModItems.BELLA.get()))
                    .title(Component.translatable("creativetab.nilastestmod.nilastestmod_items"))
                    .displayItems((itemDisplayParameters, output) -> {
                        output.accept(ModItems.BELLA.get());
                        output.accept(ModItems.PIZZA.get());
                        output.accept(ModItems.SOLARIUM_INGOT.get());
                        output.accept(ModItems.RAW_SOLARIUM.get());
                        output.accept(ModItems.SOLARIUM_EXTRACTOR.get());

                    }).build());

    public static final RegistryObject<CreativeModeTab> NILAS_TEST_MOD_BLOCKS_TAB = CREATIVE_MODE_TABS.register("nilastestmod_blocks_tab",
            () -> CreativeModeTab.builder().icon(() -> new ItemStack(ModBlocks.BELLA_BLOCK.get()))
                    .withTabsBefore(NILAS_TEST_MOD_ITEMS_TAB.getId())
                    .title(Component.translatable("creativetab.nilastestmod.nilastestmod_block"))
                    .displayItems((itemDisplayParameters, output) -> {
                        output.accept(ModBlocks.BELLA_BLOCK.get());
                        output.accept(ModBlocks.PIZZA_BLOCK.get());
                        output.accept(ModBlocks.RAW_SOLARIUM_BLOCK.get());
                        output.accept(ModBlocks.SOLARIUM_BLOCK.get());
                        output.accept(ModBlocks.SOLARIUM_ORE.get());
                        output.accept(ModBlocks.DEEPSLATE_SOLARIUM_ORE.get());
                        output.accept(ModBlocks.SOLARIUM_ALTAR.get());

                    }).build());




    public static void register(IEventBus eventBus)
    {
        CREATIVE_MODE_TABS.register(eventBus);
    }
}
