# 程式碼度量

受測版本：`main` `280a718`。2026-12-18（台灣時間），Linux 雲端桌面，Azul Zulu OpenJDK 25.0.5.1、Maven 3.9.11。

| 指標 | Java 25 實測 | 證據 |
|---|---|---|
| 分支涵蓋率 | 318/319（99.69%），通過 90% 門檻 | [JaCoCo 總覽](screenshots/jacoco.png) |
| 行涵蓋率 | 538/559（96.24%） | [JaCoCo 總覽](screenshots/jacoco.png) |
| PMD | PMD 7.17.0，專案預設規則 0 項違規 | [PMD 報告](screenshots/pmd.png) |
| PIT mutation score | 未取得。PIT 1.31.0 嘗試建立 Unix domain socket 時收到 `Operation not permitted`，未產生可用報告 | [PIT 執行錯誤](screenshots/pit-blocked.png) |
| MetricsReloaded McCabe WMC | 未取得。已取得 IntelliJ IDEA 2025.3.1.1 與 MetricsReloaded 1.12；IDE 在初始化目錄鎖時因 Unix domain socket 遭拒而無法啟動。因此 **WMC > 200 尚未正式驗證** | [IntelliJ 啟動錯誤](screenshots/metricsreloaded-blocked.png) |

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

## 待補正式量測

1. 在可正常啟動的 IntelliJ IDEA 開啟專案，Project SDK 選 JDK 25。用 MetricsReloaded 只分析 `src/main/java`，以各方法 McCabe v(G) 為權重逐類別加總 WMC，附度量設定及結果截圖。
2. 在可執行 PIT 子程序的環境執行 `mvn pitest:mutationCoverage`，取得新版報告後填入 mutation score。
