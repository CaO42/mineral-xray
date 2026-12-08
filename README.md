# Mineral XRay（矿物透视）

Minecraft **1.21.1** / **NeoForge** 客户端模组：可配置矿物白名单、按键开关透视、可选透明地形，以及可选的 **JEI** 白名单面板。

## 安装

1. 安装 Minecraft 1.21.1 与对应 NeoForge（构建时使用 `21.1.268`）。
2. 将 `mineralxray-1.3.1.jar` 放入 `.minecraft/mods/`。
3. （可选）安装 JEI 以使用左侧白名单面板。
4. 启动游戏。

## 按键

| 功能 | 默认按键 |
|------|----------|
| 切换矿物透视 | **X** |
| 切换透明地形 | **H** |

- **仅 X**：透过地形显示白名单矿物；近处矿物正确遮挡远处矿物。
- **仅 H**：隐藏非矿物；矿物所有面入网（含被埋面），满亮度光照，保留方向明暗。
- **H + X**：在 H 基础上关闭 AO 与方向阴影，被遮蔽面与暴露面一样亮。

## 配置

`config/mineralxray-client.toml`

- `oreWhitelist`：方块 ID 或 `#标签`（与 1.0.x / 1.1.x 兼容）
- `oreWhitelistDisabled`：暂时关闭但仍保留在白名单中的条目（1.2.0 新增，默认真空）
- `scanRadius` / `rescanIntervalTicks` / `transparentModeDefault`

## JEI 白名单面板（可选）

打开背包等容器且 JEI 物品列表可见时，屏幕左侧显示面板：

- 每行：**开关** + **方块图标** + **ID/标签文本** + **× 删除**
- 从 JEI 拖拽方块加入（默认启用）
- 点开关可临时禁用/启用，无需删除
- 点 × 从白名单移除
- 标签条目用标签内第一个方块作图标

未安装 JEI 时不影响透视功能。

## 性能（1.3.0）

- 矿物扫描按 **16³ section** 进行：跳过空 section，并用 palette `maybeHas` 跳过不含白名单方块的 section。
- 白名单标签在 reload 时展开为 Block 集合，匹配为 O(1)。
- X 透视叠加网格缓存到 GPU（VertexBuffer）；仅在矿物列表变化或相机移动超过约 8 格时重建。

## 构建

```bash
./gradlew build
```

产物：`build/libs/mineralxray-1.3.1.jar`（不打包 JEI）。

## 许可

MIT
