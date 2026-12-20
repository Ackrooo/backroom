package com.lastexit;

import com.mojang.serialization.Codec;
import com.lastexit.world.Level0Generator;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;

public class LastExit implements ModInitializer {
    public static final String ID = "lastexit";
    public static Identifier id(String p) { return Identifier.fromNamespaceAndPath(ID, p); }
    public static final ResourceKey<Level> LEVEL_0 = ResourceKey.create(Registries.DIMENSION, id("level_0"));
    public static final SoundEvent BUZZ = SoundEvent.createVariableRangeEvent(id("buzz"));
    public static final AttachmentType<Boolean> TAKEN = AttachmentRegistry.create(id("taken"),
            b -> b.persistent(Codec.BOOL).copyOnDeath());

    @Override
    public void onInitialize() {
        Registry.register(BuiltInRegistries.SOUND_EVENT, id("buzz"), BUZZ);
        ModBlocks.init();
        ModItems.init();
        Sanity.init();
        Registry.register(BuiltInRegistries.CHUNK_GENERATOR, id("level_0"), Level0Generator.CODEC);
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayer p : server.getPlayerList().getPlayers()) tickSleep(p);
        });
    }

    private static void tickSleep(ServerPlayer p) {
        if (!p.isSleeping() || p.getAttachedOrElse(TAKEN, false)) return;
        ServerLevel from = p.level();
        if (from.dimension() != Level.OVERWORLD) return;
        int t = p.getSleepTimer();
        if (t == 20) from.playSound(null, p.blockPosition(), BUZZ, SoundSource.AMBIENT, 0.15f, 1.0f);
        if (t == 50) from.playSound(null, p.blockPosition(), BUZZ, SoundSource.AMBIENT, 0.6f, 1.0f);
        if (t < 85) return;
        ServerLevel dest = p.level().getServer().getLevel(LEVEL_0);
        if (dest == null) return;
        p.setAttached(TAKEN, true);
        p.stopSleepInBed(true, false);
        p.teleport(new TeleportTransition(dest, new Vec3(3.5, 65.0, 3.5), Vec3.ZERO,
                p.getYRot(), 0f, TeleportTransition.DO_NOTHING));
        p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 70, 0, false, false, false));
        dest.playSound(null, p.blockPosition(), BUZZ, SoundSource.AMBIENT, 1.0f, 1.0f);
    }
}