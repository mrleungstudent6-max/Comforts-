package lilypuree.decorative_blocks.fluid;

import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;

import java.util.function.Supplier;

public class ForgeThatchFluidBlock extends LiquidBlock implements ThatchBlock {
    public ForgeThatchFluidBlock(Supplier<FlowingFluid> fluid, Properties properties) {
        super(fluid.get(), properties);
    }

    @SuppressWarnings("deprecation")
    @Override
    public void entityInside(BlockState state, Level worldIn, BlockPos pos, Entity entityIn, InsideBlockEffectApplier effectApplier, boolean isPrecise) {
        if (entityIn instanceof Player) {
            Player player = (Player) entityIn;
            boolean isPlayerMoving = player.getDeltaMovement().length() > 0.1;
            if (worldIn.getRandom().nextFloat() < 0.1F && isPlayerMoving) {
                worldIn.playSound(player, pos, SoundEvents.GRASS_HIT, SoundSource.BLOCKS, 0.8f, 1.5f);
            }
        }
    }

    // Minecraft 1.21.9 calls this without the last parameter
    public void entityInside(BlockState state, Level worldIn, BlockPos pos, Entity entityIn, InsideBlockEffectApplier effectApplier) {
        entityInside(state, worldIn, pos, entityIn, effectApplier, true);
    }

    @Override
    public ItemStack pickupBlock(LivingEntity player, LevelAccessor pLevel, BlockPos pPos, BlockState pState) {
        return ItemStack.EMPTY;
    }
}
