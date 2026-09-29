package tnt.tarkovcraft.medsystem.common.health_event.condition;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.FloatProvider;
import net.minecraft.util.valueproviders.FloatProviders;
import tnt.tarkovcraft.medsystem.common.health_event.HealthEventContext;
import tnt.tarkovcraft.medsystem.common.health_event.HealthEventResult;
import tnt.tarkovcraft.medsystem.common.health_event.function.HealthEventFunction;

import java.util.Collections;
import java.util.List;

public record RandomChanceEventCondition(FloatProvider baseChance, List<HealthEventFunction> functions) implements HealthEventCondition {

    public static final MapCodec<RandomChanceEventCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            FloatProviders.codec(0.0f, 1.0f).fieldOf("base_chance").forGetter(RandomChanceEventCondition::baseChance),
            HealthEventFunction.CODEC.listOf().optionalFieldOf("functions", Collections.emptyList()).forGetter(RandomChanceEventCondition::functions)
    ).apply(instance, RandomChanceEventCondition::new));

    @Override
    public HealthEventResult test(HealthEventContext ctx) {
        RandomSource random = ctx.getEntity().getRandom();
        float chance = HealthEventFunction.applyFunctions(this.baseChance.sample(random), ctx, this.functions);
        return HealthEventResult.condition(random.nextFloat() < chance);
    }

    @Override
    public MapCodec<? extends HealthEventCondition> codec() {
        return CODEC;
    }
}
