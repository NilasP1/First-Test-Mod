
package net.nilas.testmod.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import net.nilas.testmod.block.custom.SolariumAltarBlock;
import net.nilas.testmod.item.ModItems;
import net.nilas.testmod.menu.SolariumAltarMenu;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class SolariumAltarBlockEntity extends BlockEntity implements Container, MenuProvider {

    public static final int INPUT_SLOT = 0;
    public static final int FUEL_SLOT = 1;
    public static final int OUTPUT_SLOT = 2;

    private static final int MAX_PROGRESS = 100;

    private final NonNullList<ItemStack> items =
            NonNullList.withSize(3, ItemStack.EMPTY);

    private int progress = 0;

    private final Random random = new Random();

    private final ContainerData dataAccess = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> progress;
                case 1 -> MAX_PROGRESS;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            if (index == 0) {
                progress = value;
            }
        }

        @Override
        public int getCount() {
            return 2;
        }
    };

    public SolariumAltarBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SOLARIUM_ALTAR_BE.get(), pos, state);
    }

    // INVENTORY

    @Override
    public int getContainerSize() {
        return items.size();
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack stack : items) {
            if (!stack.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        return items.get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack result = ContainerHelper.removeItem(items, slot, amount);

        if (!result.isEmpty()) {
            setChanged();
        }

        return result;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(items, slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        items.set(slot, stack);

        if (stack.getCount() > getMaxStackSize()) {
            stack.setCount(getMaxStackSize());
        }

        setChanged();
    }

    @Override
    public boolean stillValid(Player player) {
        if (level == null || level.getBlockEntity(worldPosition) != this) {
            return false;
        }

        return player.distanceToSqr(
                worldPosition.getX() + 0.5,
                worldPosition.getY() + 0.5,
                worldPosition.getZ() + 0.5
        ) <= 64.0;
    }

    @Override
    public void clearContent() {
        items.clear();
        progress = 0;
        resetLightStage();
        setChanged();
    }

    // MENU

    @Override
    public Component getDisplayName() {
        return Component.translatable(
                "container.nilastestmod.solarium_altar"
        );
    }

    @Override
    public SolariumAltarMenu createMenu(
            int id,
            Inventory inventory,
            Player player
    ) {
        return new SolariumAltarMenu(id, inventory, this);
    }

    public ContainerData getDataAccess() {
        return dataAccess;
    }

    // SAVE AND LOAD

    @Override
    protected void saveAdditional(
            CompoundTag tag,
            HolderLookup.Provider registries
    ) {
        super.saveAdditional(tag, registries);

        ContainerHelper.saveAllItems(tag, items, registries);
        tag.putInt("Progress", progress);
    }

    @Override
    protected void loadAdditional(
            CompoundTag tag,
            HolderLookup.Provider registries
    ) {
        super.loadAdditional(tag, registries);

        ContainerHelper.loadAllItems(tag, items, registries);
        progress = tag.getInt("Progress");
    }

    public int getProgress() {
        return progress;
    }

    public int getMaxProgress() {
        return MAX_PROGRESS;
    }

    // ITEM VALIDATION

    private boolean isValidFuel(ItemStack stack) {
        return stack.is(ModItems.SOLARIUM_INGOT.get());
    }

    private boolean isExcluded(Item item) {
        return item == Items.AIR
                || item == Items.BARRIER
                || item == Items.COMMAND_BLOCK
                || item == Items.CHAIN_COMMAND_BLOCK
                || item == Items.REPEATING_COMMAND_BLOCK
                || item == Items.STRUCTURE_BLOCK
                || item == Items.JIGSAW
                || item == Items.DEBUG_STICK
                || item == Items.KNOWLEDGE_BOOK
                || item == Items.LIGHT
                || item == Items.STRUCTURE_VOID;
    }

    // FIND RANDOM RESULT WITH SAME RARITY

    private ItemStack findRandomResult(ItemStack input) {
        Rarity rarity = input.getRarity();

        List<Item> candidates = new ArrayList<>();

        for (Item item : BuiltInRegistries.ITEM) {
            if (isExcluded(item) || item == input.getItem()) {
                continue;
            }

            ItemStack candidate = new ItemStack(item);

            if (candidate.getRarity() == rarity) {
                candidates.add(item);
            }
        }

        if (candidates.isEmpty()) {
            return ItemStack.EMPTY;
        }

        Item selected = candidates.get(random.nextInt(candidates.size()));

        return new ItemStack(selected, 1);
    }

    // LIGHT CONTROL

    private void updateLightStage(int stage) {
        if (level == null || level.isClientSide) {
            return;
        }

        BlockState state = level.getBlockState(worldPosition);

        if (state.hasProperty(SolariumAltarBlock.LIGHT_STAGE)
                && state.getValue(SolariumAltarBlock.LIGHT_STAGE) != stage) {

            level.setBlock(
                    worldPosition,
                    state.setValue(SolariumAltarBlock.LIGHT_STAGE, stage),
                    3
            );
        }
    }

    private void resetLightStage() {
        updateLightStage(0);
    }

    // CLIENT PARTICLES

    public static void clientTick(
            Level level,
            BlockPos pos,
            BlockState state,
            SolariumAltarBlockEntity entity
    ) {
        int stage = state.getValue(SolariumAltarBlock.LIGHT_STAGE);

        if (stage == 0) {
            return;
        }

        RandomSource random = level.random;

        int particleCount = stage + 1;

        for (int i = 0; i < particleCount; i++) {
            double x = pos.getX() + 0.5
                    + (random.nextDouble() - 0.5) * 0.12;

            double y = pos.getY() + 1.0
                    + random.nextDouble() * 3.0;

            double z = pos.getZ() + 0.5
                    + (random.nextDouble() - 0.5) * 0.12;

            level.addParticle(
                    ParticleTypes.END_ROD,
                    x, y, z,
                    0.0,
                    0.12 + random.nextDouble() * 0.08,
                    0.0
            );
        }
    }

    // SERVER MACHINE TICK

    public static void serverTick(
            Level level,
            BlockPos pos,
            BlockState state,
            SolariumAltarBlockEntity entity
    ) {
        if (level.isClientSide) {
            return;
        }

        ItemStack input = entity.items.get(INPUT_SLOT);
        ItemStack fuel = entity.items.get(FUEL_SLOT);
        ItemStack output = entity.items.get(OUTPUT_SLOT);

        if (input.isEmpty()
                || !entity.isValidFuel(fuel)
                || !output.isEmpty()) {

            if (entity.progress != 0) {
                entity.progress = 0;
                entity.resetLightStage();
                entity.setChanged();
            }

            return;
        }

        ItemStack result = entity.findRandomResult(input);

        if (result.isEmpty()) {
            if (entity.progress != 0) {
                entity.progress = 0;
                entity.resetLightStage();
                entity.setChanged();
            }
            return;
        }

        entity.progress++;

        int newStage = Math.min(
                15,
                entity.progress * 15 / MAX_PROGRESS
        );

        entity.updateLightStage(newStage);

        if (entity.progress >= MAX_PROGRESS) {
            input.shrink(1);
            fuel.shrink(1);

            entity.items.set(OUTPUT_SLOT, result);
            entity.progress = 0;

            entity.resetLightStage();
            entity.setChanged();
        }
    }
}
