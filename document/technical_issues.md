# 开发技术层面问题

> 记录一些 **软件开发** 上的设计、规范等问题

## 零、关于开发（文档）的精准表达
- “不把话说绝”靠的是“限定边界”，而不是“弱化事实本身”。
- 在开发中，不要误以为“留有余地”（用“可能”、“大概”、“也许”）就是严谨或谦虚 —— 那只是在弱化事实。
- 精准的做法是：明确说出这个事实成立的前提、范围和失效条件（即“限定边界”）。
- 一句话：“不说废话，只说条件”。

---

## 一、关于架构 ”洁癖“
### 问
- 这是架构审视里最容易被"洁癖"带偏的地方，得先厘清一个概念：类里有多个方法 ≠ 耦合。
- 耦合指的是"职责边界被破坏"——混入了不属于本技术职责、或属于另一技术层、或本该被独立复用的东西。
- 而私有辅助方法 = 实现细节 = 内聚的表现。

### 答
- 完全同意。这个观点非常透彻，直接点出了很多所谓“架构洁癖”的误区。
- “类里有多个方法 ≠ 耦合”，这句话是架构审视里的一剂清醒药。
- 很多人一看到类里方法多，就条件反射地想拆分，结果把原本完整的逻辑拆得支离破碎，反而增加了跳转和协作成本。
- 结合上述提到的观点，我们可以把“耦合”和“内聚”的边界再厘清一下：

耦合的本质是“职责边界被破坏”。
耦合不是看代码行数，也不是看方法数量，而是看依赖关系是否健康。

真正的耦合是：
跨层依赖：Controller 里直接写 SQL，或者 Service 里直接处理 HTTP 请求。
实现细节泄露：模块 A 直接依赖模块 B 的内部私有方法或具体实现类，而不是接口。
共享可变状态：多个模块随意修改同一个全局对象，导致调用顺序影响最终结果。

私有辅助方法 = 实现细节 = 内聚的表现
私有方法（private methods）是类的内部实现细节，对外部完全不可见。
封装性：把复杂的逻辑拆成多个私有方法，是高内聚的体现。它让主方法（public）只负责编排流程，私有方法负责具体步骤，代码可读性反而更高。
变化隔离：只要对外暴露的接口不变，内部私有方法怎么改、怎么拆分，外部调用方完全无感知。这正是低耦合的目标。

什么时候才需要拆分？
判断标准不是“方法多不多”，而是“变化原因是否单一”（单一职责原则）：
如果一个类里的方法，有的负责订单计算，有的负责邮件发送，有的负责报表导出——这些方法的变化原因完全不同，这时候才需要拆分。
如果一个类里的方法，都是围绕“订单创建”这一个目标，只是步骤多、逻辑复杂，拆成了多个私有方法——这是高内聚，不需要拆。

> 本节判「类」级拆分；「方法单开 / 接口上提」的可操作判据，见第五十二节。

总结
架构审视最怕的就是“为了拆而拆”。
耦合看的是模块之间，依赖是否通过稳定接口，而不是实现细节。
内聚看的是模块内部，代码是否围绕同一个目标紧密协作。

私有方法多，恰恰说明在做信息隐藏，把实现细节封装在内部，对外只暴露必要接口。这是好设计的标志，不是坏味道。

---

## 二、关于 Java 被称为半编译半解释型语言（可跳过）

是因为它的执行过程既经过编译生成字节码，又通过解释器和即时编译器（JIT）将字节码转换为机器码执行。

### 编译阶段
- Java源代码（.java文件）首先由Java编译器（javac）编译成字节码（.class文件），这种字节码是平台无关的，可以在任何安装了Java虚拟机（JVM）的系统上运行
- 编译阶段将高级Java代码转换为JVM可理解的中间表示，但此时还不是最终的机器码。

### 解释阶段
- 当Java程序运行时，JVM的类加载器会加载字节码文件，并将其交给解释器逐行读取和执行。解释器将字节码动态转换为对应平台的机器码并执行，这种方式类似于解释型语言的逐行执行
- 解释器的优点是程序可以快速启动，无需等待全部代码编译完成，但执行效率相对较低。

### 即时编译（JIT）优化
- 为了提高性能，JVM引入了即时编译器（JIT, Just In Time）。当某些方法或代码块被频繁调用时，JIT会将这些“热点代码”编译成优化后的本地机器码，并缓存起来供后续调用
- 这种机制结合了解释执行的灵活性和编译执行的高效性，使Java程序在跨平台的同时也能获得较高的运行速度。

### 半编译半解释的意义

Java的这种设计兼顾了跨平台性和性能：
- 跨平台性：字节码可以在任何JVM上运行，无需针对不同操作系统重新编译。
- 性能优化：解释器保证程序快速启动，JIT编译器在运行时优化热点代码，提高执行效率。
- 灵活性：解释器可以作为JIT优化失败时的“回退机制”，保证程序稳定执行

因此，Java既不是传统意义上的纯编译型语言，也不是纯解释型语言，而是通过先编译成字节码，再解释执行并结合JIT优化的方式，实现了半编译半解释的特性。

---
---


## 三、关于「可 N」与「不可 N」的职责拆分

**判据**：
- 看职责操作的对象是「集合」还是「单值」，与调用次数无关。

- **可 N**（操作集合，可叠加多个）→ 单独开方法收集，便于将来扩展：效果、音效、粒子。
- **不可 N**（操作单值，一次确定）→ 直接调用，无需收集：实体转换、选择算法、伤害结算。

例：
- `applyShocked`（施加感电）、`playStrikeSound`（播放雷声）抽出独立方法；
- `EntityTransformHelper.applyConversion`、`ChainLightningHelper.selectTargets` 直接调用。

---

## 四、关于链式伤害的归属（伤害 or 影响）（例：element.lightning）
- AOE 链式伤害无法 `setAmount`（`LivingHurtEvent` 只有一个 target），只能对每个链式目标独立 `hurt`，故它是「攻击特效（影响）」，不是「基础伤害」。
- 攻击本质 = **基础伤害结算**（onHit 返回 float，触发层 setAmount 叠加防无敌帧）+ **攻击特效**（其余一切，含 AOE 伤害）。
- 链式伤害的「计算 + 结算」先内聚在 `CombatHelper.dealChainDamage`，不拆进 `Damage`（避免 Damage/CombatHelper 互相依赖）。

