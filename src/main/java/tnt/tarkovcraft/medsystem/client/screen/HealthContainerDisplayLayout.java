package tnt.tarkovcraft.medsystem.client.screen;

import org.joml.Vector2f;
import org.joml.Vector4i;
import tnt.tarkovcraft.medsystem.common.health.HealthContainer;
import tnt.tarkovcraft.medsystem.common.health.HealthContainerDisplay;
import tnt.tarkovcraft.medsystem.common.health.Limb;

public final class HealthContainerDisplayLayout {

    private final HealthContainer container;
    private final HealthContainerDisplay display;
    private Vector2f center;
    private float scale;

    public HealthContainerDisplayLayout(HealthContainer container, HealthContainerDisplay display) {
        this.container = container;
        this.display = display;
    }

    public void centerAt(Vector2f center) {
        this.center = center;
    }

    public void setupScaling(int width, int windowWidth) {
        this.scale = Math.min(
                width / 32.0F,
                (windowWidth / 256.0F) * 2.0F
        );
    }

    public void build(WidgetBuilder builder) {
        this.display.accept((code, data) -> {
            Limb limb = this.container.getLimbByCode(code);
            if (limb == null)
                return;
            Vector4i positionAndSize = data.getGuiPos(this.scale, this.center);
            builder.build(limb, positionAndSize);
        });
    }

    public interface WidgetBuilder {
        void build(Limb limb, Vector4i positionAndSize);
    }
}
