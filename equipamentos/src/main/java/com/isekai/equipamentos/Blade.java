package com.isekai.equipamentos;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;

public class Blade extends SwordItem {
    private final String effect;

    public Blade(Tier tier, int damage, float speed, String effect, Properties p) {
        super(tier, damage, speed, p);
        this.effect = effect;
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity user) {
        if (target.level() instanceof ServerLevel world) {
            switch (effect) {
                case "fire" -> target.setSecondsOnFire(6);
                case "frost" -> target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 2));
                case "wither" -> target.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 1));
                case "holy" -> user.heal(2f);
                case "thunder" -> {
                    if (world.random.nextInt(4) == 0) {
                        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(world);
                        if (bolt != null) {
                            bolt.setVisualOnly(true);
                            bolt.moveTo(target.position());
                            world.addFreshEntity(bolt);
                            target.invulnerableTime = 0;
                            target.hurt(world.damageSources().indirectMagic(user, user), 8f);
                        }
                    }
                }
                default -> {}
            }
            if (!effect.equals("none"))
                world.sendParticles(ParticleTypes.ENCHANTED_HIT, target.getX(), target.getY() + 1, target.getZ(), 12, 0.3, 0.5, 0.3, 0.1);
        }
        return super.hurtEnemy(stack, target, user);
    }
}