---

## 五、关于 `indirectMagic` 参数与击杀归属取舍
- `indirectMagic(directEntity, owner)` 的**第二个参数才是凶手**（决定死亡信息、仇恨、经验掉落）。
- 旧代码 `indirectMagic(attacker, null)` 把 attacker 放错位置 → 凶手为 null（不拉仇恨、不算玩家击杀、死亡信息无凶手）。
- 修复为 `indirectMagic(attacker, attacker)`，并把「是否归属玩家」做成配置 `chainKillCredit` 交给玩家取舍（归属 = 拉仇恨 + 掉经验；不归属 = 两者皆无）。

---

## 六、关于「入口套入口」与内部瓦解

`onHit` 直接转发给大而全的 `createChainLightning`（旧版内部又编排完整流程），就是「入口套入口」。

正确做法：
- **先内部瓦解**（拆 `ChainLightningHelper` 为纯算法 + combat 子包），
- **再外部收敛**（`onHit` 编排「冷却 → 倍率 → 中心伤害 → 特效」两个正交职责），与 fire/ice 同构。

---

## 七、关于 capability 与模块级状态管理

capability 是 `CapabilityManager` 管理的 per-entity 数据（可同步/持久化）；lightning 的冷却 Map 是**模块级 transient 内存状态**，两者不是同一维度，冷却不需要 capability 化。

---

## 八、关于 AN 套 AN：reaction 领域内「业务 + 技术」并存（例：reaction）

reaction 领域内部既按技术拆（`engine` / `trigger` / `effect` / `sound`），又按业务拆（`reactions/{melt,superconduct,overload}`），是「AN 内套一层 AN」。

判据：
- 反应模块是**独立业务单元**（各自包含配对 + 标记 + 特效），加反应 = 加模块；
- 引擎 / 触发器是**跨反应共享设施**，改算法 = 改引擎。两者变化原因不同，故不强统一为纯 NA 或纯 AN。

---

## 九、关于用返回值 0 表达「未触发」（例：reaction）

`react` 返回 double，以「0 = 未触发、> 0 = 触发」的隐式约定代替布尔 / 枚举。

- 好处：单一返回通道，调用方用 `damage > 0` 同时拿到「是否触发 + 伤害」。
- 代价：0 的语义是约定而非显式，可读性略差。
- 取舍：当前「触发必伤害 > 0」（等级 ≥ 1、基础伤害 > 0），0 恰好等价「未触发」，约定可靠；暂不为 3 个反应引入 Result 对象。

---

## 十、关于反应模块不拆 combat 子包（例：reaction）

`applyImpacts` / `spawnXxxParticles` 无需像 element 那样拆 combat 子包。

- element 拆 combat 因「伤害结算 + 攻击特效」两块都重（独立算法 + AOE）。
- 反应模块的伤害算法已收敛到引擎，模块只剩「编排 + 轻量表现」，拆包是过度设计。
- 方法层面已分离（apply / applyImpacts / spawnXxx / playXxx），职责清晰即可，不必升包层级。

---

## 十一、关于反应去重/冷却用标记自身充当计时器（例：reaction）

反应冷却复用「反应标记效果」自身：`hasEffect(reactionMarker)` 即「冷却中」。

- 零额外状态；效果到期自动解除；冷却随等级变长。
- 去重与打标记绑定：去重判定保证「打标记」只执行一次，故「伤害 + 表现」也只触发一次。

---

## 十二、关于「提取到公共层」的判据：有第二处使用才提

上提公共层（如 `api`）的真实动机是「消除重复 / 避免不一致」，而非「逻辑看起来很通用」。单一使用点的逻辑留在原地，等出现第二处使用再提（YAGNI设计原则）。

例：
- `AttackMultipliers` 上提 `api` 因三元素共用；
- 反应伤害 / 冷却公式只有 `ReactionEngine.react` 一处使用，故不提。

---

## 十三、关于「必然动作 vs 尝试操作」决定副作用是否无条件执行

副作用（特效 / 命令）是否无条件执行，取决于方法是「必然发生的动作」还是「可能失败的尝试」。

- 必然动作（如 `onHit`，攻击已命中）→ 无条件副作用；
- 尝试操作（如反应 `apply`，可能未触发）→ 需成功信号（返回值 > 0）再执行副作用。

例：
- element `onHit` 无条件 `applyImpacts`；
- reaction `apply` 需 `damage > 0` 才 `applyImpacts`。

---

## 十四、关于包名避 Minecraft 概念撞名（例：trigger）

trigger 领域的触发方式媒介是「效果 / 物品」，与 Minecraft 核心概念 `effect` / `item` 同名，裸包名易与 `net.minecraft.world.effect` / `world.item` 混淆。

- 用合成词 `effecttrigger` / `itemtrigger`（效果触发 / 物品触发）避开撞名；包名全小写连写，不按下划线。
- 代价：`trigger/effecttrigger` 里「trigger」与领域名重复，但有 `reaction/reactions` 先例，可接受。

---

## 十五、关于「开关触发器」：软删除 vs 硬删除

关闭某触发器，本质是「注册了但返回 0」（软删除）还是「不注册」（硬删除）。

- 软删除（dispatch 首行布尔短路）简单、可逆、可热读配置；对象仍在内存表被遍历，但成本可忽略。
- 硬删除（不注册）要搬注册时机到配置加载事件；且 `DeferredRegister` 效果无法条件化，做不彻底。
- 判据：被关闭的触发器无额外副作用时，软删除够用；只有关闭会带来不可忽略副作用才值得硬删。

---

## 十六、关于 Forge 配置加载时序 vs 注册顺序

`context.registerConfig(...)` 只注册 spec，配置值在 `ModConfigEvent.Loading`（mod 构造之后）才加载。

