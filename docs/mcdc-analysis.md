# MC/DC 與圈複雜度分析

資格條件 C = 年齡(A) ∧ 收入(I) ∧ DTI(D) ∧ 年資(E) ∧ 違約(F)。
MC/DC 案例（LoanDecisionMCDCTest）：基準 A=I=D=E=F=true → true；
逐一翻轉單一條件（年齡 19/66、收入 19999、DTI 0.51、年資 0、違約 2）→ false。
每條件均有獨立影響，滿足 MC/DC（6+1 案例）。

圈複雜度（McCabe，估算 = 決策點 + 1）：
| 方法 | 決策點 | 複雜度 |
|---|---|---|
| ScoringPolicy 各 points 方法 | 2–4 | 3–5 |
| ApplicationValidator.validate/validateApplicant | 8 / 9 | 9 / 10 |
| LoanEligibilityService.isEligible | 6（5 條件 + 年齡雙界） | 7 |
| LoanApprovalService.process | 5 | 6 |
| RepaymentService.monthlyPayment | 4 | 5 |
複雜度較高的方法以參數化/CSV 案例覆蓋各分支。

> 本文件為原版設計，擴充部分見 [expanded-requirements.md](expanded-requirements.md)。
