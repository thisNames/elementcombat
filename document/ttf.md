# 暮色森林联动（The Twilight Forest）

> 纯数据包联动：不涉及任何 Java 代码，仅通过 itemtrigger 数据包为暮色森林武器配置元素攻击。

## 一、联动数据包配置（默认）

为暮色森林武器配置元素攻击的 itemtrigger 数据包，位于 `data/elementcombat/itemtrigger/`，文件名 `twilightforest_<物品ID>.json`。数据包作者可用 **同名文件** 覆盖默认配置。

| 名称 | 文件 | 对应物品（ID） | 元素 | 等级 |
|---|---|---|---|---|
| 炽铁剑 | `twilightforest_fiery_sword.json` | `twilightforest:fiery_sword` | fire | 1 |
| 炽铁镐 | `twilightforest_fiery_pickaxe.json` | `twilightforest:fiery_pickaxe` | fire | 1 |
| 寒冰剑 | `twilightforest_ice_sword.json` | `twilightforest:ice_sword` | ice | 1 |
| 寒冰弓 | `twilightforest_ice_bow.json` | `twilightforest:ice_bow` | ice | 1 |
| 玻璃剑 | `twilightforest_glass_sword.json` | `twilightforest:glass_sword` | fire / ice / lightning | 3 / 3 / 3 |

> 玻璃剑为彩蛋武器（仅 1 点耐久，命中即碎），三元素各 level 3。
