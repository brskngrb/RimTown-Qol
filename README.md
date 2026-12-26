# RimTown QoL

RimTown（Minecraft 1.21.1、NeoForge）用的客戶端模組與材質包。都不會改動原本的模組。

| 資料夾 | 內容 |
|---|---|
| `mod/` | RimTownQoL 模組原始碼：神祕時代研究桌與魔導手冊縮放、EMI 修正、解構工作台自動領取、效能與 VRAM 改善等 |
| `resourcepacks/AR_zh_tw/` | 模組包的繁體中文（台灣）翻譯補完 |
| `resourcepacks/TBS_small_particles/` | 縮小 Gathering Torches Become Sunlight 的粒子貼圖，節省 VRAM |

## 安裝

- 模組：把編譯好的 jar 放進 `mods/`，只有客戶端需要。
- 材質包：把資料夾**裡面**的內容（`pack.mcmeta` 在最上層）壓成 zip，放進 `resourcepacks/`；整個資料夾直接放進去也可以。

## 編譯

`mod/build.sh` 在 Windows 的 Git Bash 執行，不用 Gradle。它會用到：

- JDK 25（`~/.jdks/azul-25.0.4.1`）
- PrismLauncher 下載的 NeoForge 21.1.268 與 `AR` 實例裡的模組
- `mod/lib/mixinextras.jar`（MixinExtras，需自行放入）

## 授權

- `mod/`：MIT。研究桌貼圖與排列來自 thaumcraft-research-tweaks，見 `mod/res/LICENSE-thaumcraft-research-tweaks.txt`。
- `resourcepacks/TBS_small_particles/`：GPL-3.0（見該資料夾的 `LICENSE`）。由 FreeFish 的 Gathering Torches Become Sunlight 與其內附的 Photon 貼圖縮小而來。
- `resourcepacks/AR_zh_tw/`：翻譯文字，原文的權利屬於各模組作者。