- 构造函数里 `Config.get()` 永远返回默认值，无论 `registerConfig` 放前放后。
- 因此「注册时按配置开关某功能」在构造函数里无效；要么全部注册 + 运行时读配置，要么把条件注册移到配置加载事件。

---

## 十七、关于「先打地基」：重构底层核心的投入与回报

本项目重构历程：`elementcombat`（顶层领域拆分）→ `element`（各元素 NA 技术层）→ `reaction`（引擎 + 反应模块）→ `trigger`（触发方式业务化）。

- 投入：把最难啃、最复杂、最麻烦的底层核心（依赖方向、注册编排、领域边界）先写好，重构期消耗大量时间。
- 回报：架构稳定后，后续维护 / 拓展（新增元素、新增反应、新增触发方式）是「往既定框架里填模块」，成本大幅下降。
- 结论：先花时间把地基打牢，是最坚实的后盾；「先对齐方案再动手」贯穿始终。

---

## 十八、关于「功能简单 ≠ 架构简单」

元素攻击 + 反应这层功能很薄，但项目真正沉淀的是它演练的一整套软件工程方法：

- 领域建模：AN 按业务切领域、AN 内 NA 按技术切，本质是「按变化原因划分边界」。
- 依赖治理：`trigger → api → element → reaction` 单向无环 + 接口 / 注册表倒置，是依赖倒置与依赖方向控制的落地。
- 职责拆分：伤害 / 影响分离、可 N / 不可 N、入口只编排，是单一职责原则的实践。
- 可扩展设计：新增元素 / 反应 / 触发方式都是「往框架里填模块」，是开闭原则（对扩展开放、对修改封闭）。
- 约束驱动：Forge 的 `DeferredRegister`、配置加载时序、双端隔离这些框架约束，反而逼出了更清晰的分层。

结论：复杂度和规模不在业务本身，而在你怎么组织它。

---

## 十九、关于「接口 + 注册表」即策略模式

「接口 + 注册表」的本质，就是给「单一的静态方法」装上多态和可扩展的骨架——方法还是那个方法，形态却从「写死」变成「可插拔」。

- 策略接口 `ITrigger.dispatch`；具体策略 `EffectTrigger` / `ItemTrigger`；策略集合 `TriggerRegistry`（静态 List，全局单例）；执行方 `TriggerDispatcher` 遍历。
- 关键：方法数量没变（还是 dispatch 一个），变的是形态——从「编译期静态实现」到「运行时多态 + 可替换策略集合」。
- 收益：多态、可扩展（新增策略 = 注册实例，Dispatcher 不改）、依赖倒置。

> 与架构文档决策 1（依赖倒置）互补：决策 1 讲「依赖抽象」，本条讲「抽象背后的设计模式是策略模式」。

---

## 二十、关于表驱动与策略模式的关系（未来展望）

未来反应引擎若改「未知表」表驱动，会采用与 trigger 同构的策略模式骨架：`IReaction` 接口 + 反应注册表 + 引擎遍历（即决策 7 的「规则对象 + 引擎遍历」）。

- 但 reaction 比 trigger 多一层「数据」：元素对、数值、资源（粒子 / 音效 ID）可配置，故是「策略模式 + 数据配置」的混合，成本更高。
- 尚未实施，暂不考虑，仅作方向预判。

---

## 二十一、关于「视觉」与「控制」的实现载体选择（例：ice 冰壳 vs lightning 定身）

效果附带的额外功能，按「职责 + 同步需求」选载体，而不是「和效果有关就都塞进 effect」：

- **控制逻辑**（服务端改实体状态，如定身清速度）→ 重写 `MobEffect.applyEffectTick`。服务端本就有完整效果实例，无需跨端同步。
- **视觉渲染**（客户端画冰块）→ capability + 自定义网络包 + 渲染事件。因为 vanilla 的 MobEffect 同步（`ClientboundUpdateMobEffectPacket`）对远程实体不可靠，视觉需要可靠跨端同步。

判据：
- **服务端状态**用 effect tick；**客户端视觉**用 capability + 网络包。
- fire/ice 的功能（点燃/减速）在攻击瞬间独立施加、标记效果是纯标记；
- lightning 的定身耦合在 effect tick 里，是唯一的耦合点，而非标准。

---

## 二十二、关于按「触发性质」选实现载体

- 持续状态（每 tick 维持）→ `applyEffectTick`（20Hz 轮询）；
- 一次性/时机敏感（攻击、按键、渲染）→ `@SubscribeEvent` 事件；
- 按键等主动输入 → 客户端 `KeyInputEvent`。

按键检测不能放 effect tick：① side 不同（effect tick 在服务端，按键在客户端）；② tick 是轮询，会漏掉离散的按键事件。「按键 + 效果」应在按键回调里即时 `hasEffect`，与 effect tick 无关。

---

## 二十三、关于每 tick 读配置的开销与热更新

`ForgeConfigSpec.ConfigValue.get()` 只读内存字段、无 IO、无解析，可放心每 tick 调用；且每次 `get()` 读最新值，天然支持配置热更新。不要改成「启动读一次存 static」——既丢热更新，又引入状态同步，负收益。

---

## 二十四、关于配置互斥时的「权威开关」

两个配置互斥（例：定身 `immobilize` 每 tick 清空速度，击退 `knockbackBase` 必被抵消）时，让其中一个成为「权威开关」，在副作用入口短路，避免「配置冲突导致执行了但无效」：

- 权威开关（`immobilize`）判断在前，开启则直接 `return`；
- 被支配项（`knockbackBase = 0`）再由工具内部短路。

---

## 二十五、关于特效实现路线：程序化 vs 序列帧

- **程序化网格 + 生长**：运行时生成锯齿折线，用「生长参数」让顶点从起点向终点推进 → 适合**动态连接点**（电弧、链式闪电，目标坐标逐帧变化）。
- **Billboard + Flipbook（序列帧）**：朝向相机的公告牌贴序列帧贴图，切 UV 播放 → 适合**固定形状**（固定位置的闪电门、技能光效）。

