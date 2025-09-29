package com.example.stealmod;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class StealGlove extends Item {
    public StealGlove(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide) {
            List<Player> players = level.players();
            if (players.size() > 1) {
                Player target;
                do {
                    target = players.get(new Random().nextInt(players.size()));
                } while (target == player);

                List<ItemStack> inventory = new ArrayList<>();
                for (ItemStack stack : target.getInventory().items) {
                    if (!stack.isEmpty()) inventory.add(stack);
                }

                if (!inventory.isEmpty()) {
                    ItemStack stolen = inventory.get(new Random().nextInt(inventory.size()));
                    target.getInventory().removeItem(stolen);
                    player.getInventory().add(new ItemStack(stolen.getItem(), 1));
                }
            }
        }
        return super.use(level, player, hand);
    }
}
