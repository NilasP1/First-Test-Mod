package net.nilas.testmod.block.entity;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.nilas.testmod.NilasTestMod;
import net.nilas.testmod.block.ModBlocks;

public class ModBlockEntities {

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(
                    ForgeRegistries.BLOCK_ENTITY_TYPES,
                    NilasTestMod.MOD_ID
            );

    public static final RegistryObject<BlockEntityType<SolariumAltarBlockEntity>>
            SOLARIUM_ALTAR_BE = BLOCK_ENTITIES.register(
            "solarium_altar",
            () -> BlockEntityType.Builder.of(
                    SolariumAltarBlockEntity::new,
                    ModBlocks.SOLARIUM_ALTAR.get()
            ).build(null)
    );

    public static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
    }
}
