# Element Combat 客户端配置

配置文件：`config/elementcombat-client.toml`（CLIENT）—— 客户端视觉，按业务领域分组（AN 架构）。

> 客户端渲染只读此文件，不跨端同步。

---

## `[element.lightning]` 雷元素视觉

| 配置项 | 说明 | 默认 | 范围 |
|---|---|---|---|
| `outerColor` | 闪电链外层光晕颜色（0xRRGGBB） | `0xB44DFF` | `0x000000 ~ 0xFFFFFF` |
| `innerColor` | 闪电链内芯颜色（0xRRGGBB） | `0xFFFFFF` | `0x000000 ~ 0xFFFFFF` |
| `outerOpacity` | 外层光晕不透明度 | `0.9` | `0.0 ~ 1.0` |
| `innerOpacity` | 内芯不透明度 | `1.0` | `0.0 ~ 1.0` |
| `chainWidth` | 闪电链宽度系数（越大越粗） | `0.5` | `0.2 ~ 3.0` |
| `spreadDuration` | 闪电链蔓延成型时长（tick，`0` = 瞬时，推荐 `5`） | `0` | `0 ~ 20` |

---

## `[element.ice]` 冰元素视觉

| 配置项 | 说明 | 默认 | 范围 |
|---|---|---|---|
| `blockWidth` | 冰块宽度系数（仅 x/z，高度 y 不变）：`1.0` = 完全包裹，`<1` 收窄露出四肢，`>1` 加宽 | `1.0` | `0.2 ~ 3.0` |
