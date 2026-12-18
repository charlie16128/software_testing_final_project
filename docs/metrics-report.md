# 程式碼度量

雲端驗收受測版本：`main` `280a718`。2026-12-18（台灣時間），Linux 雲端桌面，Azul Zulu OpenJDK 25.0.5.1、Maven 3.9.11。

| 指標 | 實測結果 | 證據 |
|---|---|---|
| 分支涵蓋率 | 318/319（99.69%），通過 90% 門檻 | [JaCoCo 總覽](screenshots/jacoco.png) |
| 行涵蓋率 | 538/559（96.24%） | [JaCoCo 總覽](screenshots/jacoco.png) |
| PMD | PMD 7.17.0，專案預設規則 0 項違規 | [PMD 報告](screenshots/pmd.png) |
| PIT mutation score | 未取得。PIT 1.31.0 嘗試建立 Unix domain socket 時收到 `Operation not permitted`，未產生可用報告 | [PIT 執行錯誤](screenshots/pit-blocked.png) |
| MetricsReloaded McCabe WMC | 介面改版前本機實測 `v(G)` 加總為 **240**，當時通過 **WMC > 200** 門檻 | [MetricsReloaded 結果](screenshots/metricsreloaded-wmc.png) |

## MetricsReloaded 正式量測

2026-12-18（台灣時間）於本機 IntelliJ IDEA 執行 MetricsReloaded 的 **Complexity metrics (system)**。量測範圍為 `src/main/java`，包含 Swing GUI，排除測試原始碼。**Method metrics** 頁籤最右欄的 McCabe `v(G)` 顯示 **Total = 240**，符合老師以方法 McCabe 圈複雜度加總驗收的 WMC 門檻。

[正式量測截圖](screenshots/metricsreloaded-wmc.png)


## JaCoCo complexity（不是 MetricsReloaded WMC）

| package | JaCoCo complexity |
|---|---:|
| exception | 1 |
| service | 181 |
| view | 32 |
| model | 35 |
| app | 2 |
| rule | 32 |
| 合計 | 283 |

JaCoCo complexity 依編譯後的類別衡量；建構子、lambda、switch 的計算可能與 MetricsReloaded 不同。不可用 283 當作正式 WMC，也不可沿用先前版本的 PIT 分數。

## Swing 介面改版待驗收

上表為改版前的驗收證據。新版已用 JDK 25 編譯並通過既有 GUI JUnit 測試。正式度量請重新量測 `src/main/java` 的 MetricsReloaded `v(G)`，再執行全專案 JaCoCo 與 PMD 覆核。

## 待補 PIT 量測

在可執行 PIT 子程序的環境執行 `mvn pitest:mutationCoverage`，取得新版報告後填入 mutation score。
