# ModelLib

`ModelLib` 是一个面向 `Paper 1.21.4` 的 Minecraft 插件。

它解决的是这条链路：

1. 准备一个 Minecraft 可用的模型目录
2. 导入到服务器插件数据目录
3. 导出资源包 zip
4. 通过命令或 API 在指定位置生成一个承载模型的 `ItemDisplay` 实体
5. 安装了资源包的客户端看到模型外观

当前实现基于 Minecraft `1.21.4` 的官方 `item_model` 资源包机制，以及 Paper 的 `ItemDisplay` API，不依赖 NMS。

## 这是什么

ModelLib 不是一个“把任意 3D 文件自动转成 Minecraft 模型”的通用转换器。

当前版本支持的是：

- 导入已经整理成 Minecraft 资源包结构的模型目录
- 自动补齐插件所需的模型元数据
- 导出可安装的资源包 zip
- 用命令或 API 生成展示实体

如果你使用 Blockbench，推荐先导出为 Minecraft 可用的模型与贴图，再交给 ModelLib 管理。

## 能做什么

- 导入一个模型目录到插件数据目录
- 导出 `1.21.4` 资源包 zip
- 用 `/modellib spawn ...` 在世界中生成模型展示实体
- 让其他插件通过 `Bukkit ServicesManager` 调用 API 生成实体
- 为每个模型保存默认材质、缩放、旋转、平移、渲染范围等参数

## 不能做什么

- 不能自动解析 `.obj`、`.fbx`、`.glb`、`.blend` 之类通用 3D 文件
- 不能自动把资源包发给玩家客户端
- 不能生成有 AI、碰撞、寻路、攻击逻辑的生物实体
- 不能保证未安装资源包的客户端看到正确外观

`spawn` 生成的是 `ItemDisplay`。它是显示实体，不是原版生物。

## 运行要求

- 服务端：`Paper 1.21.4`
- Java：构建使用 `Java 21+`
- 客户端：`Minecraft Java 1.21.4`

如果客户端没有安装导出的资源包，玩家只会看到底层物品材质，而不是你期望的模型外观。

## 构建

在项目根目录执行：

```bash
./gradlew build
```

构建产物：

```text
build/libs/modellib-0.1.0-SNAPSHOT.jar
```

## 安装

1. 将插件 jar 放进服务器 `plugins/` 目录
2. 启动一次服务器
3. 插件会生成自己的数据目录和默认配置
4. 使用 `/modellib import ...` 导入模型
5. 使用 `/modellib export` 导出资源包
6. 将资源包安装到客户端，或通过你自己的方式分发给玩家
7. 使用 `/modellib spawn ...` 生成模型实体

## 插件数据目录

插件启动后会生成类似下面的结构：

```text
plugins/ModelLib/
├── config.yml
├── exports/
└── models/
```

说明：

- `config.yml`
  插件配置
- `models/`
  导入后的模型副本，按 `model-id` 存放
- `exports/`
  导出的资源包 zip 输出目录

## 快速开始

仓库自带了一个最小示例模型：

```text
examples/cube-demo/
```

它直接使用原版石头贴图，适合先验证整条链路。

### 1. 导入示例模型

```text
/modellib import cube-demo /absolute/path/to/modellib/examples/cube-demo
```

### 2. 导出资源包

```text
/modellib export
```

默认会导出到：

```text
plugins/ModelLib/exports/modellib-pack.zip
```

### 3. 安装资源包

把导出的 zip 安装到客户端资源包列表中，然后启用。

### 4. 生成模型实体

玩家在游戏内执行：

```text
/modellib spawn cube-demo 0 64 0
```

或显式指定世界：

```text
/modellib spawn cube-demo world 0 64 0
```

## 使用方式

插件默认有两种使用方式：

1. 命令使用
2. API 使用

### 命令使用

适合：

- 手工导入模型
- 手工导出资源包
- 在服内测试显示效果

### API 使用

适合：

- 让别的插件动态生成模型展示
- 把模型展示整合进你自己的玩法系统

## 命令总览

