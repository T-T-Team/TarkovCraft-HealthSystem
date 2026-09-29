package tnt.tarkovcraft.medsystem.common.health_event.action;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.FloatProvider;
import net.minecraft.util.valueproviders.FloatProviders;
import net.minecraft.world.entity.LivingEntity;
import tnt.tarkovcraft.medsystem.common.blood_system.BloodSystemManager;
import tnt.tarkovcraft.medsystem.common.blood_system.assignment.EntityBloodSystem;
import tnt.tarkovcraft.medsystem.common.blood_system.assignment.EntityBloodSystemDefinition;
import tnt.tarkovcraft.medsystem.common.health_event.HealthEventContext;
import tnt.tarkovcraft.medsystem.common.health_event.function.HealthEventFunction;

import java.util.Collections;
import java.util.List;

public record AddShockEventAction(List<HealthEventFunction> scaleFunctions, FloatProvider amount) implements HealthEventAction {

    public static final MapCodec<AddShockEventAction> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            HealthEventFunction.CODEC.listOf().optionalFieldOf("scale_functions", Collections.emptyList()).forGetter(AddShockEventAction::scaleFunctions),
            FloatProviders.CODEC.fieldOf("amount").forGetter(AddShockEventAction::amount)
    ).apply(instance, AddShockEventAction::new));

    @Override
    public boolean apply(HealthEventContext ctx) {
        LivingEntity entity = ctx.getEntity();
        if (BloodSystemManager.isEnabled(entity)) {
            RandomSource random = entity.getRandom();
            float amount = Math.max(0.0F, this.amount.sample(random));
            float shockAmount = HealthEventFunction.applyFunctions(amount, ctx, this.scaleFunctions);
            EntityBloodSystem bloodSystem = EntityBloodSystem.getAttached(entity);
            EntityBloodSystemDefinition definition = bloodSystem.getDefinition();
            float receivedShock = definition.getReceivedShockValue(shockAmount, entity);
            bloodSystem.addShock(receivedShock);
        }
        return true;
    }

    @Override
    public MapCodec<? extends HealthEventAction> codec() {
        return CODEC;
    }
}
