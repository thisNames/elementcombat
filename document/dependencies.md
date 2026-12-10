# 依赖文档（可选联动）

> 本模组所有联动模组均为**弱依赖**（可选联动）：装了启用联动内容，不装也能正常游玩。
> 本文档说明依赖管理方式，以及如何新增一个联动模组。

## 一、核心约定

| 项 | 约定 |
|---|---|
| jar 位置 | 项目根目录 `libs/` |
| 依赖方式 | 本地 flatDir（不走 Maven 仓库） |
| 依赖性质 | `compileOnly`（编译期引用 API）+ `runtimeOnly`（开发联调，由 `-PwithCompat` 开关控制） |
| 版本管理 | 版本号统一放 `gradle.properties`，`build.gradle` / `mods.toml` 用 `${变量}` 引用 |

## 二、依赖清单

| 模组 | modId | 版本变量 | 当前版本 | 前置 |
|---|---|---|---|---|
| Mantle | `mantle` | `mantle_version` | 1.11.104 | 无 |
| Tinkers' Construct 3 | `tconstruct` | `tconstruct_version` | 3.11.2.166 | Mantle |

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

### 3. `build.gradle` dependencies 加声明
```groovy
compileOnly fg.deobf("blank:XxxLib-${minecraft_version}:${xxxlib_version}")
compileOnly fg.deobf("blank:XxxMod-${minecraft_version}:${xxx_version}")

if (project.hasProperty("withCompat")) {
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

### 6. 回到「二、依赖清单」追加一行

## 四、注意事项

- **flatDir 无传递性**：主模组的前置必须显式 `runtimeOnly`，否则开发环境运行会因缺前置崩溃。
- **mods.toml 不声明前置**：前置由主模组自己的 `mods.toml` 声明，本模组不越权声明。
- **`${}` 两条路**：`build.gradle` 的 `${}` 由 Gradle 直接读 `gradle.properties`；`mods.toml` 的 `${}` 由 `processResources` 的 `expand` 替换，变量必须先加进 `replaceProperties`。

## 五、测试

| 场景 | 命令 |
|---|---|
| 无联动（默认） | `gradlew.bat runClient` |
| 启用联动 | `gradlew.bat runClient -PwithCompat` |