```text
/modellib reload
/modellib list
/modellib import <model-id> <source-dir>
/modellib export [zip-name]
/modellib spawn <model-id> <x> <y> <z> [yaw] [pitch]
/modellib spawn <model-id> <world> <x> <y> <z> [yaw] [pitch]
```

## 命令说明

### `/modellib reload`

重新加载配置和已导入模型。

```text
/modellib reload
```

适用场景：

- 你手动修改了 `config.yml`
- 你直接修改了插件数据目录里的模型文件

### `/modellib list`

列出当前已加载的模型。

```text
/modellib list
```

输出会显示：

- 模型 ID
- 模型资源路径

### `/modellib import <model-id> <source-dir>`

从一个目录导入模型。

```text
/modellib import dragon-statue /absolute/path/to/dragon-model
```

行为说明：

- `model-id` 会成为插件内部的唯一模型标识
- 插件会把源目录复制到 `plugins/ModelLib/models/<model-id>/`
- 如果同一个 `model-id` 已存在，会被新导入内容覆盖
- 插件会自动生成或补齐 `model.yml` 默认值

`model-id` 限制：

- 只允许 `a-z`、`0-9`、`_`、`-`
- 会统一按小写处理

### `/modellib export [zip-name]`

导出当前所有模型为资源包 zip。

```text
/modellib export
/modellib export my-pack
/modellib export my pack v1
```

行为说明：

- 不传名称时，默认文件名是 `modellib-pack.zip`
- 非法文件名字符会被清洗
- 输出目录由 `config.yml` 中的 `pack.output-directory` 决定

### `/modellib spawn <model-id> <x> <y> <z> [yaw] [pitch]`

在当前玩家所在世界生成一个模型实体。

```text
/modellib spawn dragon-statue 100 65 200
/modellib spawn dragon-statue 100 65 200 90
/modellib spawn dragon-statue 100 65 200 90 0
```

说明：

- 这个形式只能由玩家执行
- `yaw` 可选
- `pitch` 可选
- 如果不传 `yaw/pitch`，默认沿用玩家当前朝向

### `/modellib spawn <model-id> <world> <x> <y> <z> [yaw] [pitch]`

在指定世界生成一个模型实体。

```text
/modellib spawn dragon-statue world 100 65 200
/modellib spawn dragon-statue world_nether 10 70 -30 180 0
```

说明：

- 适合控制台、命令方块或显式指定世界
- 控制台使用时必须带 `world`

## 模型目录格式

导入目录至少需要：

```text
your-model/
├── model.json
└── model.yml        # 可选
```

### 最小要求

- 必须有 `model.json`
- `model.yml` 没有也可以，插件会自动生成默认值

### 推荐目录结构

```text
your-model/
├── model.json
├── model.yml
└── assets/
    ├── textures/
    ├── models/
    ├── items/
    └── ...
```

### 兼容旧习惯目录结构

```text
your-model/
├── model.json
├── model.yml
├── textures/
├── models/
├── items/
└── lang/
```

## `model.json` 是什么

`model.json` 是你这个模型的主模型文件。

导出时它会被写到：

```text
assets/<namespace>/models/<model-path>.json
```

例如：

- `namespace = modellib`
- `model-path = entity/cube-demo`

最终输出：

```text
assets/modellib/models/entity/cube-demo.json
```

## `model.yml` 说明

`model.yml` 用来描述这个模型在插件里的行为与默认显示参数。

示例：

```yaml
display-name: cube-demo
material: PAPER
item-model: cube-demo
model-path: entity/cube-demo
item-display-transform: FIXED
billboard: FIXED
translation: [0.0, 0.0, 0.0]
scale: [1.0, 1.0, 1.0]
rotation: [0.0, 0.0, 0.0]
view-range: 32.0
display-width: 1.0
display-height: 1.0
shadow-radius: 0.0
shadow-strength: 0.0
persistent: true
gravity: false
hand-animation-on-swap: false
```

### 字段说明

`display-name`

- 显示名称
- 用于生成展示物品时的名字

`material`

- 底层承载物品材质
- 例如 `PAPER`、`STICK`、`CARROT_ON_A_STICK`
- 客户端没装资源包时，玩家看到的就是这个材质

