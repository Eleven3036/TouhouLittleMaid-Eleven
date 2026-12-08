# 26.3 Fabric 移植启动自检清单

> 静态自检（未启动游戏）。产物：`..\mods\touhou-little-maid-26.3-port-2.0.0.jar`
> 构建：`build.ps1` → `compile ok`，jar 23,248,389 字节（2026-12-06 21:07）。

## 一、入口与事件触发顺序

### 通用入口 `TLMFabricMod.onInitialize`
1. `new TouhouLittleMaid(MOD_BUS, ModContainer)`：构造函数内所有 `DeferredRegister#register(bus)` 直接写入 `BuiltInRegistries`（实体类型、方块、物品、声音、BlockEntity、属性、DataComponent 等）。
2. `registerSubscribers`：反射加载 `SubscriberList`（64 条），同时挂到 `MOD_BUS` 与 `NeoForge.EVENT_BUS`。
3. `RegisterEvent`
4. `RegisterPayloadHandlersEvent`
5. `RegisterCapabilitiesEvent`
6. `EntityAttributeCreationEvent` → `flush()` 写入 `DefaultAttributes.SUPPLIERS`
7. `RegisterSpawnPlacementsEvent` → `flush()` 写入 `SpawnPlacements.DATA_BY_TYPE`
8. `FMLCommonSetupEvent`
9. `InterModEnqueueEvent`

每一步独立 `try/catch` + 日志，单步失败不阻断后续启动。

### 客户端入口 `TLMFabricClient.onInitializeClient`
1. `FMLClientSetupEvent`
2. `EntityRenderersEvent.RegisterRenderers`
3. `EntityRenderersEvent.RegisterLayerDefinitions`
4. `RegisterGuiLayersEvent`
5. `RegisterKeyMappingsEvent`
6. `RegisterMenuScreensEvent`
7. `RegisterClientTooltipComponentFactoriesEvent`
8. `RegisterSpecialModelRendererEvent`
9. `AddClientReloadListenersEvent`

## 二、实际落点（是否真正写入 26.3 注册体系）

| 事件 | 落点 | 是否真实生效 |
| --- | --- | --- |
| `RegisterEvent` | 按 key 解析 `BuiltInRegistries`，helper 直接 `Registry.register` | 已接线；当前源码内无有效订阅（`CommonRegistry` 为 `if(false)`） |
| `RegisterPayloadHandlersEvent` | `PayloadRegistrar` → Fabric `PayloadTypeRegistry` + `Server/ClientPlayNetworking.registerGlobalReceiver` | 是（NetworkHandler 全量 payload） |
| `RegisterCapabilitiesEvent` | 桩内 `EntityCapability` / `BlockCapability` 映射 | 是（仅本移植内的能力查询） |
| `EntityAttributeCreationEvent` | 反射写 `DefaultAttributes.SUPPLIERS` | 是（4 个实体：maid/fairy/chair/broom） |
| `RegisterSpawnPlacementsEvent` | 反射构造 `SpawnPlacements$Data` 写 `DATA_BY_TYPE` | 是（fairy 生成规则） |
| `EntityRenderersEvent.RegisterRenderers` | 订阅者走 `RendererRegistrar`（反射原版私有 `register`）；事件对象也提供 Fabric `EntityRendererRegistry`/`BlockEntityRendererRegistry` 入口 | 是（12 实体 + 13 方块实体） |
| `EntityRenderersEvent.RegisterLayerDefinitions` | Fabric `ModelLayerRegistry.registerModelLayer` | 是（DebugFloorModel 层） |
| `RegisterGuiLayersEvent` | Fabric `HudElementRegistry.attachElementAfter/Before` | 是（3 个 overlay） |
| `RegisterKeyMappingsEvent` | `KeyMapping.Category.register(id)`；KeyMapping 构造器已自动登记 | 是（分类 + 2 个按键） |
| `RegisterMenuScreensEvent` | 代理 `MenuScreens$ScreenConstructor` 写入私有 `MenuScreens.SCREENS` | 是（10 个容器界面） |
| `RegisterClientTooltipComponentFactoriesEvent` | Fabric `ClientTooltipComponentCallback.EVENT` | 是（2 个 tooltip） |
| `RegisterSpecialModelRendererEvent` | 反射 `SpecialModelRenderers.ID_MAPPER.put` | 是（chair / garage_kit） |
| `AddClientReloadListenersEvent` | Fabric `ResourceLoader.get(CLIENT_RESOURCES).registerReloadListener` | 是（4 个资源监听器） |

## 三、已知未接线项

- **game 总线事件未投递**：`NeoForge.EVENT_BUS` 只注册了订阅者，没有对应的 26.3 触发点（如 `PlayerTickEvent`、`EntityJoinLevelEvent`、`LivingDeathEvent`、`PlayerInteractEvent`、`LevelEvent.PotentialSpawns` 等）。依赖这些事件的玩法逻辑本轮不会执行。
- **mixin 未验证**：jar 内含 mixin 配置，但未在真实客户端加载验证。
- `EntityRenderersEvent.RegisterRenderers` 的 Fabric 注册方法当前未被业务代码调用（业务统一走 `RendererRegistrar`），两条路径等价，未同时使用。
- `RegisterKeyMappingsEvent#register` 为语义占位：26.3 的 `KeyMapping` 构造即登记，重复登记会重复。
- 配置（Common/Server config）仍由 `ModConfigSpec` 桩承接，未接入 Fabric 配置界面/持久化流程。

## 四、启动最可能崩溃点（按概率）

1. **`RegisterPayloadHandlersEvent`**：一次性注册约 40 个 payload，任一 payload 类型重复/ID 冲突，或专用服务端加载 `ClientPlayNetworking` 相关路径时报错，会影响整个初始化。
2. **`EntityAttributeCreationEvent.flush`**：反射字段名 `SUPPLIERS` 若与运行时 jar 不一致，会记录错误并跳过——启动不崩，但实体生成时缺属性会崩。
3. **`RegisterMenuScreensEvent`**：对包私有 `MenuScreens$ScreenConstructor` 使用动态代理，若运行期模块/类加载器限制导致代理创建失败，客户端初始化报错。
4. **`RegisterSpecialModelRendererEvent` / `AddClientReloadListenersEvent`**：依赖 Fabric 渲染/资源加载 API 的具体版本；版本不匹配时抛 `NoSuchMethod/NoClassDefFound`（已被 try/catch 包住启动）。
5. **`RendererRegistrar` 静默吞异常**：渲染器注册失败不报错，首次渲染对应实体/方块实体时崩溃，而非启动期。
6. **模型层注册时机**：`ModelLayerRegistry` 必须在模型烘焙前完成；当前在客户端初始化阶段调用，若 Fabric 调整了时序可能失效。

## 五、静态自检结果

- `build.ps1`：`compile ok`，jar 已覆盖 `mods\touhou-little-maid-26.3-port-2.0.0.jar`。
- `jdeps --multi-release 25` 检查入口 `TLMFabricMod` / `TLMFabricClient` 与全部本轮修改的事件桩：`missing=0`。
- `javap` 确认入口类结构正常（`post(String, Event)`、`onInitializeClient()` 等）。
