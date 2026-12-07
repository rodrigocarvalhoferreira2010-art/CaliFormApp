package com.example.caliform.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Healing
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.ui.graphics.vector.ImageVector

enum class ConquistaCategoria {
    TODAS,
    SEQUENCIAS,
    MISSOES,
    TEMPO,
    SOCIAL,
    DIVERSOS
}

data class Conquista(
    val id: String,
    val titulo: String,
    val descricao: String,
    val icone: ImageVector,
    val categoria: ConquistaCategoria,
    val progressoAtual: Int,
    val meta: Int,
    val desbloqueada: Boolean = progressoAtual >= meta,
    val unidade: String = ""
) {
    fun progressRatio(): Float {
        if (meta <= 0) return if (desbloqueada) 1f else 0f
        if (desbloqueada) return 1f
        return (progressoAtual.toFloat() / meta.toFloat()).coerceIn(0f, 1f)
    }

    fun textoProgresso(): String {
        val safeCurrent = progressoAtual.coerceAtLeast(0)
        return when {
            id.startsWith("soc_top_") -> if (desbloqueada) "Conquistado" else "0 / 1 pódio"
            unidade.isNotBlank() -> "${safeCurrent.coerceAtMost(meta)} / $meta $unidade"
            else -> "${safeCurrent.coerceAtMost(meta)} / $meta"
        }
    }
}

