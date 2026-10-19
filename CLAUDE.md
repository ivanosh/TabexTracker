# Cytisine Course

Личные напоминания и журнал приёма для фиксированной 25-дневной схемы цитизина 1,5 мг из инструкции (100 таблеток): напоминания, лог приёмов, прогресс, советы по курению из инструкции.
Play: `me.ivanosh.tabex` (debug — `me.ivanosh.tabex.debug`; package id не менять), личный аккаунт разработчика. Название — «Cytisine Course», локализованное во всех локалях без бренда: «Курс цитизина», «Курс цитизину», «Цитизин курсы», «Kurs cytyzyny», «Курс с цитизин», «Курс цитизина»/«Kurs citizina» (sr), «Cytisin-Kur», «Cytisinová kúra», «Cura de citizină», «Ciclo di citisina», «Ciclo de citisina» (es, pt), «Cure de cytisine», «Cytisinekuur». Имена `Tabex*` в коде (классы, тема, `TabexSchedule`) — внутренние, пользователю не видны.

## Структура
- `shared/` — KMP-модуль. `commonMain/domain` — чистая логика без строк и платформы (`TabexSchedule`, `CourseCalculator`, `ReminderPlanner`, `Milestones`, `TabexGuide`); `commonMain/data` — `CourseRepository` / `TabexCourse` поверх `KeyValueStore` (Android — SharedPreferences, iOS — NSUserDefaults).
- `androidApp/` — Compose UI (`ui/`), напоминания на AlarmManager (`reminders/`), Play-ресурсы в `src/main/play/`.
- `docs/privacy-policy.md` — текст политики конфиденциальности.

## Команды
- Тесты: `./gradlew :shared:testDebugUnitTest`
- Линт: `./gradlew ktlintCheck` (правила в `.editorconfig`); CI гоняет оба перед релизом.
- Debug на устройство: `./gradlew :androidApp:installDebug`

## Правила
- Схема приёма — только в `TabexSchedule`; следующий приём считается от фактического времени последнего (`CourseCalculator`).
- Сутки курса меняются не в полночь, а посреди ночи между отбоем и подъёмом (`CourseCalculator.courseDateOf`): таблетка в час ночи закрывает вчерашний день. Таблетки после отбоя не планируются, от отбоя до подъёма напоминаний нет (`ReminderPlanner.isQuiet`).
- Все пользовательские строки — в ресурсах, во всех 17 локалях: `values` (en, основная), `values-ru`, `values-uk`, `values-kk`, `values-pl`, `values-bg`, `values-sr`, `values-b+sr+Latn`, `values-b+sr+Latn+ME` (черногорский: код `cnr` Play не принимает), `values-de`, `values-cs`, `values-ro`, `values-it`, `values-es`, `values-fr`, `values-pt` (европейский португальский), `values-nl`. Проверка полноты, плюралов, плейсхолдеров и лимитов листинга: `python3 scripts/check_translations.py`.
- Никаких брендов препаратов (Tabex/Табекс и др.) в строках приложения, названии, кратком описании, иконке и графике — везде местное «цитизин». `dnd_text` называет приложение ровно как `app_name` (падеж допустим). Бренд в строках локалей и в title/short листингов ловит `check_translations.py`.
- Позиционирование (после реджекта Google Play «Inaccurate Health Apps Declaration»): личные напоминания и журнал приёма по схеме из инструкции. Не писать, что приложение лечит, «помогает бросить курить» или «помогает пройти курс» (MHRA считает «help with» признаком медизделия), не обещать отказа от курения; в листингах — без конкретных доз («6 таблеток в день», схема по этапам), «25-дневный курс» можно. Приложение не назначает, не рассчитывает и не меняет дозы, не ставит диагнозов, не продаёт лекарств.
- Листинги (все коды): что это → чего оно не делает (не медизделие и т. д.) → дисклеймер + противопоказания из `guide_contraindications` + «посоветуйтесь с врачом/фармацевтом» → строка «🌍 Языки» → одна заключительная фраза «следует стандартной схеме препаратов цитизина 1,5 мг, таких как <местные бренды>» + оговорка о товарных знаках. Бренды — только в этой фразе.
- Онбординг и вкладка «Инструкция» показывают `disclaimer` (не медизделие, не меняет дозы, проконсультируйтесь с врачом/фармацевтом); онбординг дополнительно — `onboarding_contraindications`.
- Курение: по инструкции можно курить между таблетками в первые дни, бросить — не позднее 5-го дня (`QUIT_SMOKING_DEADLINE_DAY`). Не формулировать как «курить запрещено с 1-го дня».
- Никаких сетевых запросов, аналитики и рекламы — на этом держатся Data safety и политика конфиденциальности.

## Релиз
- Тег `X.Y` (совпадает с `versionName`) → `.github/workflows/release.yml`: ktlint + тесты → `publishBundle publishListing` в трек `alpha` (закрытое тестирование). Перед тегом поднять `versionCode` и `versionName`, обновить `play/release-notes/*/alpha.txt`.
- Только листинг: workflow `listing.yml` (workflow_dispatch).
- Подпись: upload-ключ общий с BillKeeper, в репозиторий не кладётся. CI — секреты `RELEASE_KEYSTORE_BASE64`, `RELEASE_STORE_PASSWORD`, `RELEASE_KEY_ALIAS`, `RELEASE_KEY_PASSWORD`, `PLAY_SERVICE_ACCOUNT_JSON` (без префикса BILLKEEPER). Локально — `TABEX_KEYSTORE_PATH` и `RELEASE_*` с фолбэком на `BILLKEEPER_*`.
- Коды языков Play-листинга (сверены со списком Google): `en-GB`, `en-CA`, `ru-RU`, `uk`, `kk`, `pl-PL`, `bg`, `sr`, `de-DE`, `cs-CZ`, `ro`, `it-IT`, `es-ES`, `fr-FR`, `fr-CA`, `pt-PT`, `nl-NL` (`bg-BG` Play отвергает). Для каждого кода нужен `release-notes/<код>/alpha.txt`.

## Play Console: грабли
- Личный аккаунт: для production нужен закрытый тест ≥12 тестеров 14 дней.
- Health apps: не отмечать ничего из раздела **Medical** (в т.ч. Medication and treatment management) — это требует аккаунта организации и даёт реджект.
- Предупреждение про native debug symbols игнорируем: единственная `.so` — `libandroidx.graphics.path.so` из Compose, уже без символов.
- Новые права сервисного аккаунта применяются с задержкой — первый 403 на commit edit может пройти при повторе.
