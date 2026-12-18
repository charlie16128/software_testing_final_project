# 測試案例摘要

- ApplicationValidatorTest：合法案例、boundary-cases.csv 17 筆邊界、null/空白。
- DebtRatioCalculatorTest：DTI 計算與捨入、非法輸入。
- CreditScoringServiceTest：96/50/100/4 分案例、pairwise-cases.csv 10 筆組合。
- LoanEligibilityServiceTest：全條件、邊界值、五項失敗原因。
- LoanLimitServiceTest：各評分區間倍數與 3,000,000 上限。
- InterestRateServiceTest：評分→風險→利率邊界（80/79、65/64、50/49）。
- RepaymentServiceTest：已知月付/總利息（含 0 利率）、非法輸入。
- LoanApprovalServiceTest：核准、額度上限、人工審核、兩種拒絕、
  decision-table.csv 10 筆、狀態轉換與重複審核。
- LoanProcessIntegrationTest：完整流程一致性、非法輸入不改狀態、人工審核後核准。
- LoanPropertyTest（jqwik）：評分範圍、負債單調性、DTI 非負/單調、額度上限、還款總額。
- LoanDecisionMCDCTest：資格五條件 MC/DC。

> 本文件為原版設計，擴充部分見 [expanded-requirements.md](expanded-requirements.md)。
