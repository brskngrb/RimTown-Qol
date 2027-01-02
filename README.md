# RimTown QoL

RimTown（Minecraft 1.21.1、NeoForge）用的模組與材質包。都不會改動原本的模組。

| 資料夾 | 內容 |
|---|---|
| `mod/` | RimTownQoL 模組原始碼，功能見下方 |
| `townsfolk-zh-tw/` | Townsfolk 繁體中文翻譯模組，伺服器與客戶端都能裝，說明見下方 |
| `tick-guard/` | TickGuard 伺服器模組，單一生物、方塊或模組出錯時不讓整個伺服器關閉，說明見下方 |
| `resourcepacks/AR_zh_tw/` | 模組包的繁體中文（台灣）翻譯補完 |
| `resourcepacks/TBS_small_particles/` | 縮小 Gathering Torches Become Sunlight 的粒子貼圖，節省 VRAM |
| `resourcepacks/KuvaLich_simple/` | 把 Kuva Lich 的武器、模組圖示與卡片外框改成接近原版的像素風；拿在手上仍是原本的 3D 模型 |
| `resourcepacks/Thaumcraft_RGB_ores/` | 神祕時代 4R 的六種蘊魔石（碎片礦石）加上會流動的 RGB 發光邊框，在黑暗中也看得到 |

## 安裝

