package com.debugtools;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

@Mod(modid = DebugToolsMod.MODID, name = DebugToolsMod.NAME, version = DebugToolsMod.VERSION)
public class DebugToolsMod {
    public static final String MODID = "debugtools";
    public static final String NAME = "Debug Tools";
    public static final String VERSION = "1.0.0";

    public static final CreativeTabs DEBUG_TAB = new CreativeTabs("debugtools_tab") {
        @Override
        public ItemStack getTabIconItem() {
            return new ItemStack(Blocks.COMMAND_BLOCK);
        }
    };

    @EventHandler
    public void preInit(FMLPreInitializationEvent event) {
    }

    @EventHandler
    public void init(FMLInitializationEvent event) {
    }
}
