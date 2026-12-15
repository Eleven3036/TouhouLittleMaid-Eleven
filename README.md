# 车万女仆：Eleven / Touhou Little Maid: Eleven

由 **Eleven** 移植的高版本 Fabric 车万女仆 Mod，基于 [Tartaric Acid 的 Touhou Little Maid](https://github.com/TartaricAcid/TouhouLittleMaid)（MIT，代码部分）移植。

- Minecraft：**26.3**（Fabric）
- Mod ID：`touhou_little_maid_eleven`
- 当前版本：**3.0.3**
- 交付文件名：`[车万女仆：Eleven]Touhou Little Maid：Eleven-26.3Fabric-3.0.3.jar`
- 这是**非官方移植**，与原作者无关

> 维护约定：本移植版的**每次更新与问题修复都要同步更新本 README**（版本号、交付文件名、功能说明、更新记录），并且**每次都要递增版本号**（`build.ps1` 的 `$modVersion`、`fabric.mod.json` 的 `version`、`TLMFabricMod` 中的版本字符串三处保持一致）。

## 前置依赖

| 模组 | 版本要求 | 必需 |
| --- | --- | --- |
| Fabric Loader | ≥ 0.20.1 | 是 |
| Fabric API | ≥ 0.160.6 | 是 |
| Forge Config API Port | ≥ 26.3.1 | 是 |
| Java | ≥ 25 | 是 |
| JEI | 任意 | 否（提供祭坛合成表） |
| Mod Menu | 任意 | 否（提供配置入口） |

> 缺少 Forge Config API Port 会在启动阶段崩溃。

## 安装

1. 安装上述前置模组。
2. 将构建产物或 Release 中的 `[车万女仆：Eleven]Touhou Little Maid：Eleven-26.3Fabric-<版本号>.jar` 放入 `.minecraft/mods/`。
   - 同一实例内只能保留一个本模组的 jar：旧命名（如 `touhou-little-maid-eleven-*.jar`）必须先删除，否则会因 Mod ID 重复导致启动失败。
3. 首次启动后会生成 `config/touhou_little_maid_eleven-*.toml`。

女仆模型包仍放在 `config/tlm_custom_pack/`（与原版 TLM 相同的格式）。

## 从源码构建

本项目**不是**标准 Gradle 工程，使用 `build.ps1` 直接调用 `javac`/`jar` 编译，因此对目录结构有要求：

1. 将本仓库放到一个 Fabric 26.3 实例的版本目录下，例如：
   ```
   .minecraft/versions/<实例名>/touhou-little-maid-26.3-src/
   ```
2. 确保该实例可正常启动：版本目录内有 Minecraft 主 jar，`mods/` 内有 Fabric API，`.minecraft/libraries/` 完整。
3. 安装 JDK 25，并确认 `build.ps1` 顶部的 `javac` / `jarTool` 路径指向你的 JDK（当前写死为 Zulu 25 的默认路径）。
4. 在仓库根目录执行：
   ```powershell
   powershell -ExecutionPolicy Bypass -File .\build.ps1
   ```
5. 构建产物输出到 `build/touhou-little-maid-26.3-port.jar`，并自动复制为
   `mods/[车万女仆：Eleven]Touhou Little Maid：Eleven-26.3Fabric-3.0.3.jar`，
   同时清理 `mods/` 下同模组的旧命名 jar。jar 名由 `build.ps1` 顶部的 `$modVersion` / `$modJarName` 控制，升级版本时只需改 `$modVersion`。

> 注意：`build.ps1` 内含中文（交付文件名），必须保存为 **UTF-8 with BOM**；否则 PowerShell 5 会按 GBK 解析导致文件名乱码。Windows 文件名不允许半角冒号，因此模组名中的冒号写作全角「：」。

`libs/` 下的第三方依赖 jar（注解处理器、MP3/Vorbis 解码等）已随仓库提供；运行时需要打包进 mod jar 的库由 `build.ps1` 自动处理。

## 传送门与跨维度行为

- **女仆不能穿越传送门，但不再被瞬移走**：26.3 移植版已移除「接触传送门时瞬移离开（并获得发光效果与传送门冷却）」的原始逻辑，女仆站在传送门里会保持原地，也不会被传送门传送到其它维度。
- **玩家通过传送门跨维度时**（真实跨维度才会触发，普通传送/同维度传送不触发）：
  - 处于**跟随状态**的女仆会自动收进玩家身上的**空魂符**；
  - 玩家身上没有空魂符时：提示「检测到身上无魂符，女仆已取消跟随并在原地等待」，女仆进入待命模式、原地等待（不坐下）；
  - 之后玩家一旦取得空魂符，留在原地的女仆会在约 1 秒内自动收进魂符，并提示「女仆已回到魂符中」；
  - 「等待魂符」状态写入女仆存档，退出重进依然有效；同时登记到世界存档（维度 + 坐标），**即使你在别的维度、她所在区块已卸载，取得魂符后也能自动收回**（收进魂符时该标记会被清除，放出后不会被再次自动收走）。
- 待命、已坐下、骑乘其它实体的女仆不受影响；被玩家抱着的女仆会先放下再处理。

## 更新记录

### 3.0.3（2026-12-15）

- 移除：女仆接触传送门时瞬移离开的行为（含发光效果与传送门冷却）。现在女仆站在传送门里保持原地，既不会被瞬移到附近，也不会被传送门传送到其它维度。

### 3.0.2（2026-12-13）

- 修复：取得魂符后**跨维度无法自动收回**女仆。原实现靠遍历已加载实体查找等待中的女仆，玩家离开维度后区块卸载就找不到她了。现改为把等待中的女仆登记进世界存档（`MaidWaitingSoulData`：uuid + 主人 + 维度 + 坐标），收回时按维度加载对应区块后精确取回实体，跨维度、跨区块卸载均可生效；女仆若已死亡/不存在则自动移出等待列表（旧存档里已处于等待状态的女仆会在下次检查时自动补登记）。

### 3.0.1（2026-12-13）

- 调整：穿门时没有空魂符的女仆不再「原地坐下」，改为**取消跟随、原地等待**（待命模式，保持站立）；取得魂符后依旧自动收进魂符并提示。

### 3.0.0（2026-12-13）

- 版本号规范化：去掉末尾的 `port` 后缀（那只是「移植版」标识，不是语义化版本的一部分），改用 `主.次.修订` 形式，此后**每次更新/修复都会递增版本号**。`build.ps1`、`fabric.mod.json`、`TLMFabricMod` 三处版本号保持一致。
- 修复：女仆被推入传送门时服务端崩溃。26.3 的 `LivingEntity.randomTeleport` 新增了 `TagKey<Block>` 避让标签参数，移植版为消除重载歧义传了 `null`，导致 `state.is(null)` 抛空指针。现改为传入 `BlockTags.DANGEROUS_FOR_TELEPORTATION`（火、熔岩、仙人掌、岩浆块等危险方块）。
- 新增：玩家穿传送门跨维度时，跟随状态的女仆自动收进魂符；没有空魂符则提示 + 原地坐下取消跟随；取得魂符后自动收回并提示（详见上一节）。
- 变更：交付 jar 更名为 `[车万女仆：Eleven]Touhou Little Maid：Eleven-26.3Fabric-<版本号>.jar`，构建脚本自动清理旧命名 jar。

## 目录说明

| 目录 | 说明 |
| --- | --- |
| `src/` | Mod 主源码 |
| `src_stubs/` | 手写的 NeoForge / 平台 API 兼容桩（非反编译代码） |
| `resources/` | 资源、数据包、内置模型包、语言文件 |
| `modules/maid-manager-codegen/` | `@MaidManagerDef` 注解处理器 |
| `libs/` | 构建期第三方依赖 |
| `docs/` | 开发过程记录（部分内容已过时） |

## 已知限制

- 女仆 GUI 的两个侧边按钮均已生效：「任务手册」打开帕秋莉手册，「全局配置」打开 Cloth Config 配置界面（仍可从 Mod Menu 进入配置）。
- Patchouli 联动为真实实现，现已自带 26.3 移植版手册（`mods/patchouli-26.3-fabric.jar`，源码见同级目录 `patchouli-26.3-src`）；Jade / Curios 等其余 NeoForge 联动仍为安全空实现。
- 第三方 `@LittleMaidExtension` 注解扩展暂不生效。
- 部分 Gecko 高级音频 / molang 函数 / 网络同步功能未实现。
- 跨维度召回仍只支持「穿传送门自动收进魂符」这一条路径；喇叭（`ItemTrumpet`）与女仆铃（`ItemServantBell`）依旧只在同一维度内生效。

## 授权与致谢

- 代码部分沿用上游 **MIT License**，见 [LICENSE](LICENSE)。
- 原作者：**Tartaric Acid**（Touhou Little Maid）；移植：**Eleven**。
- **素材（贴图、模型、音效、内置模型包等）不属于 MIT 授权范围**，其版权归原作者及东方 Project 二次创作相关权利方所有，请遵循东方 Project 二次创作规约，不得用于商业用途。
