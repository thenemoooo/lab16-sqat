# Лаб 16 — Эцсийн нэгтгэсэн даалгавар

**Оюутан:** Н.Ням-Од · **Оюутны код:** B222270805 · **Курсын код:** F.CSA313 — Программ хангамжийн чанарын баталгаа ба тест (2026)
**Хэлбэр:** ганцаарчилсан ажил · **Репо:** https://github.com/thenemoooo/lab16-sqat

Кино театрын тасалбарын үнийн логик (`TicketPricing`) дээр курсын бүх гол урсгалыг нэгэнд нь хийв:
спецификациас тест дизайн (EP + BVA) → JUnit тест → нуугдсан алдаануудыг тестээр илрүүлж тусдаа commit-оор
засах → хамралтын хаалга → PIT mutation score → бүгд Git workflow (хамгаалагдсан main, PR, review, CI) дотор.

---

## 1. Орчин ба хувилбар (`results/versions.txt`)

```text
openjdk version "17.0.18" 2026-01-20
OpenJDK Runtime Environment Homebrew (build 17.0.18+0)
OpenJDK 64-Bit Server VM Homebrew (build 17.0.18+0, mixed mode, sharing)
Apache Maven 3.9.12 (848fbb4bf2d427b72bdb2471c22fced7ebd9a7a1)
Maven home: /opt/homebrew/Cellar/maven/3.9.12/libexec
Java version: 17.0.18, vendor: Homebrew, runtime: /opt/homebrew/Cellar/openjdk@17/17.0.18/libexec/openjdk.jdk/Contents/Home
Default locale: en_MN, platform encoding: UTF-8
OS name: "mac os x", version: "26.5", arch: "aarch64", family: "mac"
```

Ажиллалтууд `results/` хавтсад текстээр баримтжсан (зургийн оронд): `mvn-verify-start.txt`, `jacoco-start.csv`,
`pit-start.txt`, `direct-push-rejected.txt`, `mvn-test-red.txt`, `mvn-verify-fixed.txt`, `pit-before.txt`,
`pit-after.txt`, `versions.txt` + нэмэлт `ruleset.txt`, `mvn-verify-final.txt`, `jacoco-final.csv`,
`ai-comparison.txt`.

---

## 2. Хэсэг 1 — Тест дизайн (кодоос ӨМНӨ)

