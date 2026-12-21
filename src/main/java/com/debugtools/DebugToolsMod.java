package com.debugtools;

import com.debugtools.items.ItemDebugBreaker;
import com.debugtools.items.ItemDebugInspector;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@Mod(modid = DebugToolsMod.MODID, name = DebugToolsMod.NAME, version = DebugToolsMod.VERSION)
@EventBusSubscriber(modid = DebugToolsMod.MODID)
public class DebugToolsMod {
    public static final String MODID = "debugtools";
    public static final String NAME = "Debug Tools";
    public static final String VERSION = "1.0.0";

    public static final Item DEBUG_INSPECTOR = new ItemDebugInspector();
    public static final Item DEBUG_BREAKER = new ItemDebugBreaker();

    public static final CreativeTabs DEBUG_TAB = new CreativeTabs("debugtools_tab") {
        @Override
        public ItemStack getTabIconItem() {
            return new ItemStack(Blocks.COMMAND_BLOCK);
        }
    };

    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> event) {
        event.getRegistry().registerAll(
            DEBUG_INSPECTOR,
            DEBUG_BREAKER
        );
    }

    @SideOnly(Side.CLIENT)
    @SubscribeEvent
    public static void registerModels(ModelRegistryEvent event) {
        ModelLoader.setCustomModelResourceLocation(
            DEBUG_INSPECTOR,
            0,
            new ModelResourceLocation("minecraft:stick", "inventory")
        );
        ModelLoader.setCustomModelResourceLocation(
            DEBUG_BREAKER,
            0,
            new ModelResourceLocation("minecraft:diamond_pickaxe", "inventory")
        );
    }

    @EventHandler
    public void preInit(FMLPreInitializationEvent event) {
    }

    @EventHandler
    public void init(FMLInitializationEvent event) {
    }
}
