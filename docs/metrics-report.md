# 程式碼度量

目前使用 JaCoCo complexity 估算 v(G) 加總；JaCoCo 與 MetricsReloaded 對建構子、lambda、switch 等的處理可能不同，**不可把此值冒充 MetricsReloaded 的正式 WMC**。

| package | JaCoCo complexity |
|---|---:|
| exception | 1 |
| service | 181 |
| view | 32 |
| model | 35 |
| app | 2 |
| rule | 32 |
| total | 283 |

在本地 JRE 21 / ECJ 21 的試跑中，純非 GUI package 的加總亦為 251；正式 Java 25/Javac 數值以 CI artifact 為準。

## 繳交前正式量測
1. IntelliJ IDEA 開啟 Maven 專案，Project SDK = 25。
2. 安裝 MetricsReloaded，選擇專案 production source（src/main/java）。
3. 執行 MetricsReloaded 的 complexity / Weighted Methods per Class 分析；以 McCabe v(G) 作為權重，逐 class 加總 WMC（不要使用單純 method count，也不要把測試碼加進去湊數）。
4. 匯出或擷取完整報告，確認總和嚴格大於 200。若工具版本或度量設定不同，附上設定及報表。
   
本環境沒有 IntelliJ/MetricsReloaded，正式報告尚未產生。
