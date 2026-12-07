package com.example.caliform.data

import com.example.caliform.i18n.AppLanguage
import com.example.caliform.model.BodyArea
import com.example.caliform.model.ChatMessage
import com.example.caliform.model.DifficultyLevel
import com.example.caliform.model.DurationCategory
import com.example.caliform.model.Equipment
import com.example.caliform.model.Exercise
import com.example.caliform.model.HistoryRecord
import com.example.caliform.model.MissionStatus
import com.example.caliform.model.UserProfile
import com.example.caliform.model.Workout
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

object CaliformAiBrain {

    /**
     * Deteção semântica e determinística de nível solicitado pelo aluno (suporta termos multilingues),
     * suportando vasta gama de vocabulário e negações:
     * - Intermédio / Médio / Moderado / Intermediate / Intermédiaire / Intermedio
     * - Iniciante / Fácil / Suave / Beginner / Débutant / Principiante
     * - Avançado / Profissional / Difícil / Advanced / Avancé / Avanzado
     */
    fun detectRequestedDifficulty(prompt: String): DifficultyLevel? {
        val lower = prompt.lowercase().trim()

        // 1. Deteção de negações de nível iniciante / fácil
        val hasNegativeIniciante = lower.contains("não iniciante") || lower.contains("nao iniciante") ||
            lower.contains("não quero iniciante") || lower.contains("nao quero iniciante") ||
            lower.contains("sem ser iniciante") || lower.contains("nada de iniciante") ||
            lower.contains("nada iniciante") || lower.contains("nem iniciante") ||
            lower.contains("não fácil") || lower.contains("nao facil") ||
            lower.contains("sem ser fácil") || lower.contains("sem ser facil") ||
            lower.contains("não quero fácil") || lower.contains("nao quero facil") ||
            lower.contains("nada de fácil") || lower.contains("nada facil") ||
            lower.contains("não básico") || lower.contains("nao basico") ||
            lower.contains("fora do iniciante") || lower.contains("chega de iniciante") ||
            lower.contains("not beginner") || lower.contains("no beginner") || lower.contains("not easy") ||
            lower.contains("pas débutant") || lower.contains("pas debutant") ||
            lower.contains("no principiante") || lower.contains("no fácil") || lower.contains("no facil") ||
            lower.contains("не початк") || lower.contains("не начинающ")

        // 2. Deteção de termos de nível Intermédio / Médio / Moderado
        val hasIntermediateWords = lower.contains("interméd") || lower.contains("intermed") ||
            lower.contains("intermediar") || lower.contains("médio") || lower.contains("medio") ||
            lower.contains("média") || lower.contains("media") || lower.contains("moderado") ||
            lower.contains("moderada") || lower.contains("moderate") ||
            lower.contains("equilibrado") || lower.contains("equilibrada") ||
            lower.contains("nível 2") || lower.contains("nivel 2") ||
            lower.contains("level 2") || lower.contains("niveau 2") ||
            lower.contains("nem fácil nem difícil") || lower.contains("nem facil nem dificil") ||
            lower.contains("meio termo") || lower.contains("medium") ||
            lower.contains("середн") || lower.contains("средн") ||
            lower.contains("рівень 2") || lower.contains("уровень 2")

        // 3. Deteção de termos de nível Avançado / Difícil / Profissional
        val hasAdvancedWords = lower.contains("avançad") || lower.contains("avancad") ||
            lower.contains("avanc") || lower.contains("advanced") || lower.contains("avanzad") ||
            lower.contains("profissional") || lower.contains("profisional") ||
            lower.contains("difícil") || lower.contains("dificil") ||
            lower.contains("difíceis") || lower.contains("dificeis") ||
            lower.contains("difficile") || lower.contains("pesado") || lower.contains("pesada") ||
            lower.contains("puxado") || lower.contains("puxada") ||
            lower.contains("hardcore") || lower.contains("extremo") || lower.contains("extreme") ||
            lower.contains("bruto") || lower.contains("nível 3") || lower.contains("nivel 3") ||
            lower.contains("level 3") || lower.contains("niveau 3") ||
            lower.contains("máximo") || lower.contains("maximo") ||
            lower.contains("просунут") || lower.contains("складн") ||
            lower.contains("продвинут") || lower.contains("сложн") ||
            lower.contains("рівень 3") || lower.contains("уровень 3") ||
            (lower.contains("pro") && (
                lower.contains("nível pro") || lower.contains("nivel pro") ||
                    lower.contains("modo pro") || lower.contains("treino pro") ||
                    lower.contains("missão pro") || lower.contains("sou pro") ||
                    lower.contains("pro level") || lower.contains("nivel pro")
                ))

        // 4. Deteção de termos de nível Iniciante / Fácil / Leve
        val hasBeginnerWords = lower.contains("iniciante") || lower.contains("iniciação") ||
            lower.contains("iniciacao") || lower.contains("fácil") || lower.contains("facil") ||
            lower.contains("fáceis") || lower.contains("faceis") || lower.contains("básico") ||
            lower.contains("basico") || lower.contains("suave") || lower.contains("tranquil") ||
            lower.contains("nível 1") || lower.contains("nivel 1") || lower.contains("do zero") ||
            lower.contains("começar do zero") || lower.contains("comecar do zero") ||
            lower.contains("beginner") || lower.contains("easy") || lower.contains("level 1") ||
            lower.contains("débutant") || lower.contains("debutant") || lower.contains("niveau 1") ||
            lower.contains("principiante") || lower.contains("gentle") ||
            lower.contains("початк") || lower.contains("легк") ||
            lower.contains("начинающ") || lower.contains("базов") ||
            lower.contains("рівень 1") || lower.contains("уровень 1")

        if (hasNegativeIniciante && !hasAdvancedWords) {
            return DifficultyLevel.INTERMEDIATE
        }
        if (hasIntermediateWords && !hasAdvancedWords) {
            return DifficultyLevel.INTERMEDIATE
        }
        if (hasAdvancedWords && !hasIntermediateWords && !hasNegativeIniciante) {
            return DifficultyLevel.ADVANCED
        }
        if (hasBeginnerWords && !hasNegativeIniciante && !hasIntermediateWords && !hasAdvancedWords) {
            return DifficultyLevel.BEGINNER
        }
        if (hasIntermediateWords) {
            return DifficultyLevel.INTERMEDIATE
        }
        if (hasAdvancedWords) {
            return DifficultyLevel.ADVANCED
        }
        if (hasBeginnerWords && !hasNegativeIniciante) {
            return DifficultyLevel.BEGINNER
        }
        return null
    }

