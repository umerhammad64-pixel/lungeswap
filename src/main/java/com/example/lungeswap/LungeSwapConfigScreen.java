package com.example.lungeswap;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.option.KeybindsScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;

public class LungeSwapConfigScreen extends Screen {
    private final Screen parent;
    private ButtonWidget toggleButton;

    public LungeSwapConfigScreen(Screen parent) {
        super(Text.translatable("lungeswap.config.title"));
        this.parent = parent;
    }

    private Text toggleText() {
        return Text.literal("Lunge Swap: ").append(LungeSwapClient.enabled ? ScreenTexts.ON : ScreenTexts.OFF);
    }

    @Override
    protected void init() {
        int cx = this.width / 2 - 100;
        toggleButton = ButtonWidget.builder(toggleText(), b -> {
            LungeSwapClient.enabled = !LungeSwapClient.enabled;
            Config.save();
            b.setMessage(toggleText());
        }).dimensions(cx, this.height / 2 - 34, 200, 20).build();
        this.addDrawableChild(toggleButton);

        this.addDrawableChild(ButtonWidget.builder(Text.translatable("lungeswap.config.keybind"),
                b -> this.client.setScreen(new KeybindsScreen(this, this.client.options)))
                .dimensions(cx, this.height / 2 - 10, 200, 20).build());

        this.addDrawableChild(ButtonWidget.builder(ScreenTexts.DONE, b -> this.close())
                .dimensions(cx, this.height / 2 + 24, 200, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, this.height / 2 - 64, 0xFFFFFFFF);
    }

    @Override
    public void close() {
        this.client.setScreen(parent);
    }
}
