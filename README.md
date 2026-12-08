# 车万女仆：Eleven / Touhou Little Maid: Eleven

由 **Eleven** 移植的高版本 Fabric 车万女仆 Mod，基于 [Tartaric Acid 的 Touhou Little Maid](https://github.com/TartaricAcid/TouhouLittleMaid)（MIT，代码部分）移植。

- Minecraft：**26.3**（Fabric）
- Mod ID：`touhou_little_maid_eleven`
- 这是**非官方移植**，与原作者无关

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
2. 将构建产物或 Release 中的 `touhou-little-maid-eleven-*.jar` 放入 `.minecraft/mods/`。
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
5. 构建产物输出到 `build/touhou-little-maid-26.3-port.jar`，并自动复制到实例的 `mods/touhou-little-maid-eleven-2.0.0.jar`。

`libs/` 下的第三方依赖 jar（注解处理器、MP3/Vorbis 解码等）已随仓库提供；运行时需要打包进 mod jar 的库由 `build.ps1` 自动处理。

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

- 女仆 GUI 的「全局配置」按钮无效，请使用 Mod Menu 的配置入口。
- Jade / Curios / Patchouli 等 NeoForge 联动为安全空实现。
- 第三方 `@LittleMaidExtension` 注解扩展暂不生效。
- 部分 Gecko 高级音频 / molang 函数 / 网络同步功能未实现。

## 授权与致谢

- 代码部分沿用上游 **MIT License**，见 [LICENSE](LICENSE)。
- 原作者：**Tartaric Acid**（Touhou Little Maid）；移植：**Eleven**。
- **素材（贴图、模型、音效、内置模型包等）不属于 MIT 授权范围**，其版权归原作者及东方 Project 二次创作相关权利方所有，请遵循东方 Project 二次创作规约，不得用于商业用途。
