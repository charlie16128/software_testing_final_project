# 實作計畫（IMPLEMENTATION_PLAN）

依 `README.md` 規劃實作「貸款評分與審核系統」。所有規則為教學模擬，非真實銀行授信標準；不使用真實資料或外部 API；核心採命令列介面、不使用資料庫；金額一律 `BigDecimal`。

## 0. 前置條件與環境

- [x] Clone repo 至雲端電腦，確認分支 `main`、工作樹乾淨。
- [x] 雲端無預裝 Java/Maven：於 `~/workspace/.tools/` 安裝 Temurin JDK 25.0.5.1+2 與 Maven 3.9.11（repo 外，不提交）。
- [x] Maven 專案設定：Java 25、JUnit 5、jqwik、JaCoCo、PIT、PMD、Surefire；UTF-8。
- 驗收：`mvn -version` 顯示 Java 25；`mvn test` 可執行。

## 1. 規則定義（集中於 ScoringPolicy / LoanPolicy）

### 1.1 輸入驗證（ApplicationValidator）
- 申請人姓名不可空白；年齡 18–75；月收入 > 0；每月既有負債 ≥ 0；
  工作年資 ≥ 0；違約次數 ≥ 0；申請金額 > 0 且 ≤ 10,000,000；期數 1–360 個月。
- 任一不合法拋 `InvalidApplicationException`，訊息指出欄位。

### 1.2 負債收入比（DebtRatioCalculator）
- DTI = 每月既有負債 / 月收入，`BigDecimal` scale 4、`HALF_UP`。
- 收入 ≤ 0 或負債 < 0 拋例外。

### 1.3 信用評分（CreditScoringService，0–100）
| 項目 | 滿分 | 規則 |
|---|---|---|
| DTI | 30 | ≤0.20:30；≤0.35:24；≤0.50:16；≤0.65:8；其餘 0 |
| 月收入 | 20 | ≥100,000:20；≥60,000:16；≥40,000:12；≥25,000:8；≥15,000:4；其餘 0 |
| 工作年資 | 20 | ≥5:20；≥3:16；≥1:12；0:4 |
| 違約紀錄 | 20 | 0 次:20；1 次:8；≥2 次:0 |
| 年齡穩定度 | 10 | 25–55:10；20–24 或 56–65:6；其餘 0 |

### 1.4 資格檢查（LoanEligibilityService，MC/DC 複合條件）
同時滿足才具資格：年齡 20–65、月收入 ≥ 20,000、DTI ≤ 0.50、工作年資 ≥ 1、違約次數 ≤ 1。
另提供失敗原因清單供決策說明。

### 1.5 風險、額度、利率
- 風險等級（RiskLevel.fromScore）：≥80 LOW；65–79 MEDIUM；50–64 HIGH；<50 VERY_HIGH。
- 最大額度（LoanLimitService）：月收入 × 倍數（≥80:24；≥65:18；≥50:12；≥35:6；<35:0），上限 3,000,000，scale 2。
- 年利率（InterestRateService）：LOW 3.5%；MEDIUM 5.5%；HIGH 8.5%；VERY_HIGH 12%。

### 1.6 還款（RepaymentService）
- 月利率 = 年利率 / 12；每月本息 = P·r(1+r)^n / ((1+r)^n − 1)，`MathContext(20)` 計算，
  結果 scale 2 `HALF_UP`；利率 0 時為本金 / 期數。
- 總利息 = 每月本息 × 期數 − 本金（scale 2）。

### 1.7 審核流程與狀態（LoanApprovalService / ApplicationStatus）
1. 驗證輸入 → 計算 DTI → 信用評分 → 資格檢查。
2. 不具資格 → `REJECTED`（核准金額 0，原因為資格失敗項目）。
3. 具資格且分數 ≥ 65 → `APPROVED`，核准金額 = min(申請金額, 最大額度)。
4. 具資格且 50 ≤ 分數 < 65 → `MANUAL_REVIEW`，附建議金額/利率/月付。
5. 具資格但分數 < 50 → `REJECTED`（評分不足）。
- 狀態機：`SUBMITTED → APPROVED / REJECTED / MANUAL_REVIEW / CANCELLED`；
  `MANUAL_REVIEW → APPROVED / REJECTED / CANCELLED`；終態（APPROVED/REJECTED/CANCELLED）不可再轉換，
  非法轉換拋 `IllegalStateException`。已審核案件不可重複審核。

## 2. 實作步驟（依 README 架構）

- [x] 步驟 A：pom.xml 測試環境（JUnit 5、jqwik、JaCoCo、PIT、PMD）＋ GitHub Actions workflow。
- [x] 步驟 B：model（Applicant、LoanApplication、LoanDecision、RiskLevel、ApplicationStatus）、
      exception、rule（ScoringPolicy、LoanPolicy）。
- [x] 步驟 C：ApplicationValidator、DebtRatioCalculator、CreditScoringService ＋ 單元測試（EP/BVA）。
- [x] 步驟 D：LoanEligibilityService、LoanLimitService、InterestRateService、RepaymentService ＋ 單元測試。
- [x] 步驟 E：LoanApprovalService 整合流程、狀態轉換、CLI `app/Main`（示範三種情境）；
      移除 IntelliJ 範本 `org.charlie.Main`。
- [x] 步驟 F：整合測試、jqwik 屬性測試、MC/DC 白箱測試、CSV 資料（boundary/pairwise/decision-table）。
- [x] 步驟 G：docs/（requirements、test-plan、test-cases、decision-tables、mcdc-analysis、test-report）。
- [x] 步驟 H：品質分析與驗收（見 §3），結果寫入 docs/test-report.md。

## 3. 驗收條件

- `mvn test` 全數通過（單元＋整合＋屬性＋白箱，CSV 驅動案例含在內）。
- `mvn verify` 產生 JaCoCo 報告；行覆蓋率 ≥ 90%、分支覆蓋率 ≥ 80%（以報告數字為準）。
- `mvn org.pitest:pitest-maven:mutationCoverage` 可執行並產出報告，記錄 mutation score。
- `mvn pmd:check` 可執行；違規若有，記錄數量與處理方式（不為追求零違規寫無意義程式碼）。
- CLI 可執行並印出核准/人工審核/拒絕三種示範決策。
- 不 push、不開 PR、不改 GitHub 遠端；`target/` 不提交。

## 4. 測試技術對應（README 測試規劃）

| 技術 | 落點 |
|---|---|
| EP | ApplicationValidatorTest 合法/非法輸入分區 |
| BVA | boundary-cases.csv：年齡、收入、DTI、期數、金額門檻 ±1 |
| Pairwise | pairwise-cases.csv：收入×DTI×年資×違約組合 |
| Decision Table | decision-table.csv：資格×分數區間 → 決策 |
| State Transition | ApplicationStatus / LoanApprovalService 狀態轉換測試 |
| Statement/Branch/Condition | 各 service 單元測試 + JaCoCo |
| MC/DC | whitebox/LoanDecisionMCDCTest：資格五條件各自獨立影響 |
| McCabe | docs/mcdc-analysis.md 圈複雜度估算 |
| jqwik | property/LoanPropertyTest：評分 0–100、DTI 單調性、還款總額 ≥ 本金、額度上限 |
| JaCoCo / PIT / PMD | Maven plugin 報告 |

> 擴充版：請見 [expanded-requirements.md](docs/expanded-requirements.md)；本檔保留原版規則與開發歷史。
