package com.example.caliform.data

import com.example.caliform.model.BodyArea
import com.example.caliform.model.DifficultyLevel
import com.example.caliform.model.DurationCategory
import com.example.caliform.model.Equipment
import com.example.caliform.model.Exercise
import com.example.caliform.model.HistoryRecord
import com.example.caliform.model.UserProfile
import com.example.caliform.model.Workout

object CalisthenicsData {

    fun createDefaultEmptyUser(): UserProfile = UserProfile(
        id = "athlete_empty",
        name = "Novo Aluno",
        email = "",
        studentLevel = "Nível 1 • Aluno Iniciante",
        avatarInitial = "A",
        targetGoal = "Dominar as bases do parque de calistenia",
        currentStreakDays = 0,
        totalWorkoutsCompleted = 0,
        totalMinutesTrained = 0,
        rankingPoints = 0,
        masteredExerciseIds = emptySet(),
        miniFichaConcluida = false
    )

    val sampleUsers: List<UserProfile> = emptyList()

    val exercises = listOf(
        // ================= BARRA 1.75M & SOLO (INICIANTE) =================
        Exercise(
            id = "remada_barra_175",
            title = "Remada Australiana na Barra 1.75m",
            subtitle = "Puxada horizontal para costas na barra baixa",
            difficulty = DifficultyLevel.BEGINNER,
            bodyArea = BodyArea.UPPER_BODY,
            targetRepsOrHold = "3x 8-12 reps",
            equipmentNeeded = listOf(Equipment.BARRA_175),
            primaryMuscles = listOf("Grande Dorsal", "Rombóides", "Trapézio"),
            secondaryMuscles = listOf("Bíceps", "Ombros", "Core"),
            setupSteps = listOf(
                "Debaixo da barra 1.75m, mãos à largura dos ombros.",
                "Pés à frente até o corpo formar linha diagonal reta.",
                "Braços esticados, abdómen e glúteos firmes."
            ),
            executionSteps = listOf(
                "Junta as omoplatas para iniciar.",
                "Puxa o peito até à barra 1.75m, cotovelos atrás.",
                "Pausa 1s no topo e desce devagar."
            ),
            formCues = listOf(
                "Mantém o corpo reto sem baixar a anca.",
                "Puxa pelos cotovelos, não pelos punhos.",
                "Recua os pés para facilitar; avança para dificultar."
            ),
            commonMistakes = listOf(
                "Dar balanço com a anca.",
                "Não esticar os braços no fundo.",
                "Subir os ombros às orelhas."
            ),
            breathingTip = "Expira a subir; inspira a descer.",
            progressionStep = "Passo 1: Puxadas",
            previousProgression = null,
            nextProgression = "elevacoes_barra_225",
            visualType = "pullup"
        ),
        Exercise(
            id = "flexao_barra_175",
            title = "Flexão Inclinada na Barra 1.75m",
            subtitle = "Empurre inclinado para ganhar técnica de flexão",
            difficulty = DifficultyLevel.BEGINNER,
            bodyArea = BodyArea.UPPER_BODY,
            targetRepsOrHold = "3x 10-15 reps",
            equipmentNeeded = listOf(Equipment.BARRA_175),
            primaryMuscles = listOf("Peitoral", "Tríceps"),
            secondaryMuscles = listOf("Ombro Anterior", "Abdómen"),
            setupSteps = listOf(
                "Mãos na barra 1.75m, pouco acima dos ombros.",
                "Pés atrás em prancha reta e firme.",
                "Contrai glúteos e abdómen."
            ),
            executionSteps = listOf(
                "Desce o peito à barra, cotovelos a 45° para trás.",
                "Pausa 1s junto à barra com controlo.",
                "Empurra com força até esticar os braços."
            ),
            formCues = listOf(
                "Cotovelos a 45°, nunca abertos em T.",
                "Corpo alinhado da cabeça aos calcanhares."
            ),
            commonMistakes = listOf(
                "Deixar a anca cair ou curvar a lombar.",
                "Abrir demasiado os cotovelos."
            ),
            breathingTip = "Inspira a descer; expira a empurrar.",
            progressionStep = "Passo 1: Empurre",
            previousProgression = null,
            nextProgression = "pushup_solo",
            visualType = "pushup"
        ),
        Exercise(
            id = "pushup_solo",
            title = "Flexão de Braços no Solo",
            subtitle = "Base clássica de peito, tríceps e estabilidade",
            difficulty = DifficultyLevel.BEGINNER,
            bodyArea = BodyArea.UPPER_BODY,
            targetRepsOrHold = "3-4x 10-15 reps",
            equipmentNeeded = listOf(Equipment.SOLO),
            primaryMuscles = listOf("Peitoral", "Tríceps", "Ombro Anterior"),
            secondaryMuscles = listOf("Serrátil", "Abdómen", "Glúteos"),
            setupSteps = listOf(
                "Mãos no chão à largura dos ombros, dedos abertos.",
                "Corpo reto, pés juntos e ombros firmes."
            ),
            executionSteps = listOf(
                "Desce em 2s até ao peito ficar a 2 cm do chão.",
                "Cotovelos a 45° junto ao tronco.",
                "Empurra o chão até esticar os braços."
            ),
            formCues = listOf(
                "Glúteos e abdómen contraídos o tempo todo.",
                "Toca primeiro com o peito, não com a barriga."
            ),
            commonMistakes = listOf(
                "Baixar a barriga antes do peito.",
                "Fazer meias repetições."
            ),
            breathingTip = "Inspira a descer; expira a subir.",
            progressionStep = "Passo 2: Empurre",
            previousProgression = "flexao_barra_175",
            nextProgression = "dips_paralelas_1m",
            visualType = "pushup"
        ),

        // ================= BANCO DE ABDOMINAIS =================
        Exercise(
            id = "abdominais_banco",
            title = "Elevação de Tronco no Banco",
            subtitle = "Abdominais no banco inclinado sem puxar o pescoço",
            difficulty = DifficultyLevel.BEGINNER,
            bodyArea = BodyArea.CORE,
            targetRepsOrHold = "3x 12-15 reps",
            equipmentNeeded = listOf(Equipment.BANCO_ABDOMINAIS),
            primaryMuscles = listOf("Reto Abdominal", "Oblíquos"),
            secondaryMuscles = listOf("Flexores da Anca", "Core"),
            setupSteps = listOf(
                "Deita-te no banco inclinado com os pés fixos.",
                "Mãos no peito ou têmporas (sem puxar a cabeça)."
            ),
            executionSteps = listOf(
                "Enrola a coluna e contrai o abdómen ao subir.",
                "Aperta 1s no topo.",
                "Desce devagar sem bater no banco."
            ),
            formCues = listOf(
                "Enrola o tronco; evita subir com as costas rígidas.",
                "Queixo afastado do peito, sem balanço."
            ),
            commonMistakes = listOf(
                "Puxar o pescoço com as mãos.",
                "Subir com impulso rápido."
            ),
            breathingTip = "Expira ao enrolar para cima; inspira a descer.",
            progressionStep = "Passo 1: Core no Banco",
            previousProgression = null,
            nextProgression = "elevacao_pernas_banco",
            visualType = "lsit"
        ),
        Exercise(
            id = "elevacao_pernas_banco",
            title = "Elevação de Pernas no Banco",
            subtitle = "Foco no abdómen inferior no banco inclinado",
            difficulty = DifficultyLevel.INTERMEDIATE,
            bodyArea = BodyArea.CORE,
            targetRepsOrHold = "3x 10-12 reps",
            equipmentNeeded = listOf(Equipment.BANCO_ABDOMINAIS),
            primaryMuscles = listOf("Abdómen Inferior", "Iliopsoas"),
            secondaryMuscles = listOf("Oblíquos", "Quadríceps"),
            setupSteps = listOf(
                "Deita-te no banco e segura a barra atrás da cabeça.",
                "Pernas esticadas juntas; lombar colada ao banco."
            ),
            executionSteps = listOf(
                "Sobe as pernas esticadas até 90°.",
                "No topo, eleva ligeiramente a bacia do banco.",
                "Desce em 3s sem pousar os pés no fundo."
            ),
            formCues = listOf(
                "Subir a bacia no topo ativa o abdómen inferior.",
                "Dobra os joelhos se precisar de facilitar."
            ),
            commonMistakes = listOf(
                "Descolar e arquear a lombar ao descer.",
                "Balançar os pés rapidamente."
            ),
            breathingTip = "Expira a subir; inspira na descida lenta.",
            progressionStep = "Passo 2: Core no Banco",
            previousProgression = "abdominais_banco",
            nextProgression = "dragon_flag_banco",
            visualType = "lsit"
        ),
        Exercise(
            id = "dragon_flag_banco",
            title = "Dragon Flag no Banco",
            subtitle = "Descida e subida de corpo inteiro no banco",
            difficulty = DifficultyLevel.ADVANCED,
            bodyArea = BodyArea.CORE,
            targetRepsOrHold = "3x 5-8 reps",
            equipmentNeeded = listOf(Equipment.BANCO_ABDOMINAIS),
            primaryMuscles = listOf("Abdómen Completo", "Dorsais"),
            secondaryMuscles = listOf("Glúteos", "Isquiotibiais", "Tríceps"),
            setupSteps = listOf(
                "Segura com firmeza a barra superior atrás da cabeça.",
                "Sobe o corpo na vertical apoiado só nos ombros."
            ),
            executionSteps = listOf(
                "Desce o corpo inteiro reto como um bloco, sem dobrar a anca.",
                "Só as omoplatas tocam no banco.",
                "Para perto do banco e sobe pelo core."
            ),
            formCues = listOf(
                "Corpo rígido dos pés aos ombros, glúteos apertados.",
                "Começa por descidas lentas de 5s se necessário."
            ),
            commonMistakes = listOf(
                "Dobrar a anca durante o movimento.",
                "Deixar a lombar cair no banco."
            ),
            breathingTip = "Inspira a descer; expira forte a subir.",
            progressionStep = "Mestre: Core no Banco",
            previousProgression = "elevacao_pernas_banco",
            nextProgression = null,
            visualType = "lsit"
        ),

        // ================= BARRAS PARALELAS 1M =================
        Exercise(
            id = "suporte_paralelas_1m",
            title = "Apoio nas Paralelas de 1m",
            subtitle = "Sustentação estática para pulsos e ombros",
            difficulty = DifficultyLevel.BEGINNER,
            bodyArea = BodyArea.UPPER_BODY,
            targetRepsOrHold = "3x 20-30s",
            equipmentNeeded = listOf(Equipment.PARALELAS_1M),
            primaryMuscles = listOf("Tríceps", "Ombros", "Peitoral"),
            secondaryMuscles = listOf("Antebraços", "Core"),
            setupSteps = listOf(
                "Sobe para as barras paralelas de 1m com braços esticados.",
                "Empurra as barras para baixo, ombros longe das orelhas."
            ),
            executionSteps = listOf(
                "Peito aberto, pernas juntas e retas.",
                "Mantém os ombros sempre empurrados para baixo.",
                "Aguenta o tempo com postura firme."
            ),
            formCues = listOf(
                "Cotovelos bloqueados, ombros descidos.",
                "Olhar fixo em frente."
            ),
            commonMistakes = listOf(
                "Afundar o pescoço entre os ombros.",
                "Dobrar os cotovelos."
            ),
            breathingTip = "Respira curto e calmo pelo nariz.",
            progressionStep = "Passo 1: Paralelas",
            previousProgression = null,
            nextProgression = "dips_paralelas_1m",
            visualType = "dip"
        ),
        Exercise(
            id = "dips_paralelas_1m",
            title = "Fundos (Dips) nas Paralelas 1m",
            subtitle = "Peito inferior, tríceps e força de empurre vertical",
            difficulty = DifficultyLevel.INTERMEDIATE,
            bodyArea = BodyArea.UPPER_BODY,
            targetRepsOrHold = "3-4x 8-12 reps",
            equipmentNeeded = listOf(Equipment.PARALELAS_1M),
            primaryMuscles = listOf("Tríceps", "Peitoral", "Ombro Anterior"),
            secondaryMuscles = listOf("Grande Dorsal", "Serrátil"),
            setupSteps = listOf(
                "Apoia-te no topo das paralelas de 1m.",
                "Inclina ligeiramente o tronco à frente e firma as pernas."
            ),
            executionSteps = listOf(
                "Desce controladamente até os cotovelos fazerem 90°.",
                "Mantém os cotovelos apontados para trás.",
                "Empurra até esticar os braços no topo."
            ),
            formCues = listOf(
                "Ombros longe das orelhas; cotovelos paralelos.",
                "Respeita o ângulo de 90° para proteger o ombro."
            ),
            commonMistakes = listOf(
                "Descer rápido sem controlo.",
                "Balançar o corpo."
            ),
            breathingTip = "Inspira a descer; expira ao empurrar.",
            progressionStep = "Passo 2: Paralelas",
            previousProgression = "suporte_paralelas_1m",
            nextProgression = "lsit_paralelas_1m",
            visualType = "dip"
        ),
        Exercise(
            id = "lsit_paralelas_1m",
            title = "L-Sit nas Paralelas de 1m",
            subtitle = "Sustentação em L a 90° de core e tríceps",
            difficulty = DifficultyLevel.ADVANCED,
            bodyArea = BodyArea.CORE,
            targetRepsOrHold = "4x 15-20s",
            equipmentNeeded = listOf(Equipment.PARALELAS_1M),
            primaryMuscles = listOf("Abdómen", "Flexores da Anca", "Tríceps"),
            secondaryMuscles = listOf("Quadríceps", "Ombros"),
            setupSteps = listOf(
                "Empurra as paralelas de 1m para baixo com ombros descidos.",
                "Estica as pernas à frente com joelhos bem travados."
            ),
            executionSteps = listOf(
                "Sustenta as pernas paralelas ao chão em ângulo de 90°.",
                "Aponta as pontas dos pés à frente.",
                "Não deixes as pernas cair."
            ),
            formCues = listOf(
                "Braços 100% esticados e coxas contraídas.",
                "Dobra os joelhos (Tuck L-Sit) se precisares."
            ),
            commonMistakes = listOf(
                "Dobrar os cotovelos.",
                "Baixar os pés abaixo das barras."
            ),
            breathingTip = "Respira curto mantendo o peito alto.",
            progressionStep = "Mestre: Paralelas",
            previousProgression = "dips_paralelas_1m",
            nextProgression = null,
            visualType = "lsit"
        ),

        // ================= BARRA 2.25M (ALTA) =================
        Exercise(
            id = "elevacoes_barra_225",
            title = "Elevações na Barra Alta (2.25m)",
            subtitle = "Puxada vertical estrita da suspensão ao queixo",
            difficulty = DifficultyLevel.INTERMEDIATE,
            bodyArea = BodyArea.UPPER_BODY,
            targetRepsOrHold = "3-4x 6-10 reps",
            equipmentNeeded = listOf(Equipment.BARRA_225),
            primaryMuscles = listOf("Grande Dorsal", "Bíceps", "Redondo Maior"),
            secondaryMuscles = listOf("Trapézio", "Antebraços", "Core"),
            setupSteps = listOf(
                "Segura a barra 2.25m, palmas para fora à largura dos ombros.",
                "Suspensão ativa: ombros longe das orelhas, corpo parado."
            ),
            executionSteps = listOf(
                "Puxa os cotovelos para baixo levando o peito à barra.",
                "Passa o queixo por cima da barra e pausa 0.5s.",
                "Desce em 2-3s até esticar totalmente os braços."
            ),
            formCues = listOf(
                "Leva o peito à barra sem balançar os joelhos.",
                "Ativa as omoplatas antes de dobrar os braços."
            ),
            commonMistakes = listOf(
                "Usar balanço das pernas (kipping).",
                "Descer a cair sem controlo."
            ),
            breathingTip = "Expira a subir; inspira a descer.",
            progressionStep = "Passo 2: Puxadas",
            previousProgression = "remada_barra_175",
            nextProgression = "muscle_up_barra_225",
            visualType = "pullup"
        ),
        Exercise(
            id = "elevacao_pernas_barra_225",
            title = "Elevação de Pernas na Barra 2.25m",
            subtitle = "Abdómen forte pendurado na barra alta",
            difficulty = DifficultyLevel.INTERMEDIATE,
            bodyArea = BodyArea.CORE,
            targetRepsOrHold = "3x 8-12 reps",
            equipmentNeeded = listOf(Equipment.BARRA_225),
            primaryMuscles = listOf("Reto Abdominal", "Flexores da Anca"),
            secondaryMuscles = listOf("Antebraços", "Dorsais"),
            setupSteps = listOf(
                "Pendura-te na barra 2.25m com braços esticados e corpo parado.",
                "Pernas esticadas e pés juntos."
            ),
            executionSteps = listOf(
                "Enrola a bacia para cima ao elevar as pernas.",
                "Sobe os pés até 90° ou até à barra.",
                "Pausa 1s e desce em 3s sem balanço."
            ),
            formCues = listOf(
                "Pressiona a barra à frente com os dorsais para não balançar.",
                "Enrola a bacia em direção às costelas."
            ),
            commonMistakes = listOf(
                "Balançar o corpo para a frente e trás.",
                "Deixar cair as pernas depressa."
            ),
            breathingTip = "Expira ao elevar; inspira na descida suave.",
            progressionStep = "Core na Barra Alta",
            previousProgression = "elevacao_pernas_banco",
            nextProgression = null,
            visualType = "pullup"
        ),
        Exercise(
            id = "muscle_up_barra_225",
            title = "Muscle-Up na Barra Alta (2.25m)",
            subtitle = "Puxada explosiva e transição acima da barra",
            difficulty = DifficultyLevel.ADVANCED,
            bodyArea = BodyArea.FULL_BODY_SKILLS,
            targetRepsOrHold = "3-4x 3-6 reps",
            equipmentNeeded = listOf(Equipment.BARRA_225),
            primaryMuscles = listOf("Dorsais", "Peitoral", "Tríceps", "Ombros"),
            secondaryMuscles = listOf("Antebraços", "Core", "Anca"),
            setupSteps = listOf(
                "Pega firme na barra 2.25m com palmas bem por cima.",
                "Corpo firme em linha oca, pés juntos."
            ),
            executionSteps = listOf(
                "Puxa com explosão em arco ao redor da barra.",
                "Quando o peito passar a barra, projeta os ombros à frente.",
                "Aterra sobre a barra e estica os braços até bloquear."
            ),
            formCues = listOf(
                "Sobe os dois cotovelos juntos — nunca um de cada vez.",
                "Base recomendada: 12 elevações e 15 fundos."
            ),
            commonMistakes = listOf(
                "Subir um braço antes do outro.",
                "Falta de explosão na primeira puxada."
            ),
            breathingTip = "Expira na explosão da subida e transição.",
            progressionStep = "Mestre: Barra Alta",
            previousProgression = "elevacoes_barra_225",
            nextProgression = null,
            visualType = "muscleup"
        ),

        // ================= SOLO (INFERIORES & ISOMÉTRICOS) =================
        Exercise(
            id = "squat_solo",
            title = "Agachamento Profundo no Solo",
            subtitle = "Força de pernas e mobilidade de anca e joelhos",
            difficulty = DifficultyLevel.BEGINNER,
            bodyArea = BodyArea.LOWER_BODY,
            targetRepsOrHold = "3-4x 15-20 reps",
            equipmentNeeded = listOf(Equipment.SOLO),
            primaryMuscles = listOf("Quadríceps", "Glúteos"),
            secondaryMuscles = listOf("Isquiotibiais", "Gémeos", "Core"),
            setupSteps = listOf(
                "Pés à largura dos ombros, pontas a 15-30° para fora.",
                "Peito alto, braços à frente para equilíbrio."
            ),
            executionSteps = listOf(
                "Dobra anca e joelhos em conjunto, baixando abaixo de 90°.",
                "Coluna neutra e calcanhares sempre colados ao chão.",
                "Empurra pelos calcanhares até ficar de pé."
            ),
            formCues = listOf(
                "Nunca levantes os calcanhares.",
                "Empurra os joelhos para fora sem deixar cair para dentro."
            ),
            commonMistakes = listOf(
                "Tirar os calcanhares do chão.",
                "Deixar os joelhos fechar para dentro."
            ),
            breathingTip = "Inspira a descer; expira ao subir.",
            progressionStep = "Passo 1: Pernas",
            previousProgression = null,
            nextProgression = "pistol_squat",
            visualType = "squat"
        ),
        Exercise(
            id = "plank_solo",
            title = "Prancha Hollow no Solo",
            subtitle = "Estabilidade abdominal e proteção lombar",
            difficulty = DifficultyLevel.BEGINNER,
            bodyArea = BodyArea.CORE,
            targetRepsOrHold = "3x 45-60s",
            equipmentNeeded = listOf(Equipment.SOLO),
            primaryMuscles = listOf("Reto Abdominal", "Transverso"),
            secondaryMuscles = listOf("Oblíquos", "Glúteos", "Serrátil"),
            setupSteps = listOf(
                "Antebraços no chão com cotovelos debaixo dos ombros.",
                "Pernas esticadas; roda a bacia para dentro e aperta glúteos."
            ),
            executionSteps = listOf(
                "Empurra o chão afastando ligeiramente as omoplatas.",
                "Mantém abdómen e glúteos contraídos durante todo o tempo."
            ),
            formCues = listOf(
                "Não deixes a lombar arquear para baixo.",
                "Glúteos sempre apertados a 100%."
            ),
            commonMistakes = listOf(
                "Deixar a anca cair para o chão.",
                "Levantar demasiado a anca."
            ),
            breathingTip = "Respira curto mantendo o abdómen firme.",
            progressionStep = "Passo 1: Prancha",
            previousProgression = null,
            nextProgression = "abdominais_banco",
            visualType = "plank"
        ),
        Exercise(
            id = "pistol_squat",
            title = "Pistol Squat (1 Perna)",
            subtitle = "Equilíbrio, mobilidade e força máxima a 1 perna",
            difficulty = DifficultyLevel.ADVANCED,
            bodyArea = BodyArea.LOWER_BODY,
            targetRepsOrHold = "3-4x 5-8 reps/perna",
            equipmentNeeded = listOf(Equipment.SOLO),
            primaryMuscles = listOf("Quadríceps", "Glúteos"),
            secondaryMuscles = listOf("Tibial", "Isquiotibiais", "Core"),
            setupSteps = listOf(
                "Equilíbrio numa perna, a outra esticada à frente no ar.",
                "Braços à frente para contrapeso."
            ),
            executionSteps = listOf(
                "Desce devagar até a coxa tocar no gémeo.",
                "Perna livre esticada sem tocar no chão.",
                "Empurra pelo calcanhar até subir por completo."
            ),
            formCues = listOf(
                "Calcanhar de apoio sempre no chão.",
                "Se precisar, segura leve na barra 1.75m para praticar."
            ),
            commonMistakes = listOf(
                "Cair no fundo sem controlo.",
                "Levantar o calcanhar de apoio."
            ),
            breathingTip = "Inspira a descer; expira forte ao subir.",
            progressionStep = "Mestre: Pernas",
            previousProgression = "squat_solo",
            nextProgression = null,
            visualType = "squat"
        )
    )

