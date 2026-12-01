# AGENT.md

本文件用于指导 AI Agent 在当前工作区内协作开发。请在执行任何代码修改前先阅读本文件。

---

## 1. 工作区性质

这是一个 **MCreator + IDE 混合开发**的 Minecraft Mod 工作区。MCreator 为过去使用，以及部分简单逻辑，IDE 用于手写复杂逻辑。因此：
- **不要随意重构 MCreator 自动生成的文件**，否则下次 MCreator 重新生成时会被覆盖。
- **手写逻辑应尽量放在独立于 MCreator 生成目录的包中**。
- 修改前先确认目标文件是「MCreator 生成」还是「用户手写」。
- 此外，在此目录对应有个1.21.1版本对应文件

---

## 2. 语言文件规范

语言文件**不要**写到 `src/main/resources/assets/<modid>/lang/` 下。

**统一写在 er.mcreator 文件中：**
- .mcreator为类似Json的格式，内部有zh_cn en_us两个key
- 写在这两下面
- 防止mcreator覆盖语言文件

**要求**：
- 格式为标准 JSON。
- 新增翻译键时，zh_cn 与 en_us 必须同时添加，避免缺失。
- 不要删除已有的翻译键，除非明确要求。

## 3. 注册代码规范（MCreator 自动生成相关）
### 有部分注册是和mcr公用一个.java。如:[ErModEntities.java](src/main/java/net/mcreator/er/init/ErModEntities.java)
- 这些修改需位于如
- // Start of user code block custom entities
- // End of user code block custom entities
- 的注释之间
### 若无，则先观察是否有另外的注册文件于net.wither.er包下 
- 若有，则在该文件中添加注册代码
- 若无，则创建一个新的注册文件，不需添加//Start/End注释

## 4. 反编译 / 解码临时文件
### 需要临时反编译、解码、查看原版或其他 Mod 的实现时：
- 统一放在工作区根目录的 extract/ 文件夹下。
- 不要提交到版本控制的正式源码目录。
- 若用户提供了原版或其他 Mod 的反编译示例，也会放在 extract/ 下供参考。
- 读取 extract/ 下内容时，仅作为参考，不要直接复制粘贴到正式源码中，需根据实际工作区版本适配。

## 5. 版本与依赖
- Minecraft 版本：以 gradle.properties / build.gradle 中的实际配置为准（常见 1.20.1 / 1.21.1）。
- 加载器：Forge / NeoForge，以实际构建配置为准。
- 修改代码前，请先确认目标 API 是否存在于当前版本。

## 6. Agent 行为约定
1. 先确认，后修改：不确定文件是否由 MCreator 生成时，先询问或搜索文件头部注释。
2. 最小改动：只改必要的部分，避免大范围重构。
3. 保留用户代码块：任何情况下不得删除或破坏 // Start of user code block 标记。
4. 语言文件双写：修改翻译时 zh_cn 与 en_us 同步。
5. 反编译资料：需要查阅原版/其他 Mod 实现时，优先在 extract/ 下查找，没有则说明需要用户提供。或自己反编译到 extract/ 下。
6. 生成代码保护：若必须修改 MCreator 生成的非用户代码块部分，先明确告知用户风险并等待确认。

## 7. 快速检查清单
### 修改前：
- [ ] 目标文件是否在 MCreator 生成目录（net.mcreator.er.init 等）？
- [ ] 若是，改动是否在 // Start of user code block 内？
- [ ] 语言文件是否写在 er.mcreator/zh_cn.json 和 en_us.json？
- [ ] 是否需要参考原版/其他 Mod？→ 去 extract/ 找。
- [ ] 版本与加载器是否与 build.gradle 一致？
### 修改后：
- [ ] 未破坏任何 MCreator 用户代码块标记。
- [ ] zh_cn 与 en_us 翻译键一一对应。
- [ ] 未在正式源码目录留下临时反编译文件。