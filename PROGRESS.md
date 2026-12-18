# 軟體測試期末專題進度

最後更新：2026-12-18（台灣時間）
專題：貸款評分與審核系統（Java 25 + Maven + Swing GUI）
主要分支：`main`（已合併 `cty`，PR #1）

## 整體進度

約 75%（依開發、驗收及報告剩餘工作估算，非正式評分）。

| 階段 | 進度 |
|---|---:|
| 核心功能開發 | 100% |
| GUI 開發 | 100%（雲端虛擬顯示實際操作已驗證） |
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
| Branch Coverage ≥ 90% | Java 25 本次實測 318/319（99.69%）；行涵蓋率 538/559（96.24%） | 已達標 |
| WMC > 200 | JaCoCo complexity 加總 283，非 GUI 部分 251；並非 MetricsReloaded 正式 WMC | 待正式量測 |
| Bug & Fix ≥ 10 | 已記錄 11 項缺陷及回歸測試，12 個回歸案例原版失敗、修正版通過 | 已完成 |
| PMD Code Review Report | Java 25 本次實測 0 項違規 | 已完成 |
| JaCoCo 報告 | CI 已成功產出 | 已完成 |
| PIT Mutation Testing | Java 25 已嘗試；執行環境拒絕 Unix domain socket，沒有新版分數 | 待完成 |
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

- [x] Java 25 雲端虛擬顯示實際開啟 GUI、操作並截圖。
- [ ] 使用 IntelliJ MetricsReloaded 量測 production code 的 McCabe WMC，確認總和 > 200，匯出或擷取正式報告。
- [ ] 重新執行 PIT 並更新新版 mutation score。
- [x] 重跑並核對 JaCoCo、PMD、JUnit 報告，見 [測試報告](docs/test-report.md)。
- [ ] 整合書面報告：專題描述、功能、測試規劃與設計、執行畫面、測試成果及程式碼度量。
- [ ] 補上組員分工、任務及貢獻比例、參考資料、工具及 AI 使用比例、心得。
- [ ] 使用 Canva 製作簡報：簡約風格、圖文搭配、實際專案程式碼，重點放在測試設計、Bug & Fix 及驗收成果。
- [ ] 錄製 5–20 分鐘影片，每位組員露臉，建議子母畫面；提供雲端影片連結。
- [ ] 依指定格式打包 `組別ID-FPJ.zip`（專案及報告），不直接上傳 MP4。

## Dot 執行任務（2026-12-18 驗收紀錄）

受測 `main`：[`280a718`](https://github.com/charlie16128/software_testing_final_project/commit/280a718494609bc034906b209a6f5af177d57220)。環境：Linux 雲端桌面（Xvfb）、Azul Zulu OpenJDK 25.0.5.1、Maven 3.9.11。

1. [x] 取得當時最新 `main`，記錄 SHA 並確認 JDK、Maven 及 IntelliJ 環境可用性。IntelliJ 已下載，不等於成功啟動，見第 4 項。
2. [x] `mvn clean verify` 通過：186 項測試全過；分支 318/319（99.69%）、行 538/559（96.24%）。[JUnit](docs/screenshots/junit.png) · [JaCoCo](docs/screenshots/jacoco.png)
3. [x] 啟動 Swing GUI，驗證核准、拒絕、人工審核、案件查詢與人工核准、兩種攤還、提前還款、逾期試算。[全部操作與截圖](docs/test-report.md#swing-視窗實測)
4. [ ] IntelliJ 2025.3.1.1 啟動時建立 Unix domain socket 遭環境拒絕，未取得 MetricsReloaded 的正式 WMC。[錯誤畫面](docs/screenshots/metricsreloaded-blocked.png)
5. [x] `mvn pmd:pmd pmd:check` 通過：PMD 7.17.0，0 項違規。[PMD 報告](docs/screenshots/pmd.png)
6. [ ] `mvn pitest:mutationCoverage` 已嘗試；PIT 1.31.0 建立子程序通訊所需 Unix domain socket 時遭環境拒絕，無新版 mutation score。[錯誤畫面](docs/screenshots/pit-blocked.png)
7. [x] 上傳本次實際取得的 GUI、測試、度量與失敗證據至 [截圖資料夾](docs/screenshots/)。未將失敗畫面當成正式結果。
8. [x] 回填本頁、[測試報告](docs/test-report.md) 與 [度量報告](docs/metrics-report.md)，未完成項目仍保留未勾選。

本次未修改業務程式碼、未製作簡報或影片，也未上傳整個 `target/`、憑證或真實個資。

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

- 2026-12-18：完成 Dot 的 Java 25 測試、PMD、Swing 操作與文件回填；PIT、正式 WMC 因環境受阻，仍待補驗。
