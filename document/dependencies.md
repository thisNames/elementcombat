# 依赖文档（可选联动）

> 本模组所有联动模组均为**弱依赖**（可选联动）：装了启用联动内容，不装也能正常游玩。
> 本文档说明依赖管理方式，以及如何新增一个联动模组。

## 一、核心约定

| 项 | 约定 |
|---|---|
| jar 位置 | 项目根目录 `libs/` |
| 依赖方式 | 本地 flatDir（不走 Maven 仓库） |
| 依赖性质 | `compileOnly`（编译期引用 API，始终声明）+ `runtimeOnly`（运行时加载，按模组开关控制） |
| 开关 | 每个联动组一个开关，命名 = modId 简称（匠魂3 特例 `tic3`）；前置随主模组连带、不单独设开关 |
| 版本管理 | 版本号统一放 `gradle.properties`，`build.gradle` / `mods.toml` 用 `${变量}` 引用（测试联动写死除外） |

## 二、依赖清单

| 模组 | modId | 版本变量 | 当前版本 | 前置 | 联动层面 | 直接开关 |
|---|---|---|---|---|---|---|
| ALL | O(∩_∩)O | O(∩_∩)O | O(∩_∩)O | O(∩_∩)O | O(∩_∩)O | `-Pall` |
| Mantle | `mantle` | `mantle_version` | 1.11.104 | 无 | 前置依赖 | 无 |
| Tinkers' Construct 3 | `tconstruct` | `tconstruct_version` | 3.11.2.166 | Mantle | 代码联动 | `-Ptic3` |
| Architectury API | `architectury` | 固定 | 9.2.14-forge | 无 | 前置依赖 | 无 |
| Off-Hand Combat | `off-hand-combat` | 固定 | 2.0.0-forge | Architectury | 测试联动 | `-Poffhand` |
| Citadel | `citadel` | `citadel_version` | 2.6.3 | 无 | 前置依赖 | 无 |
| Ice and Fire | `iceandfire` | `iceandfire_version` | 2.1.13-1.20.1 | Citadel | 代码联动 | `-Piaf` |
| JEI | `jei` | 固定 | 15.56.0.205 | 无 | 测试联动 | `-Pjei` |
| Configured | `configured` | 固定 | 2.2.3 | 无 | 测试联动 | `-Pcfg` |
| Spark | `spark` | 固定 | 1.10.53 | 无 | 性能查看 | `-Pspark` |
| Progressive Mechanics Library | `pml` | `pml_version` | 1.0.5b | 无 | 前置依赖 | 无 |
| Forgotten Nunchakus | `fn` | `fn_version` | 1.0.5e | Progressive Mechanics Library | 代码联动 | `-Pfn` |
| Spartan Weaponry | `spartanweaponry` | `sw_version` | 3.2.1 | 无 | 前置依赖 | 无 |
| Spartan Weaponry Addon Toolkit | `spartantoolkit` | `sw_addon_toolkit_version` | 1.20.1-1.6.1 | Spartan Weaponry | 前置依赖 | 无 |
| Spartan Weaponry: Ice and Fire | `spartanfire` | `sw_iceandfire_version` | 2.1.0 | Ice and Fire, Spartan Weaponry Addon Toolkit | 代码联动 | `-Pswiaf` |
| The Twilight Forest | `twilightforest` | `the_twilight_forest_version` | 4.3.2508 | 无 | 数据包联动 | `-Pttf`|
| Spartan Weaponry: Twilight Forest | `spartantwilight` | `sw_the_twilight_forest_version` | 1.20.1-3.1.1 | The Twilight Forest, Spartan Weaponry Addon Toolkit | 数据包联动 | `-Pswttf` |

> 联动层面：**代码联动**（有联动代码引用其 API，如 `tic3trigger` 引用 tconstruct）、**测试联动**（无代码引用，仅 dev 加载测试机制查看等）、**前置依赖**（某联动的前置，随其主模组开关连带加载，无独立开关）。