    /**
     * Processa a mensagem do aluno com compreensão contextual profunda nos 6 idiomas offline.
     */
    fun processUserMessage(
        userPrompt: String,
        currentUser: UserProfile,
        historyList: List<HistoryRecord>,
        chatHistory: List<ChatMessage>,
        language: AppLanguage = AppLanguage.PT
    ): ChatMessage {
        val lower = userPrompt.lowercase().trim()
        val timeNow = SimpleDateFormat("HH:mm", language.javaLocale()).format(Date())
        val recentHistory = historyList.firstOrNull()
        val langCode = language.code.substringBefore('-').lowercase()

        var replyText = ""
        var recommendedWorkout: Workout? = null

        val requestedDifficulty = detectRequestedDifficulty(lower)

        val isInjuryOrRehab = lower.contains("lesion") || lower.contains("lesão") || lower.contains("lesao") ||
            lower.contains("injury") || lower.contains("injured") || lower.contains("pain") ||
            lower.contains("blessure") || lower.contains("douleur") || lower.contains("lesión") ||
            lower.contains("dor") || lower.contains("dores") || lower.contains("mago") ||
            (lower.contains("repor") && (lower.contains("força") || lower.contains("forca") || lower.contains("energia"))) ||
            (lower.contains("começar") && lower.contains("leve")) ||
            (lower.contains("retoma") && lower.contains("leve")) ||
            lower.contains("reabilit") || lower.contains("rehab") || lower.contains("recovery") ||
            lower.contains("machuc") ||
            lower.contains("травм") || lower.contains("біль") || lower.contains("болит") ||
            lower.contains("віднов") || lower.contains("восстанов")

        val extractedMinutes = extractCustomMinutes(lower)

        val isReturningAfterBreak = lower.contains("parado") || lower.contains("recomeçar") ||
            lower.contains("voltar") || lower.contains("meses") || lower.contains("enferruj") ||
            lower.contains("destrein") || lower.contains("break") || lower.contains("restart") ||
            lower.contains("reprise") || lower.contains("volver") ||
            lower.contains("перерв") || lower.contains("перерыв") || lower.contains("повернут") || lower.contains("вернут")

        val isFatigued = lower.contains("cansad") || lower.contains("moído") || lower.contains("exausto") ||
            lower.contains("dor muscular") || lower.contains("fadiga") || lower.contains("sem energia") ||
            lower.contains("tired") || lower.contains("sore") || lower.contains("fatigu") ||
            lower.contains("втом") || lower.contains("устал")

        val isMuscleUp = lower.contains("muscle") || lower.contains("muscle-up") || lower.contains("muscle up") ||
            lower.contains("вихід сил") || lower.contains("выход сил")
        val isLsit = lower.contains("l-sit") || lower.contains("lsit")
        val isDragonFlag = lower.contains("dragon") || lower.contains("bruce lee")

        val mentionsBarra175 = lower.contains("1.75") || lower.contains("barra baixa") ||
            lower.contains("australian") || lower.contains("low bar") || lower.contains("barre basse") ||
            lower.contains("низьк") || lower.contains("низк")
        val mentionsBarra225 = lower.contains("2.25") || lower.contains("barra alta") ||
            lower.contains("elevações") || lower.contains("pull-up") || lower.contains("traction") ||
            lower.contains("dominada") || lower.contains("турнік") || lower.contains("турник") ||
            lower.contains("підтягув") || lower.contains("подтягив")
        val mentionsParalelas = lower.contains("paralela") || lower.contains("parall") ||
            lower.contains("1m") || lower.contains("1м") || lower.contains("fundos") || lower.contains("dips") ||
            lower.contains("брус")
        val mentionsBanco = lower.contains("banco") || lower.contains("bench") || lower.contains("banc") ||
            lower.contains("abdominal") || lower.contains("abdo") || lower.contains("core") ||
            lower.contains("лавк") || lower.contains("скам") || lower.contains("прес")
        val mentionsHistoryRecall = lower.contains("ontem") || lower.contains("último") ||
            lower.contains("passado") || lower.contains("yesterday") || lower.contains("last") ||
            lower.contains("hier") || lower.contains("ayer") ||
            lower.contains("вчора") || lower.contains("вчера")

        when {
            isInjuryOrRehab -> {
                replyText = when (langCode) {
                    "pt" -> "Lamento a tua lesão, ${currentUser.name}. Para recuperar sem risco:\n" +
                        "• Evita saltos ou fundos pesados.\n" +
                        "• Usa a Barra 1.75m com pés no chão para tirar carga.\n" +
                        "• Pranchas e banco leves sem forçar articulações.\n\n" +
                        "Preparei este treino leve (15 min). Se doer, pára logo."
                    "fr" -> "Désolé pour ta blessure, ${currentUser.name}. Pour récupérer sans risque :\n" +
                        "• Évite les sauts et les dips lourds.\n" +
                        "• Utilise la Barre 1.75m avec pieds au sol pour alléger la charge.\n" +
                        "• Gainage doux et banc sans forcer sur les articulations.\n\n" +
                        "Voici cette séance douce de 15 min. Arrête tout de suite en cas de douleur."
                    "es" -> "Siento lo de tu lesión, ${currentUser.name}. Para recuperarte sin riesgos:\n" +
                        "• Evita saltos o fondos pesados.\n" +
                        "• Usa la Barra 1.75m con los pies apoyados para reducir carga.\n" +
                        "• Planchas y banco suaves sin forzar articulaciones.\n\n" +
                        "Preparé este entreno suave de 15 min. Si duele, detente de inmediato."
                    "uk", "ua" -> "Прикро через травму, ${currentUser.name}. Для безпечного відновлення:\n" +
                        "• Уникай стрибків і важких віджимань на брусах.\n" +
                        "• Використовуй перекладину 1.75м зі стопами на землі, щоб зменшити навантаження.\n" +
                        "• Легкі вправи на прес і планка без перевантаження суглобів.\n\n" +
                        "Я підготував це щадне тренування (15 хв). При різкому болю одразу зупинись."
                    "ru" -> "Сожалею о травме, ${currentUser.name}. Для безопасного восстановления:\n" +
                        "• Избегай прыжков и тяжелых отжиманий на брусьях.\n" +
                        "• Используй турник 1.75м с опорой стоп на землю для снижения нагрузки.\n" +
                        "• Легкая планка и упражнения на скамье без нагрузки на суставы.\n\n" +
                        "Я подготовил эту щадящую тренировку (15 мин). При острой боли сразу остановись."
                    else -> "Sorry about your injury, ${currentUser.name}. To recover safely:\n" +
                        "• Avoid jumps or heavy dips.\n" +
                        "• Use the 1.75m Bar with feet planted to reduce load.\n" +
                        "• Light bench core work and gentle planks without straining joints.\n\n" +
                        "I built this gentle 15 min routine. Stop immediately if you feel sharp pain."
                }

                recommendedWorkout = Workout(
                    id = "rehab_mission_" + UUID.randomUUID().toString().take(6),
                    title = when (langCode) {
                        "pt" -> "Reabilitação Leve: Retoma Segura"
                        "fr" -> "Rééducation Douce : Reprise Sûre"
                        "es" -> "Rehabilitación Suave: Vuelta Segura"
                        "uk", "ua" -> "Легка реабілітація: безпечне повернення"
                        "ru" -> "Мягкая реабилитация: безопасный старт"
                        else -> "Gentle Rehab: Safe Return"
                    },
                    subtitle = when (langCode) {
                        "pt" -> "Baixo impacto na barra 1.75m, banco e solo"
                        "fr" -> "Faible impact sur barre 1.75m, banc et sol"
                        "es" -> "Bajo impacto en barra 1.75m, banco y suelo"
                        "uk", "ua" -> "Низьке навантаження: 1.75м, лавка та земля"
                        "ru" -> "Щадящая нагрузка: 1.75м, скамья и земля"
                        else -> "Low impact on 1.75m bar, bench and floor"
                    },
                    durationCategory = DurationCategory.FIFTEEN_MIN,
                    durationMinutes = 15,
                    difficulty = DifficultyLevel.BEGINNER,
                    bodyArea = BodyArea.FULL_BODY_SKILLS,
                    equipmentNeeded = listOf(Equipment.BARRA_175, Equipment.BANCO_ABDOMINAIS, Equipment.SOLO),
                    description = when (langCode) {
                        "pt" -> "Remadas assistidas na barra 1.75m, abdominais no banco e prancha suave."
                        "fr" -> "Rowing assisté sur barre 1.75m, abdos au banc et planche douce."
                        "es" -> "Remos asistidos en barra 1.75m, abdominales en banco y plancha suave."
                        "uk", "ua" -> "Підтягування з опорою на 1.75м, скручування на лавці та легка планка."
                        "ru" -> "Подтягивания с опорой на 1.75м, скручивания на скамье и легкая планка."
                        else -> "Assisted rows on the 1.75m bar, bench crunches and gentle plank."
                    },
                    exerciseIds = listOf("remada_barra_175", "abdominais_banco", "plank_solo"),
                    rounds = 2,
                    workSecPerExercise = 30,
                    restSecBetweenExercises = 35,
                    calorieBurnEstimate = 85,
                    isAiGenerated = true,
                    isRecoveryWorkout = true
                )
            }

            requestedDifficulty != null -> {
                when (requestedDifficulty) {
                    DifficultyLevel.INTERMEDIATE -> {
                        val missionMins = 15
                        val pts = CaliformRepository.calculateMissionPoints(missionMins, DifficultyLevel.INTERMEDIATE)
                        replyText = when (langCode) {
                            "pt" -> "Certo, ${currentUser.name}! Treino de Nível Intermédio.\n" +
                                "Fundos nas Paralelas 1m, elevações na Barra 2.25m e pernas no Banco.\n" +
                                "Vale +$pts pontos."
                            "fr" -> "Compris, ${currentUser.name} ! Séance Niveau Intermédiaire prête.\n" +
                                "Dips aux Parallèles 1m, tractions Barre 2.25m et relevés au Banc.\n" +
                                "Rapporte +$pts points."
                            "es" -> "Entendido, ${currentUser.name}. Entreno de Nivel Intermedio listo.\n" +
                                "Fondos en Paralelas 1m, dominadas en Barra 2.25m y piernas en Banco.\n" +
                                "Vale +$pts puntos."
                            "uk", "ua" -> "Зрозуміло, ${currentUser.name}! Тренування Середнього рівня готове.\n" +
                                "Віджимання на брусах 1м, підтягування на турніку 2.25м та підйом ніг на лавці.\n" +
                                "Принесе +$pts балів."
                            "ru" -> "Принято, ${currentUser.name}! Тренировка Среднего уровня готова.\n" +
                                "Отжимания на брусьях 1м, подтягивания на турнике 2.25м и подъем ног на скамье.\n" +
                                "Даст +$pts очков."
                            else -> "Got it, ${currentUser.name}! Intermediate Level workout ready.\n" +
                                "1m Parallel bar dips, 2.25m bar pull-ups and bench leg raises.\n" +
                                "Worth +$pts points."
                        }

                        recommendedWorkout = Workout(
                            id = "interm_mission_" + UUID.randomUUID().toString().take(6),
                            title = when (langCode) {
                                "pt" -> "Missão Intermédia: Potência"
                                "fr" -> "Mission Intermédiaire : Puissance"
                                "es" -> "Misión Intermedia: Potencia"
                                "uk", "ua" -> "Середня місія: Потужність"
                                "ru" -> "Средняя миссия: Мощь"
                                else -> "Intermediate Mission: Power"
                            },
                            subtitle = when (langCode) {
                                "pt" -> "Paralelas 1m, Barra 2.25m e Banco"
                                "fr" -> "Parallèles 1m, Barre 2.25m & Banc"
                                "es" -> "Paralelas 1m, Barra 2.25m y Banco"
                                "uk", "ua" -> "Бруси 1м, турнік 2.25м і лавка"
                                "ru" -> "Брусья 1м, турник 2.25м и скамья"
                                else -> "Parallels 1m, Bar 2.25m & Bench"
                            },
                            durationCategory = DurationCategory.FIFTEEN_MIN,
                            durationMinutes = missionMins,
                            difficulty = DifficultyLevel.INTERMEDIATE,
                            bodyArea = BodyArea.FULL_BODY_SKILLS,
                            equipmentNeeded = listOf(Equipment.PARALELAS_1M, Equipment.BARRA_225, Equipment.BANCO_ABDOMINAIS),
                            description = when (langCode) {
                                "pt" -> "Fundos nas paralelas 1m, elevações na barra 2.25m e pernas no banco."
                                "fr" -> "Dips aux parallèles 1m, tractions à la barre 2.25m et relevés sur banc."
                                "es" -> "Fondos en paralelas 1m, dominadas en barra 2.25m y piernas en banco."
                                "uk", "ua" -> "Віджимання на брусах 1м, підтягування 2.25м і підйоми ніг на лавці."
                                "ru" -> "Отжимания на брусьях 1м, подтягивания 2.25м и подъемы ног на скамье."
                                else -> "Dips on 1m parallel bars, pull-ups on 2.25m bar and bench leg raises."
                            },
                            exerciseIds = listOf("dips_paralelas_1m", "elevacoes_barra_225", "elevacao_pernas_banco"),
                            rounds = 3,
                            workSecPerExercise = 40,
                            restSecBetweenExercises = 25,
                            calorieBurnEstimate = 165,
                            isAiGenerated = true
                        )
                    }

                    DifficultyLevel.ADVANCED -> {
                        val missionMins = 20
                        val pts = CaliformRepository.calculateMissionPoints(missionMins, DifficultyLevel.ADVANCED)
                        replyText = when (langCode) {
                            "pt" -> "Nível Avançado, ${currentUser.name}!\n" +
                                "Muscle-ups na Barra 2.25m, Dragon Flag no Banco e L-Sit nas Paralelas 1m.\n" +
                                "Vale +$pts pontos."
                            "fr" -> "Niveau Avancé, ${currentUser.name} !\n" +
                                "Muscle-ups Barre 2.25m, Dragon Flag sur Banc et L-Sit aux Parallèles 1m.\n" +
                                "Rapporte +$pts points."
                            "es" -> "Nivel Avanzado, ${currentUser.name}.\n" +
                                "Muscle-ups en Barra 2.25m, Dragon Flag en Banco y L-Sit en Paralelas 1m.\n" +
                                "Vale +$pts puntos."
                            "uk", "ua" -> "Просунутий рівень, ${currentUser.name}!\n" +
                                "Виходи силою на 2.25м, Dragon Flag на лавці та L-Sit на брусах 1м.\n" +
                                "Принесе +$pts балів."
                            "ru" -> "Продвинутый уровень, ${currentUser.name}!\n" +
                                "Выходы силой на 2.25м, Dragon Flag на скамье и L-Sit на брусьях 1м.\n" +
                                "Даст +$pts очков."
                            else -> "Advanced Level, ${currentUser.name}!\n" +
                                "Muscle-ups on the 2.25m Bar, Dragon Flag on Bench and L-Sit on 1m Parallels.\n" +
                                "Worth +$pts points."
                        }

                        recommendedWorkout = Workout(
                            id = "adv_mission_" + UUID.randomUUID().toString().take(6),
                            title = when (langCode) {
                                "pt" -> "Missão Avançada: Força Explosiva"
                                "fr" -> "Mission Avancée : Force Explosive"
                                "es" -> "Misión Avanzada: Fuerza Explosiva"
                                "uk", "ua" -> "Просунута місія: Вибухова сила"
                                "ru" -> "Продвинутая миссия: Взрывная сила"
                                else -> "Advanced Mission: Explosive Strength"
                            },
                            subtitle = when (langCode) {
                                "pt" -> "Barra 2.25m, Banco e Paralelas 1m"
                                "fr" -> "Barre 2.25m, Banc & Parallèles 1m"
                                "es" -> "Barra 2.25m, Banco y Paralelas 1m"
                                "uk", "ua" -> "Турнік 2.25м, лавка та бруси 1м"
                                "ru" -> "Турник 2.25м, скамья и брусья 1м"
                                else -> "Bar 2.25m, Bench & Parallels 1m"
                            },
                            durationCategory = DurationCategory.THIRTY_MIN,
                            durationMinutes = missionMins,
                            difficulty = DifficultyLevel.ADVANCED,
                            bodyArea = BodyArea.FULL_BODY_SKILLS,
                            equipmentNeeded = listOf(Equipment.BARRA_225, Equipment.BANCO_ABDOMINAIS, Equipment.PARALELAS_1M),
                            description = when (langCode) {
                                "pt" -> "Muscle-ups 2.25m, L-sit nas paralelas 1m e Dragon Flag no banco."
                                "fr" -> "Muscle-ups 2.25m, L-sit parallèles 1m et Dragon Flag sur banc."
                                "es" -> "Muscle-ups 2.25m, L-sit en paralelas 1m y Dragon Flag en banco."
                                "uk", "ua" -> "Виходи силою 2.25м, L-sit на брусах 1м і Dragon Flag на лавці."
                                "ru" -> "Выходы силой 2.25м, L-sit на брусьях 1м и Dragon Flag на скамье."
                                else -> "2.25m Muscle-ups, 1m parallel bar L-sit and Dragon Flag on bench."
                            },
                            exerciseIds = listOf("muscle_up_barra_225", "dragon_flag_banco", "lsit_paralelas_1m"),
                            rounds = 4,
                            workSecPerExercise = 45,
                            restSecBetweenExercises = 35,
                            calorieBurnEstimate = 220,
                            isAiGenerated = true
                        )
                    }

                    DifficultyLevel.BEGINNER -> {
                        val missionMins = 15
                        val pts = CaliformRepository.calculateMissionPoints(missionMins, DifficultyLevel.BEGINNER)
                        replyText = when (langCode) {
                            "pt" -> "Perfeito, ${currentUser.name}! Treino Iniciante.\n" +
                                "Remadas e flexões na Barra 1.75m mais abdominais no Banco.\n" +
                                "Vale +$pts pontos."
                            "fr" -> "Parfait, ${currentUser.name} ! Séance Débutant.\n" +
                                "Rowing et pompes sur Barre 1.75m plus abdos sur Banc.\n" +
                                "Rapporte +$pts points."
                            "es" -> "Perfecto, ${currentUser.name}. Entreno Principiante.\n" +
                                "Remos y flexiones en Barra 1.75m más abdominales en Banco.\n" +
                                "Vale +$pts puntos."
                            "uk", "ua" -> "Чудово, ${currentUser.name}! Тренування Початкового рівня.\n" +
                                "Тяги та віджимання на перекладині 1.75м і прес на лавці.\n" +
                                "Принесе +$pts балів."
                            "ru" -> "Отлично, ${currentUser.name}! Тренировка Начального уровня.\n" +
                                "Тяги и отжимания на турнике 1.75м плюс пресс на скамье.\n" +
                                "Даст +$pts очков."
                            else -> "Great, ${currentUser.name}! Beginner workout.\n" +
                                "Rows and incline push-ups on 1.75m Bar plus bench crunches.\n" +
                                "Worth +$pts points."
                        }

                        recommendedWorkout = Workout(
                            id = "beg_mission_" + UUID.randomUUID().toString().take(6),
                            title = when (langCode) {
                                "pt" -> "Missão Iniciante: Base Segura"
                                "fr" -> "Mission Débutant : Base Solide"
                                "es" -> "Misión Principiante: Base Segura"
                                "uk", "ua" -> "Початкова місія: Міцна база"
                                "ru" -> "Начальная миссия: Прочная база"
                                else -> "Beginner Mission: Solid Base"
                            },
                            subtitle = when (langCode) {
                                "pt" -> "Barra 1.75m, Banco e Solo"
                                "fr" -> "Barre 1.75m, Banc & Sol"
                                "es" -> "Barra 1.75m, Banco y Suelo"
                                "uk", "ua" -> "Перекладина 1.75м, лавка та земля"
                                "ru" -> "Турник 1.75м, скамья и земля"
                                else -> "Bar 1.75m, Bench & Floor"
                            },
                            durationCategory = DurationCategory.FIFTEEN_MIN,
                            durationMinutes = missionMins,
                            difficulty = DifficultyLevel.BEGINNER,
                            bodyArea = BodyArea.FULL_BODY_SKILLS,
                            equipmentNeeded = listOf(Equipment.BARRA_175, Equipment.BANCO_ABDOMINAIS, Equipment.SOLO),
                            description = when (langCode) {
                                "pt" -> "Remadas e flexões na barra 1.75m com abdominais no banco."
                                "fr" -> "Rowing et pompes sur barre 1.75m avec abdos sur banc."
                                "es" -> "Remos y flexiones en barra 1.75m con abdominales en banco."
                                "uk", "ua" -> "Австралійські тяги та віджимання 1.75м із пресом на лавці."
                                "ru" -> "Австралийские тяги и отжимания 1.75м с прессом на скамье."
                                else -> "Rows and push-ups on 1.75m bar with bench crunches."
                            },
                            exerciseIds = listOf("remada_barra_175", "flexao_barra_175", "abdominais_banco"),
                            rounds = 3,
                            workSecPerExercise = 35,
                            restSecBetweenExercises = 25,
                            calorieBurnEstimate = 110,
                            isAiGenerated = true
                        )
                    }
                }
            }

            extractedMinutes != null -> {
                val mins = extractedMinutes
                val hoursText = when {
                    mins >= 120 -> when (langCode) {
                        "pt", "es" -> "2 horas"
                        "fr" -> "2 heures"
                        "uk", "ua" -> "2 години"
                        "ru" -> "2 часа"
                        else -> "2 hours"
                    }
                    mins >= 60 -> "${mins / 60}h ${if (mins % 60 > 0) "${mins % 60}m" else ""}".trim()
                    else -> when (langCode) {
                        "uk", "ua" -> "$mins хв"
                        "ru" -> "$mins мин"
                        else -> "$mins min"
                    }
                }

                val rounds = when {
                    mins <= 10 -> 2
                    mins <= 20 -> 3
                    mins <= 45 -> 4
                    mins <= 90 -> 6
                    else -> 8
                }

                replyText = when (langCode) {
                    "pt" -> "Treino de $hoursText ($mins min) pronto, ${currentUser.name}.\n" +
                        "• 15% aquecimento (barra 1.75m)\n" +
                        "• 70% força (paralelas 1m, barra 2.25m, banco)\n" +
                        "• 15% alongamentos"
                    "fr" -> "Séance de $hoursText ($mins min) prête, ${currentUser.name}.\n" +
                        "• 15% échauffement (barre 1.75m)\n" +
                        "• 70% force (parallèles 1m, barre 2.25m, banc)\n" +
                        "• 15% étirements"
                    "es" -> "Entreno de $hoursText ($mins min) listo, ${currentUser.name}.\n" +
                        "• 15% calentamiento (barra 1.75m)\n" +
                        "• 70% fuerza (paralelas 1m, barra 2.25m, banco)\n" +
                        "• 15% estiramientos"
                    "uk", "ua" -> "Тренування на $hoursText ($mins хв) готове, ${currentUser.name}.\n" +
                        "• 15% розминка (перекладина 1.75м)\n" +
                        "• 70% сила (бруси 1м, турнік 2.25м, лавка)\n" +
                        "• 15% розтяжка"
                    "ru" -> "Тренировка на $hoursText ($mins мин) готова, ${currentUser.name}.\n" +
                        "• 15% разминка (турник 1.75м)\n" +
                        "• 70% сила (брусья 1м, турник 2.25м, скамья)\n" +
                        "• 15% растяжка"
                    else -> "Your $hoursText ($mins min) session is ready, ${currentUser.name}.\n" +
                        "• 15% warm-up (1.75m bar)\n" +
                        "• 70% strength (1m parallels, 2.25m bar, bench)\n" +
                        "• 15% cool-down stretches"
                }

                recommendedWorkout = Workout(
                    id = "custom_time_" + UUID.randomUUID().toString().take(6),
                    title = when (langCode) {
                        "pt" -> "Treino $hoursText ($mins min)"
                        "fr" -> "Séance $hoursText ($mins min)"
                        "es" -> "Entreno $hoursText ($mins min)"
                        "uk", "ua" -> "Тренування $hoursText ($mins хв)"
                        "ru" -> "Тренировка $hoursText ($mins мин)"
                        else -> "$hoursText Workout ($mins min)"
                    },
                    subtitle = when (langCode) {
                        "pt" -> "Todos os aparelhos do parque"
                        "fr" -> "Tous les agrès du parc"
                        "es" -> "Todos los aparatos del parque"
                        "uk", "ua" -> "Усі снаряди майданчика"
                        "ru" -> "Все снаряды площадки"
                        else -> "All park equipment"
                    },
                    durationCategory = if (mins >= 120) DurationCategory.TWO_HOURS else if (mins >= 60) DurationCategory.SIXTY_MIN else DurationCategory.THIRTY_MIN,
                    durationMinutes = mins,
                    difficulty = inferDifficultyFromProfile(currentUser.nivelBase.ifBlank { currentUser.studentLevel }),
                    bodyArea = BodyArea.FULL_BODY_SKILLS,
                    equipmentNeeded = listOf(Equipment.BARRA_175, Equipment.BARRA_225, Equipment.PARALELAS_1M, Equipment.BANCO_ABDOMINAIS, Equipment.SOLO),
                    description = when (langCode) {
                        "pt" -> "Rotina de $mins minutos nos equipamentos do parque com pausas equilibradas."
                        "fr" -> "Programme de $mins minutes sur les agrès du parc avec repos équilibrés."
                        "es" -> "Rutina de $mins minutos en los aparatos del parque con descansos equilibrados."
                        "uk", "ua" -> "Програма на $mins хвилин на снарядах майданчика зі збалансованим відпочинком."
                        "ru" -> "Программа на $mins минут на снарядах площадки со сбалансированным отдыхом."
                        else -> "$mins-minute park equipment routine with balanced rest periods."
                    },
                    exerciseIds = listOf("elevacoes_barra_225", "dips_paralelas_1m", "remada_barra_175", "elevacao_pernas_banco", "pushup_solo", "squat_solo"),
                    rounds = rounds,
                    workSecPerExercise = 45,
                    restSecBetweenExercises = 35,
                    calorieBurnEstimate = mins * 9,
                    isAiGenerated = true
                )
            }

            isReturningAfterBreak -> {
                replyText = when (langCode) {
                    "pt" -> "Bem-vindo de volta, ${currentUser.name}!\n" +
                        "Retoma sem exagerar: 3 séries com margem de esforço para acordar os músculos sem dores fortes."
                    "fr" -> "Bon retour, ${currentUser.name} !\n" +
                        "Reprise progressive : 3 séries propres avec marge d'effort pour réveiller les muscles sans excès."
                    "es" -> "Bienvenido de nuevo, ${currentUser.name}.\n" +
                        "Vuelve sin excesos: 3 series controladas para activar los músculos sin sobrecarga."
                    "uk", "ua" -> "З поверненням, ${currentUser.name}!\n" +
                        "Повертайся поступово: 3 підходи із запасом сил, щоб активувати м'язи без перевантаження."
                    "ru" -> "С возвращением, ${currentUser.name}!\n" +
                        "Возвращайся плавно: 3 подхода с запасом усилий, чтобы включить мышцы без перегрузки."
                    else -> "Welcome back, ${currentUser.name}!\n" +
                        "Ease back in: 3 sets with clean form and effort in reserve to wake up your muscles safely."
                }

                recommendedWorkout = Workout(
                    id = "return_mission_" + UUID.randomUUID().toString().take(6),
                    title = when (langCode) {
                        "pt" -> "Retoma Progressiva"
                        "fr" -> "Reprise Progressive"
                        "es" -> "Regreso Progresivo"
                        "uk", "ua" -> "Поступове повернення"
                        "ru" -> "Плавное возвращение"
                        else -> "Progressive Comeback"
                    },
                    subtitle = when (langCode) {
                        "pt" -> "Barra 1.75m, banco e solo"
                        "fr" -> "Barre 1.75m, banc et sol"
                        "es" -> "Barra 1.75m, banco y suelo"
                        "uk", "ua" -> "Перекладина 1.75м, лавка та земля"
                        "ru" -> "Турник 1.75м, скамья и земля"
                        else -> "Bar 1.75m, bench and floor"
                    },
                    durationCategory = DurationCategory.FIFTEEN_MIN,
                    durationMinutes = 15,
                    difficulty = DifficultyLevel.BEGINNER,
                    bodyArea = BodyArea.FULL_BODY_SKILLS,
                    equipmentNeeded = listOf(Equipment.BARRA_175, Equipment.BANCO_ABDOMINAIS, Equipment.SOLO),
                    description = when (langCode) {
                        "pt" -> "Remadas na barra 1.75m, flexões suaves e abdominais no banco."
                        "fr" -> "Rowing barre 1.75m, pompes douces et abdos sur banc."
                        "es" -> "Remos en barra 1.75m, flexiones suaves y abdominales en banco."
                        "uk", "ua" -> "Тяги на перекладині 1.75м, легкі віджимання та прес на лавці."
                        "ru" -> "Тяги на турнике 1.75м, легкие отжимания и пресс на скамье."
                        else -> "1.75m bar rows, incline push-ups and bench crunches."
                    },
                    exerciseIds = listOf("remada_barra_175", "flexao_barra_175", "abdominais_banco", "squat_solo"),
                    rounds = 3,
                    workSecPerExercise = 35,
                    restSecBetweenExercises = 25,
                    calorieBurnEstimate = 120,
                    isAiGenerated = true
                )
            }

            isFatigued -> {
                replyText = when (langCode) {
                    "pt" -> "Se estás cansado, ${currentUser.name}, hoje fazemos Recuperação Ativa (5 min).\n" +
                        "Suspensão suave na barra 2.25m e abdominais leves para descomprimir."
                    "fr" -> "Fatigué, ${currentUser.name} ? Aujourd'hui : Récupération Active (5 min).\n" +
                        "Travail léger à la barre 2.25m et abdos doux sur banc."
                    "es" -> "Si estás cansado, ${currentUser.name}, hoy hacemos Recuperación Activa (5 min).\n" +
                        "Trabajo suave en barra 2.25m y abdominales ligeros para descomprimir."
                    "uk", "ua" -> "Відчуваєш втому, ${currentUser.name}? Сьогодні робимо Активне відновлення (5 хв).\n" +
                        "Легка робота на турніку 2.25м та спокійний прес для розвантаження."
                    "ru" -> "Чувствуешь усталость, ${currentUser.name}? Сегодня делаем Активное восстановление (5 мин).\n" +
                        "Легкая работа на турнике 2.25м и спокойный пресс для разгрузки."
                    else -> "Feeling tired, ${currentUser.name}? Today we do Active Recovery (5 min).\n" +
                        "Light work on the 2.25m bar and gentle bench core decompression."
                }

                recommendedWorkout = Workout(
                    id = "recovery_mission_" + UUID.randomUUID().toString().take(6),
                    title = when (langCode) {
                        "pt" -> "Recuperação Ativa"
                        "fr" -> "Récupération Active"
                        "es" -> "Recuperación Activa"
                        "uk", "ua" -> "Активне відновлення"
                        "ru" -> "Активное восстановление"
                        else -> "Active Recovery"
                    },
                    subtitle = when (langCode) {
                        "pt" -> "Barra 2.25m e banco leve"
                        "fr" -> "Barre 2.25m & banc doux"
                        "es" -> "Barra 2.25m y banco suave"
                        "uk", "ua" -> "Турнік 2.25м і легка лавка"
                        "ru" -> "Турник 2.25м и легкая скамья"
                        else -> "Bar 2.25m & light bench"
                    },
                    durationCategory = DurationCategory.FIVE_MIN,
                    durationMinutes = 5,
                    difficulty = DifficultyLevel.BEGINNER,
                    bodyArea = BodyArea.CORE,
                    equipmentNeeded = listOf(Equipment.BARRA_225, Equipment.BANCO_ABDOMINAIS),
                    description = when (langCode) {
                        "pt" -> "Suspensão na barra 2.25m e respiração controlada no banco."
                        "fr" -> "Passage doux à la barre 2.25m et respiration contrôlée sur banc."
                        "es" -> "Trabajo suave en barra 2.25m y respiración controlada en banco."
                        "uk", "ua" -> "Легка робота на турніку 2.25м і контрольоване дихання на лавці."
                        "ru" -> "Легкая работа на турнике 2.25м и контролируемое дыхание на скамье."
                        else -> "Light 2.25m bar work and controlled breathing on bench."
                    },
                    exerciseIds = listOf("elevacoes_barra_225", "abdominais_banco"),
                    rounds = 2,
                    workSecPerExercise = 30,
                    restSecBetweenExercises = 30,
                    calorieBurnEstimate = 45,
                    isAiGenerated = true,
                    isRecoveryWorkout = true
                )
            }

            isMuscleUp -> {
                replyText = when (langCode) {
                    "pt" -> "Foco no Muscle-Up (Barra 2.25m):\n" +
                        "1. Puxada explosiva ao peito.\n" +
                        "2. Transição rápida dos ombros acima da barra.\n" +
                        "3. Fundos fortes nas paralelas 1m."
                    "fr" -> "Objectif Muscle-Up (Barre 2.25m) :\n" +
                        "1. Tirage explosif vers la poitrine.\n" +
                        "2. Transition rapide des épaules au-dessus de la barre.\n" +
                        "3. Dips puissants aux parallèles 1m."
                    "es" -> "Foco en Muscle-Up (Barra 2.25m):\n" +
                        "1. Tirón explosivo al pecho.\n" +
                        "2. Transición rápida de hombros sobre la barra.\n" +
                        "3. Fondos fuertes en paralelas 1m."
                    "uk", "ua" -> "Фокус на Вихід силою (Турнік 2.25м):\n" +
                        "1. Вибухова тяга до грудей.\n" +
                        "2. Швидкий перехід плечима над перекладиною.\n" +
                        "3. Потужні віджимання на брусах 1м."
                    "ru" -> "Фокус на Выход силой (Турник 2.25м):\n" +
                        "1. Взрывная тяга к груди.\n" +
                        "2. Быстрый переход плеч над перекладиной.\n" +
                        "3. Мощные отжимания на брусьях 1м."
                    else -> "Muscle-Up Focus (2.25m Bar):\n" +
                        "1. Explosive pull to the chest.\n" +
                        "2. Fast shoulder transition over the bar.\n" +
                        "3. Strong dips on 1m parallel bars."
                }

                recommendedWorkout = Workout(
                    id = "skill_mu_" + UUID.randomUUID().toString().take(6),
                    title = when (langCode) {
                        "pt" -> "Progressão Muscle-Up"
                        "fr" -> "Progression Muscle-Up"
                        "es" -> "Progresión Muscle-Up"
                        "uk", "ua" -> "Прогресія виходу силою"
                        "ru" -> "Прогрессия выхода силой"
                        else -> "Muscle-Up Progression"
                    },
                    subtitle = when (langCode) {
                        "pt" -> "Barra 2.25m e paralelas 1m"
                        "fr" -> "Barre 2.25m & parallèles 1m"
                        "es" -> "Barra 2.25m y paralelas 1m"
                        "uk", "ua" -> "Турнік 2.25м і бруси 1м"
                        "ru" -> "Турник 2.25м и брусья 1м"
                        else -> "Bar 2.25m & parallels 1m"
                    },
                    durationCategory = DurationCategory.FIFTEEN_MIN,
                    durationMinutes = 15,
                    difficulty = DifficultyLevel.INTERMEDIATE,
                    bodyArea = BodyArea.FULL_BODY_SKILLS,
                    equipmentNeeded = listOf(Equipment.BARRA_225, Equipment.PARALELAS_1M),
                    description = when (langCode) {
                        "pt" -> "Elevações altas na barra 2.25m e fundos nas paralelas 1m."
                        "fr" -> "Tractions hautes barre 2.25m et dips aux parallèles 1m."
                        "es" -> "Dominadas altas en barra 2.25m y fondos en paralelas 1m."
                        "uk", "ua" -> "Високі підтягування на 2.25м і віджимання на брусах 1м."
                        "ru" -> "Высокие подтягивания на 2.25м и отжимания на брусьях 1м."
                        else -> "High pull-ups on 2.25m bar and dips on 1m parallel bars."
                    },
                    exerciseIds = listOf("elevacoes_barra_225", "dips_paralelas_1m", "elevacao_pernas_barra_225"),
                    rounds = 3,
                    workSecPerExercise = 40,
                    restSecBetweenExercises = 30,
                    calorieBurnEstimate = 175,
                    isAiGenerated = true
                )
            }

            isLsit || isDragonFlag -> {
                replyText = when (langCode) {
                    "pt" -> "Foco em L-Sit & Dragon Flag:\n" +
                        "Braços esticados e ombros empurrados para baixo nas Paralelas 1m + controlo lento no Banco."
                    "fr" -> "Focus L-Sit & Dragon Flag :\n" +
                        "Bras tendus et épaules abaissées aux Parallèles 1m + descente lente sur le Banc."
                    "es" -> "Foco en L-Sit & Dragon Flag:\n" +
                        "Brazos bloqueados y hombros abajo en Paralelas 1m + control lento en Banco."
                    "uk", "ua" -> "Фокус на L-Sit & Dragon Flag:\n" +
                        "Прямі руки та опущені плечі на брусах 1м + повільний контроль на лавці."
                    "ru" -> "Фокус на L-Sit & Dragon Flag:\n" +
                        "Прямые руки и опущенные плечи на брусьях 1м + медленный контроль на скамье."
                    else -> "L-Sit & Dragon Flag Focus:\n" +
                        "Locked arms and depressed shoulders on 1m Parallels + slow eccentric control on the Bench."
                }

                recommendedWorkout = Workout(
                    id = "skill_lsit_" + UUID.randomUUID().toString().take(6),
                    title = when (langCode) {
                        "pt" -> "Tensão Estática: L-Sit & Dragon"
                        "fr" -> "Tension Statique : L-Sit & Dragon"
                        "es" -> "Tensión Estática: L-Sit & Dragon"
                        "uk", "ua" -> "Статичне напруження: L-Sit & Dragon"
                        "ru" -> "Статическое напряжение: L-Sit & Dragon"
                        else -> "Static Tension: L-Sit & Dragon"
                    },
                    subtitle = when (langCode) {
                        "pt" -> "Paralelas 1m e banco"
                        "fr" -> "Parallèles 1m & banc"
                        "es" -> "Paralelas 1m y banco"
                        "uk", "ua" -> "Бруси 1м і лавка"
                        "ru" -> "Брусья 1м и скамья"
                        else -> "Parallels 1m & bench"
                    },
                    durationCategory = DurationCategory.FIFTEEN_MIN,
                    durationMinutes = 15,
                    difficulty = DifficultyLevel.INTERMEDIATE,
                    bodyArea = BodyArea.CORE,
                    equipmentNeeded = listOf(Equipment.PARALELAS_1M, Equipment.BANCO_ABDOMINAIS),
                    description = when (langCode) {
                        "pt" -> "L-sit nas paralelas 1m e Dragon Flag / pernas no banco."
                        "fr" -> "L-sit aux parallèles 1m et Dragon Flag / relevés sur banc."
                        "es" -> "L-sit en paralelas 1m y Dragon Flag / piernas en banco."
                        "uk", "ua" -> "L-sit на брусах 1м і Dragon Flag / підйоми ніг на лавці."
                        "ru" -> "L-sit на брусьях 1м и Dragon Flag / подъемы ног на скамье."
                        else -> "1m parallel bar L-sit and bench Dragon Flag / leg raises."
                    },
                    exerciseIds = listOf("lsit_paralelas_1m", "dragon_flag_banco", "elevacao_pernas_banco"),
                    rounds = 3,
                    workSecPerExercise = 30,
                    restSecBetweenExercises = 30,
                    calorieBurnEstimate = 150,
                    isAiGenerated = true
                )
            }

            mentionsBanco -> {
                replyText = when (langCode) {
                    "pt" -> "Treino no Banco de Abdominais pronto!\n" +
                        "Inclinação ideal para trabalhar tronco e pernas com mais intensidade."
                    "fr" -> "Séance Banc d'Abdominaux prête !\n" +
                        "Inclinaison idéale pour engager tronc et jambes avec contrôle."
                    "es" -> "Entreno en Banco de Abdominales listo.\n" +
                        "Inclinación ideal para trabajar tronco y piernas con intensidad."
                    "uk", "ua" -> "Тренування на лавці для пресу готове!\n" +
                        "Ідеальний нахил для акценту на корпус і м'язи кору."
                    "ru" -> "Тренировка на скамье для пресса готова!\n" +
                        "Отличный наклон для проработки корпуса и ног под контролем."
                    else -> "Abdominal Bench workout ready!\n" +
                        "Great angle to target your upper and lower core with controlled tension."
                }

                recommendedWorkout = Workout(
                    id = "bench_core_" + UUID.randomUUID().toString().take(6),
                    title = when (langCode) {
                        "pt" -> "Foco Banco de Abdominais"
                        "fr" -> "Focus Banc Abdominaux"
                        "es" -> "Foco Banco de Abdominales"
                        "uk", "ua" -> "Акцент: Лавка для пресу"
                        "ru" -> "Фокус: Скамья для пресса"
                        else -> "Abdominal Bench Focus"
                    },
                    subtitle = when (langCode) {
                        "pt" -> "Banco inclinado e solo"
                        "fr" -> "Banc incliné & sol"
                        "es" -> "Banco inclinado y suelo"
                        "uk", "ua" -> "Похила лавка та земля"
                        "ru" -> "Наклонная скамья и земля"
                        else -> "Incline bench & floor"
                    },
                    durationCategory = DurationCategory.FIFTEEN_MIN,
                    durationMinutes = 15,
                    difficulty = DifficultyLevel.BEGINNER,
                    bodyArea = BodyArea.CORE,
                    equipmentNeeded = listOf(Equipment.BANCO_ABDOMINAIS, Equipment.SOLO),
                    description = when (langCode) {
                        "pt" -> "Elevações de tronco e pernas no banco inclinado com prancha no solo."
                        "fr" -> "Relevés de buste et jambes sur banc incliné avec gainage au sol."
                        "es" -> "Abdominales y elevaciones en banco inclinado con plancha en suelo."
                        "uk", "ua" -> "Підйоми корпусу й ніг на лавці та планка на землі."
                        "ru" -> "Подъемы корпуса и ног на скамье с планкой на земле."
                        else -> "Sit-ups and leg raises on incline bench paired with floor plank."
                    },
                    exerciseIds = listOf("abdominais_banco", "elevacao_pernas_banco", "plank_solo"),
                    rounds = 3,
                    workSecPerExercise = 40,
                    restSecBetweenExercises = 20,
                    calorieBurnEstimate = 140,
                    isAiGenerated = true
                )
            }

            mentionsParalelas -> {
                replyText = when (langCode) {
                    "pt" -> "Treino nas Paralelas de 1m:\n" +
                        "Inclina o tronco à frente e mantém os ombros baixos para proteger a articulação."
                    "fr" -> "Séance aux Parallèles 1m :\n" +
                        "Penche légèrement le buste et garde les épaules basses pour protéger tes articulations."
                    "es" -> "Entreno en Paralelas 1m:\n" +
                        "Inclina el tronco al frente y mantén los hombros bajos para cuidar las articulaciones."
                    "uk", "ua" -> "Тренування на Брусах 1м:\n" +
                        "Злегка нахили корпус вперед і тримай плечі опущеними для захисту суглобів."
                    "ru" -> "Тренировка на Брусьях 1м:\n" +
                        "Слегка наклони корпус вперед и держи плечи опущенными для защиты суставов."
                    else -> "1m Parallel Bars workout:\n" +
                        "Lean slightly forward and keep shoulders depressed to protect the joints."
                }

                recommendedWorkout = Workout(
                    id = "dips_mission_" + UUID.randomUUID().toString().take(6),
                    title = when (langCode) {
                        "pt" -> "Paralelas 1m: Fundos & Apoio"
                        "fr" -> "Parallèles 1m : Dips & Appui"
                        "es" -> "Paralelas 1m: Fondos y Apoyo"
                        "uk", "ua" -> "Бруси 1м: Віджимання та утримання"
                        "ru" -> "Брусья 1м: Отжимания и опора"
                        else -> "1m Parallels: Dips & Support"
                    },
                    subtitle = when (langCode) {
                        "pt" -> "Peito e tríceps"
                        "fr" -> "Pectoraux & triceps"
                        "es" -> "Pecho y tríceps"
                        "uk", "ua" -> "Груди і трицепс"
                        "ru" -> "Грудь и трицепс"
                        else -> "Chest & triceps"
                    },
                    durationCategory = DurationCategory.FIFTEEN_MIN,
                    durationMinutes = 15,
                    difficulty = DifficultyLevel.INTERMEDIATE,
                    bodyArea = BodyArea.UPPER_BODY,
                    equipmentNeeded = listOf(Equipment.PARALELAS_1M, Equipment.SOLO),
                    description = when (langCode) {
                        "pt" -> "Fundos estritos, apoios nas paralelas 1m e flexões."
                        "fr" -> "Dips stricts, maintiens en appui et pompes."
                        "es" -> "Fondos estrictos, apoyos en paralelas y flexiones."
                        "uk", "ua" -> "Чисті віджимання на брусах 1м, утримання та віджимання від землі."
                        "ru" -> "Строгие отжимания на брусьях 1м, упор и отжимания от земли."
                        else -> "Strict dips, parallel support holds and push-ups."
                    },
                    exerciseIds = listOf("dips_paralelas_1m", "suporte_paralelas_1m", "pushup_solo"),
                    rounds = 3,
                    workSecPerExercise = 40,
                    restSecBetweenExercises = 25,
                    calorieBurnEstimate = 160,
                    isAiGenerated = true
                )
            }

            mentionsBarra175 || mentionsBarra225 -> {
                replyText = when (langCode) {
                    "pt" -> "Treino nas Barras 1.75m & 2.25m!\n" +
                        "Combina remadas na barra baixa com elevações na barra alta para costas completas."
                    "fr" -> "Séance Barres 1.75m & 2.25m !\n" +
                        "Combine rowing barre basse et tractions barre haute pour un dos complet."
                    "es" -> "Entreno en Barras 1.75m y 2.25m.\n" +
                        "Combina remos en barra baja con dominadas en barra alta para espalda completa."
                    "uk", "ua" -> "Тренування на Перекладинах 1.75м і 2.25м!\n" +
                        "Поєднай австралійські тяги на низькій із підтягуваннями на високій для повної спини."
                    "ru" -> "Тренировка на Турниках 1.75м и 2.25м!\n" +
                        "Комбинируй тяги на низком турнике с подтягиваниями на высоком для сильной спины."
                    else -> "1.75m & 2.25m Bars workout!\n" +
                        "Combines low-bar rows with high-bar pull-ups for full back strength."
                }

                recommendedWorkout = Workout(
                    id = "bars_mission_" + UUID.randomUUID().toString().take(6),
                    title = when (langCode) {
                        "pt" -> "Barras 1.75m & 2.25m"
                        "fr" -> "Barres 1.75m & 2.25m"
                        "es" -> "Barras 1.75m y 2.25m"
                        "uk", "ua" -> "Турніки 1.75м і 2.25м"
                        "ru" -> "Турники 1.75м и 2.25м"
                        else -> "1.75m & 2.25m Bars"
                    },
                    subtitle = when (langCode) {
                        "pt" -> "Costas e bíceps"
                        "fr" -> "Dos & biceps"
                        "es" -> "Espalda y bíceps"
                        "uk", "ua" -> "Спина і біцепс"
                        "ru" -> "Спина и бицепс"
                        else -> "Back & biceps"
                    },
                    durationCategory = DurationCategory.FIFTEEN_MIN,
                    durationMinutes = 15,
                    difficulty = DifficultyLevel.INTERMEDIATE,
                    bodyArea = BodyArea.UPPER_BODY,
                    equipmentNeeded = listOf(Equipment.BARRA_175, Equipment.BARRA_225),
                    description = when (langCode) {
                        "pt" -> "Remadas australianas 1.75m e elevações na barra 2.25m."
                        "fr" -> "Rowing australien 1.75m et tractions barre 2.25m."
                        "es" -> "Remos australianos 1.75m y dominadas en barra 2.25m."
                        "uk", "ua" -> "Австралійські підтягування 1.75м і підтягування 2.25м."
                        "ru" -> "Австралийские подтягивания 1.75м и подтягивания 2.25м."
                        else -> "1.75m Australian rows and 2.25m bar pull-ups."
                    },
                    exerciseIds = listOf("remada_barra_175", "elevacoes_barra_225", "remada_barra_175"),
                    rounds = 3,
                    workSecPerExercise = 40,
                    restSecBetweenExercises = 25,
                    calorieBurnEstimate = 165,
                    isAiGenerated = true
                )
            }

            mentionsHistoryRecall -> {
                if (recentHistory != null) {
                    replyText = when (langCode) {
                        "pt" -> "Último treino: '${recentHistory.workoutTitle}' (${recentHistory.durationMinutes} min).\n" +
                            "Para equilibrar e não repetir fadiga, hoje focamos no core e pernas!"
                        "fr" -> "Dernière séance : '${recentHistory.workoutTitle}' (${recentHistory.durationMinutes} min).\n" +
                            "Pour équilibrer la récupération, place au gainage et aux jambes aujourd'hui !"
                        "es" -> "Último entreno: '${recentHistory.workoutTitle}' (${recentHistory.durationMinutes} min).\n" +
                            "Para equilibrar la fatiga, hoy nos centramos en core y piernas."
                        "uk", "ua" -> "Останнє тренування: '${recentHistory.workoutTitle}' (${recentHistory.durationMinutes} хв).\n" +
                            "Щоб збалансувати втому, сьогодні зосередимося на корі та ногах!"
                        "ru" -> "Последняя тренировка: '${recentHistory.workoutTitle}' (${recentHistory.durationMinutes} мин).\n" +
                            "Чтобы сбалансировать усталость, сегодня фокус на кор и ноги!"
                        else -> "Last workout: '${recentHistory.workoutTitle}' (${recentHistory.durationMinutes} min).\n" +
                            "To balance fatigue and keep progressing, today we target core and legs!"
                    }

                    recommendedWorkout = Workout(
                        id = "antagonist_" + UUID.randomUUID().toString().take(6),
                        title = when (langCode) {
                            "pt" -> "Equilíbrio: Core & Pernas"
                            "fr" -> "Équilibre : Gainage & Jambes"
                            "es" -> "Equilibrio: Core y Piernas"
                            "uk", "ua" -> "Баланс: Кор і Ноги"
                            "ru" -> "Баланс: Кор и Ноги"
                            else -> "Balance: Core & Legs"
                        },
                        subtitle = when (langCode) {
                            "pt" -> "Pós-${recentHistory.workoutTitle}"
                            "fr" -> "Après ${recentHistory.workoutTitle}"
                            "es" -> "Tras ${recentHistory.workoutTitle}"
                            "uk", "ua" -> "Після ${recentHistory.workoutTitle}"
                            "ru" -> "После ${recentHistory.workoutTitle}"
                            else -> "Post-${recentHistory.workoutTitle}"
                        },
                        durationCategory = DurationCategory.FIFTEEN_MIN,
                        durationMinutes = 15,
                        difficulty = recentHistory.difficulty,
                        bodyArea = BodyArea.CORE,
                        equipmentNeeded = listOf(Equipment.BANCO_ABDOMINAIS, Equipment.PARALELAS_1M, Equipment.SOLO),
                        description = when (langCode) {
                            "pt" -> "Abdominais no banco inclinado e agachamentos no solo."
                            "fr" -> "Abdos sur banc incliné et squats au sol."
                            "es" -> "Abdominales en banco inclinado y sentadillas en suelo."
                            "uk", "ua" -> "Прес на похилій лавці та присідання на землі."
                            "ru" -> "Пресс на наклонной скамье и приседания на земле."
                            else -> "Incline bench crunches and bodyweight floor squats."
                        },
                        exerciseIds = listOf("abdominais_banco", "elevacao_pernas_banco", "squat_solo"),
                        rounds = 3,
                        workSecPerExercise = 40,
                        restSecBetweenExercises = 25,
                        calorieBurnEstimate = 150,
                        isAiGenerated = true
                    )
                } else {
                    replyText = when (langCode) {
                        "pt" -> "Ainda não tens treinos registados, ${currentUser.name}.\nFaz o teu primeiro treino hoje para iniciar o histórico!"
                        "fr" -> "Tu n'as pas encore de séances enregistrées, ${currentUser.name}.\nTermine ta première séance chronométrée pour démarrer ton journal !"
                        "es" -> "Aún no tienes entrenos registrados, ${currentUser.name}.\nCompleta tu primer entreno cronometrado para empezar tu historial."
                        "uk", "ua" -> "У тебе ще немає записаних тренувань, ${currentUser.name}.\nЗаверши першу сесію за таймером сьогодні, щоб почати історію!"
                        "ru" -> "У тебя еще нет записанных тренировок, ${currentUser.name}.\nЗаверши первую тренировку по таймеру сегодня, чтобы начать историю!"
                        else -> "You have no recorded workouts yet, ${currentUser.name}.\nComplete your first timed session today to start your log!"
                    }
                }
            }

            else -> {
                replyText = when (langCode) {
                    "pt" -> "Pronto, ${currentUser.name}! Posso adaptar o tempo (5m a 2h), nível ou aparelhos do parque.\n" +
                        "Sugestão para o teu nível (${currentUser.studentLevel}):"
                    "fr" -> "Prêt, ${currentUser.name} ! Je peux adapter la durée (5m à 2h), le niveau ou les agrès.\n" +
                        "Suggestion pour ton profil (${currentUser.studentLevel}) :"
                    "es" -> "Listo, ${currentUser.name}. Puedo adaptar duración (5m a 2h), nivel o aparatos del parque.\n" +
                        "Sugerencia para tu nivel (${currentUser.studentLevel}):"
                    "uk", "ua" -> "Готово, ${currentUser.name}! Можу адаптувати час (5хв – 2год), рівень чи снаряди майданчика.\n" +
                        "Рекомендація для твого рівня (${currentUser.studentLevel}):"
                    "ru" -> "Готово, ${currentUser.name}! Могу адаптировать время (5м – 2ч), уровень или снаряды площадки.\n" +
                        "Рекомендация для твоего уровня (${currentUser.studentLevel}):"
                    else -> "Ready, ${currentUser.name}! I can adapt duration (5m to 2h), difficulty or park bars.\n" +
                        "Suggestion for your level (${currentUser.studentLevel}):"
                }

                recommendedWorkout = Workout(
                    id = "adaptive_" + UUID.randomUUID().toString().take(6),
                    title = when (langCode) {
                        "pt" -> "Treino Equilibrado: Parque"
                        "fr" -> "Séance Équilibrée : Parc"
                        "es" -> "Entreno Equilibrado: Parque"
                        "uk", "ua" -> "Збалансоване тренування: Парк"
                        "ru" -> "Сбалансированная тренировка: Парк"
                        else -> "Balanced Park Workout"
                    },
                    subtitle = when (langCode) {
                        "pt" -> "Nível: ${currentUser.studentLevel}"
                        "fr" -> "Niveau : ${currentUser.studentLevel}"
                        "es" -> "Nivel: ${currentUser.studentLevel}"
                        "uk", "ua" -> "Рівень: ${currentUser.studentLevel}"
                        "ru" -> "Уровень: ${currentUser.studentLevel}"
                        else -> "Level: ${currentUser.studentLevel}"
                    },
                    durationCategory = DurationCategory.FIFTEEN_MIN,
                    durationMinutes = 15,
                    difficulty = inferDifficultyFromProfile(currentUser.nivelBase.ifBlank { currentUser.studentLevel }),
                    bodyArea = BodyArea.FULL_BODY_SKILLS,
                    equipmentNeeded = listOf(Equipment.BARRA_175, Equipment.PARALELAS_1M, Equipment.BANCO_ABDOMINAIS),
                    description = when (langCode) {
                        "pt" -> "Remadas 1.75m, fundos 1m e abdominais no banco."
                        "fr" -> "Rowing 1.75m, dips 1m et abdos sur banc."
                        "es" -> "Remos 1.75m, fondos 1m y abdominales en banco."
                        "uk", "ua" -> "Тяги 1.75м, віджимання на брусах 1м і прес на лавці."
                        "ru" -> "Тяги 1.75м, отжимания на брусьях 1м и пресс на скамье."
                        else -> "1.75m rows, 1m dips and bench crunches."
                    },
                    exerciseIds = listOf("remada_barra_175", "dips_paralelas_1m", "abdominais_banco"),
                    rounds = 3,
                    workSecPerExercise = 40,
                    restSecBetweenExercises = 25,
                    calorieBurnEstimate = 150,
                    isAiGenerated = true
                )
            }
        }

        val adaptedWorkout = recommendedWorkout?.let { workout ->
            val filteredIds = filterExercisesForProfile(
                candidateIds = workout.exerciseIds,
                difficulty = workout.difficulty,
                user = currentUser
            )
            val filteredEquips = filteredIds
                .mapNotNull { id -> CalisthenicsData.exercises.find { it.id == id } }
                .flatMap { it.equipmentNeeded }
                .distinct()
                .ifEmpty { listOf(Equipment.SOLO) }
            workout.copy(
                exerciseIds = filteredIds,
                equipmentNeeded = filteredEquips
            )
        }

        val noteBuilder = StringBuilder(replyText)
        if (adaptedWorkout != null && currentUser.limitacaoFisica.isNotBlank()) {
            val injuryNote = when (langCode) {
                "pt" -> "\n\nRotina adaptada aos teus aparelhos disponíveis e à limitação registada (${currentUser.limitacaoFisica.trim()})."
                "fr" -> "\n\nSéance adaptée à tes agrès disponibles et à ta limitation enregistrée (${currentUser.limitacaoFisica.trim()})."
                "es" -> "\n\nRutina adaptada a tus aparatos disponibles y a tu limitación registrada (${currentUser.limitacaoFisica.trim()})."
                "uk", "ua" -> "\n\nПрограму адаптовано до наявних снарядів та обмеження (${currentUser.limitacaoFisica.trim()})."
                "ru" -> "\n\nПрограмма адаптирована под доступные снаряды и ограничение (${currentUser.limitacaoFisica.trim()})."
                else -> "\n\nRoutine tailored to your park equipment and noted limitation (${currentUser.limitacaoFisica.trim()})."
            }
            noteBuilder.append(injuryNote)
        }

        return ChatMessage(
            id = "ai_msg_" + UUID.randomUUID().toString().take(6),
            isFromAi = true,
            text = noteBuilder.toString(),
            timestamp = timeNow,
            recommendedWorkout = adaptedWorkout,
            missionStatus = if (adaptedWorkout != null) MissionStatus.PENDING else MissionStatus.ACCEPTED
        )
    }

