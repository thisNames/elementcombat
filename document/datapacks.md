# 模组数据包配置说明

## 使用（手持物品触发）

通过数据包配置的方式，添加自定义的物品，然后手持攻击目标即可：

数据包路径：`elementcombat/itemtrigger/<filename>.json`，一个 json 文件为一个物品：
```json
{
    "ingredient": {
        "item": "elementcombat:element_stick"
    },
    "elements": [
        {
            "element": "lightning",
            "level": 1
        }
    ]
}
```

支持 NBT，格式为（nbt = SNBT）：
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

多个元素可同时持有，攻击时同时触发对应特效，互不冲突：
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

如果要覆盖取消默认配置，用相同文件名称 + elements 设置为空即可（本条会被静默丢弃）：
```json
{
    "ingredient": {
        "item": "elementcombat:element_stick"
    },
    "elements": []
}
```

---
