package com.debugtools.client;

import com.debugtools.DebugToolsMod;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

@EventBusSubscriber(modid = DebugToolsMod.MODID, value = Side.CLIENT)
public class ClientTooltipHandler {

    private static final int TOGGLE_BUTTON_ID = 98765;
    public static boolean rawNamesEnabled = false;

    @SubscribeEvent
    public static void onGuiInit(GuiScreenEvent.InitGuiEvent.Post event) {
        if (event.getGui() instanceof GuiContainer) {
            event.getButtonList().add(new GuiButton(TOGGLE_BUTTON_ID, 6, 6, 130, 20, getButtonText()));
        }
    }

    @SubscribeEvent
    public static void onGuiAction(GuiScreenEvent.ActionPerformedEvent.Post event) {
        if (event.getGui() instanceof GuiContainer && event.getButton().id == TOGGLE_BUTTON_ID) {
            rawNamesEnabled = !rawNamesEnabled;
            event.getButton().displayString = getButtonText();
        }
    }

    private static String getButtonText() {
        return rawNamesEnabled ? "Raw Keys: ВКЛ" : "Raw Keys: ВЫКЛ";
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onItemTooltip(ItemTooltipEvent event) {
        if (!rawNamesEnabled) {
            return;
        }

        ItemStack stack = event.getItemStack();
        if (!stack.isEmpty() && !event.getToolTip().isEmpty()) {
            String rawKey = stack.getItem().getUnlocalizedName(stack) + ".name";
            event.getToolTip().set(0, rawKey);
        }
    }
}