    fun allowedEquipmentFromUser(user: UserProfile): Set<Equipment> {
        val mapped = user.aparelhosHabituais
            .mapNotNull { CaliformPreferences.labelToEquipment(it) }
            .toSet()
        return mapped.ifEmpty { Equipment.entries.toSet() }
    }

    fun isExerciseSafeForLimitation(exercise: Exercise, limitation: String): Boolean {
        val lower = limitation.lowercase().trim()
        if (lower.isBlank()) return true

        val shoulderOrWrist = lower.contains("ombro") || lower.contains("shoulder") || lower.contains("épaule") ||
            lower.contains("punho") || lower.contains("pulso") || lower.contains("wrist") || lower.contains("poignet") ||
            lower.contains("muñeca") || lower.contains("cotovelo") || lower.contains("elbow") || lower.contains("codo") ||
            lower.contains("плеч") || lower.contains("зап'яст") || lower.contains("запяст") ||
            lower.contains("лікот") || lower.contains("локот")
        val kneeOrAnkle = lower.contains("joelho") || lower.contains("knee") || lower.contains("genou") ||
            lower.contains("rodilla") || lower.contains("tornozelo") || lower.contains("ankle") || lower.contains("perna") ||
            lower.contains("leg") || lower.contains("колін") || lower.contains("колен") ||
            lower.contains("гомілк") || lower.contains("голеностоп") || lower.contains("ног")
        val lowerBack = lower.contains("lombar") || lower.contains("costas") || lower.contains("coluna") ||
            lower.contains("back") || lower.contains("espalda") || lower.contains("dos") ||
            lower.contains("поперек") || lower.contains("поясниц") || lower.contains("спин")

        if (shoulderOrWrist) {
            val heavyShoulderIds = setOf(
                "muscle_up_barra_225", "dips_paralelas_1m", "lsit_paralelas_1m",
                "pushup_solo", "elevacoes_barra_225", "suporte_paralelas_1m"
            )
            if (exercise.id in heavyShoulderIds) return false
        }
        if (kneeOrAnkle && exercise.bodyArea == BodyArea.LOWER_BODY) {
            return false
        }
        if (lowerBack && exercise.id in setOf("dragon_flag_banco", "elevacao_pernas_barra_225", "pistol_squat")) {
            return false
        }
        return true
    }

