
package net.nilas.testmod.menu;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.nilas.testmod.block.entity.SolariumAltarBlockEntity;
import net.nilas.testmod.item.ModItems;

public class SolariumAltarMenu extends AbstractContainerMenu {

    private final Container container;
    private final ContainerData data;

    // Client constructor
    public SolariumAltarMenu(int id, Inventory playerInventory, FriendlyByteBuf buffer) {
        this(
                id,
                playerInventory,
                getAltarContainer(playerInventory, buffer),
                new SimpleContainerData(2)
        );
    }

    // Server constructor
    public SolariumAltarMenu(
            int id,
            Inventory playerInventory,
            SolariumAltarBlockEntity blockEntity
    ) {
        this(
                id,
                playerInventory,
                (Container) blockEntity,
                blockEntity.getDataAccess()
        );
    }

    // Main constructor
    private SolariumAltarMenu(
            int id,
            Inventory playerInventory,
            Container container,
            ContainerData data
    ) {
        super(ModMenus.SOLARIUM_ALTAR_MENU.get(), id);

        checkContainerSize(container, 3);
        checkContainerDataCount(data, 2);

        this.container = container;
        this.data = data;

        // Input slot
        addSlot(new Slot(container, 0, 44, 35));

        // Fuel slot: Solarium Ingots only
        addSlot(new Slot(container, 1, 80, 35) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(ModItems.SOLARIUM_INGOT.get());
            }
        });

        // Output slot: extraction only
        addSlot(new Slot(container, 2, 134, 35) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });

        // Player inventory
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(
                        playerInventory,
                        column + row * 9 + 9,
                        8 + column * 18,
                        84 + row * 18
                ));
            }
        }

        // Player hotbar
        for (int column = 0; column < 9; column++) {
            addSlot(new Slot(
                    playerInventory,
                    column,
                    8 + column * 18,
                    142
            ));
        }

        // Synchronize progress with the client
        addDataSlots(data);
    }

    private static Container getAltarContainer(
            Inventory inventory,
            FriendlyByteBuf buffer
    ) {
        var pos = buffer.readBlockPos();
        var blockEntity = inventory.player.level().getBlockEntity(pos);

        if (blockEntity instanceof SolariumAltarBlockEntity altar) {
            return altar;
        }

        throw new IllegalStateException(
                "Solarium Altar block entity not found!"
        );
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack original = ItemStack.EMPTY;
        Slot slot = slots.get(index);

        if (slot != null && slot.hasItem()) {
            ItemStack stack = slot.getItem();
            original = stack.copy();

            // Move altar items into player inventory
            if (index < 3) {
                if (!moveItemStackTo(stack, 3, 39, true)) {
                    return ItemStack.EMPTY;
                }
            }

            // Move Solarium Ingots into fuel slot
            else if (stack.is(ModItems.SOLARIUM_INGOT.get())) {
                if (!moveItemStackTo(stack, 1, 2, false)) {
                    return ItemStack.EMPTY;
                }
            }

            // Move other items into input slot
            else {
                if (!moveItemStackTo(stack, 0, 1, false)) {
                    return ItemStack.EMPTY;
                }
            }

            if (stack.isEmpty()) {
                slot.set(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }

            if (stack.getCount() == original.getCount()) {
                return ItemStack.EMPTY;
            }

            slot.onTake(player, stack);
        }

        return original;
    }

    public int getProgress() {
        return data.get(0);
    }

    public int getMaxProgress() {
        return data.get(1);
    }

    @Override
    public boolean stillValid(Player player) {
        return container.stillValid(player);
    }
}
