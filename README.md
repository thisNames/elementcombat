# Element Combat（元素攻击）

一个 Minecraft Forge 1.20.1 模组，提供「元素」攻击玩法。

## 核心机制

- 是否触发元素攻击，取决于「触发方式」是否满足条件，与手持武器无关。
- 多个元素攻击可同时生效、同时触发，互不冲突。
- 元素状态两两组合会触发**元素反应**，造成额外魔法伤害。

## 触发方式

触发方式是独立于元素的扩展维度，可随时新增而不影响元素本身。

| 触发方式 | 说明 | 状态 |
|---|---|---|
| 持有效果（effect） | 攻击者持有对应元素的攻击 buff 时命中触发 | 已实现 |
| 手持物品（item） | 攻击者手持特定物品时触发 | 已实现 |
| 附魔 | 武器附魔 | 已实现 |

## 元素

| 元素 | 攻击效果 |
|---|---|
| 火 | 点燃 + 烈焰标记 + 击退（目标冰封时免疫点燃） |
| 冰 | 冰封标记 + 缓慢 + 挖掘疲劳 + 灭火 |
| 雷 | 闪电链（AOE）+ 感电定身 |

## 元素反应

| 组合 | 反应 |
|---|---|
| 冰 + 火 | 融化 |
| 冰 + 电 | 超导 |
| 火 + 电 | 超载 |

## 配置

配置文件位于 `config/` 目录，分两个：

- `elementcombat-common.toml` —— 服务端：数值、机制。
- `elementcombat-client.toml` —— 客户端：视觉。

> 完整配置项见 `document/config_server.md`（服务端）与 `document/config_client.md`（客户端）；伤害、倍率、反应规则等计算体系见 `document/mechanics.md`。

## 使用（持有效果触发）

通过命令附加元素效果（创造模式下），然后攻击目标即可：

```
/effect give @s elementcombat:fire_attack 60 0
/effect give @s elementcombat:ice_attack 60 0
/effect give @s elementcombat:lightning_attack 60 0
```

多个元素可同时持有，攻击时同时触发对应特效，互不冲突。

## 使用（手持物品触发）

通过数据包配置的方式，添加自定义的物品，然后手持攻击目标即可：

数据包路径：`elementcombat/itemtrigger/*.json`，一个 json 文件为一个物品，支持 NBT，格式为：

```json
{
    "ingredient": {
        "item": "elementcombat:element_stick"
    },
    "nbt": "{element:\"lightning\"}",
    "elements": [
        {
            "element": "lightning",
            "level": 1
        }
    ]
}
```

多个元素可同时持有，攻击时同时触发对应特效，互不冲突。

```json
{
    "ingredient": {
        "item": "elementcombat:element_stick"
    },
    "nbt": "{element:\"all\"}",
    "elements": [
        {
            "element": "fire",
            "level": 1
        },
        {
            "element": "ice",
            "level": 1
        },
        {
            "element": "lightning",
            "level": 1
        }
    ]
}

```
