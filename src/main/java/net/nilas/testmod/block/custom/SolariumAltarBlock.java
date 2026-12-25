
package net.nilas.testmod.block.custom;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

import net.nilas.testmod.block.entity.ModBlockEntities;
import net.nilas.testmod.block.entity.SolariumAltarBlockEntity;

public class SolariumAltarBlock extends BaseEntityBlock {

    public static final MapCodec<SolariumAltarBlock> CODEC =
            simpleCodec(SolariumAltarBlock::new);

    // All Minecraft light levels: 0–15
    public static final IntegerProperty LIGHT_STAGE =
            IntegerProperty.create("light_stage", 0, 15);

    public SolariumAltarBlock(Properties properties) {
        super(properties);

        registerDefaultState(
                stateDefinition.any().setValue(LIGHT_STAGE, 0)
        );
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(
            StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder
    ) {
        builder.add(LIGHT_STAGE);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SolariumAltarBlockEntity(pos, state);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    // Open altar GUI
    @Override
    protected InteractionResult useWithoutItem(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            BlockHitResult hit
    ) {
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {

            BlockEntity blockEntity = level.getBlockEntity(pos);

            if (blockEntity instanceof SolariumAltarBlockEntity altar) {
                serverPlayer.openMenu(
                        altar,
                        buffer -> buffer.writeBlockPos(pos)
                );
            }
        }

        return InteractionResult.SUCCESS;
    }

    // Register server and client ticking
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level,
            BlockState state,
            BlockEntityType<T> type
    ) {
        if (level.isClientSide) {
            return createTickerHelper(
                    type,
                    ModBlockEntities.SOLARIUM_ALTAR_BE.get(),
                    SolariumAltarBlockEntity::clientTick
            );
        }

        return createTickerHelper(
                type,
                ModBlockEntities.SOLARIUM_ALTAR_BE.get(),
                SolariumAltarBlockEntity::serverTick
        );
    }

    // Convert light stage directly into Minecraft light level
    public static int getLightForStage(int stage) {
        return Math.max(0, Math.min(15, stage));
    }
}
