# AGENT.md

本文件用于指导 AI Agent 在当前工作区内协作开发。请在执行任何代码修改前先阅读本文件。

---

## 1. 工作区性质

这是一个 **纯 Forge Gradle 开发** 的 Minecraft Mod 工作区，**已弃用 MCreator**，之后不会再使用 MCreator 生成或重新生成代码。因此：
- 源码目录中**没有**「受 MCreator 保护、不可修改」的文件，所有代码都可以直接修改。
- 大部分代码（源于 MCreator 历史生成）位于 `net.mcreator.er` 包，目前仍正常工作；无特殊必要不做大规模重构。
- 新增的手写逻辑应放在独立的包中（目前约定为 `net.wither.er`），与该包内的遗留代码分开。
- 此外，此目录对应有一个 1.21.1 版本的对应文件。

---

## 2. 语言文件规范

语言文件**统一写在** `src/main/resources/assets/er/lang/` 下：
- `zh_cn.json`
- `en_us.json`

**要求**：
- 格式为标准 JSON。
- 新增翻译键时，zh_cn 与 en_us 必须同时添加，避免缺失。
- 不要删除已有的翻译键，除非明确要求。

> 注：根目录的 `er.mcreator` 是 MCreator 遗留的工程文件。MCreator 已弃用，之后不再需要同步它，也不要依赖其中的语言内容。

---

## 3. 注册代码规范
- MCreator 遗留的注册代码集中在 `net.mcreator.er.init` 包下的 `ErMod*.java` 中（如 [ErModEntities.java](src/main/java/net/mcreator/er/init/ErModEntities.java)），沿用现有注册方式即可。
- 文件内 `// Start of user code block ... // End of user code block` 标记是 MCreator 时代的注释，已无程序会读取，可保留也可随修改移除，无需刻意保护。
- 需要新增注册类别时，新建文件并保持与现有命名风格一致。

---

## 4. 反编译 / 解码临时文件
### 需要临时反编译、解码、查看原版或其他 Mod 的实现时：
- 统一放在工作区根目录的 extract/ 文件夹下。
- 不要提交到版本控制的正式源码目录。
- 若用户提供了原版或其他 Mod 的反编译示例，也会放在 extract/ 下供参考。
- 读取 extract/ 下内容时，仅作为参考，不要直接复制粘贴到正式源码中，需根据实际工作区版本适配。

---

## 5. 版本与依赖
- Minecraft 版本：以 gradle.properties / build.gradle 中的实际配置为准（常见 1.20.1 / 1.21.1）。
- 加载器：Forge / NeoForge，以实际构建配置为准。
- 修改代码前，请先确认目标 API 是否存在于当前版本。

---

## 6. Agent 行为约定
1. 最小改动：只改必要的部分，避免大范围重构。
2. 保留已有结构：尽量沿用现有代码的组织方式与命名风格。
3. 语言文件双写：修改翻译时 zh_cn 与 en_us 同步。
4. 反编译资料：需要查阅原版/其他 Mod 实现时，优先在 extract/ 下查找，没有则说明需要用户提供，或自己反编译到 extract/ 下。
5. 构建产物：jar 命名遵循 [build.gradle](build.gradle) 中的约定（`er-<version>-forge-1.20.1.jar`），不要改动该约定，除非明确要求。

---

## 7. 快速检查清单
### 修改前：
- [ ] 改动与现有代码风格是否一致？
- [ ] 语言文件是否写在 `src/main/resources/assets/er/lang/` 下？
- [ ] 是否需要参考原版/其他 Mod？→ 去 extract/ 找。
- [ ] 版本与加载器是否与 build.gradle 一致？
### 修改后：
- [ ] zh_cn 与 en_us 翻译键一一对应。
- [ ] 未在正式源码目录留下临时反编译文件。
- [ ] 构建产物名符合 `er-<version>-forge-1.20.1.jar` 约定。