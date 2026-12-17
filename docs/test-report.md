# 擴充版測試成果

基準版本：cty 原始匯入 commit 24dc13e；原始 GitHub Actions 103 tests pass。
修正回歸：同一份 OriginalDefectsTest 在原版 12 失敗、修改版全數通過，見 bug-fix-report.md。

本地測試使用 JRE 21 / ECJ 21、JUnit Platform 1.13.4、jqwik 1.9.2、JaCoCo 0.8.13，因本地未安裝 JDK 25 與 Maven；Java 25 的 Maven verify 以 GitHub Actions 為準。

本地完整測試：186/186 通過（0 失敗、0 跳過）；branch 318/319（99.69%）、line 541/568（95.25%）、complexity 283。包含 25 組全狀態轉換與 10 組 Pairwise 驗證；Java 25 最終結果見 CI。
   
PMD 與 PIT 舊報告數字不沿用；CI 產生 PMD 報告。MetricsReloaded 需要在 IntelliJ 實際執行，詳見 metrics-report.md。
