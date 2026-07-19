package ru.examprep.examprep.data.local

import ru.examprep.examprep.data.local.entity.AchievementEntity
import ru.examprep.examprep.data.local.entity.QuestionEntity
import ru.examprep.examprep.data.local.entity.SubjectEntity
import ru.examprep.examprep.data.local.entity.TopicEntity

/**
 * Демонстрационный банк заданий.
 * Задания написаны в стиле и по темам кодификатора ОГЭ, но НЕ являются
 * дословными копиями из открытого банка ФИПИ
 *
 * CURRENT_VERSION нужно увеличивать при каждом изменении контента ниже
 * OgeEgePrepApp при старте сравнит версию с сохранённой и автоматически
 * пересоздаст локальные данные, если они устарели. Так не нужно вручную
 * очищать данные приложения после каждого обновления банка заданий.
 */
object SeedData {

    const val CURRENT_VERSION = 2

    /** Полная пересборка локального банка: используется и при первом запуске, и при обновлении версии. */
    suspend fun reseed(db: AppDatabase) {
        db.questionDao().deleteAll()
        db.topicDao().deleteAll()
        db.subjectDao().deleteAll()
        insertAll(db)
    }

    private suspend fun insertAll(db: AppDatabase) {
        val subjects = listOf(
            SubjectEntity("math", "Математика", "OGE", 10, 0),
            SubjectEntity("rus", "Русский язык", "OGE", 5, 0),
            SubjectEntity("phys", "Физика", "OGE", 4, 0)
        )

        val topics = listOf(
            TopicEntity("math_tables", "math", "Работа с таблицами и диаграммами", 1, 0),
            TopicEntity("math_calc", "math", "Вычисления и преобразования выражений", 2, 0),
            TopicEntity("math_fractions", "math", "Дроби и проценты", 3, 0),
            TopicEntity("math_eq", "math", "Уравнения и неравенства", 4, 0),
            TopicEntity("math_seq", "math", "Числовые последовательности и прогрессии", 5, 0),
            TopicEntity("math_word", "math", "Текстовые задачи", 6, 0),
            TopicEntity("math_func", "math", "Функции и графики", 7, 0),
            TopicEntity("math_geo", "math", "Планиметрия", 8, 0),
            TopicEntity("math_prob", "math", "Теория вероятностей и статистика", 9, 0),
            TopicEntity("math_real", "math", "Реальная математика", 10, 0),

            TopicEntity("rus_orfo", "rus", "Орфография", 1, 0),
            TopicEntity("rus_punct", "rus", "Пунктуация", 2, 0),
            TopicEntity("rus_lexic", "rus", "Лексика и фразеология", 3, 0),
            TopicEntity("rus_syntax", "rus", "Синтаксический анализ", 4, 0),
            TopicEntity("rus_speech", "rus", "Средства выразительности речи", 5, 0),

            TopicEntity("phys_mech", "phys", "Механика", 1, 0),
            TopicEntity("phys_thermal", "phys", "Тепловые явления", 2, 0),
            TopicEntity("phys_electro", "phys", "Электродинамика", 3, 0),
            TopicEntity("phys_optics", "phys", "Оптика и квантовые явления", 4, 0)
        )

        fun q(
            id: String, topicId: String, text: String,
            optionIds: List<String> = emptyList(), optionTexts: List<String> = emptyList(),
            correctOptionId: String? = null, correctShortAnswer: String? = null,
            explanation: String, difficulty: Int = 1
        ) = QuestionEntity(
            id = id, topicId = topicId, examType = "OGE", text = text, imageUrl = null,
            optionIds = optionIds, optionTexts = optionTexts,
            correctOptionId = correctOptionId, correctShortAnswer = correctShortAnswer,
            explanation = explanation, difficulty = difficulty,
            updatedAtMillis = System.currentTimeMillis()
        )

        val mathQuestions = listOf(
            q("mt_tables_1", "math_tables", "На диаграмме показана температура воздуха по дням недели. В какой день недели температура была наибольшей?",
                listOf("a","b","c","d"), listOf("Понедельник","Среда","Пятница","Суббота"), "c",
                explanation = "На диаграмме столбец за пятницу самый высокий среди всех дней недели."),
            q("mt_tables_2", "math_tables", "В таблице приведены цены на билеты в кино в будни и выходные. Сколько будет стоить 3 билета в субботу, если один стоит 350 рублей?",
                correctShortAnswer = "1050", explanation = "350 × 3 = 1050 рублей."),
            q("mt_tables_3", "math_tables", "По графику видно, что курс валюты за неделю вырос с 90 до 96 рублей. На сколько рублей вырос курс?",
                correctShortAnswer = "6", explanation = "96 − 90 = 6 рублей."),

            q("mt_calc_1", "math_calc", "Найдите значение выражения (2/5 + 1/10) × 20",
                listOf("a","b","c","d"), listOf("9","10","11","12"), "b",
                explanation = "2/5 + 1/10 = 0.5. Далее 0.5 × 20 = 10."),
            q("mt_calc_2", "math_calc", "Вычислите: 3.7 × 10² − 15",
                correctShortAnswer = "355", explanation = "3.7 × 100 = 370. 370 − 15 = 355."),
            q("mt_calc_3", "math_calc", "Найдите значение выражения √49 + √16",
                correctShortAnswer = "11", explanation = "√49 = 7, √16 = 4. 7 + 4 = 11."),

            q("mt_fractions_1", "math_fractions", "Товар стоил 2000 рублей. Цену снизили на 15%. Сколько стал стоить товар?",
                listOf("a","b","c","d"), listOf("1700 руб.","1800 руб.","1850 руб.","1900 руб."), "b",
                explanation = "15% от 2000 — это 300 рублей. 2000 − 300 = 1700 рублей."),
            q("mt_fractions_2", "math_fractions", "Найдите число, если 40% этого числа равны 68.",
                correctShortAnswer = "170", explanation = "68 / 0.4 = 170.", difficulty = 2),
            q("mt_fractions_3", "math_fractions", "Смешали 3 кг конфет по 200 руб/кг и 2 кг по 300 руб/кг. Найдите среднюю цену смеси за 1 кг.",
                correctShortAnswer = "240", explanation = "(3×200 + 2×300) / 5 = (600+600)/5 = 1200/5 = 240.", difficulty = 2),

            q("mt_eq_1", "math_eq", "Решите уравнение: 3x − 7 = 2x + 5. Укажите корень.",
                correctShortAnswer = "12", explanation = "3x − 2x = 5 + 7 → x = 12."),
            q("mt_eq_2", "math_eq", "Решите неравенство 2x + 3 > 11. Укажите наименьшее целое решение.",
                listOf("a","b","c","d"), listOf("3","4","5","6"), "c",
                explanation = "2x > 8 → x > 4. Наименьшее целое число, большее 4, — это 5.", difficulty = 2),
            q("mt_eq_3", "math_eq", "Решите уравнение x² − 9 = 0. Укажите больший корень.",
                correctShortAnswer = "3", explanation = "x² = 9 → x = 3 или x = −3. Больший корень — 3.", difficulty = 2),

            q("mt_seq_1", "math_seq", "Арифметическая прогрессия задана условиями a₁ = 5, d = 3. Найдите a₁₀.",
                correctShortAnswer = "32", explanation = "aₙ = a₁ + (n−1)d = 5 + 9×3 = 32.", difficulty = 2),
            q("mt_seq_2", "math_seq", "Найдите сумму первых пяти членов геометрической прогрессии 2, 4, 8, 16, ...",
                listOf("a","b","c","d"), listOf("30","62","64","31"), "b",
                explanation = "2+4+8+16+32 = 62.", difficulty = 2),
            q("mt_seq_3", "math_seq", "Найдите d арифметической прогрессии, если a₁ = 2, a₅ = 18.",
                correctShortAnswer = "4", explanation = "a₅ = a₁ + 4d → 18 = 2 + 4d → d = 4.", difficulty = 2),

            q("mt_word_1", "math_word", "Велосипедист проехал 60 км за 4 часа. С какой средней скоростью он двигался?",
                correctShortAnswer = "15", explanation = "60 / 4 = 15 км/ч."),
            q("mt_word_2", "math_word", "Первый рабочий выполняет заказ за 6 дней, второй — за 12 дней. За сколько дней они выполнят заказ вместе?",
                listOf("a","b","c","d"), listOf("3","4","5","6"), "b",
                explanation = "1/6 + 1/12 = 1/4 в день. Время = 4 дня.", difficulty = 2),
            q("mt_word_3", "math_word", "Поезд прошёл 350 км за 5 часов, а затем ещё 150 км за 3 часа. Найдите среднюю скорость поезда за всё время.",
                correctShortAnswer = "62.5", explanation = "Общий путь 500 км, время 8 часов. 500/8 = 62.5 км/ч.", difficulty = 2),

            q("mt_func_1", "math_func", "График функции y = 2x − 3 пересекает ось Oy в точке с координатой y, равной:",
                listOf("a","b","c","d"), listOf("-3","0","2","3"), "a",
                explanation = "При x = 0 значение y = 2×0 − 3 = −3."),
            q("mt_func_2", "math_func", "Найдите значение функции y = x² − 4x + 3 при x = 1.",
                correctShortAnswer = "0", explanation = "1 − 4 + 3 = 0."),
            q("mt_func_3", "math_func", "При каком значении x функция y = 5x − 10 обращается в ноль?",
                correctShortAnswer = "2", explanation = "5x − 10 = 0 → x = 2."),

            q("mt_geo_1", "math_geo", "Сумма углов треугольника равна:",
                listOf("a","b","c"), listOf("90°","180°","360°"), "b",
                explanation = "Сумма внутренних углов любого треугольника на плоскости всегда равна 180°."),
            q("mt_geo_2", "math_geo", "Катеты прямоугольного треугольника равны 6 и 8. Найдите гипотенузу.",
                correctShortAnswer = "10", explanation = "По теореме Пифагора: √(36+64) = 10."),
            q("mt_geo_3", "math_geo", "Найдите площадь прямоугольника со сторонами 7 см и 5 см.",
                correctShortAnswer = "35", explanation = "Площадь прямоугольника = произведение сторон: 7×5 = 35 см²."),

            q("mt_prob_1", "math_prob", "В классе 25 учеников, среди них два близнеца. Класс случайным образом делят на две группы по 12 и 13 человек. Найдите вероятность того, что близнецы окажутся в одной группе.",
                listOf("a","b","c","d"), listOf("0.46","0.5","0.52","0.48"), "a",
                explanation = "P = (12/25)×(11/24) + (13/25)×(12/24) ≈ 0.46.", difficulty = 2),
            q("mt_prob_2", "math_prob", "В коробке 4 красных и 6 синих шаров. Найдите вероятность того, что наугад вынутый шар красный.",
                correctShortAnswer = "0.4", explanation = "P = 4 / (4+6) = 0.4."),
            q("mt_prob_3", "math_prob", "Монету бросают дважды. Найдите вероятность того, что оба раза выпадет орёл.",
                correctShortAnswer = "0.25", explanation = "P = 0.5 × 0.5 = 0.25.", difficulty = 2),

            q("mt_real_1", "math_real", "Тариф на такси: посадка 100 руб. + 20 руб. за км. Сколько будет стоить поездка на 12 км?",
                correctShortAnswer = "340", explanation = "100 + 20×12 = 340 рублей."),
            q("mt_real_2", "math_real", "Комната имеет форму прямоугольника 4 м × 5 м. Сколько потребуется банок краски, если одной хватает на 10 м²?",
                listOf("a","b","c","d"), listOf("1","2","3","4"), "b",
                explanation = "Площадь пола 4×5=20 м². 20 / 10 = 2 банки."),
            q("mt_real_3", "math_real", "Тариф на мобильную связь: 300 руб. абонплата + 3 руб. за минуту сверх 200 минут. Сколько заплатит абонент при 250 минутах разговора?",
                correctShortAnswer = "450", explanation = "300 + (250−200)×3 = 300 + 150 = 450 рублей.", difficulty = 2)
        )

        val rusQuestions = listOf(
            q("ru_orfo_1", "rus_orfo", "В каком слове пропущена буква Е: пр…образовать, пр…града, пр…рвать?",
                listOf("a","b","c"), listOf("пр_образовать","пр_града","пр_рвать"), "b",
                explanation = "«Преграда» пишется с «пре-» в значении «через, очень» — приставка при- здесь не подходит по смыслу."),
            q("ru_orfo_2", "rus_orfo", "В каком слове пишется НН: жаре...ый картофель, серебря...ый браслет, ветре...ый день?",
                listOf("a","b","c"), listOf("жаре_ый","серебря_ый","ветре_ый"), "b",
                explanation = "«Серебряный» — суффикс -ян-, пишется с одной Н как прилагательное, образованное от существительного."),
            q("ru_orfo_3", "rus_orfo", "Укажите слово, где на месте пропуска пишется буква О после шипящей: ш...рох, ш...пот, крыж...вник.",
                correctShortAnswer = "крыжовник", explanation = "В корне слова «крыжовник» после шипящей под ударением пишется О, это словарное слово-исключение."),

            q("ru_punct_1", "rus_punct", "Нужна ли запятая: 'Собираясь в поход мы тщательно проверили снаряжение'?",
                listOf("a","b"), listOf("Да, после «поход»","Нет, запятая не нужна"), "a",
                explanation = "Деепричастный оборот «Собираясь в поход» обособляется запятой."),
            q("ru_punct_2", "rus_punct", "Сколько запятых нужно в предложении 'Дождь который шёл всю ночь наконец прекратился'?",
                correctShortAnswer = "2", explanation = "Придаточная часть «который шёл всю ночь» выделяется запятыми с двух сторон."),
            q("ru_punct_3", "rus_punct", "Нужно ли тире: 'Москва — столица России'?",
                listOf("a","b"), listOf("Да","Нет"), "a",
                explanation = "Тире ставится между подлежащим и сказуемым, выраженными существительными в именительном падеже."),

            q("ru_lexic_1", "rus_lexic", "Подберите синоним к слову «беспечный»",
                listOf("a","b","c"), listOf("легкомысленный","аккуратный","трудолюбивый"), "a",
                explanation = "«Беспечный» и «легкомысленный» оба означают отсутствие заботы о последствиях."),
            q("ru_lexic_2", "rus_lexic", "Укажите слово с фразеологизмом, означающим «бездельничать»",
                listOf("a","b","c"), listOf("бить баклуши","держать слово","вешать нос"), "a",
                explanation = "«Бить баклуши» — устойчивое выражение со значением «ничего не делать, бездельничать»."),

            q("ru_syntax_1", "rus_syntax", "Определите вид связи в словосочетании «читать книгу»",
                listOf("a","b","c"), listOf("управление","согласование","примыкание"), "a",
                explanation = "В управлении зависимое слово ставится в определённом падеже, здесь — винительном («книгу»)."),
            q("ru_syntax_2", "rus_syntax", "Сколько грамматических основ в предложении 'Ветер утих, и на небе показалось солнце'?",
                correctShortAnswer = "2", explanation = "Две основы: «ветер утих» и «солнце показалось», предложение сложносочинённое."),

            q("ru_speech_1", "rus_speech", "Как называется троп в выражении «золотые руки»?",
                listOf("a","b","c"), listOf("метафора","гипербола","олицетворение"), "a",
                explanation = "«Золотые руки» — скрытое сравнение по признаку ценности, это метафора."),
            q("ru_speech_2", "rus_speech", "Какое средство выразительности используется во фразе «миллион алых роз»?",
                listOf("a","b","c"), listOf("гипербола","литота","антитеза"), "a",
                explanation = "Явное преувеличение количества — гипербола.")
        )

        val physQuestions = listOf(
            q("ph_mech_1", "phys_mech", "Тело равномерно движется со скоростью 5 м/с. Какой путь оно пройдёт за 20 секунд?",
                correctShortAnswer = "100", explanation = "s = v×t = 5×20 = 100 метров."),
            q("ph_mech_2", "phys_mech", "Чему равна масса тела, если сила 20 Н сообщает ему ускорение 4 м/с²?",
                correctShortAnswer = "5", explanation = "По второму закону Ньютона m = F/a = 20/4 = 5 кг."),
            q("ph_mech_3", "phys_mech", "Какая величина измеряется в ньютонах?",
                listOf("a","b","c"), listOf("Сила","Масса","Скорость"), "a",
                explanation = "Ньютон (Н) — единица измерения силы в СИ."),

            q("ph_thermal_1", "phys_thermal", "Сколько энергии нужно, чтобы нагреть 2 кг воды на 10°C (удельная теплоёмкость воды 4200 Дж/(кг·°C))?",
                correctShortAnswer = "84000", explanation = "Q = c×m×ΔT = 4200×2×10 = 84000 Дж."),
            q("ph_thermal_2", "phys_thermal", "При какой температуре по шкале Цельсия кипит вода при нормальном атмосферном давлении?",
                correctShortAnswer = "100", explanation = "Температура кипения воды при нормальном давлении — 100°C."),

            q("ph_electro_1", "phys_electro", "Найдите силу тока в цепи, если напряжение 12 В, а сопротивление 4 Ом.",
                correctShortAnswer = "3", explanation = "По закону Ома I = U/R = 12/4 = 3 А."),
            q("ph_electro_2", "phys_electro", "Как называется единица измерения электрического сопротивления?",
                listOf("a","b","c"), listOf("Ом","Ампер","Вольт"), "a",
                explanation = "Ом (Ом) — единица измерения электрического сопротивления."),

            q("ph_optics_1", "phys_optics", "Как называется явление изменения направления света при переходе из одной среды в другую?",
                listOf("a","b","c"), listOf("Преломление","Отражение","Дифракция"), "a",
                explanation = "Изменение направления луча на границе двух сред называется преломлением света.")
        )

        db.subjectDao().upsertAll(subjects)
        db.topicDao().upsertAll(topics)
        db.questionDao().upsertAll(mathQuestions + rusQuestions + physQuestions)

        db.achievementDao().upsertAll(
            listOf(
                AchievementEntity("streak_3", "Учёба 3 дня подряд", "Продолжай в том же духе!", 3, 3, true),
                AchievementEntity("streak_7", "Учёба 7 дней подряд", "Неделя занятий подряд", 3, 7, false),
                AchievementEntity("tests_50", "50 тестов решено", "Решите 50 тестов", 10, 50, false),
                AchievementEntity("math_genius", "Математический гений", "100% по математике", 73, 100, false),
                AchievementEntity("oge_master", "Мастер ОГЭ", "Завершите все темы ОГЭ", 2, 10, false)
            )
        )
    }
}