- Файл: [`test-design.md`](test-design.md)
- Дизайн commit: [`04a1cfc docs: test design (EP + BVA) before tests`](https://github.com/thenemoooo/lab16-sqat/commit/04a1cfc5366a8dcb8d346e801087df4cf7286c4e)
  — энэ commit-д **зөвхөн `test-design.md`** орсон (`git show --stat`), тестийн commit `3d5a592`-ээс **ӨМНӨ** байна.
- **EP:** `basePrice`-д 6 анги (E1 хүчингүй доод, E2 багачууд 0–5, E3 хүүхэд 6–17, E4 том хүн 18–64,
  E5 ахмад 65–120, E6 хүчингүй дээд) + `finalPrice`-ийн 5 анги (F1 weekend үнэн, F2 ажлын өдөр,
  F3 бүлэг < 1, F4 бүлэг 1–9, F5 бүлэг ≥ 10).
- **BVA заагууд:** -1/0, 5/6, 17/18, 64/65, 120/121, groupSize 0/1, groupSize 9/10, weekend үнэн/худал
  (бүгдэд хоёр талын утга) + нэмэгдэлтэй бүлгийн хослол (30,true,9 ба 30,true,10).
- **Тестийн төлөвлөгөө:** T1–T26. Бүх хүлээгдэх утгыг зөвхөн Javadoc-аас
  (суурь үнэ → weekend үнэн бол +20% → groupSize ≥ 10 бол нэмэгдлийн ДАРААХ үнээс −15% → бүгд int)
  алхам алхмаар тооцсон. Жишээ: 10000 → 12000 → 10200; 4000 → 4800 → 4080.

---

## 3. Хэсэг 2 — PUBLIC репо + хамгаалагдсан main

- Репо нэр: **`lab16-sqat`** (public) — https://github.com/thenemoooo/lab16-sqat
- Эхний commit: `721b6b0 chore: starter with hidden bugs` (starter файлууд + Алхам 1-ийн `results/`).
- Эхний CI: [run 50465931361](https://github.com/thenemoooo/lab16-sqat/actions/runs/50465931361) — **success**.
- Ruleset **`protect-main`** (Target: default branch буюу `main`, enforcement `active`) — дэлгэрэнгүй `results/ruleset.txt`:

| Дүрэм | Утга |
|---|---|
| `pull_request` | Require a pull request before merging, **required approvals 0**, code owner шаардлагагүй |
| `required_status_checks` | context **`build`** заавал ногоон (`strict` бус) |
| `non_fast_forward` | force push хориглосон |
| `bypass_actors` | **хоосон** (өөртөө bypass үгүй: `current_user_can_bypass: never`) |

**Шууд push татгалзсан нотолгоо — `results/direct-push-rejected.txt`:**

```text
remote: error: GH013: Repository rule violations found for refs/heads/main.
remote: Review all repository rules at https://github.com/thenemoooo/lab16-sqat/rules?ref=refs%2Fheads%2Fmain
remote:
remote: - Changes must be made through a pull request.
remote:
remote: - Required status check "build" is expected.
remote:
To https://github.com/thenemoooo/lab16-sqat.git
 ! [remote rejected] main -> main (push declined due to repository rule violations)
error: failed to push some refs to 'https://github.com/thenemoooo/lab16-sqat.git'
```

---

## 4. Хэсэг 3 — PR #1: тестүүд алдааг илчлэв

**PR:** https://github.com/thenemoooo/lab16-sqat/pull/1 (`feature/spec-tests` → `main`)

**Улаан үе** (`results/mvn-test-red.txt`):

```text
[INFO] You have 0 Checkstyle violations.
[ERROR] Tests run: 40, Failures: 7, Errors: 0, Skipped: 0
[INFO] BUILD FAILURE
```

- CI: [run 50466132748](https://github.com/thenemoooo/lab16-sqat/actions/runs/50466132748) — **fail** (PR #1 Checks дээр улаан).
- Эхлэлийн 8 регресс тест **устаагүй**, шинээр спецификациас бичсэн тестүүд нэмэгдэв.

**Ногоон үе** (`results/mvn-verify-fixed.txt`):

```text
[INFO] You have 0 Checkstyle violations.
[INFO] Tests run: 40, Failures: 0, Errors: 0, Skipped: 0
[INFO] All coverage checks have been met.
[INFO] BUILD SUCCESS
```

- CI: [run 50466282513](https://github.com/thenemoooo/lab16-sqat/actions/runs/50466282513) — **pass**.
  PR-ын Checks дээр **улаан → ногоон** түүх үлдлээ.
- Merge: `89360213adef9b6e24cdf954145a2d089f2dbc24` (PR #1, `--merge`, branch хадгалсан).

**7 унасан тест ≠ 3 алдаа** — нэг алдаа хэд хэдэн тестийг унагадаг (B3 ганцаараа 4 мөрийг унагасан).

### Алдааны хүснэгт

| Алдаа № | Мөр/код | Спецификаци | Тест яаж барив | Төрөл | Засварын commit |
|---|---|---|---|---|---|
| **B1** | `src/main/java/mn/edu/must/sqat/TicketPricing.java:36` `if (age <= 6) { return 0; }` | 0–5 нас = 0 төгрөг, **6–17 нас = 5000 төгрөг** | `basePriceAtBoundaries` (нас=6): `expected: <5000> but was: <0>` — `results/mvn-test-red.txt:161` | зааг (off-by-one: `<=` биш `<` ёстой) | `e5c59bf` fix(B1) |
| **B2** | `TicketPricing.java:42` `if (age > 65) { return 4000; }` | **65–120** нас = 4000 төгрөг (ахмад) | `basePriceAtBoundaries` (нас=65): `expected: <4000> but was: <10000>` — `results/mvn-test-red.txt:202` | зааг (off-by-one: `>=` ёстой) | `39ac41e` fix(B2) |
| **B3** | `TicketPricing.java:55` `price = price + price / 20;` | weekend үнэн бол суурь үнэ дээр **20%** нэмэгдэл (`price/20` = зөвхөн 5%) | `finalPriceWeekendSurcharge` (30,true,1): `expected: <12000> but was: <10500>` — `results/mvn-test-red.txt:38`; мөн `finalPriceAtGroupBoundaries` (30,true,10): `expected: <10200> but was: <8925>` — мөр 284 | буруу тогтмол (хувь буруу бодогдсон) | `a7c5db1` fix(B3) |

Нэмэлт нотолгоо: нас=65 дээрх `finalPrice(65, true, 1)` бүрэн хос алдааг харуулсан —
`expected: <4800> but was: <10500>` (`results/mvn-test-red.txt:120`) = B2 + B3 хамтран.

**Засварын зарчим:** бүх `fix(Bn)` commit-д **зөвхөн `src/main`** өөрчлөгдсөн (доорх `git show --stat`), тест
**өөрчлөөгүй** — ингэснээр "тестийг дагаж ногоон болгох" арга хэрэглээгүй.

| commit | файл | дүн |
|---|---|---|
| [`e5c59bf` fix(B1)](https://github.com/thenemoooo/lab16-sqat/commit/e5c59bfa5dbaa8f006fc5cc81a392df997055bad) | `TicketPricing.java` | 1 мөр |
| [`39ac41e` fix(B2)](https://github.com/thenemoooo/lab16-sqat/commit/39ac41e142fcf1a3b9114c2535109f3bf34b4093) | `TicketPricing.java` | 1 мөр |
| [`a7c5db1` fix(B3)](https://github.com/thenemoooo/lab16-sqat/commit/a7c5db1900489364068eb975a447a0dddffe0989) | `TicketPricing.java` | 1 мөр |

---

## 5. Хэсэг 4 — PR #2: PIT mutation score

**PR:** https://github.com/thenemoooo/lab16-sqat/pull/2 (`feature/mutation` → `main`), CI [run 50466552133](https://github.com/thenemoooo/lab16-sqat/actions/runs/50466552133) — **pass**, merge `61805a5bee6e87ab558bd07aa471167b1f2cae9e`.

| Үе | Generated | Killed | Score | Эх сурвалж |
|---|---|---|---|---|
| Эхлэл (starter, 8 тест, код алдаатай) | 31 | 23 | **74%** | `results/pit-start.txt` |
| **Өмнө** (PR #1 дараа: зааг/ангийн тестүүд) | 32 | 32 | **100%** | `results/pit-before.txt` |
| **Дараа** (PR #2-ийн нэмэлт тестүүд) | 32 | 32 | **100%** | `results/pit-after.txt` |

Команд бүр `mvn -B test-compile org.pitest:pitest-maven:mutationCoverage` (test-compile үгүй бол «No mutations found»).

**SURVIVED = 0.** PR #1-ийн зааг тестүүд бүх мутантыг аль хэдийн алсан тул "амьд мутант алах" шинэ тест
шаардлагагүй болсон (удирдамжийн "бүгд үхсэн бол яагаад гэдгээ тайлбарла" зам). Үүний оронд тестийн хүчийг
нэмэгдүүлсэн: `finalPriceFullSpecMatrix` (4 ангийн × weekend × бүлгийн **32 яг утгын хослол**),
`basePriceRejectsEveryAgeOutOfRange` (−50..−1, 121..150 нас бүрт exception),
`finalPriceRejectsEveryGroupSizeBelowOne` (−100..0 бүлгийн хэмжээ бүрт exception) — 74 тест болжээ
(`results/mvn-verify-final.txt`: `Tests run: 74, Failures: 0`).

**Аль тест аль мутантыг алсны жишээ (PIT тайлангаас):**

1. мөр 36 `ConditionalsBoundaryMutator` (`age <= 5` ирмэгийг `<` болгов) → алсан тест **`basePriceAtBoundaries`**
   (5 → 0, 6 → 5000). Энэ мутант B1-тэй ижил төрлийн off-by-one үүсгэнэ — яг энэ заагийг тест шалгаж байна.
2. мөр 55 `MathMutator`: *Replaced integer multiplication with division* (`price * 20 / 100`) →
   алсан тест **`finalPriceWeekendSurcharge`** (30, true, 1) = 12000. Мутант weekend нэмэгдэлийг устгана.
3. мөр 58 `MathMutator`: *Replaced integer division with multiplication* (`price * 85 / 100`) →
   алсан тест **`finalPriceGroupDiscount`** (30, false, 10) = 8500. Мутант бүлгийн хөнгөлөлтийг 85 дахин
   үржүүлсэн мөргүй утга болгоно.
4. мөр 50 `ConditionalsBoundaryMutator` (`groupSize < 1`) → алсан тест **`finalPriceInvalidGroupSizeThrows`**.

74%-100% зөрүүний гол шалтгаан: 100% **мөрийн хамралт** нь "мөрүүдийн аль нь ажилласан" -ыг, **mutation score**
нь "ажилласан мөрүүдийн утга/логик өөрчлөлтөд тест тэсвэртэй юу" -ыг хэмждэг — хоёр өөр зүйл.

---

## 6. Review (checklist-ийн 6 чиглэлээр self-review)

PR #1 дээр **6 inline** сэтгэгдэл, бүр нь `review-checklist.md`-ийн чиглэлтэй холбогдсон:

| # | Чиглэл | Мөр | Сэтгэгдэл |
|---|---|---|---|
| 1 | Зөв байдал | `TicketPricing.java:36` | [discussion_r4987053490](https://github.com/thenemoooo/lab16-sqat/pull/1#discussion_r4987053490) — off-by-one (B1) ба хоёр талын зааг |
| 2 | Тестүүд | `TicketPricingTest.java:124` | [discussion_r4987054038](https://github.com/thenemoooo/lab16-sqat/pull/1#discussion_r4987054038) — сул assert оронд яг утга |
| 3 | Уншигдах байдал | `TicketPricingTest.java:92` | [discussion_r4987054113](https://github.com/thenemoooo/lab16-sqat/pull/1#discussion_r4987054113) — camelCase нэршил, CSV name template |
| 4 | Аюулгүй байдал | `TicketPricingTest.java:155` | [discussion_r4987054161](https://github.com/thenemoooo/lab16-sqat/pull/1#discussion_r4987054161) — input validation, алдааны мэдээлэл |
| 5 | Дизайн | `TicketPricing.java:55` | [discussion_r4987054213](https://github.com/thenemoooo/lab16-sqat/pull/1#discussion_r4987054213) — магик тоог констант болгох санал |
| 6 | Процесс | `results/mvn-test-red.txt:336` | [discussion_r4987054263](https://github.com/thenemoooo/lab16-sqat/pull/1#discussion_r4987054263) — улаан→ногоон түүх, тусдаа fix commit-ууд |

---

## 7. Дүгнэлт (8–10 өгүүлбэр)

EP оролтын огторгуйг бүрэн хувааж, BVA заагийн **хоёр талыг** авснаар B1 (`age <= 6`) ба B2 (`age > 65`)
гэсэн хоёр off-by-one алдаа тэр дор л баригдсан — нэг талыг л авсан бол нас 6 эсвэл 65 буруу хэвээр үлдэх байв.
B3 (weekend 5% биш 20%) нь заагийн алдаа биш тул хүлээгдэх утгыг **спецификациас гараар тооцсон** яг
утгын тестээр баригдсан; "үнэ нэмэгддэг" гэдэг чиглэлийг л шалгадаг `assertTrue` ийм алдааг хэзээ ч олохгүй байв.
Starter-ийн 8 тест LINE_MISSED = 0 (100% хамралт) атлаа ямар ч алдаа олоогүй, учир нь тэд ангиудын **дунд**
утгууд (3, 12, 30, 70) дээр тогтмол үнэн байсан зөв утгыг давтаж байсан бөгөөд assert-ууд сул эсвэл тогтмол
зөрөөгүй хэрэглээ байв.
Унасан тест 7, алдаа 3 байсан нь "алдаа = кодын өөр байрлал" гэдгийг баталдаг: нэг мөр (B3) дөрвөн тестийг
унагасан тул унасан тест тоогоор дүгнэхэд хэтрүүлэл хийнэ.
Эхлэлд 100% мөрийн хамралт ба 74% mutation score зэрэгцээ байсан нь хоёр хэмжигдэхүүн өөр үнэ цэнийг
хэмждэгийг харуулсан: хамралт мөрүүдийг "дамжсан" эсэхийг, mutation score тэдгээр мөр дэх логик өөрчлөлтийг
"алсан" эсэхийг хэлдэг.
PR #1-ийн зааг/ангийн тестүүд нэмэгдсэний дараа score 74% → 100% болсон нь сайн тестийн үр дүнг
тоон дээр харуулж байгаа бөгөөд энэ бол биетээр хэмжих боломжтой сайжруулалт юм.
Ажлын урсгал (protected main → branch → тест түрүүлж улаан → засвар тусдаа commit → ногоон CI → merge)
багийн бодит ажлын загвар бөгөөд `build` хаалгагүйгээр main руу юу ч орох боломжгүй нь GH013-оор баталгаажлаа.
Засварыг тест өөрчилж "ногоон болгох" биш, зөвхөн `src/main`-ийг `fix(B1)`, `fix(B2)`, `fix(B3)` гэсэн
тусдаа commit-оор зассан нь үнэлэгчид алдаа бүртэй кодын өөрчлөлтийг шууд холбох боломж өгдөг.
`review-checklist.md`-ийн 6 чиглэлээр өөрийн PR-аа inline сэтгэгдлээр шалгах нь "LGTM" гэхээс өмнө бодит
олдвор олдогийг харуулсан (жишээ нь магик тоо 20/100-ийн констант болгох санал).
Бодит ажилд энэ урсгалыг: спецификациас EP+BVA дизайн → тест түрүүлж бичих → алдааг баримттай засах →
CI/PR хаалга → mutation score-оор тестийн чанарыг дахин хэмжих дарааллаар хэрэглэх бөгөөд хамралт ганц
KPI биш, чанарыг BVA + яг утгын assert + PIT гурваар хамтад нь харах ёстой гэдгийг энэ лаб надад харууллаа.

---

## 8. Нэмэлт даалгавар (а) — AI-аар спецификациас тест бичүүлж, өөрийн BVA-тай харьцуулах

AI туслахад **зөвхөн Javadoc спецификаци** өгсөн (кодыг үзүүлээгүй) бөгөөд тэр 10 заагийн хослол сонгож
(−1/0, 5/6, 17/18, 64/65, 119/120, 120/121, groupSize 0/1, 9/10, 10/11, weekend false/true), бүх хүлээгдэх
утгуудыг (12000, 10200, 8500, 5100, 4080, 4250, 3400, 4800, 6000) **миний гар тооцоотой яг тааруулсан** —
түүний арифметик юуг ч буруу тооцоогүй тул би өөрийн BVA-гийн утгуудыг дахин баталгаажууллаа.
AI эхний 8 гол заагаас **алдаагүй**, харин **finalPrice-г нас зааг (65, 120) дээр туршаагүй**, сөрөг
groupSize (−5) туршаагүй, харин 119/120 болон 10/11 гэсэн давхардсан утгатай нэмэлт хослол авсан —
миний хувьд уг заагууд үнэ цэнээ (бүх утга ижил 4000/8500) гаргаж өгөхгүй тул оруулаагүй юм.
Түүний тестүүдийг **буруу код дээр (commit `721b6b0`) тусгайлан ажиллуулсан** (`mvn test`, бүтэн гаралт:
[`results/ai-comparison.txt`](results/ai-comparison.txt)): 43 кейсээс
**9 мөр унаж, бүх 3 алдааг барьсан** — `expected: <5000> but was: <0>` (B1), `expected: <4000> but was:
<10000>` (B2), мөн weekend-ийн 7 мөр (`<6000>/<5250>`, `<12000>/<10500>`, `<4800>/<4200>`, `<10200>/<8925>`,
`<5100>/<4462>`, `<4080>/<3570>`) бүгд B3-ын үр дагавар; өөрөөр хэлбэл AI-ийн дизайн ч манай 3 алдааг олж
чадах байв.
Гэхдээ AI-ийн кодыг шууд ашиглахад **хоёр асуудал** гарна: нэгт, методын нэрүүд (`basePrice_bandsAndBoundaries`)
underscore-той бөгөөд манай Checkstyle-ийн `MethodName` дүрэм (`^[a-z][a-zA-Z0-9]*$`)-тэй зөрөхийг би тусгай
туршилтаар баталгаажуулсан (ажиллуулахад `You have 1 Checkstyle violation` → CI улаан), хоёрт, CsvSource
дотор "IAE" гэсэн String-ээр exception-ийг утгатай хольсон нь уншигдах байдал, баталгаат байдлыг сулруулна.
AI өөртөө илэрхийлэгдээгүй зүйлсийг (finalPrice-ээр дамжин exception шидэх, int rounding бодлого) **эргэлзээтэй
гэж тодорхойлон тайлбарласан нь зөв** байсан бөгөөд би тэдгээрийг өөрийн дизайндаа T25/T26 мөрөөр тусгаж,
утгыг спецификациас яг тооцсоноор арилгасан.

---

## 9. results/ жагсаалт

| Файл | Агуулга |
|---|---|
| `versions.txt` | java / mvn хувилбар (README-ийн 1-р хэсэг) |
| `mvn-verify-start.txt` | Эхлэлийн `mvn -B clean verify`: `Tests run: 8, Failures: 0`, BUILD SUCCESS |
| `jacoco-start.csv` | Эхлэл: `LINE_MISSED=0`, `LINE_COVERED=18`, `BRANCH_MISSED=1`, `BRANCH_COVERED=15` |
| `pit-start.txt` | Эхлэл PIT: `Generated 31 mutations Killed 23 (74%)` |
| `direct-push-rejected.txt` | GH013 шууд push татгалзсан нотолгоо |
| `ruleset.txt` | Ruleset-ийн API JSON (нэмэлт) |
| `mvn-test-red.txt` | Улаан: `Tests run: 40, Failures: 7`, Checkstyle 0 |
| `mvn-verify-fixed.txt` | Ногоон (PR #1): `Tests run: 40, Failures: 0`, coverage checks met |
| `pit-before.txt` | PR #2 өмнө: `Generated 32 mutations Killed 32 (100%)` |
| `pit-after.txt` | PR #2 дараа: `Generated 32 mutations Killed 32 (100%)` |
| `mvn-verify-final.txt` | Эцсийн байдал (нэмэлт): `Tests run: 74, Failures: 0`, BUILD SUCCESS |
| `jacoco-final.csv` | Эцсийн байдал (нэмэлт): `LINE_MISSED=0`, `BRANCH_MISSED=0` |
| `ai-comparison.txt` | Нэмэлт даалгавар (а): AI-ийн тестүүд буруу код дээр (43/9), унасан мөрүүд, Checkstyle зөрчил |

## 10. Цэвэр дээр шалгах

```bash
git clone https://github.com/thenemoooo/lab16-sqat /tmp/l16check && cd /tmp/l16check && mvn -B clean verify
```

`target/`, `.docx`, `starter.zip` репод ороогүй (`.gitignore`), force push болон PR/branch устгал хийгээгүй.
