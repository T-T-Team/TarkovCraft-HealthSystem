package tnt.tarkovcraft.medsystem.client.screen.widget;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.joml.Vector4i;
import tnt.tarkovcraft.core.client.screen.listener.SimpleClickListener;
import tnt.tarkovcraft.core.util.helper.ARGB;
import tnt.tarkovcraft.core.util.helper.RenderUtils;
import tnt.tarkovcraft.medsystem.client.MedicalSystemClient;
import tnt.tarkovcraft.medsystem.client.config.HealthOverlayConfiguration;
import tnt.tarkovcraft.medsystem.client.overlay.HealthLayer;
import tnt.tarkovcraft.medsystem.common.health.Limb;

import java.util.ArrayList;
import java.util.List;
import java.util.function.ToIntFunction;

public class LimbWidget extends AbstractWidget {

    private final Screen parent;
    private final Limb limb;
    private final Font font;

    private int scale = 2;
    private ToIntFunction<Limb> colorProvider;
    private SimpleClickListener onClick;

    private List<Component> customTooltip = new ArrayList<>();

    public LimbWidget(int x, int y, int width, int height, Limb limb, Font font, Screen parent) {
        super(x, y, width, height, limb.getDisplayName());
        this.parent = parent;
        this.limb = limb;
        this.font = font;
        this.colorProvider = selectedLimb -> {
            HealthOverlayConfiguration overlay = MedicalSystemClient.getConfig().healthOverlay;
            return HealthLayer.getColor(overlay.deadLimbColor, overlay.colorSchema, selectedLimb) | 0xFF << 24;
        };
    }

    public LimbWidget(Vector4i posAndSize, Limb limb, Font font, Screen parent) {
        this(posAndSize.x, posAndSize.y, posAndSize.z, posAndSize.w, limb, font, parent);
    }

    @Override
    public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        int color = this.getColor();
        graphics.fill(this.getX(), this.getY(), this.getRight(), this.getBottom(), ARGB.scaleRGB(color, 0.8F));
        graphics.fill(this.getX() + this.scale, this.getY() + this.scale, this.getRight() - this.scale, this.getBottom() - this.scale, color);

        if (!this.customTooltip.isEmpty() && this.isHovered()) {
            this.parent.setTooltipForNextRenderPass(RenderUtils.splitTooltip(this.customTooltip, this.font));
        }
    }

    public int getColor() {
        return this.colorProvider.applyAsInt(this.limb);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {
    }

    @Override
    protected boolean isValidClickButton(int button) {
        return this.onClick != null;
    }

    @Override
    public void onClick(double mouseX, double mouseY, int button) {
        this.onClick.onClick();
    }

    public void setScale(int scale) {
        this.scale = scale;
    }

    public void setColorProvider(ToIntFunction<Limb> colorProvider) {
        this.colorProvider = colorProvider;
    }

    public void setDefaultColorProvider(boolean healable) {
        this.setColorProvider(limb -> {
            HealthOverlayConfiguration overlay = MedicalSystemClient.getConfig().healthOverlay;
            return healable
                    ? HealthLayer.getColor(overlay.deadLimbColor, overlay.colorSchema, limb) | 0xFF << 24
                    : Integer.decode(overlay.deadLimbColor) | 0xFF << 24;
        });
    }

    public void setOnClick(SimpleClickListener onClick) {
        this.onClick = onClick;
    }

    public void addTooltip(Component line) {
        this.customTooltip.add(line);
    }
}
