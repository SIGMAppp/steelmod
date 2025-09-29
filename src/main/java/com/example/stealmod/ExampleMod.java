package com.example.stealmod;

import com.mojang.logging.LogUtils;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Mod("stealmod")
public class ExampleMod {
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, "stealmod");
    public static final RegistryObject<Item> STEAL_GLOVE = ITEMS.register("steal_glove", () -> new StealGlove(new Item.Properties().stacksTo(1)));

    public ExampleMod() {
        ITEMS.register(net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext.get().getModEventBus());
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(LiteralArgumentBuilder.<CommandSourceStack>literal("stealrandom")
            .then(Commands.argument("target", net.minecraft.commands.arguments.EntityArgument.player())
            .executes(ctx -> {
                Player target = net.minecraft.commands.arguments.EntityArgument.getPlayer(ctx, "target");
                Player thief = ctx.getSource().getPlayer();
                stealRandomItem(target, thief);
                return 1;
            })));
    }

    private void stealRandomItem(Player target, Player thief) {
        List<ItemStack> inventory = new ArrayList<>();
        for (ItemStack stack : target.getInventory().items) {
            if (!stack.isEmpty()) inventory.add(stack);
        }
        if (inventory.isEmpty()) return;
        ItemStack stolen = inventory.get(new Random().nextInt(inventory.size()));
        target.getInventory().removeItem(stolen);
        thief.getInventory().add(new ItemStack(stolen.getItem(), 1));
        target.sendSystemMessage(net.minecraft.network.chat.Component.literal("誰かにアイテムを盗まれた！"));
        thief.sendSystemMessage(net.minecraft.network.chat.Component.literal("アイテムを盗んだ: " + stolen.getDisplayName().getString()));
    }
}
