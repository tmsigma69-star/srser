package com.example.blizzardmod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

public class BlizzardEvents {

    @SubscribeEvent
    public void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        Level level = player.level();
        BlockPos pos = player.blockPosition();

        if (!isBlizzardActive(level, pos)) {
            return;
        }

        RandomSource random = level.getRandom();

        if (level.isClientSide()) {
            for (int i = 0; i < 25; i++) {
                double offsetX = (random.nextDouble() - 0.5) * 16.0;
                double offsetY = random.nextDouble() * 6.0;
                double offsetZ = (random.nextDouble() - 0.5) * 16.0;

                level.addParticle(
                    ParticleTypes.SNOWFLAKE,
                    player.getX() + offsetX,
                    player.getY() + offsetY,
                    player.getZ() + offsetZ,
                    0.35, -0.15, 0.15
                );
            }

            if (random.nextInt(60) == 0) {
                level.playLocalSound(
                    player.getX(), player.getY(), player.getZ(),
                    SoundEvents.ELYTRA_FLYING, SoundSource.WEATHER,
                    0.25F, 0.5F, false
                );
            }
        }
    }

    @SubscribeEvent
    public void onEntityTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof LivingEntity entity)) {
            return;
        }

        Level level = entity.level();
        if (level.isClientSide() || !(level instanceof ServerLevel)) {
            return;
        }

        BlockPos pos = entity.blockPosition();
        if (!isBlizzardActive(level, pos)) {
            return;
        }

        if (entity.onGround() && level.getGameTime() % 5 == 0) {
            Vec3 windPush = new Vec3(0.06, 0.0, 0.03);
            entity.setDeltaMovement(entity.getDeltaMovement().add(windPush));
            entity.hurtMarked = true;
        }

        if (level.getGameTime() % 40 == 0) {
            entity.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 0, false, false));

            if (!hasWarmArmor(entity)) {
                int currentFreeze = entity.getTicksFrozen();
                entity.setTicksFrozen(Math.min(entity.getTicksRequiredToFreeze() + 40, currentFreeze + 30));
            }
        }
    }

    private boolean isBlizzardActive(Level level, BlockPos pos) {
        if (!level.isThundering() || !level.canSeeSky(pos)) {
            return false;
        }
        Biome biome = level.getBiome(pos).value();
        return biome.coldEnoughToSnow(pos, level.getSeaLevel());
    }

    private boolean hasWarmArmor(LivingEntity entity) {
        return entity.getItemBySlot(EquipmentSlot.HEAD).is(Items.LEATHER_HELMET)
            && entity.getItemBySlot(EquipmentSlot.CHEST).is(Items.LEATHER_CHESTPLATE)
            && entity.getItemBySlot(EquipmentSlot.LEGS).is(Items.LEATHER_LEGGINGS)
            && entity.getItemBySlot(EquipmentSlot.FEET).is(Items.LEATHER_BOOTS);
    }
}
