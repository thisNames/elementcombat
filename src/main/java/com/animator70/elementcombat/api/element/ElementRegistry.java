package com.animator70.elementcombat.api.element;

import java.util.Collection;
import java.util.EnumMap;
import java.util.Map;

/**
 * 元素注册表：外部统一收敛点。
 * 各元素通过 register 注册，trigger 通过 get / all 访问，只认识 {@link IElement} 契约。
 */
public final class ElementRegistry {

    private static final Map<ElementType, IElement> ELEMENTS = new EnumMap<>(ElementType.class);

    private ElementRegistry() {
    }

    public static void register(IElement element) {
        ELEMENTS.put(element.type(), element);
    }

    public static IElement get(ElementType type) {
        return ELEMENTS.get(type);
    }

    public static Collection<IElement> all() {
        return ELEMENTS.values();
    }
}