判据：
- 连接点是否动态。链式闪电是「中心 → 动态目标」，走程序化；
- 「蔓延/生长」是程序化动画（按 age 截断渲染），不是换帧。
- Minecraft 自定义 Particle 自己控制渲染，两种都做得出来。

---

## 二十六、关于「循环不变量判断」的优化时机与 trade-off 判据

`if (loopInvariant > 0)` 是循环不变量，理论上可提到循环外判断一次；但「每次 `new`（不同坐标）≠ 单例」，提出来只省「判断」、省不了「new」。

判据：
- **循环次数少 + 判断极轻（纳秒级）时不必优化**。
- 提出来要么重复 for、要么引工厂——「代码量/复杂度换性能」与算法「空间换时间」同构，但只有收益是**量级**（O(n)→O(1)）才值得换；
- 常数级收益 + 增复杂度 = 负收益。等规模涨到 N 种再上工厂/注册表。

---

## 二十七、关于「组装层 vs 注册中心」：出度与入度（例：创造物品栏）

「知道所有模块」的类只有一个（组装层 `ElementCombat`），但「被所有模块依赖」的类可以有多个（注册中心），两者方向相反、不冲突：

- **组装层**（出度）：主动 import 所有业务模块、负责组装——唯一。
- **注册中心**（入度）：被各业务模块正向 `register` 依赖，自身只认抽象契约、不 import 业务——可多个（`ElementRegistry`、`ModCreativeTab`）。

判据：
- 注册中心会不会变成「第二个上帝类」，看它 import 不 import 业务模块；
- 只要只认契约、不认具体模块，就是「被依赖的基础设施」，不是「知道所有模块的组装层」。

---

## 二十八、关于「业务契约 vs 平台基础设施」的归类（例：ModCreativeTab 放哪）

「被所有模块依赖」不等于「放 `api`」。共享依赖分两层：

- **业务契约层 `api`**：领域间共享的**业务语义**（`IElement`、`ElementRegistry`、`ElementStatusHelper`、`combat/*`）。
- **平台基础设施层**（根包 / `network` / `config`）：模组级的**技术机制**（`ElementCombatConstants`、`ModNetwork`、`config`、`ModCreativeTab`）。

判据：
- 承载的是「业务语义」还是「MC 平台机制」。
- `ModCreativeTab` 承载 `Consumer<CreativeModeTab.Output>` 这种纯平台类型，故归根包；`ModNetwork` 同理在 `network` 领域，都不放 `api`。

---

## 二十九、关于「fail-fast vs fail-silent」：内部自调用不加 null 检查

null 检查的正确场景是「边界」（外部输入不可控），不是「内部自调用」：

- **边界**（用户配置、网络包解析、第三方 mod 调你的 API）→ 要 null 检查，输入不可控。
- **内部自调用**（自己模块互调，传内联 lambda / `new` 对象）→ 编译期 / 构造期非 null，不加。

关键：内部自调用加 `if (x != null)`，会把「显式传 null 的笔误」从「立即 NPE、栈帧明确」变成「静默跳过、物品悄悄不显示」，更难排查——fail-fast 优于 fail-silent。

例：`ModCreativeTab.addDisplayItems` 不加 `contributor != null`，与 `ElementRegistry.register` 一致。

---

## 三十、关于物品触发（itemtrigger）与附魔同构：数据-行为分离

附魔本质是「数据与行为分离」：附魔数据（ID + 等级）挂在 **ItemStack 实例**上，行为逻辑归 `Enchantment` 系统，剑（Item 类）里没有任何特效代码。

itemtrigger 同构：物品只挂「元素标识」，元素结算归 `ElementRegistry` 统一，攻击时读标识 → `onHit`。与 effecttrigger 也同构，只差标识载体（效果 vs 主手物品）。

## 三十一、关于 itemtrigger 判定「只读主手」：副手攻击的实现原理

副手攻击模组（如 OffHandCombat）并非「真副手攻击」，而是**交换主副手插槽 → 走原版主手攻击 → 还原**。故攻击结算瞬间（`LivingHurtEvent`）主手槽 = 本次实际攻击武器，读 `attacker.getMainHandItem()` 天然覆盖主手 / 副手 / 左右键同按三种场景。

无需判主副手、无需防副手泄漏（副手元素剑 + 主手攻击时，主手槽仍是主手物品）。抢夺 bug 的根因「事后结算丢攻击上下文」也由「即时 on-hit」规避。

---

## 三十二、关于数据驱动方案选型：优先复用平台机制（例：itemtrigger）

itemtrigger 的「物品标识」配置选型：tag（Item 级、无 NBT）、toml（扁平 KV、不适合嵌套 NBT）、自定义 JSON（需自写 reload 与默认值生成）、数据包（复用原版 reload / 覆盖 / 随 jar 打包）。

结论：数据包 = 原版配方同构，选型时优先复用平台已有的数据驱动机制，不自造轮子。但自定义资源类型仍需自己写 reload listener ——「数据包解决文件从哪来、怎么覆盖；listener 解决文件怎么变成业务对象」，是不同层。

---

## 三十三、关于哈希的本质边界与分层索引（例：itemtrigger 索引）

哈希只能索引「相等」（等价关系），不能索引「包含」（部分匹配不是等价关系）。故精确匹配可哈希但脆弱（= 可堆叠判定，加字段就断）；部分匹配健壮但不可哈希。

解法：
- **可哈希维度（Item 单例身份）哈希 + 不可哈希维度（NBT 部分匹配）压到 k≈1 线性**。
- Item 是注册表单例，identity hash/equals 优于 String / ResourceLocation 的内容 hash。

同 item 多规则靠 NBT 区分（互斥非重复），NBT 组合无限故不去重，匹配首个即返回（顺序即优先级）。缓存是负优化（key 构造贵、命中率低、易失效）。

---

## 三十四、关于数据与逻辑分离：模型 / 解析 / 索引 / 调度各司其职（例：itemtrigger）

ItemTriggerEntry 纯数据 record（含内部 ElementLevel），解析归 Parser、索引归 Index、reload 调度归 ReloadListener、触发归 Trigger。

教训：不要把解析 / 匹配逻辑塞进数据模型（贫血模型），也不要把解析逻辑塞进「调度器」—— ReloadListener 只调度，不碰解析与索引细节。

