package dev.eng11s.client;

import dev.eng11s.config.AFKHoldConfig;
import dev.eng11s.config.AutoEatMode;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.Set;

public class AutoEatManager {
    public static final AutoEatManager INSTANCE = new AutoEatManager();

    private static final Set<Item> BLOCKLIST = Set.of(
            Items.GOLDEN_APPLE,
            Items.ENCHANTED_GOLDEN_APPLE,
            Items.CHORUS_FRUIT,
            Items.SUSPICIOUS_STEW,
            Items.ROTTEN_FLESH,
            Items.PUFFERFISH,
            Items.SPIDER_EYE,
            Items.POISONOUS_POTATO,
            Items.CHICKEN
    );

    private static final int HOTBAR_SIZE = 9;
    private static final int RETRY_TICKS = 10;
    private static final int MAX_EAT_TICKS = 200;

    private boolean eating;
    private int savedSlot = -1;
    private int eatingSlot = -1;
    private int ticksEating;
    private int retryDelay;
    private String eatingName = "";

    public boolean isEating() {
        return eating;
    }

    public String getEatingName() {
        return eatingName;
    }

    public void update(Minecraft mc) {
        LocalPlayer player = mc.player;
        if (player == null || mc.gameMode == null) {
            clear();
            return;
        }

        AFKHoldConfig config = AFKHoldConfig.get();
        if (!config.autoEat || player.isSpectator()) {
            stop(mc);
            return;
        }

        if (eating) {
            maintain(mc, player);
            return;
        }

        if (player.getFoodData().getFoodLevel() > config.autoEatHunger) {
            retryDelay = 0;
            return;
        }
        if (retryDelay > 0) {
            retryDelay--;
            return;
        }

        boolean manual = config.autoEatMode == AutoEatMode.MANUAL;
        int slot = manual ? manualSlot(player, config) : automaticSlot(player);
        if (slot < 0) {
            return;
        }

        savedSlot = player.getInventory().getSelectedSlot();
        eatingSlot = slot;
        eatingName = player.getInventory().getItem(slot).getHoverName().getString();
        if (player.isUsingItem()) {
            if (savedSlot == slot && player.getUsedItemHand() == InteractionHand.MAIN_HAND) {
                eating = true;
                ticksEating = 0;
                holdUse(mc);
                return;
            }
            mc.gameMode.releaseUsingItem(player);
        }
        player.getInventory().setSelectedSlot(slot);
        mc.gameMode.useItem(player, InteractionHand.MAIN_HAND);
        if (!player.isUsingItem()) {
            player.getInventory().setSelectedSlot(savedSlot);
            clear();
            retryDelay = RETRY_TICKS;
            return;
        }

        eating = true;
        ticksEating = 0;
        holdUse(mc);
    }

    public void stop(Minecraft mc) {
        if (!eating && savedSlot < 0) {
            return;
        }

        LocalPlayer player = mc.player;
        if (player != null && player.isUsingItem() && mc.gameMode != null) {
            mc.gameMode.releaseUsingItem(player);
        }
        if (player != null && savedSlot >= 0) {
            player.getInventory().setSelectedSlot(savedSlot);
        }
        if (mc.options != null && !isHeld(mc.options.keyUse)) {
            mc.options.keyUse.setDown(false);
        }
        clear();
    }

    public void holdUse(Minecraft mc) {
        if (!eating || mc.options == null) {
            return;
        }
        if (mc.player != null && eatingSlot >= 0) {
            mc.player.getInventory().setSelectedSlot(eatingSlot);
        }
        mc.options.keyUse.setDown(true);
        mc.options.keyAttack.setDown(false);
    }

    private void maintain(Minecraft mc, LocalPlayer player) {
        player.getInventory().setSelectedSlot(eatingSlot);
        ticksEating++;

        ItemStack stack = player.getInventory().getItem(eatingSlot);
        boolean finished = !player.isUsingItem();
        boolean tooLong = ticksEating > MAX_EAT_TICKS;
        if (stack.isEmpty() || finished || tooLong) {
            stop(mc);
            return;
        }
        holdUse(mc);
    }

    private int automaticSlot(LocalPlayer player) {
        Inventory inventory = player.getInventory();
        int selected = inventory.getSelectedSlot();
        int best = -1;
        int bestNutrition = -1;
        float bestSaturation = -1.0F;

        for (int slot = 0; slot < HOTBAR_SIZE; slot++) {
            ItemStack stack = inventory.getItem(slot);
            FoodProperties food = edibleFood(player, stack, false);
            if (food == null) {
                continue;
            }

            boolean betterNutrition = food.nutrition() > bestNutrition;
            boolean betterSaturation = food.nutrition() == bestNutrition && food.saturation() > bestSaturation;
            boolean preferSelected = food.nutrition() == bestNutrition
                    && food.saturation() == bestSaturation
                    && slot == selected;
            if (best < 0 || betterNutrition || betterSaturation || preferSelected) {
                best = slot;
                bestNutrition = food.nutrition();
                bestSaturation = food.saturation();
            }
        }
        return best;
    }

    private int manualSlot(LocalPlayer player, AFKHoldConfig config) {
        int slot = Math.clamp(config.autoEatSlot, 1, HOTBAR_SIZE) - 1;
        ItemStack stack = player.getInventory().getItem(slot);
        if (edibleFood(player, stack, true) == null) {
            return -1;
        }
        return slot;
    }

    private FoodProperties edibleFood(LocalPlayer player, ItemStack stack, boolean ignoreBlocklist) {
        if (stack.isEmpty() || player.getCooldowns().isOnCooldown(stack)) {
            return null;
        }
        if (!ignoreBlocklist && BLOCKLIST.contains(stack.getItem())) {
            return null;
        }

        FoodProperties food = stack.get(DataComponents.FOOD);
        if (food == null) {
            return null;
        }
        if (!player.getFoodData().needsFood() && !food.canAlwaysEat()) {
            return null;
        }
        return food;
    }

    private boolean isHeld(KeyMapping key) {
        return KeybindHandler.INSTANCE.getEnabledKeys().contains(key);
    }

    private void clear() {
        eating = false;
        savedSlot = -1;
        eatingSlot = -1;
        ticksEating = 0;
        eatingName = "";
    }
}
