package com.animator70.elementcombat.trigger.fntrigger;

import com.github.alexthe666.iceandfire.entity.EntityFireDragon;
import com.github.alexthe666.iceandfire.entity.EntityIceDragon;
import com.github.alexthe666.iceandfire.entity.props.EntityDataProvider;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/**
 * FN × IAF 交互门面：fntrigger 里唯一 import 冰火传说类的地方。
 *
 * mixin 方法体只引用本类（本类始终存在，Mixin 预处理可解析元数据）；
 * 本类方法只在 {@code ModList.isLoaded("iceandfire")} 通过后才被调用，
 * 借助 JVM 惰性类加载，未装 IAF 时 IAF 类不会被解析（与 tic3trigger 门面隔离同构，
 * 详见 technical_issues 三十八节 / 四十九节）。
 */
public final class FnIafCompat {

    private FnIafCompat() {
    }

    /** 火龙骨双截棍：对冰龙克制伤害（+8，清无敌帧后结算）。 */
    public static void hurtIceDragon(LivingEntity target, Player player) {
        if (target instanceof EntityIceDragon) {
            target.hurtTime = 0;
            target.invulnerableTime = 0;

            target.hurt(player.level().damageSources().onFire(), 8);
        }
    }

    /** 冰龙骨双截棍：对火龙克制伤害（+8，清无敌帧后结算）。 */
    public static void hurtFireDragon(LivingEntity target, Player player) {
        if (target instanceof EntityFireDragon) {
            target.hurtTime = 0;
            target.invulnerableTime = 0;

            target.hurt(player.level().damageSources().drown(), 8);
        }
    }

    /** 冰龙骨双截棍：施加 IAF 冰冻（300t）。 */
    public static void applyFrozen(LivingEntity target) {
        EntityDataProvider.getCapability(target).ifPresent(data -> data.frozenData.setFrozen(target, 300));
    }
}
