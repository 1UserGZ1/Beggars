package com.dyxiaojiazi.beggars.events;

import com.dyxiaojiazi.beggars.BeggarsMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BeggarsMod.MODID, value = Dist.CLIENT)
public class ClientGuiHandler {
    private static final int CHARGE_TICKS = 60; // 3秒

    @SubscribeEvent
    public static void onRenderGui(RenderGuiOverlayEvent.Post event) {
        if (ClientBeggingHandler.hasStarted) {
            GuiGraphics gui = event.getGuiGraphics();
            Minecraft mc = Minecraft.getInstance();
            int w = mc.getWindow().getGuiScaledWidth();
            int h = mc.getWindow().getGuiScaledHeight();

            // 蓝色边框
            float progress = (float) ClientBeggingHandler.chargeTicks / CHARGE_TICKS;
            int alpha = (int) (Math.min(progress, 1.0f) * 150);
            int color = (alpha << 24) | 0x80A0FF;
            gui.fill(0, 0, w, 2, color);
            gui.fill(0, h - 2, w, h, color);
            gui.fill(0, 0, 2, h, color);
            gui.fill(w - 2, 0, w, h, color);

            // 倒计时数字（剩余秒数）
            int remainingTicks = Math.max(0, CHARGE_TICKS - ClientBeggingHandler.chargeTicks);
            int seconds = (int) Math.ceil(remainingTicks / 20.0);
            if (seconds < 0) seconds = 0;
            String text = seconds + "s";
            Font font = mc.font;
            int textWidth = font.width(text);
            int x = (w - textWidth) / 2;
            int y = h / 2 - 20;
            gui.drawString(font, text, x, y, 0xFFFFFF);

            // 中央提示文字
            String tip = "§b乞讨中...";
            int tipWidth = font.width(tip);
            int tx = (w - tipWidth) / 2;
            int ty = h / 2 + 10;
            gui.drawString(font, tip, tx, ty, 0xFFFFFF);
        }
    }
}