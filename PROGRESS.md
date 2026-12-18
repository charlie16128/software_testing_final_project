# 軟體測試期末專題進度

最後更新：2026-12-18（台灣時間）
專題：貸款評分與審核系統（Java 25 + Maven + Swing GUI）
主要分支：`main`（已合併 `cty`，PR #1）

## 整體進度

約 75%（依開發、驗收及報告剩餘工作估算，非正式評分）。

| 階段 | 進度 |
|---|---:|
| 核心功能開發 | 100% |
| GUI 開發 | 100%（待實機目視驗證） |
| 自動化測試 | 100% |
| 程式碼度量及驗收 | 80% |
| 書面報告 | 40% |
| Canva 簡報 | 0% |
| 報告影片 | 0% |

## 評分要求驗收

| 項目 | 目前成果 | 狀態 |
|---|---|---|
| 有意義功能 > 5 | 原有九項核心功能，另加入貸款產品、還款、案件管理等功能 | 已達標 |
| Java based 應用程式 | Java 25、Swing GUI | 已完成 |
| 測試規劃與設計 | EP、BVA、Decision Table、Pairwise、State Transition、MC/DC、Property-based、Integration、Regression、GUI testing | 已完成 |
| JUnit 自動化測試 | 186 項全數通過，0 failures、0 errors | 已達標 |
| Branch Coverage ≥ 90% | 本地 JaCoCo 318/319 = 99.69%；Java 25 CI 通過 90% 門檻 | 已達標 |
| WMC > 200 | JaCoCo complexity 加總 283，非 GUI 部分 251；並非 MetricsReloaded 正式 WMC | 待正式量測 |
| Bug & Fix ≥ 10 | 已記錄 11 項缺陷及回歸測試，12 個回歸案例原版失敗、修正版通過 | 已完成 |
| PMD Code Review Report | CI 已成功產出 | 已完成 |
| JaCoCo 報告 | CI 已成功產出 | 已完成 |
| PIT Mutation Testing | 新版尚未重新量測；舊版 91% 不適用於新版 | 待完成 |
| 書面報告 | 已有需求、測試設計及技術文件 | 待整合 |
| 口頭報告影片 | 5–20 分鐘，每位組員均須露臉 | 未開始 |

## 已完成的工作

- [x] 保留原始貸款驗證、信用評分、DTI、資格、額度與審核功能。
- [x] 加入信貸、車貸、房貸產品規則。
- [x] 加入本息／本金平均攤還、還款明細、提前還款及逾期費用試算。
- [x] 加入人工複核、案件管理、搜尋、篩選、排序與統計。
- [x] 實作 Swing GUI 並完成 headless 操作測試。
- [x] 新增 25 組完整狀態轉換測試與 L9 Pairwise 組合驗證。
- [x] 完成 11 項缺陷修復與回歸測試紀錄。
- [x] Maven 加入全專案 Branch Coverage 90% 驗收門檻。
- [x] `cty` 合併至 `main`，合併後 GitHub Actions 成功。

## 剩餘工作

- [ ] 實機開啟 GUI 驗證操作及截取執行畫面。
- [ ] 使用 IntelliJ MetricsReloaded 量測 production code 的 McCabe WMC，確認總和 > 200，匯出或擷取正式報告。
- [ ] 重新執行 PIT 並更新新版 mutation score。
- [ ] 下載最新 JaCoCo、PMD、JUnit 報告，確認報告內容及數值。
- [ ] 整合書面報告：專題描述、功能、測試規劃與設計、執行畫面、測試成果及程式碼度量。
- [ ] 補上組員分工、任務及貢獻比例、參考資料、工具及 AI 使用比例、心得。
- [ ] 使用 Canva 製作簡報：簡約風格、圖文搭配、實際專案程式碼，重點放在測試設計、Bug & Fix 及驗收成果。
- [ ] 錄製 5–20 分鐘影片，每位組員露臉，建議子母畫面；提供雲端影片連結。
- [ ] 依指定格式打包 `組別ID-FPJ.zip`（專案及報告），不直接上傳 MP4。

## Dot 執行任務（待執行）

下一階段由使用者交辦 Dot（DOG）在可用的實際桌面環境執行以下驗收及截圖工作。本節是交接清單，**尚未完成，不代表已取得截圖或正式度量結果**。

1. [ ] 取得 GitHub `main` 最新程式碼，記錄 commit SHA，確認 JDK 25、Maven 與 IntelliJ 環境。
2. [ ] 執行 `mvn clean verify`（全部 JUnit 測試與 JaCoCo 門檻），截取測試成功及 JaCoCo 總覽畫面，記錄實際 Branch Coverage、Line Coverage。
3. [ ] 執行 `java -cp target/classes com.charlie.loan.view.LoanDesktop` 啟動 GUI；使用模擬資料驗證貸款申請（核准、拒絕、人工審核）、案件管理、兩種攤還方式、提前還款、逾期試算，截取實際操作畫面。
4. [ ] 在 IntelliJ 使用 MetricsReloaded 分析 `src/main/java`，確認 McCabe v(G) 加總 WMC > 200；截取度量設定及正式結果，記錄數字。若無法執行，回報原因，不得用 JaCoCo complexity 冒充。
5. [ ] 執行 `mvn pmd:pmd pmd:check`（靜態分析），截取 PMD 報告；記錄實際違規數。
6. [ ] 執行 `mvn pitest:mutationCoverage`（變異測試），截取新版 PIT 報告，記錄 mutation score。
7. [ ] 將實際截圖上傳至 `main` 分支的 `docs/screenshots/`，建議命名為 `gui-approval.png`、`gui-rejection.png`、`gui-review.png`、`gui-repayment.png`、`gui-settlement.png`、`junit.png`、`jacoco.png`、`metricsreloaded.png`、`pmd.png`、`pit.png`（其他畫面可依功能命名）。
8. [ ] 更新本文件與 `docs/test-report.md`、`docs/metrics-report.md`，附上實際數據、截圖相對連結、測試環境及執行日期；只有實際完成並有證據的項目才能勾選。

注意：使用模擬資料，不包含真實個資；避免上傳整個 `target/` 或本機憑證。若遇到測試失敗、度量未達標或工具缺失，先記錄並回報，不竄改成果。此階段不製作 Canva 簡報，不錄製影片，也不任意修改業務程式碼。

## 已知限制

- 案件紀錄為記憶體儲存，關閉程式後清除。
- 未實作永久儲存與退件補件流程；非作業明定必要項目。
- 正式 MetricsReloaded WMC 尚未驗證，不可將 JaCoCo complexity 當作正式 WMC。
- 本系統為教學模擬，非真實授信或金融服務。

## 相關資源

- [README](README.md)
- [擴充版需求與測試設計](docs/expanded-requirements.md)
- [測試報告](docs/test-report.md)
- [Bug & Fix 紀錄](docs/bug-fix-report.md)
- [度量報告](docs/metrics-report.md)
- [main 分支 CI 執行結果與報告下載](https://github.com/charlie16128/software_testing_final_project/actions/runs/50256528488)

## 更新紀錄

- 2026-12-17：完成 GUI、功能擴充、186 項測試、缺陷修復及 CI 報告設定，推送至 cty。
- 2026-12-18：確認 cty 已合併至 main，main CI 成功，建立本進度追蹤文件。

- 2026-12-18：新增 Dot 實機驗收、截圖、報告上傳與進度回填的交接任務；整體進度維持約 75%，等待實際執行。
