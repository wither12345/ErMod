# AGENT.md

本文件用于指导 AI Agent 在当前工作区内协作开发。请在执行任何代码修改前先阅读本文件。

---

## 1. 工作区性质

这是一个 **NeoForge 1.21.1 Mod 工作区**，已脱离 MCreator：
- 所有源码均为手写维护，可自由修改与重构。
- 构建由 Gradle（net.neoforged.moddev 插件）直接完成，产物名格式：`er-<version>-neoforge-1.21.1.jar`。
- 常见的 `// Start of user code block` 注释是 MCreator 遗留标记，仅作历史遗留，不再要求遵守。

## 2. 语言文件规范

语言文件统一写在 `src/main/resources/assets/er/lang/` 下：
- `zh_cn.json`、`en_us.json`
- 新增翻译键时，zh_cn 与 en_us 必须同时添加，避免缺失。
- 不要删除已有的翻译键，除非明确要求。

## 3. 注册代码规范

- 历史遗留的 `net.mcreator.er` 包（init、block、item、entity 等）仍为有效源码，可直接编辑。
- 手写逻辑放在 `net.wither.er` 包下。
- 新增注册时，先在 `net.wither.er.init` 下查找是否有对应注册文件；没有则新建。

## 4. 反编译 / 解码临时文件
### 需要临时反编译、解码、查看原版或其他 Mod 的实现时：
- 统一放在工作区根目录的 extract/ 文件夹下。
- 不要提交到版本控制的正式源码目录。
- 若用户提供了原版或其他 Mod 的反编译示例，也会放在 extract/ 下供参考。
- 读取 extract/ 下内容时，仅作为参考，不要直接复制粘贴到正式源码中，需根据实际工作区版本适配。

## 5. 版本与依赖
- Minecraft 版本：1.21.1
- 加载器：NeoForge，版本以 `build.gradle` 中 `neoForge.version` 为准（当前 21.1.190）。
- 依赖（JEI、Xaero 系列等）在 `build.gradle` 中声明。
- 修改代码前，请先确认目标 API 是否存在于当前版本。

## 6. Agent 行为约定
1. 先确认，后修改：不确定影响面时先搜索或询问。
2. 最小改动：只改必要的部分，避免无关重构。
3. 语言文件双写：修改翻译时 zh_cn 与 en_us 同步。
4. MCreator 遗留标记：`// Start of user code block ... // End of user code block` 标记可以保留也可以移除，但不得破坏标记内的有效代码。
5. 反编译资料：需要查阅原版/其他 Mod 实现时，优先在 extract/ 下查找，没有则说明需要用户提供，或自己反编译到 extract/ 下。

## 7. 构建与产物
- 常用命令（在工作区根目录执行）：
  - `./gradlew build`：完整构建
  - `./gradlew jar`：仅打包
  - `./gradlew runClient`：启动客户端
- 产物路径：`build/libs/er-<version>-neoforge-1.21.1.jar`

## 8. 快速检查清单
### 修改后：
- [ ] zh_cn 与 en_us 翻译键一一对应。
- [ ] 未在正式源码目录留下临时反编译文件。
- [ ] 版本号与构建配置一致。