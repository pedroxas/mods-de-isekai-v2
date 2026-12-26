package com.isekai.monstros.client;

import com.isekai.monstros.IsekaiMonster;
import com.isekai.monstros.MonsterMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

@Mod.EventBusSubscriber(modid = MonsterMod.ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {
    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
        reg(e, MonsterMod.GOBLIN.get(), "goblin", true);
        reg(e, MonsterMod.ARCANE_SLIME.get(), "arcane_slime", false);
        reg(e, MonsterMod.CAVE_BAT.get(), "cave_bat", true);
        reg(e, MonsterMod.KOBOLD.get(), "kobold", true);
        reg(e, MonsterMod.GOBLIN_SHAMAN.get(), "goblin_shaman", true);
        reg(e, MonsterMod.SKELETON_WARRIOR.get(), "skeleton_warrior", true);
        reg(e, MonsterMod.HELL_WOLF.get(), "hell_wolf", true);
        reg(e, MonsterMod.CRYSTAL_SPIDER.get(), "crystal_spider", true);
        reg(e, MonsterMod.ORC_WARRIOR.get(), "orc_warrior", true);
        reg(e, MonsterMod.ZOMBIE_MUMMY.get(), "zombie_mummy", true);
        reg(e, MonsterMod.LIZARDMAN.get(), "lizardman", true);
        reg(e, MonsterMod.VENOM_SPIDER.get(), "venom_spider", true);
        reg(e, MonsterMod.TOXIC_SLIME.get(), "toxic_slime", false);
        reg(e, MonsterMod.HARPY.get(), "harpy", true);
        reg(e, MonsterMod.WRAITH.get(), "wraith", true);
        reg(e, MonsterMod.DARK_MAGE.get(), "dark_mage", true);
        reg(e, MonsterMod.FROST_WOLF.get(), "frost_wolf", true);
        reg(e, MonsterMod.ICE_GOLEM.get(), "ice_golem", true);
        reg(e, MonsterMod.MINOTAUR.get(), "minotaur", true);
        reg(e, MonsterMod.GARGOYLE.get(), "gargoyle", true);
        reg(e, MonsterMod.CURSED_KNIGHT.get(), "cursed_knight", true);
        reg(e, MonsterMod.LAVA_GOLEM.get(), "lava_golem", true);
        reg(e, MonsterMod.IMP.get(), "imp", true);
        reg(e, MonsterMod.NECROMANCER.get(), "necromancer", true);
        reg(e, MonsterMod.TROLL.get(), "troll", true);
        reg(e, MonsterMod.SHADOW_ASSASSIN.get(), "shadow_assassin", true);
        reg(e, MonsterMod.TREANT.get(), "treant", true);
        reg(e, MonsterMod.MAGMA_SLIME.get(), "magma_slime", false);
        reg(e, MonsterMod.DEMON_KNIGHT.get(), "demon_knight", true);
        reg(e, MonsterMod.LICH.get(), "lich", true);
        reg(e, MonsterMod.ABYSS_DRAGON.get(), "abyss_dragon", true);
        reg(e, MonsterMod.BABY_DRAGON.get(), "baby_dragon", true);
        reg(e, MonsterMod.ABYSS_SPIDER.get(), "abyss_spider", true);
        reg(e, MonsterMod.CRYSTAL_GOLEM.get(), "crystal_golem", true);
        reg(e, MonsterMod.DEMON_LORD.get(), "demon_lord", true);
    }

    private static <T extends IsekaiMonster> void reg(EntityRenderersEvent.RegisterRenderers e, EntityType<T> type, String name, boolean head) {
        e.registerEntityRenderer(type, ctx -> {
            GeoEntityRenderer<T> r = new GeoEntityRenderer<T>(ctx,
                    new DefaultedEntityGeoModel<T>(new ResourceLocation(MonsterMod.ID, name), head)) {
                @Override
                protected float getDeathMaxRotation(T entity) { return 0f; }
            };
            r.addRenderLayer(new AutoGlowingGeoLayer<>(r));
            return r;
        });
    }
}
