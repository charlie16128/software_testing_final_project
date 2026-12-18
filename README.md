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

## 程式執行流程與對應測試

**填寫申請資料 → 送出並驗證 → 計算分數與資格 → 顯示審核結果 → 管理案件 → 還款試算**

| 步驟 | 使用者操作與程式行為 | 對應的測試方法 |
|---|---|---|
| **1. 填寫申請資料** | 選擇信貸、車貸或房貸，填寫年齡、收入、負債、申請金額及期數。車貸與房貸另需填寫擔保品價值。 | **等價分割**，從有效與無效的輸入類別選代表值，例如正數金額、零和負數金額。 |
| **2. 送出並驗證** | 按「送出審核」，系統檢查欄位、金額精度和產品期數，並在右側顯示輸入錯誤。 | **邊界值分析**。以信貸上限 84 期為例，其他欄位有效時，83 及 84 期應通過期數驗證，85 期應被拒絕。 |
| **3. 計算分數與資格** | 系統計算負債收入比（DTI）與信用分數，再依資格與產品規則計算利率和額度。 | **MC/DC** 固定其他條件，只改一項（例如年齡），檢查它能否獨立影響資格判定。**Pairwise** 驗證產品、收入、期數和擔保品的兩兩組合。 |
| **4. 顯示審核結果** | 右側顯示核准、拒絕或待人工審核，並列出分數、金額和理由。 | **決策表測試**比對不同條件組合的預期狀態。**GUI 測試**觸發送出操作，檢查畫面顯示的結果。 |
| **5. 管理案件** | 搜尋或篩選案件，點選待審案件後可進行人工複核。 | **狀態轉換測試**。例如「待人工審核 → 核准」合法，「核准 → 已送出」不合法。 |
| **6. 還款試算** | 選擇本息平均或本金平均，查看逐期明細，也可試算提前還款和逾期費用。 | **單元測試**比對月付、利息及餘額。**邊界值測試**檢查費用規則。**回歸測試**確認曾被接受的 361 期輸入已被還款服務拒絕。 |

**GUI 示範**。用預填信貸資料送出申請，月收入 80,000 元、月負債 10,000 元，預期 DTI 為 12.50%，結果為核准。保留其他欄位，只將月負債改成 50,000 元再送出，預期 DTI 升至 62.50%，超過 50% 的資格上限，結果為拒絕。逐一比對右側的 DTI、審核狀態及理由。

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
