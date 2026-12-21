package com.debugtools.items;

import com.debugtools.DebugToolsMod;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.entity.player.EntityPlayer;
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
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class ItemDebugInspector extends Item {

    public ItemDebugInspector() {
        setRegistryName(DebugToolsMod.MODID, "debug_inspector");
        setUnlocalizedName(DebugToolsMod.MODID + ".debug_inspector");
        setCreativeTab(DebugToolsMod.DEBUG_TAB);
        setMaxStackSize(1);
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);

        if (world.isRemote) {
            inspectTarget(world, player);
        }

        return new ActionResult<>(EnumActionResult.SUCCESS, stack);
    }

    @SideOnly(Side.CLIENT)
    private void inspectTarget(World world, EntityPlayer player) {
        boolean includeFluids = player.isSneaking();
        double reach = 10.0D;

        Vec3d eyePos = player.getPositionEyes(1.0F);
        Vec3d lookVec = player.getLook(1.0F);
        Vec3d endPos = eyePos.addVector(lookVec.x * reach, lookVec.y * reach, lookVec.z * reach);

        RayTraceResult ray = world.rayTraceBlocks(eyePos, endPos, includeFluids, false, false);
        BlockPos pos;

        if (ray != null && ray.typeOfHit == RayTraceResult.Type.BLOCK) {
            pos = ray.getBlockPos();
        } else {
            // Если не попали ни в какой блок — берем координату воздуха на дистанции 3 блока перед игроком
            Vec3d airVec = eyePos.addVector(lookVec.x * 3.0D, lookVec.y * 3.0D, lookVec.z * 3.0D);
            pos = new BlockPos(airVec);
        }

        IBlockState state = world.getBlockState(pos);
        Block block = state.getBlock();
        int numericId = Block.getIdFromBlock(block);
        int meta = block.getMetaFromState(state);
        String regName = block.getRegistryName() != null ? block.getRegistryName().toString() : "null";
        String unlocalized = block.getUnlocalizedName() + ".name";

        player.sendMessage(new TextComponentString(TextFormatting.GOLD + "=== [Debug Inspector] ==="));
        player.sendMessage(new TextComponentString(TextFormatting.YELLOW + "Pos: " + TextFormatting.WHITE + pos.getX() + ", " + pos.getY() + ", " + pos.getZ()));
        player.sendMessage(new TextComponentString(TextFormatting.YELLOW + "ID: " + TextFormatting.GREEN + regName + TextFormatting.GRAY + " (" + numericId + ":" + meta + ")"));
        player.sendMessage(new TextComponentString(TextFormatting.YELLOW + "Raw Key: " + TextFormatting.AQUA + unlocalized));
        player.sendMessage(new TextComponentString(TextFormatting.YELLOW + "State: " + TextFormatting.WHITE + state.toString()));

        try {
            TextureAtlasSprite sprite = Minecraft.getMinecraft().getBlockRendererDispatcher().getBlockModelShapes().getTexture(state);
            if (sprite != null) {
                String iconName = sprite.getIconName();
                String uv = String.format("U[%.4f..%.4f] V[%.4f..%.4f]", sprite.getMinU(), sprite.getMaxU(), sprite.getMinV(), sprite.getMaxV());
                player.sendMessage(new TextComponentString(TextFormatting.YELLOW + "Atlas Sprite: " + TextFormatting.LIGHT_PURPLE + iconName));
                player.sendMessage(new TextComponentString(TextFormatting.YELLOW + "Atlas UV: " + TextFormatting.GRAY + uv));
            } else {
                player.sendMessage(new TextComponentString(TextFormatting.RED + "Atlas Sprite: NULL (No texture)"));
            }
        } catch (Exception e) {
            player.sendMessage(new TextComponentString(TextFormatting.RED + "Atlas Error: " + e.getMessage()));
        }
    }
}