fun calcularConquistas(
    user: UserProfile,
    posicaoRanking: Int?
): List<Conquista> {
    val streak = user.currentStreakDays.coerceAtLeast(0)
    val minutos = user.totalMinutesTrained.coerceAtLeast(0)
    val maiorSessao = user.maiorSessaoMinutos.coerceAtLeast(0)
    val missoesIa = user.missoesIaConcluidas.coerceAtLeast(0)
    val missoesSeguidas = user.missoesSeguidasSemRecusar.coerceAtLeast(0)
    val recuperacoes = user.treinosRecuperacaoConcluidos.coerceAtLeast(0)
    val treinosIniciante = user.treinosIniciante.coerceAtLeast(0)
    val treinosIntermedio = user.treinosIntermedio.coerceAtLeast(0)
    val treinosAvancado = user.treinosAvancado.coerceAtLeast(0)
    val amigos = user.totalAmigos.coerceAtLeast(0)
    val mensagens = user.mensagensEnviadas.coerceAtLeast(0)

    val hasActivePoints = user.rankingPoints > 0 || user.weeklyPoints > 0
    val livePos = if (hasActivePoints && posicaoRanking != null && posicaoRanking > 0) posicaoRanking else 0
    val bestRecordedPos = user.melhorPosicaoRanking.coerceAtLeast(0)
    val reachedPositions = user.posicoesRankingAlcancadas

    fun reachedTop(threshold: Int): Boolean {
        if (livePos == threshold) return true
        if (threshold in reachedPositions) return true
        return reachedPositions.isEmpty() && bestRecordedPos == threshold
    }

    val niveisDistintosConcluidos = listOf(
        treinosIniciante >= 1,
        treinosIntermedio >= 1,
        treinosAvancado >= 1
    ).count { it }

    val base29 = listOf(
        // 1. Sequências (5)
        Conquista(
            id = "seq_consistente",
            titulo = "Consistente",
            descricao = "Atingir 3 dias seguidos de treino.",
            icone = Icons.Rounded.LocalFireDepartment,
            categoria = ConquistaCategoria.SEQUENCIAS,
            progressoAtual = streak,
            meta = 3,
            desbloqueada = streak >= 3,
            unidade = "dias"
        ),
        Conquista(
            id = "seq_consistencia_ferro",
            titulo = "Consistência de Ferro",
            descricao = "Atingir 5 dias seguidos de treino.",
            icone = Icons.Rounded.Whatshot,
            categoria = ConquistaCategoria.SEQUENCIAS,
            progressoAtual = streak,
            meta = 5,
            desbloqueada = streak >= 5,
            unidade = "dias"
        ),
        Conquista(
            id = "seq_mente_corpo_aco",
            titulo = "Mente e Corpo de Aço",
            descricao = "Atingir 10 dias seguidos de treino.",
            icone = Icons.Rounded.Shield,
            categoria = ConquistaCategoria.SEQUENCIAS,
            progressoAtual = streak,
            meta = 10,
            desbloqueada = streak >= 10,
            unidade = "dias"
        ),
        Conquista(
            id = "seq_determinado",
            titulo = "Determinado",
            descricao = "Atingir 30 dias (1 mês) seguidos de treino.",
            icone = Icons.Rounded.Verified,
            categoria = ConquistaCategoria.SEQUENCIAS,
            progressoAtual = streak,
            meta = 30,
            desbloqueada = streak >= 30,
            unidade = "dias"
        ),
        Conquista(
            id = "seq_indomavel",
            titulo = "Indomável",
            descricao = "Atingir 90 dias (3 meses) seguidos de treino.",
            icone = Icons.Rounded.WorkspacePremium,
            categoria = ConquistaCategoria.SEQUENCIAS,
            progressoAtual = streak,
            meta = 90,
            desbloqueada = streak >= 90,
            unidade = "dias"
        ),

        // 2. Diversos e Níveis (5 + Mestre = 6)
        Conquista(
            id = "div_bem_vindo",
            titulo = "Bem-vindo",
            descricao = "Entrar na aplicação pela primeira vez.",
            icone = Icons.Rounded.Flag,
            categoria = ConquistaCategoria.DIVERSOS,
            progressoAtual = if (user.id.isNotBlank()) 1 else 0,
            meta = 1,
            desbloqueada = user.id.isNotBlank(),
            unidade = "acesso"
        ),
        Conquista(
            id = "div_primeiros_passos",
            titulo = "Primeiros Passos",
            descricao = "Concluir 5 treinos de nível Iniciante.",
            icone = Icons.Rounded.FitnessCenter,
            categoria = ConquistaCategoria.DIVERSOS,
            progressoAtual = treinosIniciante,
            meta = 5,
            desbloqueada = treinosIniciante >= 5,
            unidade = "treinos"
        ),
        Conquista(
            id = "div_salto_nivel",
            titulo = "Salto de Nível",
            descricao = "Concluir o primeiro treino de nível Intermédio.",
            icone = Icons.Rounded.TrendingUp,
            categoria = ConquistaCategoria.DIVERSOS,
            progressoAtual = treinosIntermedio,
            meta = 1,
            desbloqueada = treinosIntermedio >= 1,
            unidade = "treinos"
        ),
        Conquista(
            id = "div_forca_bruta",
            titulo = "Força Bruta",
            descricao = "Concluir o primeiro treino de nível Avançado.",
            icone = Icons.Rounded.Bolt,
            categoria = ConquistaCategoria.DIVERSOS,
            progressoAtual = treinosAvancado,
            meta = 1,
            desbloqueada = treinosAvancado >= 1,
            unidade = "treinos"
        ),
        Conquista(
            id = "div_versatil",
            titulo = "Versátil",
            descricao = "Concluir pelo menos 1 treino em cada um dos 3 níveis (Iniciante, Intermédio e Avançado).",
            icone = Icons.Rounded.Star,
            categoria = ConquistaCategoria.DIVERSOS,
            progressoAtual = niveisDistintosConcluidos,
            meta = 3,
            desbloqueada = niveisDistintosConcluidos >= 3,
            unidade = "níveis"
        ),

        // 3. Social (6)
        Conquista(
            id = "soc_parceiro_treino",
            titulo = "Parceiro de Treino",
            descricao = "Adicionar o primeiro amigo na aplicação.",
            icone = Icons.Rounded.GroupAdd,
            categoria = ConquistaCategoria.SOCIAL,
            progressoAtual = amigos,
            meta = 1,
            desbloqueada = amigos >= 1,
            unidade = "amigos"
        ),
        Conquista(
            id = "soc_equipa_parque",
            titulo = "Equipa do Parque",
            descricao = "Ter 5 amigos adicionados na aplicação.",
            icone = Icons.Rounded.Groups,
            categoria = ConquistaCategoria.SOCIAL,
            progressoAtual = amigos,
            meta = 5,
            desbloqueada = amigos >= 5,
            unidade = "amigos"
        ),
        Conquista(
            id = "soc_incentivador",
            titulo = "Incentivador",
            descricao = "Enviar a primeira mensagem a outro atleta.",
            icone = Icons.AutoMirrored.Rounded.Chat,
            categoria = ConquistaCategoria.SOCIAL,
            progressoAtual = mensagens,
            meta = 1,
            desbloqueada = mensagens >= 1,
            unidade = "mensagens"
        ),
        Conquista(
            id = "soc_top_3",
            titulo = "Top 3 da Escola",
            descricao = "Alcançar o 3.º lugar no ranking global com pontuação ativa.",
            icone = Icons.Rounded.EmojiEvents,
            categoria = ConquistaCategoria.SOCIAL,
            progressoAtual = if (reachedTop(3)) 1 else 0,
            meta = 1,
            desbloqueada = reachedTop(3),
            unidade = "pódio"
        ),
        Conquista(
            id = "soc_top_2",
            titulo = "Top 2 da Escola",
            descricao = "Alcançar o 2.º lugar no ranking global com pontuação ativa.",
            icone = Icons.Rounded.EmojiEvents,
            categoria = ConquistaCategoria.SOCIAL,
            progressoAtual = if (reachedTop(2)) 1 else 0,
            meta = 1,
            desbloqueada = reachedTop(2),
            unidade = "pódio"
        ),
        Conquista(
            id = "soc_top_1",
            titulo = "Top 1 da Escola",
            descricao = "Alcançar o 1.º lugar no ranking global com pontuação ativa.",
            icone = Icons.Rounded.MilitaryTech,
            categoria = ConquistaCategoria.SOCIAL,
            progressoAtual = if (reachedTop(1)) 1 else 0,
            meta = 1,
            desbloqueada = reachedTop(1),
            unidade = "pódio"
        ),

        // 4. Missões (Treinador IA) (6)
        Conquista(
            id = "mis_primeiro_contato",
            titulo = "Primeiro Contato",
            descricao = "Concluir a primeira missão sugerida pelo Treinador IA.",
            icone = Icons.Rounded.Psychology,
            categoria = ConquistaCategoria.MISSOES,
            progressoAtual = missoesIa,
            meta = 1,
            desbloqueada = missoesIa >= 1,
            unidade = "missões"
        ),
        Conquista(
            id = "mis_recruta_ia",
            titulo = "Recruta da IA",
            descricao = "Concluir 5 missões do Treinador IA.",
            icone = Icons.Rounded.AutoAwesome,
            categoria = ConquistaCategoria.MISSOES,
            progressoAtual = missoesIa,
            meta = 5,
            desbloqueada = missoesIa >= 5,
            unidade = "missões"
        ),
        Conquista(
            id = "mis_estrategista_parque",
            titulo = "Estrategista do Parque",
            descricao = "Concluir 15 missões do Treinador IA.",
            icone = Icons.Rounded.Psychology,
            categoria = ConquistaCategoria.MISSOES,
            progressoAtual = missoesIa,
            meta = 15,
            desbloqueada = missoesIa >= 15,
            unidade = "missões"
        ),
        Conquista(
            id = "mis_comandante_calistenico",
            titulo = "Comandante Calisténico",
            descricao = "Concluir 30 missões do Treinador IA.",
            icone = Icons.Rounded.MilitaryTech,
            categoria = ConquistaCategoria.MISSOES,
            progressoAtual = missoesIa,
            meta = 30,
            desbloqueada = missoesIa >= 30,
            unidade = "missões"
        ),
        Conquista(
            id = "mis_foco_total",
            titulo = "Foco Total",
            descricao = "Aceitar e concluir 3 missões seguidas do Treinador IA sem recusar nenhuma.",
            icone = Icons.Rounded.Verified,
            categoria = ConquistaCategoria.MISSOES,
            progressoAtual = missoesSeguidas,
            meta = 3,
            desbloqueada = missoesSeguidas >= 3,
            unidade = "missões"
        ),
        Conquista(
            id = "mis_recuperacao_inteligente",
            titulo = "Recuperação Inteligente",
            descricao = "Pedir e concluir um treino adaptado a recuperação ou lesão com o Treinador IA.",
            icone = Icons.Rounded.Healing,
            categoria = ConquistaCategoria.MISSOES,
            progressoAtual = recuperacoes,
            meta = 1,
            desbloqueada = recuperacoes >= 1,
            unidade = "treinos"
        ),

        // 5. Tempo de Treino (7)
        Conquista(
            id = "tmp_aquecimento_feito",
            titulo = "Aquecimento Feito",
            descricao = "Acumular 60 minutos totais de treino.",
            icone = Icons.Rounded.Timer,
            categoria = ConquistaCategoria.TEMPO,
            progressoAtual = minutos,
            meta = 60,
            desbloqueada = minutos >= 60,
            unidade = "min"
        ),
        Conquista(
            id = "tmp_resistencia_urbana",
            titulo = "Resistência Urbana",
            descricao = "Acumular 120 minutos totais de treino.",
            icone = Icons.Rounded.Schedule,
            categoria = ConquistaCategoria.TEMPO,
            progressoAtual = minutos,
            meta = 120,
            desbloqueada = minutos >= 120,
            unidade = "min"
        ),
        Conquista(
            id = "tmp_lenda_parque",
            titulo = "Lenda do Parque",
            descricao = "Acumular 500 minutos totais de treino.",
            icone = Icons.Rounded.Speed,
            categoria = ConquistaCategoria.TEMPO,
            progressoAtual = minutos,
            meta = 500,
            desbloqueada = minutos >= 500,
            unidade = "min"
        ),
        Conquista(
            id = "tmp_campeao",
            titulo = "Campeão",
            descricao = "Acumular 1.000 minutos totais de treino.",
            icone = Icons.Rounded.EmojiEvents,
            categoria = ConquistaCategoria.TEMPO,
            progressoAtual = minutos,
            meta = 1000,
            desbloqueada = minutos >= 1000,
            unidade = "min"
        ),
        Conquista(
            id = "tmp_rei_barras",
            titulo = "Rei das Barras",
            descricao = "Acumular 10.000 minutos totais de treino.",
            icone = Icons.Rounded.WorkspacePremium,
            categoria = ConquistaCategoria.TEMPO,
            progressoAtual = minutos,
            meta = 10000,
            desbloqueada = minutos >= 10000,
            unidade = "min"
        ),
        Conquista(
            id = "tmp_focado",
            titulo = "Focado",
            descricao = "Concluir um único treino contínuo de 60 minutos (1 hora).",
            icone = Icons.Rounded.Timer,
            categoria = ConquistaCategoria.TEMPO,
            progressoAtual = maiorSessao,
            meta = 60,
            desbloqueada = maiorSessao >= 60,
            unidade = "min"
        ),
        Conquista(
            id = "tmp_maratonista",
            titulo = "Maratonista",
            descricao = "Concluir um único treino contínuo de 120 minutos (2 horas).",
            icone = Icons.Rounded.Schedule,
            categoria = ConquistaCategoria.TEMPO,
            progressoAtual = maiorSessao,
            meta = 120,
            desbloqueada = maiorSessao >= 120,
            unidade = "min"
        )
    )

    val manualOverrides = user.conquistasManuais.toSet()
    val resolvedBase29 = base29.map { c ->
        if (c.id in manualOverrides && !c.desbloqueada) {
            c.copy(
                progressoAtual = maxOf(c.progressoAtual, c.meta),
                desbloqueada = true
            )
        } else {
            c
        }
    }

    val unlocked29 = resolvedBase29.count { it.desbloqueada }
    val mestre = Conquista(
        id = "div_mestre",
        titulo = "Mestre",
        descricao = "Concluir todas as outras 29 conquistas da aplicação.",
        icone = Icons.Rounded.WorkspacePremium,
        categoria = ConquistaCategoria.DIVERSOS,
        progressoAtual = if ("div_mestre" in manualOverrides) 29 else unlocked29,
        meta = 29,
        desbloqueada = unlocked29 >= 29 || "div_mestre" in manualOverrides,
        unidade = "conquistas"
    )

    // Ordenação natural mantendo Mestre dentro de Diversos
    val result = resolvedBase29.toMutableList()
    val insertIndex = result.indexOfLast { it.categoria == ConquistaCategoria.DIVERSOS } + 1
    result.add(insertIndex, mestre)
    return result
}
