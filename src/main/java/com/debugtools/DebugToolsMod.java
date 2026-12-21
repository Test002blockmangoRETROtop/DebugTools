package com.debugtools;

import com.debugtools.commands.CommandGiveDebug;
import com.debugtools.items.ItemDebugBreaker;
import com.debugtools.items.ItemDebugInspector;
import com.debugtools.items.ItemDebugSpawnEgg;
import com.debugtools.items.ItemHiddenBlock;
import com.debugtools.items.ItemTextureBrush;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.ArrayList;
import java.util.List;

@Mod(modid = DebugToolsMod.MODID, name = DebugToolsMod.NAME, version = DebugToolsMod.VERSION)
@EventBusSubscriber(modid = DebugToolsMod.MODID)
public class DebugToolsMod {
    public static final String MODID = "debugtools";
    public static final String NAME = "Debug Tools";
    public static final String VERSION = "1.0.0";

    public static final Item DEBUG_INSPECTOR = new ItemDebugInspector();
    public static final Item DEBUG_BREAKER = new ItemDebugBreaker();
    public static final Item DEBUG_SPAWN_EGG = new ItemDebugSpawnEgg();
    public static final Item TEXTURE_BRUSH = new ItemTextureBrush();
    public static final List<ItemHiddenBlock> HIDDEN_ITEMS = new ArrayList<>();

    public static final CreativeTabs DEBUG_TAB = new CreativeTabs("debugtools_tab") {
        @Override
        public ItemStack getTabIconItem() {
            return new ItemStack(Blocks.COMMAND_BLOCK);
        }
    };

    public static final CreativeTabs HIDDEN_BLOCKS_TAB = new CreativeTabs("debugtools_hidden_tab") {
        @Override
        public ItemStack getTabIconItem() {
            return new ItemStack(Blocks.BARRIER);
        }
    };

    public static final CreativeTabs ENTITIES_TAB = new CreativeTabs("debugtools_entities_tab") {
        @Override
        public ItemStack getTabIconItem() {
            return new ItemStack(Items.SPAWN_EGG);
        }
    };

    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> event) {
        event.getRegistry().registerAll(
            DEBUG_INSPECTOR,
            DEBUG_BREAKER,
            DEBUG_SPAWN_EGG,
            TEXTURE_BRUSH
        );

        for (Block block : Block.REGISTRY) {
            ResourceLocation reg = block.getRegistryName();
            if (reg != null) {
                String cleanName = reg.getResourceDomain() + "_" + reg.getResourcePath();
                ItemHiddenBlock hiddenItem = new ItemHiddenBlock(block, cleanName);
                HIDDEN_ITEMS.add(hiddenItem);
                event.getRegistry().register(hiddenItem);
            }
        }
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
        ModelLoader.setCustomModelResourceLocation(
            TEXTURE_BRUSH,
            0,
            new ModelResourceLocation("minecraft:blaze_rod", "inventory")
        );

        ModelResourceLocation eggModel = new ModelResourceLocation("minecraft:spawn_egg", "inventory");
        for (int i = 0; i < 512; i++) {
            ModelLoader.setCustomModelResourceLocation(DEBUG_SPAWN_EGG, i, eggModel);
        }

        ModelResourceLocation debugCubeModel = new ModelResourceLocation(new ResourceLocation(MODID, "debug_cube"), "inventory");

        for (ItemHiddenBlock item : HIDDEN_ITEMS) {
            Block block = item.getTargetBlock();
            ResourceLocation reg = block.getRegistryName();
            Item vanillaItem = Item.getItemFromBlock(block);

            for (int meta = 0; meta <= 15; meta++) {
                if (vanillaItem != null && reg != null) {
                    ModelLoader.setCustomModelResourceLocation(
                        item,
                        meta,
                        new ModelResourceLocation(reg, "inventory")
                    );
                } else {
                    ModelLoader.setCustomModelResourceLocation(
                        item,
                        meta,
                        debugCubeModel
                    );
                }
            }
        }
    }

    @EventHandler
    public void preInit(FMLPreInitializationEvent event) {
    }

    @EventHandler
    public void init(FMLInitializationEvent event) {
    }

    @EventHandler
    public void serverStarting(FMLServerStartingEvent event) {
        event.registerServerCommand(new CommandGiveDebug());
    }
}
