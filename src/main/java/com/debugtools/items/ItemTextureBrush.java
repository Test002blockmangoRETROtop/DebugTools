package com.debugtools.items;

import com.debugtools.DebugToolsMod;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockRendererDispatcher;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.opengl.GL11;

import java.util.HashMap;
import java.util.Map;

@EventBusSubscriber(modid = DebugToolsMod.MODID, value = Side.CLIENT)
public class ItemTextureBrush extends Item {

    public static IBlockState copiedState = null;
    public static final Map<BlockPos, IBlockState> OVERRIDDEN_BLOCKS = new HashMap<>();

    public ItemTextureBrush() {
        setRegistryName(DebugToolsMod.MODID, "texture_brush");
        setUnlocalizedName(DebugToolsMod.MODID + ".texture_brush");
        setCreativeTab(DebugToolsMod.DEBUG_TAB);
        setMaxStackSize(1);
    }

    @Override
    public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        if (world.isRemote) {
            if (player.isSneaking()) {
                copiedState = world.getBlockState(pos);
                player.sendStatusMessage(new TextComponentString(TextFormatting.LIGHT_PURPLE + "Скопирована текстура: " + copiedState.getBlock().getRegistryName()), true);
            } else {
                if (copiedState == null) {
                    OVERRIDDEN_BLOCKS.remove(pos);
                    player.sendStatusMessage(new TextComponentString(TextFormatting.YELLOW + "Текстура сброшена"), true);
                } else {
                    OVERRIDDEN_BLOCKS.put(pos.toImmutable(), copiedState);
                    player.sendStatusMessage(new TextComponentString(TextFormatting.GREEN + "Текстура наложена!"), true);
                }
            }
        }
        return EnumActionResult.SUCCESS;
    }

    @SideOnly(Side.CLIENT)
    @SubscribeEvent
    public static void onRenderWorldLast(RenderWorldLastEvent event) {
        if (OVERRIDDEN_BLOCKS.isEmpty()) return;

        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayer player = mc.player;
        if (player == null) return;

        double dx = player.lastTickPosX + (player.posX - player.lastTickPosX) * event.getPartialTicks();
        double dy = player.lastTickPosY + (player.posY - player.lastTickPosY) * event.getPartialTicks();
        double dz = player.lastTickPosZ + (player.posZ - player.lastTickPosZ) * event.getPartialTicks();

        mc.getTextureManager().bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
        GlStateManager.pushMatrix();
        GlStateManager.translate(-dx, -dy, -dz);
        GlStateManager.enablePolygonOffset();
        GlStateManager.doPolygonOffset(-1.0F, -10.0F);

        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.getBuffer();
        BlockRendererDispatcher dispatcher = mc.getBlockRendererDispatcher();

        buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.BLOCK);
        for (Map.Entry<BlockPos, IBlockState> entry : OVERRIDDEN_BLOCKS.entrySet()) {
            BlockPos pos = entry.getKey();
            if (mc.world.isBlockLoaded(pos)) {
                dispatcher.renderBlock(entry.getValue(), pos, mc.world, buffer);
            }
        }
        tessellator.draw();

        GlStateManager.disablePolygonOffset();
        GlStateManager.popMatrix();
    }
}
