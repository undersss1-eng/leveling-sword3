package com.example.levelingsword;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.component.type.TooltipDisplayComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.function.Consumer;

public class LevelingSwordItem extends Item {

    /** Сколько урона нужно получить владельцу для +1 уровня остроты. */
    public static final float DAMAGE_PER_LEVEL = 40.0f;
    /** Максимальный уровень остроты, до которого меч может вырасти. */
    public static final int MAX_SHARPNESS = 10;

    private static final String KEY_PROGRESS = "LevelingDamage";

    public LevelingSwordItem(Item.Settings settings) {
        super(settings);
    }

    /** Накопленный урон до следующего уровня. */
    public static float getProgress(ItemStack stack) {
        NbtComponent data = stack.getOrDefault(DataComponentTypes.CUSTOM_DATA, NbtComponent.DEFAULT);
        return data.copyNbt().getFloat(KEY_PROGRESS, 0.0f);
    }

    private static void setProgress(ItemStack stack, float value) {
        NbtComponent.set(DataComponentTypes.CUSTOM_DATA, stack, nbt -> nbt.putFloat(KEY_PROGRESS, value));
    }

    public static void addDamageProgress(ServerPlayerEntity player, ItemStack stack, float damage) {
        if (!(player.getEntityWorld() instanceof ServerWorld world)) return;

        RegistryEntry<Enchantment> sharpness = world.getRegistryManager()
                .getOrThrow(RegistryKeys.ENCHANTMENT)
                .getOrThrow(Enchantments.SHARPNESS);

        int level = EnchantmentHelper.getLevel(sharpness, stack);
        if (level >= MAX_SHARPNESS) return;

        float progress = getProgress(stack) + damage;
        boolean leveled = false;

        while (progress >= DAMAGE_PER_LEVEL && level < MAX_SHARPNESS) {
            progress -= DAMAGE_PER_LEVEL;
            level++;
            leveled = true;
        }
        if (level >= MAX_SHARPNESS) progress = 0;

        setProgress(stack, progress);

        if (leveled) {
            stack.addEnchantment(sharpness, level);
            player.sendMessage(Text.literal("Меч стал острее: Острота " + level)
                    .formatted(Formatting.RED), true);
            world.playSound(null, player.getBlockPos(), SoundEvents.BLOCK_ANVIL_USE,
                    SoundCategory.PLAYERS, 0.6f, 1.4f);
        }
    }

    @Override
    public void appendTooltip(ItemStack stack, Item.TooltipContext context,
                              TooltipDisplayComponent displayComponent,
                              Consumer<Text> textConsumer, TooltipType type) {
        super.appendTooltip(stack, context, displayComponent, textConsumer, type);
        textConsumer.accept(Text.literal(String.format("Прогресс: %.1f / %.0f урона",
                getProgress(stack), DAMAGE_PER_LEVEL)).formatted(Formatting.DARK_RED));
    }
}
