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
            cachedEntities = new ArrayList<ResourceLocation>(EntityList.getEntityNameList());
            Collections.sort(cachedEntities, new Comparator<ResourceLocation>() {
                @Override
                public int compare(ResourceLocation a, ResourceLocation b) {
                    return a.toString().compareTo(b.toString());
                }
            });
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
        if (index >= 0 && list.size() > index) {
            return list.get(index);
        }
        return null;
    }

    @Override
    public String getItemStackDisplayName(ItemStack stack) {
        int index = stack.getMetadata();
        ResourceLocation entityId = getEntityByIndex(index);
        if (entityId != null) {
            return TextFormatting.AQUA + "#" + index + " " + TextFormatting.WHITE + "Spawn: " + entityId.toString();
        }
        return "Debug Spawn Egg #" + index;
    }

    @Override
    public void getSubItems(CreativeTabs tab, NonNullList<ItemStack> items) {
        if (this.isInCreativeTab(tab)) {
            List<ResourceLocation> list = getAllEntities();
            for (int i = 0; list.size() > i; i++) {
                items.add(new ItemStack(this, 1, i));
            }
        }
    }

    @Override
    public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        ItemStack stack = player.getHeldItem(hand);
        int index = stack.getMetadata();
        ResourceLocation entityId = getEntityByIndex(index);

        if (entityId == null) {
            return EnumActionResult.FAIL;
        }

        if (!world.isRemote) {
            BlockPos spawnPos = pos.offset(facing);
            double x = spawnPos.getX() + 0.5D;
            double y = spawnPos.getY();
            double z = spawnPos.getZ() + 0.5D;

            try {
                if (entityId.toString().equals("minecraft:lightning_bolt")) {
                    world.addWeatherEffect(new EntityLightningBolt(world, x, y, z, false));
                } else {
                    Entity entity = EntityList.createEntityByIDFromName(entityId, world);
                    if (entity != null) {
                        entity.setLocationAndAngles(x, y, z, player.rotationYaw, 0.0F);
                        world.spawnEntity(entity);
                    } else {
                        player.sendStatusMessage(new TextComponentString(TextFormatting.RED + "Не удалось создать сущность: " + entityId), true);
                        return EnumActionResult.FAIL;
                    }
                }
            } catch (Exception e) {
                player.sendStatusMessage(new TextComponentString(TextFormatting.RED + "Ошибка призыва: " + e.getMessage()), true);
                return EnumActionResult.FAIL;
            }
        }

        return EnumActionResult.SUCCESS;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void addInformation(ItemStack stack, @Nullable World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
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
