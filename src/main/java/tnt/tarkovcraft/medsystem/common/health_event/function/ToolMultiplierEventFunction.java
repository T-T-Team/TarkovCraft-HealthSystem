package tnt.tarkovcraft.medsystem.common.health_event.function;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.FloatProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import tnt.tarkovcraft.medsystem.common.health.DamageContext;
import tnt.tarkovcraft.medsystem.common.health_event.HealthEventContext;
import tnt.tarkovcraft.medsystem.common.health_event.HealthEventParams;
import tnt.tarkovcraft.medsystem.common.health.DamageContext;

public record ToolMultiplierEventFunction(TagKey<Item> tag, FloatProvider multiplier) implements HealthEventFunction {

    public static final MapCodec<ToolMultiplierEventFunction> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            TagKey.codec(Registries.ITEM).fieldOf("tag").forGetter(ToolMultiplierEventFunction::tag),
            FloatProvider.codec(0.0F, Float.MAX_VALUE).fieldOf("multiplier").forGetter(ToolMultiplierEventFunction::multiplier)
    ).apply(instance, ToolMultiplierEventFunction::new));

    @Override
    public float apply(float value, HealthEventContext ctx) {
        DamageContext damageContext = ctx.getParameter(HealthEventParams.DAMAGE_CONTEXT);
        if (damageContext != null) {
            DamageSource damageSource = damageContext.getSource();
            ItemStack itemStack = damageSource.getWeaponItem();
            if (itemStack != null && !itemStack.isEmpty() && itemStack.is(this.tag)) {
                RandomSource random = ctx.getEntity().getRandom();
                return value * this.multiplier.sample(random);
            }
        }
        return value;
    }

    @Override
    public MapCodec<? extends HealthEventFunction> codec() {
        return CODEC;
    }
}
