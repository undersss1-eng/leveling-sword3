package com.example.levelingsword;

import net.minecraft.item.Item;
import net.minecraft.item.ToolMaterial;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;

public class ModItems {
    private static final Identifier SWORD_ID = Identifier.of(LevelingSwordMod.MOD_ID, "leveling_sword");
    private static final RegistryKey<Item> SWORD_KEY = RegistryKey.of(RegistryKeys.ITEM, SWORD_ID);

    public static final Item LEVELING_SWORD = Registry.register(
            Registries.ITEM,
            SWORD_KEY,
            new LevelingSwordItem(new Item.Settings()
                    .registryKey(SWORD_KEY)
                    .maxCount(1)
                    .fireproof()
                    // как у незеритового меча: урон 3 (+материал), скорость -2.4
                    .sword(ToolMaterial.NETHERITE, 3.0f, -2.4f)));

    public static void register() {
        // Вызов нужен, чтобы класс загрузился и предмет зарегистрировался.
    }
}