到 [Releases](https://github.com/brskngrb/RimTown-Qol/releases) 下載現成檔案。

- 模組：把 `RimTownQoL` 的 jar 放進 `mods/`，只有客戶端需要。
- Townsfolk 翻譯：把 `TownsfolkZhTw` 的 jar 放進伺服器或客戶端的 `mods/`，兩邊是同一個檔案。
- TickGuard：把 `TickGuard` 的 jar 放進伺服器的 `mods/`，玩家不用裝。
- 材質包：把 zip 直接放進 `resourcepacks/`，再到遊戲的「資源包」畫面啟用。

## RimTownQoL 做了哪些事

只裝在客戶端，伺服器不用裝。各功能只在對應的模組存在時啟用，沒裝那個模組也不會出錯。

### 神祕時代（Thaumcraft 4R）

- **研究桌**：改成 GTNH 的排列，元素分列左右兩側，中間是研究筆記。滾輪縮放筆記，按 `0` 還原，`Ctrl`＋滾輪縮放整個介面。
- **研究桌操作**：拖曳元素到六角格寫入，或拖到另一個元素上合成；`Shift`＋點擊自動用成分合成；按住 `Ctrl` 合成一次最多 10 個。
- **魔導手冊**：依視窗自動調整大小，研究樹可填滿視窗。滾輪縮放書內大小，`Ctrl`＋滾輪縮放介面。
- **前置研究提示**：研究還鎖著時，列出缺哪些前置研究、可以先從哪裡開始。
- **注魔風險**：直接顯示數字。
- **注魔源質檢查**：手持法杖指著注魔祭壇（符文矩陣、柱子或中央基座），準心旁會顯示範圍內的源質夠不夠目前擺放的配方、每種要素有多少與缺多少，以及源質總量。注魔進行中則顯示還需要多少。源質魔鏡另一端的內容無法得知，不會計入。
- **解構工作台**：自動領取附近工作台分解出的要素，不用打開介面。
- **解構機率**：物品的要素提示下方顯示降解後的初始元素、成功率，以及每種元素的機率，方便挑選要解構的物品。在解構工作台畫面不用按 `Shift`；沒掃描過的物品不顯示。
- **降解搜尋**：在 EMI 搜尋欄輸入 `,` 加要素名稱，例如 `,ignis` 或 `,火`，只列出解構後可能得到該要素的物品，機率最高的排前面。只打 `,` 則依成功率列出全部。可以和其他條件合用，例如 `,ignis @minecraft`、`,ignis -,terra`。只列出掃描過的物品。
- **注魔原料搜尋**：在 EMI 搜尋欄用 `'` 開頭，列出適合煉成源質的物品，最合適的排前面，提示會寫每種要素要幾個。
  - `'ordo14 per10`：直接輸入要素與數量。要素可用拉丁文、中文或英文，也可只打開頭。
  - `'虛無長袍`、`'void robe`：輸入物品名，自動套用它的注魔配方。中英文都能模糊搜尋，少打幾個字或打錯一兩個字母也可以。
  - `'旅行者之靴 'iter25`：兩個條件一起用，只留下含有 Iter 的推薦原料。詳見[搜尋範例](#emi-要素搜尋範例)。
  - 只列出掃描過的物品，不推薦源質結晶、要素安瓿、生怪蛋，以及總共只有 1 點要素的物品。裝備與稀有物品排在最後。
- **法杖組件**：杖芯顯示容量與特殊效果（例如自動恢復哪種魔力），杖端顯示減免；Thaumic Bases 的手鐲也會顯示特殊效果。
- **物品說明**：Thaumcraft 物品的名稱下方顯示用途說明，涵蓋材料、工具、裝置、傀儡與建材。原本就有說明的物品（如藏寶袋）不重複。不影響 EMI 搜尋。
- **Ponder 教學**（需機械動力）：在物品提示上按住 Ponder 鍵（預設 `W`），用動畫示範結構怎麼蓋、裝置怎麼用。共七段：坩堝、煉金爐與奧術蒸餾器、注魔祭壇、秘術煉金塔、煉獄熔爐、節點封罐、活化靈氣節點。用法杖啟動的五種結構，在法杖的提示上就能依序看完。Ponder 索引裡也有「神祕時代」分類。開關要重新啟動遊戲才生效。
- **掃描背包物品**（需 Salis Arcana）：掃描過的物品直接顯示要素圖示與數量；還不能掃描的會說明原因，例如沒有要素、還缺哪個要素。
- **魔導透鏡**：修正部分模組物品只顯示代碼、沒有名稱的問題。
- **Loot Journal**：法杖與綴飾補充 Vis 時，在畫面角落顯示對應要素。

### EMI 要素搜尋範例

兩種開頭查的是不同的事：

- `,`：這個物品放進**解構工作台**能拆出什麼。結果只會是初始要素。
- `'`：這個物品適不適合**煉成源質**給注魔用。看的是物品本身含有的要素，複合要素也可以。

以「旅行者之靴」為例，它的注魔需要 25 個 Volatus 和 25 個 Iter：

| 想找什麼 | 輸入 |
|---|---|
| 這個配方的推薦原料 | `'旅行者之靴` |
| 推薦原料中，只留含 Iter 的 | `'旅行者之靴 'iter25` |
| 同上，但 Iter 最合適的排前面 | `'iter25 '旅行者之靴` |
| 不管配方，只找 Iter 的原料 | `'iter25` |
| 只看原版物品 | `'旅行者之靴 'iter25 @minecraft` |
| 能拆出 Ignis 的物品 | `,ignis` |
| 能拆出 Ignis，但不會拆出 Terra | `,ignis -,terra` |

- 用空格隔開的條件要全部符合，中間加不加 `&` 都一樣；用 `|` 隔開則是符合其中一邊就好。
- `'` 後面的要素**一定要加數字**，例如 `'iter25`。沒有數字的 `'iter` 會被當成物品名稱去找配方。
- 數字填配方需要的數量，排序才準。先只搜尋物品名稱，再把滑鼠移到結果上，提示會寫每種要素要多少。
- 有兩個 `'` 條件時，依第一個排序，提示顯示的也是第一個的需求。
- 物品名稱是模糊搜尋，只套用最接近的一個配方。提示會寫出是哪個物品的配方，不對就多打幾個字。
- 結果可能還含有其他要素，浪費越少的排越前面。
- 不要用 `,iter` 找含 Iter 的物品：Iter 是複合要素，解構時會拆成 Aer、Ordo、Terra，所以會列出能拆出其中任何一種的物品。

### EMI 配方

- **頁籤排序**：拖曳配方頁籤調整順序；右鍵移到最後，`Shift`＋右鍵移到最前，`Ctrl`＋右鍵全部還原。
- **擠成一格的頁面**：修正要素來源、標籤、Chipped 工作台等頁面的物品全疊在一起的問題，改成可捲動的格子。
- **缺少的材料**：把缺料的紅色標記放到正確的格子上，數量不夠的也會標出來。
- **注魔附魔**：要素提示不再重複列出同樣的項目。

### 其他介面

- **Relics**：在聖物介面按 `Ctrl`＋滾輪縮放。
- **Polymorph × Hands-On Vanilla**：配方有多種產物時，切換按鈕直接畫在工作站上，點開選擇產物。

### Yes Steve Model（YSM 2.6.5）

- **Kuva Lich 武器姿勢**：每把近戰武器、赤毒布拉瑪與赤毒雙子史度巴各有自己的拿法，走路、蹲下、副手拿東西時都會配合。適用任何 YSM 模型。
- **Kuva Lich 攻擊動作**：巨劍、錘、鐮刀、長柄、細劍、鋸、野太刀、單手刀各有 2～3 招輪流使用。只改外觀，不影響命中與傷害。
- **第一人稱雙手握持**：拿 Kuva Lich 的雙手武器時，待機也會用兩隻手握著（副手要空著）；沒裝 YSM 也有效。
- **Mob Bottle**：瓶子裡的 Chromeware 偽人保留最後偽裝的外觀，斷肢與義肢也照樣顯示。可在設定切換顯示該玩家選的 YSM 模型（2.6.5）或原版 Skin；模型選擇在你看到該玩家時記在 `config/rimtownqol-ysm-looks.json`，沒見過的玩家顯示 Skin。只改自己看到的畫面，放出來的生物不變。
- **血跡**：Hemodynamics 的血跡會貼在 YSM 模型上。要先在 Hemodynamics 的設定裡開啟血跡。血量很多時只畫噴濺與血滴，不塗滿整層，臉和深色頭髮仍看得清楚。

YSM 每一版都會更換內部名稱，其他版本會自動停用 YSM 相關功能。姿勢與動作寫在 `assets/rimtownqol/held_poses.json`，可用材質包覆蓋修改。

### 效能

不改顯示設定，只省掉其他模組重複做的工作：

- **每格畫面或每 tick 的重複查詢**：SuperbWarfare、Better Combat、Relics、The Aether、Particle Rain、Curios、Artifacts、Client Tweaks、Time Vortex、Xaero 小地圖雷達等模組。
- **繪製**：合併快捷列物品邊框（Item Borders）與 TaCZ 工作台的繪製；減少 Xaero 世界地圖更新時的等待；Continuity 只處理真的會發光的模型。
- **模擬**：Chromeware 收起的鋼絲不再跑完整的繩索模擬。Particle Rain 的風每 tick 只查一次雷雨，也不再處理沒有真正出現的粒子。
- **VRAM**：搭配 ImmediatelyFast 時，少用的字型先用小張字型圖，裝滿才換大張。全螢幕特效 30 秒沒用到就釋放暫存畫布，需要時立刻重建。
- **進入世界時先載入周圍**（預設關閉）：進入世界或伺服器後先鎖住操作，全速載入並建好四周的地形，好了才開始玩。實測剛進去的前 5 秒約從 42 FPS 提升到 86 FPS，約 1 秒的卡頓消失，代價是多等約 6 秒。伺服器不會跟著暫停，所以受到攻擊會立刻放開，也可以按 Esc 跳過。
- **Accelerated Rendering 當機**：修正身上沾血（Hemodynamics）時打開物品欄會當機。
- **Hemodynamics 身上血跡**：先排除不可能沾到的身體部位，並記住每個面上次畫的血跡，直接重畫。YSM 模型沾血時仍整批寫入，之後才補上血跡。實測 50 個沾血的 YSM 玩家，每幀從約 67 毫秒降到約 28 毫秒。沾到新的血會立刻更新；身體動作造成的血跡位置變化，最多晚 63 次繪製（60 FPS 時約一秒）。
- **Hemodynamics 地面血跡**：只處理附近的血跡，遠處的走近才算。
- **Accelerated Rendering 相容**（要另外安裝該模組）：冰與火之歌的龍、海蛇等模型也存進顯示卡，不必每一幀重算；赤毒奴僕的外框不會消失。
- **研究桌**：要素數量的文字合併成一次畫出，畫面不變。
- **精妙背包／精妙儲存**：介面裡的物品、數字與 Item Borders 外框集中起來一次畫完（物品要裝 ImmediatelyFast），畫面不變；背包圖示記住讀過的升級，不再每畫一次就重讀兩三遍。實測大箱子介面的繪製次數從約 410 次降到 68 次；另外裝了 EMI 與 Accelerated Rendering 時，整個介面的 CPU 時間約少 7%。
- **`/rimtownqol vram`**：列出每張貼圖與緩衝佔用多少 VRAM，存到 `logs/rimtownqol-vram.txt`。

### 錯誤修正

- Relics 介面的中文換行：不再把整句擠到下一行，或在行內留下大片空白。
- Continuity 與神祕時代機器模型同時使用時的當機。
- Seamless Loading Screen 離開世界時的當機。
- RuOK 讓方塊整個消失：RuOK 只畫最近的 64 個特殊方塊，連木桶、漏斗都算在內，附近方塊一多，東方女僕的祭壇、床、棋盤等就會不見。改成不計入沒有特殊模型或超出顯示距離的方塊，大型模型與東方女僕的方塊一律保留；RuOK 的方塊白名單也會正確生效。
- EMI 裡的 JEI 配方頁：神祕時代奧術合成頁一指到物品就變成「錯誤渲染」，以及 Time Vortex 機器頁沒有文字。
- **附魔說明不見**：同時裝 Enchantment Descriptions 與 Astral Sorcery 時，附魔書與裝備完全不顯示附魔說明。現在會正常顯示，也補上森羅廚房「清掃」「快刀手」缺少的說明。
- 未綁定按鍵造成的 `Invalid key -1` 紀錄洗版。
- **材質包與模組按鍵被重設**：資源載入失敗時，Minecraft 會關閉所有材質包並存檔；如果發生在啟動時，模組的按鍵也會變回預設值。現在會先把 `options.txt` 備份成同資料夾的 `options.txt.rimtownqol-backup-日期-時間`，並在標題畫面提示怎麼復原。模組載入失敗（NeoForge 錯誤畫面或當機）時則完全不存檔，按鍵與材質包維持原樣。
- **Create: New Age 造成的啟動當機**：它和 Create 同時載入時，有時會搶用同一張音效表，遊戲隨機開不起來（`ConcurrentModificationException`，`AllSoundEvents.prepare`）。
- **More MekaSuit Modules 造成的拿槍當機**：它加快換彈動畫的功能對不上 TaCZ 1.2.0，一畫出槍枝遊戲就崩潰（`MixinObjectAnimationRunner`，`reloadingTime`）。不相容時只略過對不上的部分，兩邊相容後會自動恢復。

### 設定

在遊戲的「模組」清單選 RimTownQoL 開啟設定，或修改 `config/rimtownqol-client.toml`。設定依模組分頁，每一頁再分成兩區，每一項都能單獨開關：

- **功能**：新增的介面、搜尋、提示、姿勢等。
- **Bug 修正與效能**：錯誤修正與效能改善。

沒安裝的模組不會出現在設定頁。大部分開關立即生效，需要重開遊戲的會在說明中註明。舊版的設定值會自動搬到新的分類，原檔留在 `config/rimtownqol-client.old.toml`。

### 更新提示

預設關閉。在設定的「更新提示」開啟後，會到 GitHub 查詢有沒有新版本，在標題畫面列出新增內容，也可以略過該版本或直接關閉提示。不會自動下載或安裝，也不會傳送任何個人資料。

## Townsfolk 繁體中文

Townsfolk 的對話、公告與介面文字寫死在程式裡，材質包和資料包都改不到，所以做成一個小模組，在文字送出或顯示時翻譯。需要原本的 Townsfolk，不會改動它。

| 誰裝 | 效果 |
|---|---|
| 伺服器和玩家都裝 | 全部中文 |
| 只有伺服器裝 | 對話、公告、告示內容、姓名和居民狀態是中文；按鈕和標題等介面固定文字仍是英文 |
| 只有玩家裝 | 只有自己看到中文；遊戲語言要設成繁體中文（台灣） |

- 居民姓名與村名採音譯，玩家名字保留原文。
- 居民姓名、村名和村莊紀錄在存檔裡仍是英文，移除模組就會變回來。
- 對照表在 `townsfolk-zh-tw/res/townsfolkzhtw/`，一行一句，格式是 `英文 => 中文`。

## TickGuard

伺服器模組。伺服器 tick 途中出錯時，只跳過出錯的那一小部分，讓伺服器繼續運作。不會改動其他模組。

- **分層攔截**：生物、方塊機器、排程更新、自然生成、模組的 tick 事件與排程工作各自攔截，最外層再包住整個 tick。
- **暫停**：同一個生物或機器一分鐘內出錯 3 次就暫停，不會刪除；玩家則是中斷連線，請他重連。
- **紀錄**：每種錯誤第一次發生時，在 `crash-reports/` 留下 `tickguard-日期.txt`，並在聊天通知管理員。
- **指令**（需要 OP 等級 3）：`/tickguard list` 查看，`/tickguard retry` 讓暫停的對象重新運作，`/tickguard remove 編號` 移除暫停的生物。
- **設定**：`config/tickguard-common.toml`，可調整暫停前的次數、整個世界連續失敗多久才關閉伺服器（預設約 10 秒）等。

攔不住的情況：記憶體不足（會照常關閉，以免弄壞存檔）、無限迴圈造成的卡死、啟動時的錯誤、區塊讀寫或生成的致命錯誤、Java 本身閃退。

出錯的動作可能只做到一半，請照常定期備份，並依報告修正真正的原因。

## 編譯

不需要 Gradle。Windows 用 Git Bash，Linux 與 macOS 用一般終端機（目前只在 Windows 實測過）。

1. 安裝 **JDK 21 或更新版本**（要 JDK，不是 JRE），並把 `JAVA_HOME` 設成它的位置。
2. 準備一個 **Minecraft 1.21.1 + NeoForge 21.1.x** 的實例，先啟動過一次讓啟動器下載好檔案。
3. 在該實例的 `mods/` 放入以下模組。這些只有編譯時全部需要，遊玩時不必全裝：
   EMI、JEI、Thaumcraft 4R、Diegesis、Relics、Better Combat、ImmediatelyFast、Curios、TaCZ、Loot Journal、Fragmentum、Yes Steve Model 2.6.5、Hemodynamics、Uranus、Accelerated Rendering、機械動力（Create 6，內含 Ponder）、Sophisticated Core、Sophisticated Backpacks、Enchantment Descriptions
4. 執行，後面接實例的遊戲資料夾（裡面有 `mods` 的那一層）：

   ```bash
   cd mod
   ./build.sh "/path/to/instance/minecraft"
   ```

完成的 jar 會在 `mod/build/`。

Townsfolk 翻譯的編譯方式相同，只是改到 `townsfolk-zh-tw/` 執行，而且只需要 Townsfolk 這個模組。

TickGuard 不需要其他模組，到 `tick-guard/` 直接執行 `./build.sh`。

Prism Launcher 的檔案位置會自動尋找。其他啟動器或自訂位置可以用環境變數指定：

| 變數 | 用途 |
|---|---|
| `JAVA_HOME` | JDK 的位置 |
| `LIBRARIES` | 啟動器的 `libraries` 資料夾 |
| `NEOFORGE` | 指定 NeoForge 版本，預設用已下載的最新 21.1.x |

## 授權

- `mod/`：MIT。研究桌貼圖與排列來自 thaumcraft-research-tweaks，見 `mod/res/LICENSE-thaumcraft-research-tweaks.txt`。YSM 血跡來自 hemoysm（MIT），見 `mod/res/LICENSE-hemoysm.txt`。
- `tick-guard/`：MIT。
- `resourcepacks/TBS_small_particles/`：GPL-3.0（見該資料夾的 `LICENSE`）。由 FreeFish 的 Gathering Torches Become Sunlight 與其內附的 Photon 貼圖縮小而來。
- `resourcepacks/KuvaLich_simple/`：CC BY-NC-SA 4.0，由 Roinflam 的 Kuva Lich 貼圖改作，見該資料夾的 `LICENSE.txt`。
- `townsfolk-zh-tw/`：程式碼 MIT；翻譯文字的原文權利屬於 Townsfolk 作者，`items.json` 的物品中文名來自 Minecraft 官方翻譯。
- `resourcepacks/AR_zh_tw/`：翻譯文字，原文的權利屬於各模組作者。
