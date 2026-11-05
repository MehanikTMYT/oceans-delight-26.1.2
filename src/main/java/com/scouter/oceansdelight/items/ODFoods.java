package com.scouter.oceansdelight.items;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import vectorwing.farmersdelight.common.registry.ModEffects;

/**
 * PORT(26.1): FoodProperties.Builder lost {@code effect()} and {@code fast()} in Minecraft 26.1 -
 * eating effects and eat speed moved to the {@link Consumable} data component. Each entry below
 * therefore carries both halves of the original single builder, preserving the exact nutrition,
 * saturation, effect, probability and eat-speed values of the 1.21.1 release.
 */
public class ODFoods {

    public static final int BRIEF_DURATION = 600;    // 30 seconds
    public static final int SHORT_DURATION = 1200;    // 1 minute
    public static final int MEDIUM_DURATION = 3600;    // 3 minutes
    public static final int LONG_DURATION = 6000;    // 5 minutes

    /** A food item: nutrition/saturation half plus the Consumable half (eat speed + effects). */
    public record ODFood(FoodProperties food, Consumable consumable) {}

    public static final ODFood TENTACLES = effect(3, 0.3F,
            new MobEffectInstance(MobEffects.BLINDNESS, BRIEF_DURATION, 0), 1.0F);
    public static final ODFood CUT_TENTACLES = plain(1, 0.1F);
    public static final ODFood SQUID_RINGS = plain(5, 0.5F);
    public static final ODFood TENTACLE_ON_A_STICK = plain(3, 0.3F);
    public static final ODFood BAKED_TENTACLE_ON_A_STICK = plain(6, 0.6F);
    public static final ODFood STUFFED_SQUID = effect(5, 0.2F,
            new MobEffectInstance(MobEffects.BLINDNESS, BRIEF_DURATION, 0), 1.0F);
    public static final ODFood COOKED_STUFFED_SQUID = effect(8, 0.3F,
            new MobEffectInstance(ModEffects.COMFORT, SHORT_DURATION, 0), 1.0F);
    public static final ODFood GUARDIAN_TAIL = plain(2, 0.2F);
    public static final ODFood COOKED_GUARDIAN_TAIL = plain(6, 0.4F);
    public static final ODFood BOWL_OF_GUARDIAN_SOUP = effect(15, 0.8F,
            new MobEffectInstance(ModEffects.COMFORT, MEDIUM_DURATION, 0), 1.0F);
    public static final ODFood ELDER_GUARDIAN_SLAB = plain(9, 0.4F);
    // PORT(26.1): MobEffects.DIG_SLOWDOWN was renamed to MINING_FATIGUE.
    public static final ODFood ELDER_GUARDIAN_SLICE = effect(1, 0.1F,
            new MobEffectInstance(MobEffects.MINING_FATIGUE, 3000, 0), 0.5F);
    public static final ODFood COOKED_ELDER_GUARDIAN_SLICE = fast(3, 0.3F);
    public static final ODFood ELDER_GUARDIAN_ROLL = plain(7, 0.6F);
    public static final ODFood CABBAGE_WRAPPED_ELDER_GUARDIAN = effect(15, 1F,
            new MobEffectInstance(ModEffects.COMFORT, BRIEF_DURATION, 0), 1.0F);
    public static final ODFood FUGU_SLICE = fast(1, 0.1F);
    public static final ODFood FUGU_ROLL = plain(7, 0.6F);
    public static final ODFood BRAISED_SEA_PICKLE = plain(8, 0.5F);
    public static final ODFood STUFFED_COD = plain(3, 0.2F);
    public static final ODFood KELP_CRUSTED_COD = plain(5, 0.6F);
    public static final ODFood COOKED_STUFFED_COD = effect(6, 0.8F,
            new MobEffectInstance(ModEffects.COMFORT, BRIEF_DURATION, 0), 1.0F);
    public static final ODFood HONEY_FRIED_KELP = alwaysEdibleFast(4, 0.1F);
    public static final ODFood SEAGRASS_SALAD = plain(2, 0.4F);

    private static FoodProperties.Builder builder(int nutrition, float saturation) {
        return new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation);
    }

    private static ODFood plain(int nutrition, float saturation) {
        return new ODFood(builder(nutrition, saturation).build(), Consumables.DEFAULT_FOOD);
    }

    private static ODFood effect(int nutrition, float saturation, MobEffectInstance effect, float probability) {
        return new ODFood(builder(nutrition, saturation).build(),
                Consumable.builder()
                        .onConsume(new ApplyStatusEffectsConsumeEffect(effect, probability))
                        .build());
    }

    /** Replaces the 1.21.1 {@code FoodProperties.Builder#fast()} (0.8s eat time). */
    private static ODFood fast(int nutrition, float saturation) {
        return new ODFood(builder(nutrition, saturation).build(),
                Consumable.builder().consumeSeconds(0.8F).build());
    }

    private static ODFood alwaysEdibleFast(int nutrition, float saturation) {
        return new ODFood(builder(nutrition, saturation).alwaysEdible().build(),
                Consumable.builder().consumeSeconds(0.8F).build());
    }
}
