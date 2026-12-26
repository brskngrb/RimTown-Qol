# RimTown QoL

RimTown（Minecraft 1.21.1、NeoForge）用的客戶端模組與材質包。都不會改動原本的模組。

| 資料夾 | 內容 |
|---|---|
| `mod/` | RimTownQoL 模組原始碼：神祕時代研究桌與魔導手冊縮放、EMI 修正、解構工作台自動領取、效能與 VRAM 改善等 |
| `resourcepacks/AR_zh_tw/` | 模組包的繁體中文（台灣）翻譯補完 |
| `resourcepacks/TBS_small_particles/` | 縮小 Gathering Torches Become Sunlight 的粒子貼圖，節省 VRAM |
| `resourcepacks/KuvaLich_simple/` | 把 Kuva Lich 的武器、模組圖示與卡片外框改成接近原版的像素風，手持近戰武器改為平面模型 |

## 安裝

到 [Releases](https://github.com/brskngrb/RimTown-Qol/releases) 下載現成檔案。

- 模組：把 `RimTownQoL` 的 jar 放進 `mods/`，只有客戶端需要。
- 材質包：把 zip 直接放進 `resourcepacks/`，再到遊戲的「資源包」畫面啟用。

## 編譯

不需要 Gradle。Windows 用 Git Bash，Linux 與 macOS 用一般終端機（目前只在 Windows 實測過）。

1. 安裝 **JDK 21 或更新版本**（要 JDK，不是 JRE），並把 `JAVA_HOME` 設成它的位置。
2. 準備一個 **Minecraft 1.21.1 + NeoForge 21.1.x** 的實例，先啟動過一次讓啟動器下載好檔案。
3. 在該實例的 `mods/` 放入以下模組。這些只有編譯時全部需要，遊玩時不必全裝：
   EMI、JEI、Thaumcraft 4R、Diegesis、Relics、Better Combat、ImmediatelyFast、Curios、TaCZ、Loot Journal、Fragmentum
4. 執行，後面接實例的遊戲資料夾（裡面有 `mods` 的那一層）：

   ```bash
   cd mod
   ./build.sh "/path/to/instance/minecraft"
   ```

完成的 jar 會在 `mod/build/`。

Prism Launcher 的檔案位置會自動尋找。其他啟動器或自訂位置可以用環境變數指定：

| 變數 | 用途 |
|---|---|
| `JAVA_HOME` | JDK 的位置 |
| `LIBRARIES` | 啟動器的 `libraries` 資料夾 |
| `NEOFORGE` | 指定 NeoForge 版本，預設用已下載的最新 21.1.x |

## 授權

- `mod/`：MIT。研究桌貼圖與排列來自 thaumcraft-research-tweaks，見 `mod/res/LICENSE-thaumcraft-research-tweaks.txt`。
- `resourcepacks/TBS_small_particles/`：GPL-3.0（見該資料夾的 `LICENSE`）。由 FreeFish 的 Gathering Torches Become Sunlight 與其內附的 Photon 貼圖縮小而來。
- `resourcepacks/KuvaLich_simple/`：CC BY-NC-SA 4.0，由 Roinflam 的 Kuva Lich 貼圖改作，見該資料夾的 `LICENSE.txt`。
- `resourcepacks/AR_zh_tw/`：翻譯文字，原文的權利屬於各模組作者。
