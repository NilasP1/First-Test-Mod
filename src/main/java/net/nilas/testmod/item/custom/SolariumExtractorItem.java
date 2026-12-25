
package net.nilas.testmod.item.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.Tags;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;

import java.util.List;

public class SolariumExtractorItem extends Item {

    private static final String XP_KEY = "ExtractorXP";
    private static final String LEVEL_KEY = "ExtractorLevel";

    private static final int BASE_XP = 100;

    public SolariumExtractorItem(Properties properties) {
        super(properties);
    }

    // Get the current level
    private int getLevel(ItemStack stack) {
        CustomData data = stack.getOrDefault(
                DataComponents.CUSTOM_DATA, CustomData.EMPTY
        );

        return Math.max(1, data.copyTag().getInt(LEVEL_KEY));
    }

    // Get current XP
    private int getXP(ItemStack stack) {
        CustomData data = stack.getOrDefault(
                DataComponents.CUSTOM_DATA, CustomData.EMPTY
        );

        return data.copyTag().getInt(XP_KEY);
    }

    // Save XP and level
    private void saveProgress(ItemStack stack, int xp, int level) {
        var tag = stack.getOrDefault(
                DataComponents.CUSTOM_DATA, CustomData.EMPTY
        ).copyTag();

        tag.putInt(XP_KEY, xp);
        tag.putInt(LEVEL_KEY, level);

        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }

    // Calculate XP needed for next level
    private int xpNeeded(int level) {
        return (int) Math.min(
                Integer.MAX_VALUE,
                BASE_XP * Math.pow(2, Math.min(level - 1, 30))
        );
    }

    // Give XP and handle leveling
    private void addXP(ItemStack stack, int amount) {
        int xp = getXP(stack) + amount;
        int level = getLevel(stack);

        while (level < 31 && xp >= xpNeeded(level)) {
            xp -= xpNeeded(level);
            level++;
        }

        saveProgress(stack, xp, level);
    }

    // Display level and XP when hovering over the item
    @Override
    public void appendHoverText(
            ItemStack stack,
            Item.TooltipContext context,
            List<Component> tooltip,
            TooltipFlag flag
    ) {
        super.appendHoverText(stack, context, tooltip, flag);

        int level = getLevel(stack);
        int xp = getXP(stack);
        int requiredXP = xpNeeded(level);

        tooltip.add(
                Component.literal("Level: " + level)
                        .withStyle(ChatFormatting.GOLD)
        );

        tooltip.add(
                Component.literal("XP: " + xp + " / " + requiredXP)
                        .withStyle(ChatFormatting.GRAY)
        );

        tooltip.add(
                Component.literal("Fortune: " + level)
                        .withStyle(ChatFormatting.AQUA)
        );
    }

    // Right-click mining
    @Override
    public InteractionResult useOn(UseOnContext context) {

        Level level = context.getLevel();

        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.PASS;
        }

        Player player = context.getPlayer();

        if (player == null) {
            return InteractionResult.PASS;
        }

        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        ItemStack extractor = context.getItemInHand();

        // Protect block entities such as chests and furnaces
        BlockEntity blockEntity = level.getBlockEntity(pos);

        if (blockEntity != null || state.isAir()) {
            return InteractionResult.PASS;
        }

        // Copy the extractor for loot calculations
        ItemStack lootTool = extractor.copy();

        int extractorLevel = getLevel(extractor);

        // Apply Fortune only to ores
        if (state.is(Tags.Blocks.ORES)) {

            var fortune = serverLevel.registryAccess()
                    .lookupOrThrow(Registries.ENCHANTMENT)
                    .getOrThrow(Enchantments.FORTUNE);

            lootTool.enchant(fortune, extractorLevel);
        }

        // Calculate block drops
        List<ItemStack> drops = Block.getDrops(
                state,
                serverLevel,
                pos,
                null,
                player,
                lootTool
        );

        // Destroy block without creating duplicate drops
        level.destroyBlock(pos, false, player);

        // Give the drops, automatically smelting eligible items
        for (ItemStack drop : drops) {

            ItemStack result = autoSmelt(drop, serverLevel);

            if (!result.isEmpty()) {
                if (!player.getInventory().add(result)) {
                    player.drop(result, false);
                }
            }
        }

        // Gain XP
        addXP(extractor, 1);

        // Damage extractor
        EquipmentSlot slot = context.getHand() == InteractionHand.MAIN_HAND
                ? EquipmentSlot.MAINHAND
                : EquipmentSlot.OFFHAND;

        extractor.hurtAndBreak(1, player, slot);

        // Short cooldown
        player.getCooldowns().addCooldown(this, 4);

        return InteractionResult.SUCCESS;
    }

    // Automatically smelt items using furnace recipes
    private ItemStack autoSmelt(ItemStack input, ServerLevel level) {

        if (input.isEmpty()) {
            return ItemStack.EMPTY;
        }

        SingleRecipeInput recipeInput = new SingleRecipeInput(input);

        var recipe = level.getRecipeManager().getRecipeFor(
                RecipeType.SMELTING,
                recipeInput,
                level
        );

        if (recipe.isPresent()) {

            ItemStack result = recipe.get().value().assemble(
                    recipeInput,
                    level.registryAccess()
            );

            if (!result.isEmpty()) {
                result.setCount(result.getCount() * input.getCount());
                return result;
            }
        }

        return input.copy();
    }
}
