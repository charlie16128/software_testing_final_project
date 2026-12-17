# 測試報告

執行環境：Temurin JDK 25.0.5.1+2、Maven 3.9.11（雲端電腦）。
註：雲端代理使 Maven 無法直接連 Maven Central，相依套件以 curl 預先下載至本地 repository 後以離線模式執行；
一般環境直接 `mvn verify` 即可。

| 指令 | 結果 |
|---|---|
| `mvn test` | 99 tests, Failures 0, Errors 0, Skipped 0 |
| `mvn verify` | BUILD SUCCESS，JaCoCo 報告產生於 target/site/jacoco |
| `mvn org.pitest:pitest-maven:mutationCoverage` | Generated 199 mutations, Killed 181 (91%)；mutated classes line coverage 236/253 (93%) |
| `mvn pmd:check` | BUILD SUCCESS，PMD 7.17.0，0 violations |
| CLI `com.charlie.loan.app.Main` | APPROVED(96) / MANUAL_REVIEW(50) / REJECTED(22) 三情境正確 |

JaCoCo 覆蓋率：LINE 95.7% (242/253)、BRANCH 99.4% (163/164)、
INSTRUCTION 88.7%、METHOD 95.9%、CLASS 94.1%。
未覆蓋主要為 CLI Main 與少數防禦分支。

版本注意：PIT 需 1.31.0、PMD plugin 需 3.28.0 才支援 Java 25（舊版分別報
Unsupported class file major version 69 / Unsupported targetJdk '25'）。
