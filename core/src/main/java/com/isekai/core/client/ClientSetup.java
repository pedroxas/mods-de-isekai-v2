package com.isekai.core.client;

import com.isekai.core.CoreMod;
import com.isekai.core.Npc;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = CoreMod.ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {
    static final KeyMapping STATUS = new KeyMapping("key.isekai.status", GLFW.GLFW_KEY_K, "key.categories.isekai");
    static final KeyMapping TRACKER = new KeyMapping("key.isekai.quests", GLFW.GLFW_KEY_J, "key.categories.isekai");

    @SubscribeEvent
    public static void keys(RegisterKeyMappingsEvent e) { e.register(STATUS); e.register(TRACKER); }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
        npc(e, CoreMod.GUILD_MASTER.get(), "guild_master");
        npc(e, CoreMod.RECEPTIONIST.get(), "receptionist");
        npc(e, CoreMod.BLACKSMITH.get(), "blacksmith");
        npc(e, CoreMod.MERCHANT.get(), "merchant");
        npc(e, CoreMod.GUARD.get(), "guard");
        npc(e, CoreMod.CITIZEN.get(), "citizen");
    }

    private static void npc(EntityRenderersEvent.RegisterRenderers e, EntityType<Npc> type, String name) {
        ResourceLocation texture = new ResourceLocation(CoreMod.ID, "textures/entity/" + name + ".png");
        e.registerEntityRenderer(type, ctx -> new HumanoidMobRenderer<Npc, HumanoidModel<Npc>>(
                ctx, new HumanoidModel<Npc>(ctx.bakeLayer(ModelLayers.PLAYER)), 0.5f) {
            @Override
            public ResourceLocation getTextureLocation(Npc n) { return texture; }
        });
    }

    @Mod.EventBusSubscriber(modid = CoreMod.ID, value = Dist.CLIENT)
    public static class Keys {
        @SubscribeEvent
        public static void tick(TickEvent.ClientTickEvent e) {
            var player = Minecraft.getInstance().player;
            if (e.phase != TickEvent.Phase.END || player == null) return;
            while (STATUS.consumeClick()) player.connection.sendCommand("isekai status");
            while (TRACKER.consumeClick()) player.connection.sendCommand("isekai tracker");
        }
    }
}