---

## 三十五、关于 fail-fast：初始化数据清洗整条丢弃（例：itemtrigger）

非法数据（不存在的 item、非法元素值）→ 整条丢弃 + 报错，不做「细粒度剔除」（静默吞错）。

判据：
- 非法枚举是「可枚举的值域校验」；
- 非法 item 是「配置引用错误」，该报错让（数据包）作者去修。

---

## 三十六、关于 NBT 谓词的匹配方向：只能父匹配子（例：itemtrigger）

数据包 `nbt` 复用原版 `NbtPredicate`：**包含匹配**（只查谓词声明的 key，忽略物品多余字段），且格式必须是 **SNBT 字符串**（`"{element:\"fire\"}"`）而非 JSON 对象。

不写 `nbt` = `NbtPredicate.ANY` = 匹配整个 item 大集合（所有变体），并非「只匹配无 NBT」。故同 item 下「无 NBT 规则」与「带 NBT 规则」重叠命中，叠加「首个命中即返回」导致顺序依赖、结果不确定。

决策：
- 物品若有变体就**全量带 NBT 互斥**（`element=all/fire/ice/lightning`），不用「无 NBT 兜底」。
- 这是原版机制，非 bug，无需改解析器。

例如：item 是大集合，带 NBT 的变体是子集。
- 写 nbt = 精确到子集；不写 nbt = 匹配整个大集合（所有变体）。
- 只能「大集合匹配子集」（父 → 子），不能「子集反推父」（x{nbt:a=1} 只匹配自己，不会匹配到无 NBT 的 x）。
- 除非无 NBT 的 x 用「不写 nbt」去匹配，但那会连所有子集一起命中。

---

## 三十七、关于附魔触发的调度选型：走 ITrigger 而非附魔钩子（例：enchanttrigger）

附魔钩子 `doPostAttack` / `doPostHurt` 无 event 对象、且时序在伤害结算之后，无法 `setAmount` 叠加；钩子里 `hurt` 直结又会被无敌帧吞。

本项目元素攻击含额外伤害，故附魔也走 `ITrigger` 自动调度（`TriggerDispatcher` 统一 `setAmount`），附魔仅作资格标识，伤害 + 影响统一由元素层 `onHit` 结算。

附魔与附魔书非两个维度（不同于效果/药水的两个注册表）：`Enchantment` 一个注册表 + 原版 `enchanted_book` 用 `StoredEnchantments` NBT 承载，注册附魔后附魔书零额外注册自动可用。

---

## 三十八、关于 Java 动态链接与惰性类加载（例如：可选联动「装了才加载」的原理）

`import` / `implements` 都是**符号引用** —— 编译后只是常量池里的一个名字，JVM **惰性加载**：不真正用到就不加载类。所以可选联动「不装也不报 NoClassDefFoundError」。

三层机制：
- `import` 只是编译期符号，运行时不加载；
- **方法体内的引用**（如 `Tic3TriggerInit.register(bus)`）执行到那一行才解析加载；
- **接口是惰性解析**（父类 superclass 才立即加载）：`implements ModifierModule` 不触发接口加载，真正 `invokeinterface` / `instanceof` / 反射才加载。

注意：Java 的「动态」仅指**类加载时机**（运行期按需解析），类型仍是**编译期静态强类型**——不要误读成「弱类型 / 解释执行」。

门控有效性前提：
- 门控类（`TriggerInit`）只 import 自己的薄门面（`Tic3TriggerInit`），对可选依赖类的引用全部隔离在门面下游——这些类只有 `register` 被执行才会加载，而 `register` 被 `ModList.isLoaded(...)` 门控。
- 若在门控类的字段类型 / 方法签名里直接写可选依赖类型，隔离即被破坏。

> 正是 JVM 的「运行期按需加载」，让 Forge/Fabric 模组系统天然支持弱依赖。

---

## 三十九、关于 mixin 注入方式选型：`@Inject(cancellable=true)` vs `@Overwrite`（例：iaftrigger）

`@Inject(cancellable = true)` 与 `@Overwrite` 都能「拦方法」，但粒度不同：

- `@Inject(cancellable = true)`：HEAD cancel 跳过**整个方法体**，方法内「要保留的逻辑」（克制伤害 / 耐久）会一起被拦，只能手动补回（脏补丁）。
- `@Overwrite`：整体重写方法体，但能**显式保留 / 删除任意逻辑**，末尾 `super.hurtEnemy` 即可保留耐久。

判据：
- 目标是「拦掉方法里一部分、保留另一部分」→ 用 `@Overwrite` 重写；
- `@Inject cancel` 只适合「整个方法都要拦」且不在乎被跳过内容。

以 swiaftrigger 为例：
- SWIAF 的特效 trait `onHitEntity` 是 void 纯特效（点燃 / 冰冻 / 落雷）、克制在隔壁 DamageBonus trait 类，整个方法都要拦、无返回值语义、无要保留的逻辑，故用 `@Inject(cancellable = true)` HEAD cancel 一行拦截，方法体零第三方类引用（门控仅 `defaultRequire: 0`）。这是「整个方法都要拦」的正面例证。

补充：`@Overwrite` 必须带 Javadoc `@author` + `@reason`，否则 Mixin 编译告警。

---

## 四十、关于 mixin 可选联动门控：`ModList.isLoaded` vs `defaultRequire: 0`（例：iaftrigger vs tic3trigger）

可选联动的门控，「时机」决定能用什么 API：

- **运行时门控**（如 `TriggerInit` 里注册能力/触发器）→ Forge 已初始化，`ModList` 就绪，用 `ModList.isLoaded(...)`。
- **mixin 加载期门控**（`IMixinConfigPlugin.shouldApplyMixin`）→ 早于 `ModList` 初始化，`ModList.get()` 返回 null，`ModList.get().isLoaded(...)` 直接 NPE。

mixin 弱依赖应改用 Mixin 原生 `defaultRequire: 0`：target 类缺失时静默跳过，既不依赖 `ModList`，也防 NoClassDefFoundError。

