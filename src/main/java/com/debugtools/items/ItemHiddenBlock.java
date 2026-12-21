package com.debugtools.items;

import com.debugtools.DebugToolsMod;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.List;

public class ItemHiddenBlock extends Item {
    private final Block targetBlock;

    public ItemHiddenBlock(Block block, String regName) {
        this.targetBlock = block;
        setRegistryName(DebugToolsMod.MODID, "hidden_" + regName);
        setUnlocalizedName(block.getUnlocalizedName().replaceFirst("^tile\\.", ""));
        setHasSubtypes(true);
        setMaxDamage(0);
        setCreativeTab(DebugToolsMod.HIDDEN_BLOCKS_TAB);
    }

    public Block getTargetBlock() {
        return targetBlock;
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        return targetBlock.getUnlocalizedName() + "_" + stack.getMetadata();
    }

    @Override
    public void getSubItems(CreativeTabs tab, NonNullList<ItemStack> items) {
        if (this.isInCreativeTab(tab)) {
            for (int meta = 0; 15 >= meta; meta++) {
                items.add(new ItemStack(this, 1, meta));
            }
        }
    }

    @Override
    @SuppressWarnings("deprecation")
    public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        ItemStack stack = player.getHeldItem(hand);
        BlockPos placePos = player.isSneaking() ? pos : pos.offset(facing);

        if (!world.isRemote) {
            try {
                IBlockState stateToPlace = targetBlock.getStateFromMeta(stack.getMetadata());
                world.setBlockState(placePos, stateToPlace, 2);
            } catch (Exception e) {
                world.setBlockState(placePos, targetBlock.getDefaultState(), 2);
            }
        }
        return EnumActionResult.SUCCESS;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void addInformation(ItemStack stack, @Nullable World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
        tooltip.add(TextFormatting.GRAY + "ID: " + TextFormatting.GREEN + targetBlock.getRegistryName() + " (" + Block.getIdFromBlock(targetBlock) + ":" + stack.getMetadata() + ")");
        tooltip.add(TextFormatting.DARK_AQUA + "Ключ: " + targetBlock.getUnlocalizedName() + ".name");
        tooltip.add(TextFormatting.DARK_GRAY + "ПКМ: поставить рядом | Shift+ПКМ: заменить блок");
    }
}