`item-model`

- 资源包里的 item model 路径
- 导出到：
  `assets/<namespace>/items/<item-model>.json`

`model-path`

- 主模型资源路径
- 导出到：
  `assets/<namespace>/models/<model-path>.json`

`item-display-transform`

- `ItemDisplay` 使用的显示变换类型
- 默认 `FIXED`

`billboard`

- Paper Display 的 billboard 模式
- 默认 `FIXED`

`translation`

- 平移，3 个浮点数

`scale`

- 缩放，3 个浮点数

`rotation`

- 欧拉角旋转，单位为度，顺序为 `x, y, z`

`view-range`

- 客户端可见范围

`display-width`

- Display 宽度

`display-height`

- Display 高度

`shadow-radius`

- 阴影半径

`shadow-strength`

- 阴影强度

`persistent`

- 实体是否持久化

`gravity`

- 实体是否受重力影响

`hand-animation-on-swap`

- 生成的 `assets/<namespace>/items/*.json` 中的
  `hand_animation_on_swap`

## 资源包导出规则

执行 `/modellib export` 时，插件会做这些事：

1. 生成 `pack.mcmeta`
2. 为每个模型生成 `assets/<namespace>/items/<item-model>.json`
3. 把 `model.json` 写入 `assets/<namespace>/models/<model-path>.json`
4. 复制模型目录中的附加资源
5. 打包成 zip

### 附加资源复制规则

如果你的模型目录里有：

```text
assets/
```

插件会自动识别两种情况。

#### 情况 1：`assets/` 里直接放当前命名空间内容

例如：

```text
assets/
├── textures/
├── models/
└── items/
```

这些内容会被复制到：

```text
assets/<namespace>/
```

#### 情况 2：`assets/` 里已经是完整资源包结构

例如：

```text
assets/
├── minecraft/
├── modellib/
└── customns/
```

这些内容会按完整结构原样保留。

### 兼容目录

如果你不用 `assets/`，也可以直接把这些目录放在模型目录根部：

- `textures`
- `models`
- `items`
- `atlases`
- `font`
- `lang`
- `equipment`
- `particles`
- `post_effect`
- `shaders`
- `sounds`
- `blockstates`
- `texts`

插件会把它们复制到当前命名空间下。

## `config.yml` 说明

默认配置：

```yaml
namespace: modellib

pack:
  format: 46
  description: "ModelLib generated resource pack"
  output-directory: exports

defaults:
  material: PAPER
  item-display-transform: FIXED
  billboard: FIXED
  translation: [0.0, 0.0, 0.0]
  scale: [1.0, 1.0, 1.0]
  rotation: [0.0, 0.0, 0.0]
  view-range: 32.0
  display-width: 1.0
  display-height: 1.0
  shadow-radius: 0.0
  shadow-strength: 0.0
  persistent: true
  gravity: false
  hand-animation-on-swap: false
```

### 重要配置项

`namespace`

- 导出资源包时使用的命名空间
- 例如 `modellib`

`pack.format`

- 当前默认是 `46`
- 对应 Minecraft `1.21.4`

`pack.description`

- 资源包描述
- 会写进 `pack.mcmeta`

`pack.output-directory`

- 导出 zip 的目录
- 相对于插件数据目录

`defaults.*`

- 新导入模型自动补齐的默认值

## API 使用

别的插件可以通过 `Bukkit ServicesManager` 取得 `ModelLibApi`。

接口定义见：

```text
src/main/java/io/github/lopleec/modellib/api/ModelLibApi.java
```

### 获取 API

```java
ModelLibApi api = Bukkit.getServicesManager().load(ModelLibApi.class);
if (api == null) {
    return;
}
```

### 生成模型展示实体

```java
ModelLibApi api = Bukkit.getServicesManager().load(ModelLibApi.class);
if (api != null) {
    api.spawnModel("cube-demo", location);
}
```

### 先生成承载物品

```java
ItemStack stack = api.createModelItem("cube-demo");
```

### 导入模型

```java
api.importModel("cube-demo", Path.of("/absolute/path/to/model-dir"));
```