判据：先问「门控发生在哪个阶段」，再选 API——运行时门控用 `ModList`，mixin 阶段门控只能用 Mixin 自身机制。

> 与三十八节互补：三十八节讲运行时类加载隔离（`ModList.isLoaded` 门控），本节讲 mixin 阶段类加载隔离（`defaultRequire: 0`）。

---

## 四十一、关于 mixin `@Overwrite` 的独占性：功能互斥冲突必然

`@Overwrite` 是 **独占改写** —— 同一方法只能被 overwrite 一次，两个 mod 都 `@Overwrite` 同一方法 → `MixinApplyError` 崩溃。`@Inject` 虽可共存，但按 priority 排序、行为顺序依赖。

因此功能互斥的 mod（都接管同一份资源，如龙武器默认特效）共存冲突是 **必然** 的，不是配置能调和的 —— mixin 门控读不到用户配置，运行时开关也不可行。

结论：
- 功能互斥的 mod 要么别同装，要么一方主动让位/做兼容；
- `iaf.md` 文档里写明兼容性提示即可，不为边缘冲突场景牺牲 `@Overwrite` 的干净性。

---

## 四十二、关于伤害结算的时序约束与可配置关闭

元素攻击的「伤害」与「特效」要分开看时序：

- **伤害结算受无敌帧约束**：只能在攻击事件（`LivingHurtEvent`）里 `setAmount`（伤害结算前叠加、合并进同一次攻击），不能在事后时机（如 `Item.hurtEnemy`，基础伤害结算后）里 `hurt()`，否则被无敌帧吞、零伤害。
- **特效 / 状态标记不受此约束**：不涉及对目标造成伤害，可在任意时机（含 `hurtEnemy`）注入。
- **中心伤害、反应伤害都可配置关闭**：设 0 即「纯特效 + 标记」场景，是合法用法（有些用户只要视觉效果 / 状态、不要数值）。

判据：
- 先区分「伤害（事件 `setAmount`、时序敏感）」与「特效 / 标记（时序无关）」；
- 「纯特效」需求靠配置关伤害实现，而非把触发点改到事后时机。

---

## 四十三、关于无敌帧：伤害为何走 setAmount 而非独立 hurt / 清无敌帧

元素攻击的额外伤害有两条路：

1. **setAmount（叠加）**：在 `LivingHurtEvent` 里 `setAmount`，把元素伤害合并进同一次攻击，共享一次无敌帧判定 → 从源头避开无敌帧，无副作用。
2. **独立 hurt + 清无敌帧**：额外调 `hurt()`，需先清 `invulnerableTime` 才不被吞。

为何不用后者：
- 清无敌帧破坏原版防秒杀机制（同 tick 多段伤害瞬间致死）；
- 破坏他模依赖无敌帧的逻辑（护盾 / 减伤 / 短暂无敌）；
- 独立 hurt 需自己管 `DamageSource` 凶手（否则不算击杀），且额外触发一轮伤害事件；
- 若再自造伤害管线，等于重写原版 `LivingEntity.hurt`。

但「独立 hurt」并非无用：**额外目标**（AOE / 链式次级目标，`LivingHurtEvent` 只有一个 target、setAmount 管不到）只能独立 hurt。至于清不清无敌帧，是游戏设计选择：单人场景额外目标通常不在无敌帧，不清也能生效；多人同时攻击时额外目标可能正处无敌帧，此时是否清取决于「是否想让元素伤害无视多人攻击的无敌帧」这一设计取向。

判据：
- 需求决定手段 ——「叠加伤害」用 setAmount（主目标）；
- 「独立伤害段」（真实伤害 / 连击，必须独立结算语义）才被迫清无敌帧；
- 「额外目标」独立 hurt 是可选操作，清不清无敌帧同样是游戏设计选择。

无敌帧是**目标级、跨来源**的原版机制——`invulnerableTime` 挂在目标上、不区分攻击者，源码判定（1.20.1）：

```java
// LivingEntity.hurt 中的无敌帧判定，不区分伤害来源
if (this.invulnerableTime > 10 && amount <= this.lastHurt) {
    return false;
}
```

因此多人同时攻击、或环境伤害（如着火燃烧）与攻击撞在同一 tick，都会抢同一个无敌帧，伤害可能会被吞。故独立 hurt 撞无敌帧并非本模组特有问题，而是原版固有规则。

补充两个精确点：

1. **无敌帧判定在 `LivingHurtEvent` 之前**：`hurt()` 在无敌帧判定处提前 `return false`，`LivingHurtEvent` 根本没机会触发，`setAmount` 也执行不了。所谓「事件被吞」，准确说是「事件前面的判定先 return 了，事件没进」——因此「叠加伤害挂 `LivingHurtEvent`」也受此前置约束：主攻击的 `hurt()` 被无敌帧拦下时，叠加伤害与反应一并停摆。

2. **原版是「规则内放行」，第三方是「规则外硬清」**：判定里 `amount <= lastHurt` 意味着更强的伤害（`amount > lastHurt`）天然穿透无敌帧——这是原版处理连续攻击的「软绕过」，原版从不主动写 `invulnerableTime = 0`。第三方模组直接 `invulnerableTime = 0` 是「硬清」，绕过保护机制（破坏防秒杀、破坏他模依赖无敌帧的逻辑），属于危险操作。

---

## 四十四、关于配置的最小实现与「非破坏性默认」（例：chainExcludePassive）

加「闪电链是否排除被动生物」配置（`chainExcludePassive`），本质是一次「极限操作」—— 把需求压到最小实现：

**二分开关优先于多档枚举**：
- 真实需求只是「保护被动生物不被误劈」，一个布尔即可覆盖；
- 三档枚举（所有 / 中立+敌对 / 只敌对）要精确区分「中立 vs 敌对」，是「智能闪电」的元凶。
- 判据：用最少的配置维度覆盖真实需求，不为假设的「精确分类」预支复杂度（YAGNI）。

**非破坏性默认**：
- 新增配置项的默认值必须复现「未加该配置前」的既有行为，升级不改变玩法；
- 本例默认值选「现状」而非「新语义」——「智能」只在用户主动开启时才发生。

