# 決策表（LoanApprovalService）

| 具資格 | 分數 ≥ 65 | 50 ≤ 分數 < 65 | 決策 |
|---|---|---|---|
| 否 | – | – | REJECTED |
| 是 | 是 | – | APPROVED（金額 = min(申請, 上限)） |
| 是 | 否 | 是 | MANUAL_REVIEW |
| 是 | 否 | 否 | REJECTED |

對應資料：src/test/resources/decision-table.csv（10 筆，含每個資格條件單獨失敗）。

> 本文件為原版設計，擴充部分見 [expanded-requirements.md](expanded-requirements.md)。