    fun filterExercisesForProfile(
        candidateIds: List<String>,
        difficulty: DifficultyLevel,
        user: UserProfile
    ): List<String> {
        val all = CalisthenicsData.exercises
        val allowedEquip = allowedEquipmentFromUser(user)
        val limitation = user.limitacaoFisica

        val validCandidates = candidateIds
            .mapNotNull { id -> all.find { it.id == id } }
            .filter { ex ->
                ex.equipmentNeeded.any { it in allowedEquip } &&
                    isExerciseSafeForLimitation(ex, limitation)
            }
            .map { it.id }

        if (validCandidates.isNotEmpty()) return validCandidates

        val sameLevelSafe = all.filter { ex ->
            ex.difficulty == difficulty &&
                ex.equipmentNeeded.any { it in allowedEquip } &&
                isExerciseSafeForLimitation(ex, limitation)
        }.map { it.id }

        if (sameLevelSafe.isNotEmpty()) return sameLevelSafe.take(3)

        val anyEquipSafe = all.filter { ex ->
            ex.equipmentNeeded.any { it in allowedEquip } &&
                isExerciseSafeForLimitation(ex, limitation)
        }.map { it.id }

        if (anyEquipSafe.isNotEmpty()) return anyEquipSafe.take(3)

        val anySafe = all.filter { ex ->
            isExerciseSafeForLimitation(ex, limitation)
        }.map { it.id }

        if (anySafe.isNotEmpty()) return anySafe.take(3)

        return all.filter { it.equipmentNeeded.any { eq -> eq in allowedEquip } }
            .ifEmpty { all }
            .take(3)
            .map { it.id }
    }

