# 缺陷修復及回歸測試紀錄

比較基準：cty 原始匯入 commit `24dc13e3ff42750725c3197a049735672651fae5`。
方法：以同一份 `OriginalDefectsTest.java` 對原始與修改後的 production code 執行。不注入人工錯誤、不使用 PIT 的 mutants 充當 Bug。
本表 B03–B11 包含公開 API 的防禦性契約修正；這些契約在擴充版需求中明確規定。B03/B06/B09 是不同入口的空值處理，不代表三種不同的 JVM 例外類型。

| ID | 重現輸入 | 原版結果（實際） | 修正及預期結果 | 回歸測試 |
|---|---|---|---|---|
| B01 | 優良申請人、0.01 元、360 期 | 審核拋 InvalidApplicationException（月付捨入為零） | 審核改回傳 REJECTED、理由及零金額 | B01_tinyLoanReturnsRejectionNotException |
| B02 | 100.005 元 | 接受、捨入可能超過要求金額 | 驗證金額最多兩位小數，拒絕輸入 | B02_fractionalCentMustNotRoundAboveRequested |
| B03 | score(null) | NullPointerException | 驗證申請人，回傳領域例外 | B03_nullScoreApplicantDomainException |
| B04 | score(validApplicant, -0.1) | 接受負 DTI，獲得高分 | 拒絕負 DTI | B04_negativeDtiCannotEarnExcellentScore |
| B05 | isEligible(validApplicant, -0.1) | 接受負 DTI | 資格檢查拒絕非法 DTI | B05_negativeDtiCannotQualify |
| B06 | failureReasons(null, 0.2) | NullPointerException | 共用申請人驗證，拋領域例外 | B06_nullApplicantInFailureReasons |
| B07 | RiskLevel.fromScore(101) | 回傳 LOW | 拒絕超過 100 分 | B07_scoreAbove100CannotMapToLowRisk |
| B08 | maxLimit(50000, -1) | 接受負分 | 共用評分範圍驗證 | B08_negativeScoreCannotComputeLimit |
| B09 | annualRate(null) | NullPointerException | 明確拒絕空風險等級 | B09_nullRiskDomainException |
| B10 | SUBMITTED.canTransitionTo(null) | NullPointerException | 合法性查詢回傳 false | B10_nullTransitionIsNotLegal |
| B11 | monthlyPayment(100000, 0.035, 361) | 接受超過全系統期數上限 | 期數須為 1–360 | B11_repaymentTermBeyond360 |

另有 nullNameAndDti 組合回歸測試，確認姓名與 DTI null 的分支。

實測（JRE 21 + Eclipse ECJ 21 編譯 + JUnit Platform 1.13.4）：原版 12/12 失敗，修改後 12/12 通過。原始測試類別保留於 regression 目錄，可用 Maven 重現：
`mvn -Dtest=OriginalDefectsTest test`。完整 Java 25 測試由 GitHub Actions 執行。

重現原版：在獨立工作樹 checkout 上述 commit，複製最新版 regression/OriginalDefectsTest.java 到相同測試路徑，再執行上述 Maven 指令。預期失敗；勿覆寫 main。