**语义可读性优先于实现简洁**：
- 配置面向玩家，排除法（「是否排除」，默认 false）比正向法（「是否链到」，默认 true）语义清晰——正向法会被误读成「只链被动」。
- 判据：面向用户的命名以「无歧义」优先。

> 玩法层面的「智能闪电」取舍与判定细节见 `architecture.md` 决策 15。

---

## 四十五、关于按「来源」拆分：架构分离 + 功能互斥（例：effecttrigger 药水酿造）

同一职责存在多个「来源」时，按来源拆成独立模块、入口门控做互斥选择，而非单模块内「替换」；前提是目标机制支持多份共存。

以 effecttrigger 药水酿造为例：
- **架构分离**：配方按「来源」拆独立类（`DefaultBrewingRecipes` / `IafBrewingRecipes`），纯数据、零门控逻辑、互不 import。
- **功能互斥**：门控在入口（`TriggerPotionBrewing`）if-else 判断加载哪个来源类；未装 iceandfire 时 `IafBrewingRecipes` 类不加载（入口 else 分支不执行）。

判据：
- 门控归入口、不归各配方类：让配方类保持纯数据，互斥关系集中在唯一入口（与 tic3trigger 的 `TriggerInit` 门控同构）。
- 只有「基础配方」是可变来源；时长（红石）/等级（萤石）恒定、单来源，按 YAGNI 不拆（拆了无收益）。
- 数据模型 `BrewingRecipeSpec` 抽出为 package-private record 供三文件共享（原为引擎私有 record）。
- `ingredient` 用静态 `Item` 而非 `Supplier<Item>`：分离方案无需动态替换，且 `.get()` 求值时机已在 FMLCommonSetup（物品已注册），非 null。
- `IafBrewingRecipes` 是唯一 import `IafItemRegistry` 的类（配方类自身即「薄门面」），方法签名只暴露 net.minecraft 类型，隔离不依赖额外门面类。

---

## 四十六、关于非等比缩放 + 归一化 UV 导致贴图变形（例：冰块宽度缩放）

给面贴纹理，UV 有两种映射：
- **归一化铺满**（固定 `0~1`，纹理铺满整面）与**世界空间边长平铺**（UV = 面物理边长，1 方块 = 1 张纹理）。

判据：
- 等比缩放时两者等价；
- **非等比缩放**（如只缩 x/z、y 不变）时，归一化 UV 会沿拉伸方向拉长纹理，必须改用边长平铺，让 UV 跟随面的物理边长，格子才保持原比例。

以冰块为例：
- 加「宽度」配置（仅 x/z）后，归一化 UV 把 frosted_ice 纹理横向拉长；
- 改按边长平铺后，裂纹格子恒为正方形、随缩放重复平铺而非变形。

---

## 四十七、关于接口 default 方法的引用姿势：extends 继承 vs abstract 声明（例：iaftrigger）

在接口里，声明一个与 default 方法同签名的**抽象方法**，语义是「覆盖（override）该 default、把它重新声明为 abstract」，而不是「引用它」——这是接口语法的既定语义：抽象声明会顶替 default 实现，让接口的该成员退回「无实现」。因此「想调用目标接口的 default 方法」时，不能靠抽象声明去"引用"，只能靠 `extends` 继承来获得。

以 iaftrigger 的 `DragonSteelOverridesMixin`（interface mixin）为例：
- 当初用 `float getAttackDamage(T item);` 抽象声明"引用"目标接口的 default 方法，Mixin 把它合并进目标接口、覆盖了 default 实现；
- 于是目标接口另一个未被 `@Overwrite` 的 default 方法 `appendHoverText` 调用 `isDragonsteelFire` 时，实现类未实现这个被改成 abstract 的方法，抛 `AbstractMethodError`（进存档构建物品搜索树时崩）。
- 改用 `extends DragonSteelOverrides<T>` 继承 default 方法后消除。

判据：
- 接口 default 方法要「引用」只能 `extends` 继承；
- 抽象声明是「覆盖」不是「引用」。

补充对照：
- class mixin 引用目标类的实例方法，用的是 `@Shadow`（影子方法，只作内部调用入口、不注入回目标类），与 interface mixin 的 `extends` 是两套机制——各自的「正确引用姿势」不同，不可混用。

---

## 四十八、关于 mixin `package` 命名空间的隔离（例：fntrigger 拆配置）

Mixin 配置文件的 `package` 声明的是「mixin 命名空间」：该包（及子包）下的类由 Mixin 类加载器接管，**落在该命名空间内的非 mixin 类（普通类）会被直接拒绝加载**（`IllegalClassLoadError: ... is in a defined mixin package ... cannot be referenced directly`）。

判据：
- mixin `package` 必须精确到「只含 mixin 类的专用子包」（如 `xxx.mixin`），**不能与任何普通类的包重叠**；
- 多个联动各自独立一个 mixin 配置文件，`package` 各指向自己的 mixin 子包。

以 elementcombat 为例：
- 为让 iaftrigger / fntrigger 共用一个配置，曾把 `package` 上提到 `com.animator70.elementcombat.trigger`，恰好覆盖了普通类 `TriggerInit` 所在的包 → 启动即崩（`TriggerInit` 非 mixin 却落在命名空间内，被拒绝加载，并连带拖崩同环境的其他 mod 的 mixin transformer）。
- 改回两个配置文件、`package` 各精确到 `...trigger.iaftrigger.mixin` / `...trigger.fntrigger.mixin` 后消除。

---

## 四十九、关于 mixin 方法体引用可选依赖类：预处理期解析 vs 运行时门控（例：fntrigger）

Mixin 的**预处理阶段**（类转换时）会扫描 mixin 类方法体的类型引用并读取元数据（用于 refmap 重映射判断），这个时机**早于任何运行时逻辑**（含 `ModList.isLoaded` 门控）。

因此：
- mixin 方法体**直接引用**「可能缺失」的类（可选依赖的类），当该类不在 classpath 时，预处理直接抛 `ClassMetadataNotFoundException`——运行时的 `ModList.isLoaded(...)` 门控**防不住**预处理期（它还没执行到）。

