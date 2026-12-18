# 擴充版測試成果

## Java 25 驗收（2026-12-18，台灣時間）

- 受測版本：`main` [`280a718`](https://github.com/charlie16128/software_testing_final_project/commit/280a718494609bc034906b209a6f5af177d57220)。
- 環境：Linux 雲端桌面、Azul Zulu OpenJDK 25.0.5.1、Apache Maven 3.9.11；Swing GUI 以 Xvfb 虛擬顯示實際啟動並操作。截圖僅使用模擬資料。

| 項目 | 實測結果 | 證據 |
|---|---|---|
| JUnit / jqwik | 186 項通過；0 失敗、0 錯誤、0 跳過，Maven BUILD SUCCESS | [Maven 測試摘要與建置結果](screenshots/junit.png) |
| JaCoCo 0.8.13 | 分支 318/319（99.69%），通過 90% 門檻；行 538/559（96.24%） | [JaCoCo 總覽](screenshots/jacoco.png) |
| PMD 7.17.0（Maven 外掛 3.28.0） | 專案設定的預設規則集回報 0 項違規；建置成功 | [PMD 報告](screenshots/pmd.png) |
| PIT 1.31.0 | 未完成；子程序使用的 Unix domain socket 遭平台拒絕，未產生新版 mutation score | [執行錯誤截圖](screenshots/pit-blocked.png) |
| IntelliJ MetricsReloaded | 該次雲端未完成。後續於本機正式量測改版前的 v(G) 加總為 240，已達標 | [啟動錯誤截圖](screenshots/metricsreloaded-blocked.png) |

JaCoCo 圖表以整數顯示分支覆蓋率；上述小數百分比依本次 `jacoco.xml` 的分子、分母換算。先前 Java 21／ECJ 的行涵蓋率（541/568）屬不同編譯環境，不與本次 Java 25／javac 混用。

## Swing 視窗實測

| 情境 | 實際結果 | 截圖 |
|---|---|---|
| 信貸核准 | 月收入 80,000、月負債 10,000、申請 500,000／36 期；`APPROVED`，信用分數 96，DTI 12.50%，年利率 3.5%，月付 14,651.04 | [核准](screenshots/gui-approval.png) |
| 信貸拒絕 | 月收入 80,000、月負債 50,000；DTI 62.50% 高於此產品的 50% 上限，`REJECTED` | [拒絕](screenshots/gui-rejection.png) |
| 人工審核與案件管理 | 案件 #3 為 `MANUAL_REVIEW`；操作人工核准後成為 `APPROVED`，按姓名與核准狀態篩選後只剩 #3 | [待人工審核](screenshots/gui-review.png)、[人工核准](screenshots/gui-case-management.png)、[案件篩選](screenshots/gui-case-filter.png) |
| 本息平均攤還 | 本金 100,000、年利率 3.5%、6 期；總利息 1,023.32，最後一期餘額 0 | [本息平均](screenshots/gui-repayment.png) |
| 本金平均攤還 | 相同本金、利率與期數；總利息 1,020.83，最後一期餘額 0 | [本金平均](screenshots/gui-repayment-equal-principal.png) |
| 提前還款 | 剩餘本金 100,000，提前還 20,000；手續費 400.00，剩餘本金 80,000.00 | [提前還款](screenshots/gui-settlement.png) |
| 逾期試算 | 本期應繳 10,000、逾期 10 天；逾期費 35.00，合計 10,035.00 | [逾期](screenshots/gui-overdue.png) |

執行順序：`mvn clean verify` 執行測試並檢查覆蓋率；以 `com.charlie.loan.view.LoanDesktop` 啟動 Swing；`mvn pmd:pmd pmd:check` 產生並檢查靜態分析報告；`mvn pitest:mutationCoverage` 嘗試產生變異測試報告。先前缺陷回歸和原版比較見 [Bug & Fix 紀錄](bug-fix-report.md)；正式 WMC 的狀態見 [程式碼度量](metrics-report.md)。


## Swing 介面改版驗證

JDK 25 編譯通過，既有 `LoanPanelTest.guiActionsOnEventThread` 通過。本節畫面以 Swing 元件實際處理輸入、執行按鈕事件後繪製，保留原版驗收圖供追溯。

| 分頁 | 操作及畫面 |
|---|---|
| 貸款申請 | [核准與摘要](screenshots/gui-v2-approval.png)、[DTI 超標拒絕](screenshots/gui-v2-rejection.png)、[待人工審核](screenshots/gui-v2-review.png) |
| 案件管理 | [點選案件帶入編號後人工核准](screenshots/gui-v2-case-management.png) |
| 還款明細 | [本息平均](screenshots/gui-v2-repayment.png)、[本金平均](screenshots/gui-v2-repayment-equal-principal.png) |
| 提前還款與逾期 | [提前還款試算](screenshots/gui-v2-settlement.png)、[逾期費用](screenshots/gui-v2-overdue.png) |
