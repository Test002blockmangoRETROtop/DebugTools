package com.debugtools.commands;

import com.debugtools.DebugToolsMod;
import com.debugtools.items.ItemHiddenBlock;
import net.minecraft.block.Block;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.JsonToNBT;
import net.minecraft.nbt.NBTException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CommandGiveDebug extends CommandBase {

    @Override
    public String getName() {
        return "gived";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/gived <игрок> <ID_блока_или_предмета> [количество] [метаданные] [NBT]";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (args.length < 2) {
            throw new WrongUsageException(getUsage(sender));
        }

        EntityPlayer player = getPlayer(server, sender, args[0]);
        Item item = resolveAnyItem(args[1]);

        if (item == null || item == Items.AIR) {
            throw new CommandException("Не удалось найти объект: " + args[1]);
        }

        int count = args.length >= 3 ? parseInt(args[2], 1, 6400) : 1;
        int meta = args.length >= 4 ? parseInt(args[3]) : 0;

        ItemStack stack = new ItemStack(item, count, meta);

        if (args.length >= 5) {
            String nbtString = buildString(args, 4);
            try {
                stack.setTagCompound(JsonToNBT.getTagFromJson(nbtString));
            } catch (NBTException e) {
                throw new CommandException("Ошибка в NBT: " + e.getMessage());
            }
        }

        boolean added = player.inventory.addItemStackToInventory(stack.copy());
        if (!added) {
            EntityItem entityItem = player.dropItem(stack.copy(), false);
            if (entityItem != null) {
                entityItem.setNoPickupDelay();
                entityItem.setOwner(player.getName());
            }
        }

        sender.sendMessage(new TextComponentString(
            TextFormatting.GREEN + "Выдано: " + TextFormatting.WHITE + item.getRegistryName() +
            TextFormatting.GRAY + " (meta: " + meta + ", x" + count + ") -> " + player.getName()
        ));
    }

    private Item resolveAnyItem(String input) {
        // 1. Проверяем, ввел ли игрок числовой ID (например, 0 для воздуха или 8 для воды)
        try {
            int numericId = Integer.parseInt(input);
            Item byId = Item.getItemById(numericId);
            if (byId != null && byId != Items.AIR) {
                return byId;
            }
            Block blockById = Block.getBlockById(numericId);
            if (blockById != null) {
                return findHiddenWrapper(blockById);
            }
        } catch (NumberFormatException ignored) {
        }

        // 2. Ищем как обычный предмет по строковому ID (например, minecraft:diamond_sword)
        ResourceLocation res = new ResourceLocation(input);
        Item item = Item.REGISTRY.getObject(res);
        if (item != null && item != Items.AIR) {
            return item;
        }

        // 3. Если это скрытый блок без предмета (воздух, вода, лава, moving_piston) — берем нашу обёртку
        if (Block.REGISTRY.containsKey(res)) {
            Block block = Block.REGISTRY.getObject(res);
            if (block != null) {
                return findHiddenWrapper(block);
            }
        }

        return null;
    }

    private Item findHiddenWrapper(Block target) {
        for (ItemHiddenBlock hidden : DebugToolsMod.HIDDEN_ITEMS) {
            if (hidden.getTargetBlock() == target) {
                return hidden;
            }
        }
        return null;
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args, @Nullable BlockPos targetPos) {
        if (args.length == 1) {
            return getListOfStringsMatchingLastWord(args, server.getOnlinePlayerNames());
        } else if (args.length == 2) {
            List<String> allIds = new ArrayList<>();
            for (ResourceLocation loc : Item.REGISTRY.getKeys()) {
                allIds.add(loc.toString());
            }
            for (ResourceLocation loc : Block.REGISTRY.getKeys()) {
                allIds.add(loc.toString());
            }
            return getListOfStringsMatchingLastWord(args, allIds);
        }
        return Collections.emptyList();
    }
}
