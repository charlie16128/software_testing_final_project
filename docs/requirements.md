# 需求規格

貸款評分與審核系統。貸款規則由專案定義，無需外部 API 或真實客戶資料。

## 功能需求
1. 輸入驗證：姓名非空白、年齡 18–75、月收入 > 0、負債 ≥ 0、年資 ≥ 0、違約 ≥ 0、
   申請金額 (0, 10,000,000]、期數 1–360。
2. DTI = 每月負債 / 月收入（scale 4, HALF_UP）。
3. 信用評分 0–100：DTI 30、收入 20、年資 20、違約 20、年齡 10（細則見 IMPLEMENTATION_PLAN.md）。
4. 資格：年齡 20–65、收入 ≥ 20,000、DTI ≤ 0.50、年資 ≥ 1、違約 ≤ 1。
5. 風險/利率：LOW 3.5%、MEDIUM 5.5%、HIGH 8.5%、VERY_HIGH 12%。
6. 最大額度：收入 × 評分倍數（24/18/12/6/0），上限 3,000,000。
7. 每月本息攤還與總利息，金額 BigDecimal scale 2 HALF_UP。
8. 決策：不具資格或分數 < 50 拒絕；50–64 人工審核；≥ 65 核准（金額取申請與上限較小者）。
9. 狀態機：SUBMITTED → APPROVED/REJECTED/MANUAL_REVIEW/CANCELLED；
   MANUAL_REVIEW → APPROVED/REJECTED/CANCELLED；終態不可轉換。
10. CLI 示範三種決策情境；不使用資料庫。

> 本文件為原版設計，擴充部分見 [expanded-requirements.md](expanded-requirements.md)。
