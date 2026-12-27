TickGuard 1.0.0（Minecraft 1.21.1 / NeoForge 21.1）

放進伺服器的 mods 資料夾後重開即可，玩家不用裝。

作用
- 伺服器 tick 途中出錯時，只跳過出錯的那一小部分，伺服器不關閉。
- 同一個生物或機器一分鐘內出錯 3 次就暫停它；玩家則是中斷連線，請他重連。
- 每種錯誤第一次發生時，會在 crash-reports 留下 tickguard-日期.txt，並在聊天通知管理員。

指令（需要 OP 等級 3）
- /tickguard list          看攔下幾次錯誤、暫停了哪些東西
- /tickguard retry         讓暫停的東西重新運作（伺服器重開也會）
- /tickguard remove 編號   移除暫停的生物

設定：config/tickguard-common.toml
- enabled            總開關
- freezeAfter        出錯幾次後暫停（預設 3）
- giveUpAfterTicks   整個世界連續壞掉幾 tick 就照常關閉（預設 200，約 10 秒；0 = 永不）
- tellOperators      是否在聊天通知管理員

攔不住的情況
- 記憶體不足：會照常關閉，硬撐可能弄壞存檔。
- 卡死（無限迴圈）：那不是錯誤，沒有東西可以攔。
- 啟動時的錯誤、區塊讀寫或生成的致命錯誤、Java 本身閃退。

注意
- 出錯的動作可能只做到一半，請照常定期備份，並把 tickguard 報告拿去修真正的原因。