### 导出资源包

```java
Path zip = api.exportResourcePack("my-pack.zip");
```

## API 概览

当前 API 提供：

- `getModels()`
- `getModel(String modelId)`
- `importModel(String modelId, Path sourceDirectory)`
- `exportResourcePack(String fileName)`
- `createModelItem(String modelId)`
- `spawnModel(String modelId, Location location)`
- `spawnModel(String modelId, Location location, ModelSpawnOptions options)`

## 完整使用流程

下面是一套推荐流程。

### 流程 1：准备模型

准备一个符合要求的目录：

```text
my-model/
├── model.json
├── model.yml
└── assets/
    └── textures/
```

### 流程 2：导入

```text
/modellib import my-model /absolute/path/to/my-model
```

### 流程 3：检查

```text
/modellib list
```

### 流程 4：导出资源包

```text
/modellib export my-model-pack
```

### 流程 5：客户端安装资源包

把导出的 zip 加入客户端资源包列表并启用。

### 流程 6：生成实体

```text
/modellib spawn my-model 0 64 0
```

### 流程 7：调参数

如果显示位置、缩放、旋转不合适：

1. 修改 `plugins/ModelLib/models/my-model/model.yml`
2. `/modellib reload`
3. 重新生成实体测试

如果贴图或模型资源不对：

1. 修改模型目录内资源文件
2. `/modellib reload`
3. `/modellib export`
4. 重新安装资源包

## 常见问题

### 1. 为什么我只看到一个纸或者木棍？

原因通常是：

- 客户端没有安装资源包
- 资源包没有启用
- `item-model` / `model-path` 配置不对
- 导出的资源包不是最新版本

### 2. 为什么生成了实体，但模型朝向不对？

检查：

- `model.yml` 里的 `rotation`
- 命令里的 `yaw` / `pitch`
- `item-display-transform`

### 3. 为什么模型位置偏了？

检查：

- `translation`
- `scale`
- 模型本身在 `model.json` 中的原点设计

### 4. 为什么控制台执行 spawn 报错？

控制台必须显式指定世界：

```text
/modellib spawn cube-demo world 0 64 0
```

### 5. 为什么导入后没反应？

检查：

- 源目录是否存在
- 是否包含 `model.json`
- `model-id` 是否只用了小写字母、数字、下划线或中横线

### 6. 为什么模型导出后贴图丢失？

检查：

- 贴图是否在 `assets/` 或兼容目录中
- 命名空间路径是否与你模型引用一致
- 客户端是否加载了最新导出的 zip

## 故障排查

建议按下面顺序排查：

1. 先用仓库自带的 `examples/cube-demo` 验证插件链路是否正常
2. 用 `/modellib list` 确认模型已加载
3. 用 `/modellib export` 重新导出资源包
4. 客户端删除旧资源包，重新安装最新 zip
5. 再执行 `/modellib spawn ...`

如果 `cube-demo` 可以正常显示，而你的自定义模型不行，问题通常在模型资源目录本身，不在插件逻辑。

## 权限

默认管理命令权限：

```text
modellib.admin
```

默认授予：

- `op`

## 开发说明

项目使用：

- Gradle Wrapper
- Paper API `1.21.4-R0.1-SNAPSHOT`
- JUnit 5

常用命令：

```bash
./gradlew build
./gradlew test
./gradlew clean build
```

## 真实能力边界

为了避免误解，这里再明确一次当前版本的边界：

- 它能管理“已经符合 Minecraft 资源包规范”的模型目录
- 它能生成资源包 zip
- 它能在服务端生成承载模型的展示实体
- 它不能替代 Blockbench、建模软件或通用 3D 转换器

如果后续你要继续扩展，可以往这些方向做：

- 直接导入 `.bbmodel`
- 自动下发资源包给玩家
- 模型热更新
- 命令删除、查询、移动已生成实体
- 实体持久化管理

## 当前状态

当前工程已经完成：

- 命令层使用
- API 层使用
- 资源包导出
- 基础测试

构建与测试可通过：

```bash
./gradlew clean test build
```
