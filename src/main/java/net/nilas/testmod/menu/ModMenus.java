
package net.nilas.testmod.menu;

import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.nilas.testmod.NilasTestMod;

public class ModMenus {

    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(
                    ForgeRegistries.MENU_TYPES,
                    NilasTestMod.MOD_ID
            );

    public static final RegistryObject<MenuType<SolariumAltarMenu>>
            SOLARIUM_ALTAR_MENU = MENUS.register(
            "solarium_altar",
            () -> IForgeMenuType.create(SolariumAltarMenu::new)
    );

    public static void register(IEventBus eventBus) {
        MENUS.register(eventBus);
    }
}
