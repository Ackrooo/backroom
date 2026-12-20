package com.lastexit;

import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Consumables;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

public final class ModItems {
    public static Item ALMOND_WATER;
    public static class AlmondWater extends Item {
        public AlmondWater(Properties p) { super(p); }
        @Override public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity e) {
            ItemStack out = super.finishUsingItem(stack, level, e);
            if (e instanceof ServerPlayer sp) Sanity.add(sp, Sanity.ALMOND_RESTORE);
            return out.isEmpty() ? new ItemStack(Items.GLASS_BOTTLE) : out;
        }
    }
    public static void init() {
        ResourceKey<Item> k = ResourceKey.create(Registries.ITEM, LastExit.id("almond_water"));
        ALMOND_WATER = Registry.register(BuiltInRegistries.ITEM, k, new AlmondWater(new Item.Properties()
                .setId(k).stacksTo(16).component(DataComponents.CONSUMABLE, Consumables.DEFAULT_DRINK)));
    }
}