    // ================= ROTINAS ORGANIZADAS POR NÍVEL E DURAÇÃO =================
    val workouts = listOf(
        // ---------- INICIANTE ----------
        Workout(
            id = "iniciante_5min",
            title = "Treino 5 min: Ativação & Core",
            subtitle = "Banco de abdominais e solo",
            durationCategory = DurationCategory.FIVE_MIN,
            durationMinutes = 5,
            difficulty = DifficultyLevel.BEGINNER,
            bodyArea = BodyArea.CORE,
            equipmentNeeded = listOf(Equipment.BANCO_ABDOMINAIS, Equipment.SOLO),
            description = "Ativação rápida de core no banco inclinado e prancha no solo.",
            exerciseIds = listOf("abdominais_banco", "plank_solo", "abdominais_banco"),
            rounds = 2,
            workSecPerExercise = 40,
            restSecBetweenExercises = 15,
            calorieBurnEstimate = 45
        ),
        Workout(
            id = "iniciante_15min",
            title = "Treino 15 min: Circuito do Parque",
            subtitle = "Barra 1.75m, banco e solo",
            durationCategory = DurationCategory.FIFTEEN_MIN,
            durationMinutes = 15,
            difficulty = DifficultyLevel.BEGINNER,
            bodyArea = BodyArea.FULL_BODY_SKILLS,
            equipmentNeeded = listOf(Equipment.BARRA_175, Equipment.BANCO_ABDOMINAIS, Equipment.SOLO),
            description = "Costas na barra 1.75m, peito, pernas e core no banco.",
            exerciseIds = listOf("remada_barra_175", "flexao_barra_175", "abdominais_banco", "squat_solo"),
            rounds = 3,
            workSecPerExercise = 40,
            restSecBetweenExercises = 20,
            calorieBurnEstimate = 135
        ),
        Workout(
            id = "iniciante_1h",
            title = "Treino 1h: Base Completa",
            subtitle = "Barra 1.75m, paralelas 1m, banco e solo",
            durationCategory = DurationCategory.SIXTY_MIN,
            durationMinutes = 60,
            difficulty = DifficultyLevel.BEGINNER,
            bodyArea = BodyArea.FULL_BODY_SKILLS,
            equipmentNeeded = listOf(Equipment.BARRA_175, Equipment.PARALELAS_1M, Equipment.BANCO_ABDOMINAIS, Equipment.SOLO),
            description = "1 hora para ganhar força base com remadas, apoio nas paralelas, flexões, pernas e core.",
            exerciseIds = listOf("remada_barra_175", "flexao_barra_175", "suporte_paralelas_1m", "squat_solo", "abdominais_banco", "plank_solo"),
            rounds = 5,
            workSecPerExercise = 45,
            restSecBetweenExercises = 35,
            calorieBurnEstimate = 480
        ),
        Workout(
            id = "iniciante_2h",
            title = "Treino 2h: Fundamentos & Técnica",
            subtitle = "Sessão longa de técnica e mobilidade",
            durationCategory = DurationCategory.TWO_HOURS,
            durationMinutes = 120,
            difficulty = DifficultyLevel.BEGINNER,
            bodyArea = BodyArea.FULL_BODY_SKILLS,
            equipmentNeeded = listOf(Equipment.BARRA_175, Equipment.BANCO_ABDOMINAIS, Equipment.SOLO, Equipment.PARALELAS_1M),
            description = "2 horas (120 min) com pausas amplas para aprender cada movimento na barra 1.75m, paralelas e banco.",
            exerciseIds = listOf("remada_barra_175", "flexao_barra_175", "suporte_paralelas_1m", "squat_solo", "abdominais_banco", "plank_solo"),
            rounds = 8,
            workSecPerExercise = 40,
            restSecBetweenExercises = 45,
            calorieBurnEstimate = 850
        ),

        // ---------- INTERMÉDIO ----------
        Workout(
            id = "intermedio_5min",
            title = "Treino 5 min: Paralelas & Banco",
            subtitle = "Fundos nas paralelas 1m e banco",
            durationCategory = DurationCategory.FIVE_MIN,
            durationMinutes = 5,
            difficulty = DifficultyLevel.INTERMEDIATE,
            bodyArea = BodyArea.UPPER_BODY,
            equipmentNeeded = listOf(Equipment.PARALELAS_1M, Equipment.BANCO_ABDOMINAIS),
            description = "Sessão curta de tríceps nas paralelas 1m e elevação de pernas no banco.",
            exerciseIds = listOf("dips_paralelas_1m", "elevacao_pernas_banco", "dips_paralelas_1m"),
            rounds = 2,
            workSecPerExercise = 35,
            restSecBetweenExercises = 15,
            calorieBurnEstimate = 65
        ),
        Workout(
            id = "intermedio_15min",
            title = "Treino 15 min: Força das Barras",
            subtitle = "Barra 2.25m, paralelas 1m e banco",
            durationCategory = DurationCategory.FIFTEEN_MIN,
            durationMinutes = 15,
            difficulty = DifficultyLevel.INTERMEDIATE,
            bodyArea = BodyArea.FULL_BODY_SKILLS,
            equipmentNeeded = listOf(Equipment.BARRA_225, Equipment.PARALELAS_1M, Equipment.BANCO_ABDOMINAIS),
            description = "Elevações na barra 2.25m, fundos nas paralelas 1m e pernas no banco.",
            exerciseIds = listOf("elevacoes_barra_225", "dips_paralelas_1m", "elevacao_pernas_banco", "pushup_solo"),
            rounds = 3,
            workSecPerExercise = 45,
            restSecBetweenExercises = 25,
            calorieBurnEstimate = 165
        ),
        Workout(
            id = "intermedio_1h",
            title = "Treino 1h: Potência & Volume",
            subtitle = "Todos os aparelhos do parque",
            durationCategory = DurationCategory.SIXTY_MIN,
            durationMinutes = 60,
            difficulty = DifficultyLevel.INTERMEDIATE,
            bodyArea = BodyArea.FULL_BODY_SKILLS,
            equipmentNeeded = listOf(Equipment.BARRA_225, Equipment.PARALELAS_1M, Equipment.BANCO_ABDOMINAIS, Equipment.SOLO),
            description = "60 min com elevações na barra 2.25m, fundos nas paralelas 1m, core e agachamentos.",
            exerciseIds = listOf("elevacoes_barra_225", "dips_paralelas_1m", "elevacao_pernas_barra_225", "elevacao_pernas_banco", "pushup_solo", "squat_solo"),
            rounds = 5,
            workSecPerExercise = 45,
            restSecBetweenExercises = 30,
            calorieBurnEstimate = 540
        ),
        Workout(
            id = "intermedio_2h",
            title = "Treino 2h: Volume no Parque",
            subtitle = "Resistência muscular de 120 minutos",
            durationCategory = DurationCategory.TWO_HOURS,
            durationMinutes = 120,
            difficulty = DifficultyLevel.INTERMEDIATE,
            bodyArea = BodyArea.FULL_BODY_SKILLS,
            equipmentNeeded = listOf(Equipment.BARRA_225, Equipment.PARALELAS_1M, Equipment.BANCO_ABDOMINAIS, Equipment.SOLO),
            description = "2 horas (120 min) com elevado volume de elevações 2.25m, fundos 1m, pernas e core.",
            exerciseIds = listOf("elevacoes_barra_225", "dips_paralelas_1m", "elevacao_pernas_banco", "pushup_solo", "squat_solo", "elevacao_pernas_barra_225"),
            rounds = 8,
            workSecPerExercise = 45,
            restSecBetweenExercises = 40,
            calorieBurnEstimate = 1050
        ),

        // ---------- AVANÇADO ----------
        Workout(
            id = "avancado_5min",
            title = "Treino 5 min: L-Sit & Dragon",
            subtitle = "Paralelas 1m e banco de abdominais",
            durationCategory = DurationCategory.FIVE_MIN,
            durationMinutes = 5,
            difficulty = DifficultyLevel.ADVANCED,
            bodyArea = BodyArea.CORE,
            equipmentNeeded = listOf(Equipment.PARALELAS_1M, Equipment.BANCO_ABDOMINAIS),
            description = "Alta tensão de core com L-Sit nas paralelas 1m e Dragon Flag no banco.",
            exerciseIds = listOf("lsit_paralelas_1m", "dragon_flag_banco", "lsit_paralelas_1m"),
            rounds = 2,
            workSecPerExercise = 30,
            restSecBetweenExercises = 20,
            calorieBurnEstimate = 70
        ),
        Workout(
            id = "avancado_15min",
            title = "Treino 15 min: Muscle-Up & Força",
            subtitle = "Barra 2.25m, paralelas 1m e solo",
            durationCategory = DurationCategory.FIFTEEN_MIN,
            durationMinutes = 15,
            difficulty = DifficultyLevel.ADVANCED,
            bodyArea = BodyArea.FULL_BODY_SKILLS,
            equipmentNeeded = listOf(Equipment.BARRA_225, Equipment.PARALELAS_1M, Equipment.SOLO),
            description = "Muscle-ups na barra 2.25m, fundos nas paralelas e Pistol Squats.",
            exerciseIds = listOf("muscle_up_barra_225", "dips_paralelas_1m", "pistol_squat", "lsit_paralelas_1m"),
            rounds = 3,
            workSecPerExercise = 40,
            restSecBetweenExercises = 30,
            calorieBurnEstimate = 180
        ),
        Workout(
            id = "avancado_1h",
            title = "Treino 1h: Domínio das Barras",
            subtitle = "Força pesada e habilidades avançadas",
            durationCategory = DurationCategory.SIXTY_MIN,
            durationMinutes = 60,
            difficulty = DifficultyLevel.ADVANCED,
            bodyArea = BodyArea.FULL_BODY_SKILLS,
            equipmentNeeded = listOf(Equipment.BARRA_225, Equipment.PARALELAS_1M, Equipment.BANCO_ABDOMINAIS, Equipment.SOLO),
            description = "1 hora com Muscle-Ups 2.25m, fundos 1m, Dragon Flags, Pistol Squats e L-Sit.",
            exerciseIds = listOf("muscle_up_barra_225", "dips_paralelas_1m", "dragon_flag_banco", "pistol_squat", "lsit_paralelas_1m", "elevacoes_barra_225"),
            rounds = 5,
            workSecPerExercise = 45,
            restSecBetweenExercises = 35,
            calorieBurnEstimate = 620
        ),
        Workout(
            id = "avancado_2h",
            title = "Treino 2h: Habilidades & Elite",
            subtitle = "Muscle-Up, Dragon Flag, L-Sit e Pistol",
            durationCategory = DurationCategory.TWO_HOURS,
            durationMinutes = 120,
            difficulty = DifficultyLevel.ADVANCED,
            bodyArea = BodyArea.FULL_BODY_SKILLS,
            equipmentNeeded = listOf(Equipment.BARRA_225, Equipment.PARALELAS_1M, Equipment.BANCO_ABDOMINAIS, Equipment.SOLO),
            description = "2 horas (120 min) de treino avançado com séries de Muscle-Ups, fundos 1m, Dragon Flag e L-Sit.",
            exerciseIds = listOf("muscle_up_barra_225", "dips_paralelas_1m", "dragon_flag_banco", "pistol_squat", "lsit_paralelas_1m", "elevacoes_barra_225"),
            rounds = 8,
            workSecPerExercise = 45,
            restSecBetweenExercises = 45,
            calorieBurnEstimate = 1250
        )
    )

    fun getStudentInitialHistory(userId: String): List<HistoryRecord> {
        return emptyList()
    }

    val sampleHistory: List<HistoryRecord> = emptyList()
}
