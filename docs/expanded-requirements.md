# 擴充版需求與測試設計

全系統是教學模擬，非金融機構規則。不使用真實客戶資料。

| 功能 | 規則／測試重點 | 測試位置 |
|---|---|---|
| 產品選擇 | 信貸 1–84 期、車貸 12–84 期、房貸 12–360 期；房／車貸須正擔保品價值；擔保比例 75%/80%；最低信用分 65/55/50 | ExpandedServicesTest、ProductPairwiseTest |
| 分期明細 | 本息平均、平均本金；每期本金、利息、月付、餘額；最後一期結清；金額兩位小數 | ExpandedServicesTest |
| 提前清償 | 部分／全額；已還 <12 期收 2%、12–23 期 1%、≥24 期 0%；不得超過剩餘本金 | ExpandedServicesTest |
| 逾期試算 | 0 日準時、1–3 日寬限、4–30 日逾期、31 日以上嚴重；寬限後每日 0.05%，上限應繳 10% | ExpandedServicesTest |
| 人工複核 | 僅 MANUAL_REVIEW 可人工核准／拒絕，必須寫原因；拒絕／取消清空核准與還款金額 | ExpandedServicesTest、StateMatrixTest |
| 案件管理 | 本次執行中的申請紀錄、姓名與狀態篩選、表格排序、統計件數與總核准額 | ExpandedServicesTest、LoanPanelTest |
| GUI | 輸入、送審、人工複核、查詢、還款及提前／逾期試算；顯示錯誤而不使 UI 崩潰 | LoanPanelTest（EDT headless） |

原版 9 項功能保留；GUI 產品審核使用 ProductLoanService，原 CLI 使用原 LoanApprovalService。

## 測試方法
- EP/BVA：金額、期數、分數、利率、抵押品、提前還款及逾期門檻。
- Decision Table：產品資格與分數，人工審核及收費規則。
- Pairwise：ProductPairwiseTest 使用 L9 直交表，4 個因子各 3 levels；檢驗所有 6 對因子，每對 9 組均覆蓋；獨立預期金額與利率。
- State Transition：StateMatrixTest 逐一測試全部 5×5 共 25 個轉換，合法與非法均檢查狀態。
- MC/DC：既有 LoanDecisionMCDCTest 驗證資格判斷五個條件獨立影響；年齡上下界分別測試。
- Property-based：既有 jqwik 五個屬性，每個通常 1000 次生成。
- Regression：OriginalDefectsTest 比較原版與修正後。
- GUI：LoanPanelTest 在 Swing EDT 建立面板並點擊實際按鈕、輸入合法／非法資料、檢查輸出及清單；頂層視窗需實機目視。
- Branch Coverage：Maven verify 啟用 JaCoCo 0.90 全專案門檻，不排除 GUI。
- PMD：mvn pmd:pmd pmd:check；報告可用 target/site/pmd.html、target/pmd.xml。
- PIT：mvn pitest:mutationCoverage；舊版 91% 記錄不代表新版結果，需重新量測。

限制：案件紀錄僅記憶體，關閉後清除；無資料庫、帳號權限或真實放款，亦未實作退件補件流程。
