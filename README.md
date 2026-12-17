# 貸款評分與審核系統（Loan Scoring and Approval System）

Java 軟體測試期末專案。已依 IMPLEMENTATION_PLAN.md 實作完成（見 docs/test-report.md）。

## 專案目標
以自訂模擬貸款規則展示黑箱與白箱測試，不使用真實銀行資料或外部 API。

## 開發工具
**Java 25（LTS）**、Maven、JUnit 5、JaCoCo、PIT、jqwik、PMD、GitHub Actions。

本專案以 **JDK 25** 為開發、編譯與測試基準。IntelliJ Project SDK、執行 Maven 的 JDK，以及後續的 GitHub Actions 都使用 JDK 25；新增測試外掛時，請選擇支援 Java 25 的版本。

## 預計專案架構

```text
software_testing/
├── pom.xml
├── README.md
├── .gitignore
├── .github/workflows/tests.yml
├── docs/
│   ├── requirements.md
│   ├── test-plan.md
│   ├── test-cases.md
│   ├── decision-tables.md
│   ├── mcdc-analysis.md
│   └── test-report.md
├── src/
│   ├── main/java/com/charlie/loan/
│   │   ├── app/Main.java
│   │   ├── model/
│   │   │   ├── Applicant.java
│   │   │   ├── LoanApplication.java
│   │   │   ├── LoanDecision.java
│   │   │   ├── RiskLevel.java
│   │   │   └── ApplicationStatus.java
│   │   ├── service/
│   │   │   ├── ApplicationValidator.java
│   │   │   ├── DebtRatioCalculator.java
│   │   │   ├── CreditScoringService.java
│   │   │   ├── LoanEligibilityService.java
│   │   │   ├── LoanApprovalService.java
│   │   │   ├── LoanLimitService.java
│   │   │   ├── InterestRateService.java
│   │   │   └── RepaymentService.java
│   │   ├── rule/
│   │   │   ├── ScoringPolicy.java
│   │   │   └── LoanPolicy.java
│   │   └── exception/InvalidApplicationException.java
│   └── test/
│       ├── java/com/charlie/loan/
│       │   ├── unit/
│       │   │   ├── ApplicationValidatorTest.java
│       │   │   ├── DebtRatioCalculatorTest.java
│       │   │   ├── CreditScoringServiceTest.java
│       │   │   ├── LoanEligibilityServiceTest.java
│       │   │   ├── LoanApprovalServiceTest.java
│       │   │   ├── LoanLimitServiceTest.java
│       │   │   ├── InterestRateServiceTest.java
│       │   │   └── RepaymentServiceTest.java
│       │   ├── integration/LoanProcessIntegrationTest.java
│       │   ├── property/LoanPropertyTest.java
│       │   └── whitebox/LoanDecisionMCDCTest.java
│       └── resources/
│           ├── boundary-cases.csv
│           ├── pairwise-cases.csv
│           └── decision-table.csv
└── target/ (Maven 自動產生，不提交)
```

## 模組職責

| 模組 | 職責 |
|---|---|
| Applicant / LoanApplication | 保存模擬申請資料 |
| ApplicationValidator | 驗證輸入合法性 |
| DebtRatioCalculator | 計算負債收入比 DTI |
| CreditScoringService | 計算 0–100 分信用評分 |
| LoanEligibilityService | 檢查必要資格 |
| LoanLimitService | 計算最大貸款額度 |
| InterestRateService | 根據風險等級決定利率 |
| RepaymentService | 計算每月本息及總利息 |
| LoanApprovalService | 整合審核流程 |
| ApplicationStatus | 管理申請、核准、拒絕、人工審核及取消狀態 |
| ScoringPolicy / LoanPolicy | 集中管理評分及貸款規則 |

## 測試規劃

| 技術 | 測試內容 |
|---|---|
| EP | 合法與非法輸入 |
| BVA | 收入、信用分數、額度門檻 |
| Pairwise | 多項申請條件組合 |
| Decision Table | 貸款審核規則 |
| State Transition | 申請與審核狀態 |
| Statement / Branch / Condition Coverage | 計算及判斷邏輯 |
| MC/DC | 複合資格條件的獨立影響 |
| McCabe | 圈複雜度分析 |
| jqwik | 評分範圍、還款公式及不變條件 |
| JaCoCo | 行與分支覆蓋率報告 |
| PIT | 變異測試 |
| PMD | 靜態分析 |

單元測試、整合測試、屬性測試及白箱測試分開管理；CSV 測試資料放在 test/resources。JaCoCo、PIT、PMD 由 Maven 管理。

## 開發順序

- [x] 建立 Maven 專案與測試環境
- [x] 完成資料驗證、負債比與信用評分
- [x] 完成額度、利率及還款計算
- [x] 完成貸款審核及狀態管理
- [x] 完成整合測試與品質分析
- [x] 整理期末報告與測試成果

## 開發原則

- 計算、判斷與流程控制分離。
- 每個主要功能均須有對應測試及明確預期結果。
- 金額使用 BigDecimal，明確定義捨入規則。
- 測試必須可重現，不依賴外部服務。
- 核心版本先採命令列介面，不使用資料庫；JavaFX 為選用擴充。
- 所有貸款規則均為教學模擬，非真實銀行授信標準。
- 不為追求覆蓋率而新增無意義的程式碼。

實作完成：99 個測試全數通過，JaCoCo 行覆蓋率 95.7%、分支 99.4%，PIT mutation score 91%，PMD 0 violations。
