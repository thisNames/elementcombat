package com.animator70.elementcombat.trigger.effect;

import com.animator70.elementcombat.api.element.ElementRegistry;
import com.animator70.elementcombat.api.element.IElement;
import com.animator70.elementcombat.trigger.ITrigger;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

/**
 * 持有效果触发：攻击者持有某元素的攻击 buff 时，触发该元素攻击。
 * 只依赖 api 契约（IElement / ElementRegistry），不 import 任何具体元素类。
 */
public class EffectTrigger implements ITrigger {

    @Override
    public float dispatch(LivingEntity attacker, LivingEntity target) {
        float total = 0.0F;

        for (IElement element : ElementRegistry.all()) {
            MobEffectInstance effect = attacker.getEffect(element.attackEffect());

            if (effect != null) {
                total += element.onHit(attacker, target, effect.getAmplifier());
            }
        }

        return total;
    }
}
