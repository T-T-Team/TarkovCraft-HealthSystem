package tnt.tarkovcraft.medsystem.common.health_event.function;

import com.mojang.serialization.MapCodec;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.FloatProvider;
import net.minecraft.util.valueproviders.FloatProviders;
import tnt.tarkovcraft.medsystem.common.health_event.HealthEventContext;

public record SetValueEventFunction(FloatProvider value) implements HealthEventFunction {

    public static final MapCodec<SetValueEventFunction> CODEC = FloatProviders.CODEC
            .xmap(SetValueEventFunction::new, SetValueEventFunction::value).fieldOf("value");

    @Override
    public float apply(float value, HealthEventContext ctx) {
        RandomSource random = ctx.getEntity().getRandom();
        return this.value.sample(random);
    }

    @Override
    public MapCodec<? extends HealthEventFunction> codec() {
        return CODEC;
    }
}
