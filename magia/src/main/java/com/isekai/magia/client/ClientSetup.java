package com.isekai.magia.client;

import com.isekai.magia.MagicMod;
import com.isekai.magia.StaffItem;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = MagicMod.ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {
    static final KeyMapping NEXT = new KeyMapping("key.isekai.spell", GLFW.GLFW_KEY_R, "key.categories.isekai");

    @SubscribeEvent
    public static void keys(RegisterKeyMappingsEvent e) { e.register(NEXT); }

    @Mod.EventBusSubscriber(modid = MagicMod.ID, value = Dist.CLIENT)
    public static class Keys {
        @SubscribeEvent
        public static void tick(TickEvent.ClientTickEvent e) {
            var player = Minecraft.getInstance().player;
            if (e.phase != TickEvent.Phase.END || player == null) return;
            while (NEXT.consumeClick())
                if (player.getMainHandItem().getItem() instanceof StaffItem)
                    player.connection.sendCommand(player.isShiftKeyDown() ? "isekai_magia prev" : "isekai_magia next");
        }
    }
}