判据：
- mixin 方法体里的引用必须是「始终存在的类」；
- 对可选依赖类的引用必须隔离到一个**门面类**（唯一 import 可选依赖类的地方），mixin 只调门面，门面方法内部再引用可选依赖类——借助 JVM 惰性类加载，门面方法只在 `ModList.isLoaded` 通过后被调用，可选依赖类执行时才解析。

以 fntrigger 为例：
- 火 / 冰 mixin 方法体原先直接 `instanceof EntityIceDragon` / 调 `EntityDataProvider.getCapability`，未装 IAF（只装 FN）时启动即崩（`ClassMetadataNotFoundException: EntityDataProvider`）。
- 抽出 `FnIafCompat` 门面（`hurtIceDragon` / `hurtFireDragon` / `applyFrozen` 收拢 IAF 类引用）后，mixin 方法体只引用门面 → 预处理可解析，未装 IAF 也能启动。

> 与三十八节互补：三十八节讲「运行时类加载隔离」（JVM 惰性 + `ModList` 门控），本节讲「mixin 预处理期」的额外约束——mixin 类的方法体引用比普通类更严格，不能直接引用可选依赖类。

---

## 五十、关于目标架构的职责分离度决定集成 / 拦截成本（例：iaftrigger / fntrigger / swiaftrigger）

拦截 / 集成一个第三方系统时，方案复杂度与成本**不由己方架构决定，而由目标系统的职责分离度决定**：

- 目标职责分离清晰（每个行为各归其位、入口单一）→ 拦截点纯、方法体无混入逻辑，可用最简手段（如 `@Inject(cancellable)`）一行拦截，门控也最简。
- 目标职责堆叠（多个行为耦合在同一方法）→ 无纯入口，被迫整体重写并手动保留其余逻辑，还可能被迫引用目标以外的第三方类（门控多层）。

以 elementcombat 三次「拦截默认特效」联动为例：
- IAF 特效内联、克制 + 耐久混入 `hurtEnemy` → `@Overwrite` 精确保留；
- FN 特效 + Combo + 克制全堆 `hurtEnemy` → `@Overwrite` 保留 Combo + 门面隔离（三层门控）；
- SWIAF 特效 / 克制拆到不同 trait 类、`onHitEntity` 纯特效 → `@Inject(cancellable)` 一行（一层门控）。

推论：
- 联动前先评估目标的职责分离度，即可预估集成成本；架构越分离，集成越便宜。
- 这也解释了「门控层数」的差异——target 与被引用类的依赖距离近（硬依赖）则一层，远则需门面 + 运行时门控（详见三十九 / 四十九节）。

---

## 五十一、关于配置字段的非法值边界（例：cooldown 下限 0）

配置字段必须把合法值边界限定在「定义处」，而不是把非法值的后果推给别的字段兜底——非法值（如除数 0、索引 -1）不会在编译期暴露，只会在运行时引发隐蔽错误或崩溃。

判据：

- **字段有多个职责时，边界按「最严格的职责」定**：一个字段若同时承担「平衡」和「防重入」两个职责，下限应按后者（更严格）来设。
- **非法值要堵在入口**：在配置定义时用范围（`defineInRange`）限定，而非依赖运行时逻辑去拦截。

以 `cooldown` 为例：
- 它承担「平衡 AOE」与「防同 tick 重入」两个职责，但设计时只认知到前者，下限写成 0；
- 默认值 10 恰好掩盖了「下限 0 会导致链式伤害同 tick 重入 → 栈溢出」的隐患。
- 把下限修到 4，就是把「防重入」这个隐式职责显式化、边界化。
- `chainKillCredit` / `useVanillaLightning` 只是「链式目标连带触发元素攻击」的前提，本身职责无错。

完整触发前提（缺一不可）：
- `useVanillaLightning=false`（魔法电分支才读 `chainKillCredit`）→ `chainKillCredit=true`（`getEntity()` 为攻击者、连带触发）→ `cooldown=0`（不挡同 tick 重入）→ 范围内存在 ≥ 2 个可互相链到的实体（否则 `selectTargets` 返回空、递归终止）。

- **充分下界与保守下界要分开陈述**：安全下界应由系统不变式精确推导出「充分下界」（低于必错、等于恰好安全），实际取值叠加的冗余须标注为「保守下界」——避免冗余被误当必需、或「降到充分下界」被误当危险。

以 `cooldown` 为例：
- 防重入的充分下界是 1 而非 4——时间粒度 1 tick 且同 tick 恒定、链式伤害同步递归展开，推出 `now - lastTrigger` 在递归全程恒为 0，故 `>=1` 即精确阻断。
- 取 4 = 1 + 3 tick 防御性冗余，用于兜未来「跨 tick 延迟结算」或「判定符号改动」等实现变更；
- 冗余零成本、手感无损，但必须与必需下界区分陈述。

---

## 五十二、关于抽象与抽取的判据（例：playerOnly / canChainTo）

抽象（接口上提）与抽取（方法单开）都遵循「有真实收益才做」；提前做不是省钱，而是锁定形状。判据分三点：

- **接口上提两条件**：签名能统一 + 语义各维度差异化，二者缺一不可；全局一致语义放调度层统一判断，不上提接口由各维度重复实现。
- **抽象时机 = 第二个真实用例**：抽象的真实成本是锁定形状（方法名 / 签名 / 语义），不是写代码；「未来上提」与「现在上提」的代码成本几乎相同，但「现在上提」额外承担猜错形状的风险。
- **方法单开三问**：复用吗？命名能显著省理解成本吗？多条件让主线看不清吗？任一「是」→ 单开；全「否」→ 留在原地（`if (!flag) return` 级别的短路是自我解释的，不抽）。

以 `playerOnly` 为例：
- 全局一致语义 → 不上提接口，放 Dispatcher 层一处短路；
- 又是轻判断 → 不单开。以 `canChainTo` 为例：多条件 + 名字直接回答「能不能链」→ 意图揭示 + 复杂度隔离 → 单开。
