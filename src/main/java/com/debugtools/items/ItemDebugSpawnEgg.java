package com.debugtools.items;

import com.debugtools.DebugToolsMod;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class ItemDebugSpawnEgg extends Item {

    private static List<ResourceLocation> cachedEntities = null;

    public ItemDebugSpawnEgg() {
        setRegistryName(DebugToolsMod.MODID, "debug_spawn_egg");
        setUnlocalizedName(DebugToolsMod.MODID + ".debug_spawn_egg");
        setHasSubtypes(true);
        setMaxDamage(0);
        setCreativeTab(DebugToolsMod.ENTITIES_TAB);
    }

    public static List<ResourceLocation> getAllEntities() {
        if (cachedEntities == null) {
            cachedEntities = new ArrayList<>(EntityList.getEntityNameList());
            Collections.sort(cachedEntities, new Comparator<ResourceLocation>() {
                @Override
                public int compare(ResourceLocation a, ResourceLocation b) {
                    return a.toString().compareTo(b.toString());
                }
            });
            // Добавляем молнию отдельно, так как в 1.12.2 её нет в общем списке EntityList
            ResourceLocation lightning = new ResourceLocation("minecraft", "lightning_bolt");
            if (!cachedEntities.contains(lightning)) {
                cachedEntities.add(lightning);
            }
        }
        return cachedEntities;
    }

    @Nullable
    public static ResourceLocation getEntityByIndex(int index) {
        List<ResourceLocation> list = getAllEntities();
        if (index >= 0 && index  items) {
        if (this.isInCreativeTab(tab)) {
            List<ResourceLocation> list = getAllEntities();
            for (int i = 0; i  tooltip, ITooltipFlag flagIn) {
        int index = stack.getMetadata();
        ResourceLocation entityId = getEntityByIndex(index);
        tooltip.add(TextFormatting.GRAY + "Порядковый номер: " + TextFormatting.YELLOW + index);
        if (entityId != null) {
            tooltip.add(TextFormatting.GRAY + "Entity ID: " + TextFormatting.GREEN + entityId.toString());
            Class<? extends Entity> clazz = EntityList.getClass(entityId);
            if (clazz != null) {
                tooltip.add(TextFormatting.DARK_GRAY + "Класс: " + clazz.getSimpleName());
            }
        }
    }
}
