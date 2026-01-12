package com.github.alexthe666.citadel.client.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/**
 * Patreon configuration GUI - disabled for 1.21.1 port
 * The Screen constructor signature changed and packet sending needs to be reworked.
 */
@OnlyIn(Dist.CLIENT)
public class GuiCitadelPatreonConfig extends Screen {

    private final Screen lastScreen;

    public GuiCitadelPatreonConfig(Screen parentScreenIn) {
        super(Component.translatable("citadel.gui.patreon_customization"));
        this.lastScreen = parentScreenIn;
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(guiGraphics, mouseX, mouseY, partialTicks);
        guiGraphics.drawCenteredString(this.font, this.title, this.width / 2, 20, 16777215);
        guiGraphics.drawCenteredString(this.font, Component.translatable("Patreon config disabled in 1.21.1 port"), this.width / 2, this.height / 2, 0xFF5555);
        super.render(guiGraphics, mouseX, mouseY, partialTicks);
    }

    @Override
    protected void init() {
        super.init();
        int i = this.width / 2;
        int j = this.height / 6;
        Button doneButton = Button.builder(CommonComponents.GUI_DONE, (p_213079_1_) -> {
            this.minecraft.setScreen(this.lastScreen);
        }).size(200, 20).pos(i - 100, j + 120).build();
        this.addRenderableWidget(doneButton);
    }
}
