# 測試計畫

| 層級 | 位置 | 技術 |
|---|---|---|
| 單元 | src/test/java/com/charlie/loan/unit | EP、BVA、Pairwise、Decision Table、State Transition |
| 整合 | .../integration | 端到端審核流程 |
| 屬性 | .../property | jqwik 不變條件 |
| 白箱 | .../whitebox | MC/DC、條件覆蓋 |
| 品質 | Maven | JaCoCo 覆蓋率、PIT 變異、PMD 靜態分析 |

執行：`mvn test`（全部測試）、`mvn verify`（含 JaCoCo 報告）、
`mvn org.pitest:pitest-maven:mutationCoverage`、`mvn pmd:check`。
測試可重現、不依賴外部服務；CSV 資料在 src/test/resources。

> 本文件為原版設計，擴充部分見 [expanded-requirements.md](expanded-requirements.md)。