## 三、新增一个联动模组

以新增「某模组」（modId=`xxx`、版本 `1.0.0`、前置 `xxxlib`）为例，按顺序：

### 1. 放 jar
把模组及其前置 jar 放进 `libs/`，命名 `名字-${minecraft_version}-版本.jar`：
```
libs/XxxLib-1.20.1-1.0.0.jar
libs/XxxMod-1.20.1-1.0.0.jar
```

### 2. `gradle.properties` 加版本变量
```properties
xxxlib_version=1.0.0
xxx_version=1.0.0
```

### 3. `build.gradle` dependencies 加声明（按模组开关，连带前置）
```groovy
compileOnly fg.deobf("blank:XxxLib-${minecraft_version}:${xxxlib_version}")
compileOnly fg.deobf("blank:XxxMod-${minecraft_version}:${xxx_version}")

// XxxMod 联动（-Pxxx，连带前置 XxxLib）
if (project.hasProperty("xxx")) {
    runtimeOnly fg.deobf("blank:XxxLib-${minecraft_version}:${xxxlib_version}")
    runtimeOnly fg.deobf("blank:XxxMod-${minecraft_version}:${xxx_version}")
}
```

### 4. `build.gradle` processResources 注册变量（仅当 `mods.toml` 引用版本变量时）
```groovy
xxxlib_version: xxxlib_version, xxx_version: xxx_version,
```

### 5. `mods.toml` 加依赖声明（只声明直接交互的模组，不声明前置）
```toml
[[dependencies.${mod_id}]]
    modId="xxx"
    mandatory=false
    versionRange="[${xxx_version},)"
    ordering="AFTER"
    side="BOTH"
```

### 6. 回到「二、依赖清单」追加一行（填「联动层面」：代码联动 / 测试联动 / 前置依赖）

## 四、注意事项

- **flatDir 无传递性**：主模组的前置必须显式 `runtimeOnly`，否则开发环境运行会因缺前置崩溃。
- **mods.toml 不声明前置**：前置由主模组自己的 `mods.toml` 声明，本模组不越权声明。
- **`${}` 两条路**：`build.gradle` 的 `${}` 由 Gradle 直接读 `gradle.properties`；`mods.toml` 的 `${}` 由 `processResources` 的 `expand` 替换，变量必须先加进 `replaceProperties`。
- **坐标一致才去重**：多个联动组重复声明同一模组（如模组 A 也依赖 tconstruct），Gradle 按 `group:name:version` 去重，不会重复加载；前提是坐标完全一致（含版本），故所有组统一引用同一 `${变量}` 单点维护。
- **Architectury 需 mixin remap**：Architectury（Loom 编译）需在 `runs.configureEach` 配 `mixin.env.remapRefMap` + `mixin.env.refMapRemappingFile`，否则 dev 环境崩 InvalidInjectionException。

## 五、测试

> 开发环境：VSCode

| 场景 | 命令 |
|---|---|
| 无联动（默认） | `gradlew.bat runc` |
| 加载所有 | `gradlew.bat runc -Pall` |
| 匠魂3（联动） | `gradlew.bat runc -Ptic3` |
| 副手战斗（测试联动） | `gradlew.bat runc -Poffhand` |
| 冰火传说（联动） | `gradlew.bat runc -Piaf` |
| 被遗忘的双截棍（联动） | `gradlew.bat runc -Pfn` |
| 斯巴达武器冰火传说（联动） | `gradlew.bat runc -Pswiaf` |
| 暮色森林（数据包联动）| `gradlew.bat runc -Pttf` |
| 斯巴达的武器：暮色森林（数据包联动）| `gradlew.bat runc -Pswttf` |
| JEI（配方查看） | `gradlew.bat runc -Pjei` |
| Configured（配置查看） | `gradlew.bat runc -Pcfg` |
| Spark 火花（性能查看） | `gradlew.bat runc -Pspark` |
