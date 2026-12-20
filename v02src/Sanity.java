package com.lastexit;

import com.lastexit.world.Level0Generator;
import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.SoundType;

public final class Sanity {
    public static final float ALMOND_RESTORE = 30f;
    static final float DRAIN = 0.05f;
    static final float DARK_EXTRA = 0.05f;
    static final float FRIEND_RECOVER = 0.08f;
    static final float OVERWORLD_RECOVER = 0.5f;
    static final double FRIEND_RANGE = 12;
    public static final AttachmentType<Float> SANITY = AttachmentRegistry.create(LastExit.id("sanity"), b -> b
            .initializer(() -> 100f).persistent(Codec.FLOAT).copyOnDeath()
            .syncWith(ByteBufCodecs.FLOAT, AttachmentSyncPredicate.targetOnly()));
    public static float get(ServerPlayer p) { return p.getAttachedOrElse(SANITY, 100f); }
    public static void add(ServerPlayer p, float d) { p.setAttached(SANITY, Math.max(0f, Math.min(100f, get(p) + d))); }
    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(s -> { for (ServerPlayer p : s.getPlayerList().getPlayers()) tick(p); });
        ServerChunkEvents.CHUNK_LOAD.register((level, chunk, fresh) -> {
            if (!fresh || level.dimension() != LastExit.LEVEL_0) return;
            ChunkPos cp = chunk.getPos();
            if (Level0Generator.h(cp.x, cp.z, 42) >= 200) return;
            int x = cp.getMinBlockX() + Level0Generator.h(cp.x, cp.z, 43) % 16;
            int z = cp.getMinBlockZ() + Level0Generator.h(cp.x, cp.z, 44) % 16;
            if (!Level0Generator.open(x, z)) return;
            level.getServer().execute(() -> {
                ItemEntity e = new ItemEntity(level, x + .5, 65.1, z + .5, new ItemStack(ModItems.ALMOND_WATER));
                e.setUnlimitedLifetime(); level.addFreshEntity(e);
            });
        });
    }
    static void tick(ServerPlayer p) {
        if (p.tickCount % 20 != 0 || p.isSpectator() || !p.isAlive()) return;
        ServerLevel lv = p.level();
        boolean inside = lv.dimension() == LastExit.LEVEL_0;
        float d;
        if (!inside) d = OVERWORLD_RECOVER;
        else {
            d = -DRAIN;
            if (lv.getBrightness(LightLayer.BLOCK, p.blockPosition()) < 5) d -= DARK_EXTRA;
            for (ServerPlayer o : lv.players())
                if (o != p && !o.isSpectator() && o.isAlive() && o.distanceToSqr(p) < FRIEND_RANGE * FRIEND_RANGE) { d += FRIEND_RECOVER; break; }
        }
        add(p, d);
        if (!inside) return;
        float s = get(p); RandomSource r = p.getRandom();
        if (s < 60 && r.nextInt(s < 30 ? 6 : 18) == 0) hallucinateSound(p, r);
        if (s < 40 && r.nextInt(s < 20 ? 8 : 25) == 0) p.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 120, 0, false, false, false));
        if (s < 25 && r.nextInt(14) == 0) p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 100, 0, false, false, false));
        if (s <= 0) {
            p.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 0, false, false, false));
            p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0, false, false, false));
        }
    }
    static void hallucinateSound(ServerPlayer p, RandomSource r) {
        int k = r.nextInt(3);
        if (k == 0) { SoundEvent step = SoundType.WOOL.getStepSound();
            for (int i = 0; i < 3; i++) p.playNotifySound(step, SoundSource.AMBIENT, 0.5f, 0.7f + r.nextFloat() * .2f); }
        else if (k == 1) p.playNotifySound(LastExit.BUZZ, SoundSource.AMBIENT, 0.8f, 0.4f + r.nextFloat() * .3f);
        else p.playNotifySound(SoundType.WOOD.getBreakSound(), SoundSource.AMBIENT, 0.6f, 0.5f);
    }
}