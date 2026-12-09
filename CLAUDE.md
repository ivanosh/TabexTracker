# Cytisine Tracker

Личные напоминания и журнал приёма для фиксированной 25-дневной схемы цитизина 1,5 мг из инструкции (100 таблеток): напоминания, лог приёмов, прогресс, советы по курению из инструкции.
Package `me.ivanosh.tabex` (debug — `me.ivanosh.tabex.debug`; не менять). Google Play не пускает (см. «Google Play» ниже) — распространение через GitHub Releases / Obtainium и F-Droid; репозиторий `ivanosh/TabexTracker`, лицензия GPL-3.0-or-later. Название — «Cytisine Tracker» (en; до 1.3 — «Cytisine Course»), в остальных локалях — локализованное название без бренда: «Курс цитизина», «Курс цитизину», «Цитизин курсы», «Kurs cytyzyny», «Курс с цитизин», «Курс цитизина»/«Kurs citizina» (sr), «Cytisin-Kur», «Cytisinová kúra», «Cura de citizină», «Ciclo di citisina», «Ciclo de citisina» (es, pt), «Cure de cytisine», «Cytisinekuur». Имена `Tabex*` в коде (классы, тема, `TabexSchedule`) — внутренние, пользователю не видны.

## Структура
- `shared/` — KMP-модуль. `commonMain/domain` — чистая логика без строк и платформы (`TabexSchedule`, `CourseCalculator`, `ReminderPlanner`, `Milestones`, `TabexGuide`); `commonMain/data` — `CourseRepository` / `TabexCourse` поверх `KeyValueStore` (Android — SharedPreferences, iOS — NSUserDefaults).
- `shared/commonMain/update` — чистая логика апдейтера (`UpdateResolver`, `AppVersion`).
- `androidApp/` — Compose UI (`ui/`), напоминания на AlarmManager (`reminders/`), листинги в `src/main/play/` (формат Triple-T — его читает F-Droid).
- Flavors (`distribution`): `github` — апдейтер из GitHub Releases (`src/github/`: `GithubUpdater`, права `INTERNET` и `REQUEST_INSTALL_PACKAGES`); `fdroid` — без сети и апдейтера (`src/fdroid/`, `createUpdater` → `null`). Политика F-Droid запрещает самообновление.
- `docs/fdroid/me.ivanosh.tabex.yml` — черновик метаданных для fdroiddata.
- `docs/privacy-policy.md` — текст политики конфиденциальности.
- `site/` — лендинг на GitHub Pages (https://ivanosh.github.io/TabexTracker/, `/ru/`), деплой `.github/workflows/pages.yml` при push в main. Кнопка «Скачать APK» (`download.js`) берёт ссылку на APK последнего релиза из GitHub API. Картинки для README и сайта — `site/images/` (скриншоты в рамке телефона, `banner.png` 1280×640 — он же social preview репозитория).

## Команды
- Тесты: `./gradlew :shared:testDebugUnitTest`
- Линт: `./gradlew ktlintCheck` (правила в `.editorconfig`); CI гоняет оба перед релизом.
- Debug на устройство: `./gradlew :androidApp:installGithubDebug`

## Правила
- Схема приёма — только в `TabexSchedule`; следующий приём считается от фактического времени последнего (`CourseCalculator`).
- Сутки курса меняются не в полночь, а посреди ночи между отбоем и подъёмом (`CourseCalculator.courseDateOf`): таблетка в час ночи закрывает вчерашний день. Таблетки после отбоя не планируются, от отбоя до подъёма напоминаний нет (`ReminderPlanner.isQuiet`).
- Все пользовательские строки — в ресурсах, во всех 17 локалях: `values` (en, основная), `values-ru`, `values-uk`, `values-kk`, `values-pl`, `values-bg`, `values-sr`, `values-b+sr+Latn`, `values-b+sr+Latn+ME` (черногорский: код `cnr` Play не принимает), `values-de`, `values-cs`, `values-ro`, `values-it`, `values-es`, `values-fr`, `values-pt` (европейский португальский), `values-nl`. Проверка полноты, плюралов, плейсхолдеров и лимитов листинга: `python3 scripts/check_translations.py`.
- Бренды препаратов (Tabex/Табекс и др.): **в самом приложении нет** — строки, `app_name`, иконка; везде местное «цитизин» (`check_translations.py` ловит бренд в strings.xml). `dnd_text` называет приложение ровно как `app_name` (падеж допустим).
- Для поиска бренд **есть** снаружи, только номинативно («for Tabex®», «для курса Табекс®») с оговоркой о товарном знаке: название репозитория, его description/topics, README, сайт, листинги (en title «Cytisine Tracker for Tabex», short description en/ru). Полный список совместимых брендов (цитизин 1,5 мг, та же 25-дневная схема) — таблица «Works with» в README и блок `#brands` на сайте; добавлять только названия, подтверждённые регулятором или листком-вкладышем (не подтвердились: Glavrinxa, Liberisan). Американская схема cytisinicline 3 мг — другая, помечена как неподдерживаемая. Не называть продукт «Tabex Tracker»: Tabex® — товарный знак Sopharma, жалоба правообладателя может закрыть репозиторий.
- Позиционирование (после реджекта Google Play «Inaccurate Health Apps Declaration»): личные напоминания и журнал приёма по схеме из инструкции. Не писать, что приложение лечит, «помогает бросить курить» или «помогает пройти курс» (MHRA считает «help with» признаком медизделия), не обещать отказа от курения; в листингах — без конкретных доз («6 таблеток в день», схема по этапам), «25-дневный курс» можно. README и сайт показывают схему из инструкции как справку (таблица «дни → таблетки → интервал» с припиской «проверьте инструкцию к своему препарату»). Приложение не назначает, не рассчитывает и не меняет дозы, не ставит диагнозов, не продаёт лекарств.
- Листинги (все коды): что это → чего оно не делает (не медизделие и т. д.) → дисклеймер + противопоказания из `guide_contraindications` + «посоветуйтесь с врачом/фармацевтом» → строка «🌍 Языки» → одна заключительная фраза «следует стандартной схеме препаратов цитизина 1,5 мг, таких как <местные бренды>» + оговорка о товарных знаках. В full description бренды — только в этой фразе (плюс «such as Tabex®» в первой фразе en); title/short — см. правило о бренде выше.
- Онбординг и вкладка «Инструкция» показывают `disclaimer` (не медизделие, не меняет дозы, проконсультируйтесь с врачом/фармацевтом); онбординг дополнительно — `onboarding_contraindications`.
- Курение: по инструкции можно курить между таблетками в первые дни, бросить — не позднее 5-го дня (`QUIT_SMOKING_DEADLINE_DAY`). Не формулировать как «курить запрещено с 1-го дня».
- Никакой аналитики и рекламы. Единственный сетевой код — проверка обновлений в flavor `github` (только `api.github.com` и скачивание APK, отключается в настройках); в `fdroid` прав на сеть нет, CI это проверяет. На этом держится политика конфиденциальности.
- iOS-таргеты в `shared` регистрируются только на macOS, чтобы на Linux (CI, F-Droid) не тянуть Kotlin/Native.

## Релиз
- Тег `X.Y` (совпадает с `versionName`) → `.github/workflows/release.yml`: переводы + ktlint + тесты → подписанный `assembleGithubRelease` → GitHub Release с `CytisineCourse-X.Y.apk` и `SHA256SUMS.txt`. Текст релиза — `play/release-notes/en-GB/alpha.txt` + SHA-256 APK и сертификата. Перед тегом поднять `versionCode` и `versionName`, обновить `play/release-notes/*/alpha.txt` (все коды — их проверяет `check_translations.py`, F-Droid берёт changelog оттуда же).
- `.github/workflows/ci.yml` — на push в main и PR: переводы, ktlint, тесты, сборка обоих flavors, проверка, что у fdroid-APK нет `INTERNET`.
- Подпись: ключ общий с BillKeeper, в репозиторий не кладётся. Без ключа release собирается неподписанным (так собирает F-Droid). CI — секреты `RELEASE_KEYSTORE_BASE64`, `RELEASE_STORE_PASSWORD`, `RELEASE_KEY_ALIAS`, `RELEASE_KEY_PASSWORD`. Локально — `TABEX_KEYSTORE_PATH` и `RELEASE_*` с фолбэком на `BILLKEEPER_*`.
- Апдейтер берёт самый новый не-черновик и не-пре-релиз с `.apk`, сверяет `digest` (SHA-256) из API, package name и versionCode. Пока репозиторий приватный, API отдаёт 404 — ручная проверка показывает ошибку, это ожидаемо.

## Google Play (заморожено)
- Реджект «Inaccurate Health Apps Declaration»: Play требует категорию Medical → Medication and treatment management, а она доступна только аккаунтам организаций; аккаунт личный (ИП). Тестеров для production хватает — блокирует только декларация. Плагин gradle-play-publisher и Play-workflow удалены (есть в истории до 1.3); коды языков Play-листинга и лимиты по-прежнему проверяет `check_translations.py`.
- Не выкладывать в Play сборку с апдейтером: самообновление в обход Play нарушает политику, а Play-копии подписаны ключом Google — APK с GitHub поверх них не встанет.
