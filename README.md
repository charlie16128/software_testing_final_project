# 貸款評分與審核系統（Loan Scoring and Approval System）

使用 Java 與 Swing 實作的貸款審核、案件管理與還款試算桌面系統。貸款規則由專案定義，案件僅保存在本次執行期間。

## 執行

環境：**JDK 25、Maven**。GUI 使用 JDK 內建 Swing（不需下載 JavaFX），保留原 CLI。

```bash
mvn clean verify
java -cp target/classes com.charlie.loan.view.LoanDesktop
```

第一行執行全部 JUnit/jqwik 測試、產生 JaCoCo 報告並要求整體 branch coverage ≥ 90%；第二行啟動桌面 GUI。
IntelliJ 可直接執行 `LoanDesktop.main`。原示範程式：`java -cp target/classes com.charlie.loan.app.Main`。

## 功能
- 申請資料驗證、負債收入比、信用評分、貸款資格、貸款額度、風險與利率、自動審核、狀態管理。
- 信貸／車貸／房貸產品規則、兩種還款方式、還款明細、提前還款、逾期試算。
- 人工複核、案件清單（本次執行中）、搜尋／篩選／排序、案件統計。
- Swing GUI 提供貸款申請、案件管理、還款明細及提前還款與逾期四個分頁。操作結果在右側顯示，可在案件清單選列帶入編號，還款明細以表格呈現。

## 測試
```bash
mvn test
mvn clean verify
mvn pmd:pmd pmd:check
mvn pitest:mutationCoverage
mvn -Dtest=OriginalDefectsTest test
```
依序：執行自動化測試、覆蓋率與門檻、靜態分析、變異測試、缺陷回歸。
JaCoCo: `target/site/jacoco/index.html`；PMD: `target/site/pmd.html`；JUnit: `target/surefire-reports/`。
GitHub Actions 自動執行前述 verify 與 PMD 並上傳 quality-reports artifact。

- [擴充版需求與測試設計](docs/expanded-requirements.md)
- [測試成果](docs/test-report.md)
- [Bug & Fix 紀錄](docs/bug-fix-report.md)
- [程式碼度量與 MetricsReloaded 驗收](docs/metrics-report.md)
- [原版規則](IMPLEMENTATION_PLAN.md)

GUI 只是介面，業務邏輯集中於 service/model/rule；測試包含 EP、BVA、Pairwise、決策表、狀態轉換、MC/DC、jqwik、整合與回歸、Swing EDT 互動。