    fun inferDifficultyFromProfile(studentLevel: String): DifficultyLevel = when {
        studentLevel.contains("Avançado", ignoreCase = true) ||
            studentLevel.contains("Advanced", ignoreCase = true) ||
            studentLevel.contains("Avancé", ignoreCase = true) ||
            studentLevel.contains("Avanzado", ignoreCase = true) ||
            studentLevel.contains("Просунут", ignoreCase = true) ||
            studentLevel.contains("Продвинут", ignoreCase = true) ||
            studentLevel.contains("3") -> DifficultyLevel.ADVANCED

        studentLevel.contains("Intermédio", ignoreCase = true) ||
            studentLevel.contains("Intermediate", ignoreCase = true) ||
            studentLevel.contains("Intermédiaire", ignoreCase = true) ||
            studentLevel.contains("Intermedio", ignoreCase = true) ||
            studentLevel.contains("Середн", ignoreCase = true) ||
            studentLevel.contains("Средн", ignoreCase = true) ||
            studentLevel.contains("2") -> DifficultyLevel.INTERMEDIATE

        else -> DifficultyLevel.BEGINNER
    }

    private fun extractCustomMinutes(prompt: String): Int? {
        if (prompt.contains("2 horas") || prompt.contains("2 hours") || prompt.contains("2 heures") ||
            prompt.contains("2 години") || prompt.contains("2 часа") || prompt.contains("2 год") ||
            prompt.contains("2ч") || prompt.contains("2h") || prompt.contains("2 hora")
        ) return 120
        if (prompt.contains("1 hora") || prompt.contains("1 hour") || prompt.contains("1 heure") ||
            prompt.contains("1 годину") || prompt.contains("1 час") || prompt.contains("1год") ||
            prompt.contains("1ч") || prompt.contains("1h") || prompt.contains("60 min") ||
            prompt.contains("60 хв") || prompt.contains("60 мин") || prompt.contains("60m")
        ) return 60
        if (prompt.contains("1h30") || prompt.contains("1h 30") || prompt.contains("90 min") ||
            prompt.contains("90 хв") || prompt.contains("90 мин") || prompt.contains("90m") || prompt.contains("90 minutos")
        ) return 90
        if (prompt.contains("100 min") || prompt.contains("100m") || prompt.contains("100 minutos")) return 100
        if (prompt.contains("45 min") || prompt.contains("45 хв") || prompt.contains("45 мин") || prompt.contains("45m") || prompt.contains("45 minutos")) return 45
        if (prompt.contains("30 min") || prompt.contains("30 хв") || prompt.contains("30 мин") || prompt.contains("30m") || prompt.contains("30 minutos")) return 30
        if (prompt.contains("15 min") || prompt.contains("15 хв") || prompt.contains("15 мин") || prompt.contains("15m") || prompt.contains("15 minutos")) return 15
        if (prompt.contains("10 min") || prompt.contains("10 хв") || prompt.contains("10 мин") || prompt.contains("10m") || prompt.contains("10 minutos")) return 10
        if (prompt.contains("5 min") || prompt.contains("5 хв") || prompt.contains("5 мин") || prompt.contains("5m") || prompt.contains("5 minutos")) return 5

        val regex = Regex("""\b(\d{1,3})\s*(min|minuto|minutos|minute|minutes|хв|мин|m|м)\b""")
        val match = regex.find(prompt)
        if (match != null) {
            val num = match.groupValues[1].toIntOrNull()
            if (num != null && num in 3..180) return num
        }
        return null
    }
}
