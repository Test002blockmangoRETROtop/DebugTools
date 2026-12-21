package com.debugtools.items;

import com.debugtools.DebugToolsMod;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;

public class ItemDebugBreaker extends Item {

    public ItemDebugBreaker() {
        setRegistryName(DebugToolsMod.MODID, "debug_breaker");
        setUnlocalizedName(DebugToolsMod.MODID + ".debug_breaker");
        setCreativeTab(DebugToolsMod.DEBUG_TAB);
        setMaxStackSize(1);
    }

    // Мгновенное ломание любого твердого блока на ЛКМ
    @Override
    public boolean onBlockStartBreak(ItemStack itemstack, BlockPos pos, EntityPlayer player) {
        World world = player.world;
        if (!world.isRemote) {
            IBlockState state = world.getBlockState(pos);
            world.playEvent(2001, pos, Block.getStateId(state));
            world.setBlockToAir(pos);
        }
        return true;
    }

    // ПКМ: ломает любой блок/жидкость (кроме воздуха)
    // Shift + ПКМ: ломает именно воздух перед игроком
    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);

        if (!world.isRemote) {
            double reach = 10.0D;
            Vec3d eyePos = player.getPositionEyes(1.0F);
            Vec3d lookVec = player.getLook(1.0F);

            if (player.isSneaking()) {
                // Режим 2 (Shift + ПКМ): ломаем воздух перед глазами
                Vec3d airVec = eyePos.addVector(lookVec.x * 2.5D, lookVec.y * 2.5D, lookVec.z * 2.5D);
                BlockPos airPos = new BlockPos(airVec);
                IBlockState state = world.getBlockState(airPos);

                if (state.getBlock() == Blocks.AIR) {
                    world.playEvent(2001, airPos, Block.getStateId(state));
                    world.setBlockState(airPos, Blocks.AIR.getDefaultState(), 3);
                    world.notifyNeighborsOfStateChange(airPos, Blocks.AIR, false);
                    player.sendStatusMessage(new TextComponentString(TextFormatting.AQUA + "Сломан воздух на: " + airPos.getX() + ", " + airPos.getY() + ", " + airPos.getZ()), true);
                } else {
                    player.sendStatusMessage(new TextComponentString(TextFormatting.RED + "Здесь не воздух, а: " + state.getBlock().getRegistryName()), true);
                }
            } else {
                // Режим 1 (Обычный ПКМ): ломаем любой блок, включая воду, лаву и огонь (игнорируя воздух)
                Vec3d endPos = eyePos.addVector(lookVec.x * reach, lookVec.y * reach, lookVec.z * reach);
                RayTraceResult ray = world.rayTraceBlocks(eyePos, endPos, true, false, false);

                if (ray != null && ray.typeOfHit == RayTraceResult.Type.BLOCK) {
                    BlockPos targetPos = ray.getBlockPos();
                    IBlockState state = world.getBlockState(targetPos);

                    if (state.getBlock() != Blocks.AIR) {
                        String blockName = state.getBlock().getRegistryName() != null ? state.getBlock().getRegistryName().toString() : "unknown";
                        world.playEvent(2001, targetPos, Block.getStateId(state));
                        world.setBlockToAir(targetPos);
                        player.sendStatusMessage(new TextComponentString(TextFormatting.GREEN + "Сломан блок: " + TextFormatting.WHITE + blockName), true);
                    }
                }
            }
        }

        return new ActionResult<>(EnumActionResult.SUCCESS, stack);
    }
}
