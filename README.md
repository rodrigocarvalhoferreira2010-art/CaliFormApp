# CaliForm - Treinador de Calistenia e Exercicios de Parque

O CaliForm e uma aplicacao para telemoveis Android criada para ajudar qualquer pessoa a treinar calistenia (exercicios com o peso do proprio corpo), tanto no chao como nos aparelhos que existem nos parques publicos ao ar livre.

Este documento serve como um relatorio completo e detalhado de tudo o que foi feito e alterado na aplicacao desde o primeiro dia ate a versao atual, usando linguagem simples e direta.

---

## Indice

1. O que e a aplicacao e para que serve
2. Os aparelhos do parque de treino
3. Relatorio completo de todas as alteracoes feitas desde o inicio
   - Fase 1: Criacao da base da aplicacao
   - Fase 2: Simplificacao do ecra inicial e adaptacao ao parque real
   - Fase 3: Menus que abrem ao toque e graficos de treino
   - Fase 4: Contas de utilizador, novo menu e Treinador com Inteligencia Artificial
   - Fase 5: Correcao de dois erros e duas grandes melhorias
   - Fase 6: Ligacao do Treinador a Inteligencia Artificial do Google Gemini
   - Fase 7: Ajuste dos pontos dos treinos e aviso visual quando a IA esta a pensar
   - Fase 8: Aprendizagem da IA sobre a aplicacao e correcao de pedidos de treino
   - Fase 9: Remocao de contas de teste, limpeza total a zeros e preparacao online
   - Fase 10: Nova paleta de cores oficial, correcao do calendario semanal e base de dados de contas
   - Fase 11: Melhoria de legibilidade e espessura do texto
   - Fase 12: Resumo de textos e melhoria da legibilidade para leitura facil
   - Fase 13: Ligacao exata ao calendario real e separacao do historico por conta
   - Fase 14: Migracao para a nuvem com Firebase Authentication e Cloud Firestore
   - Fase 15: Novas logos oficiais e sistema de conquistas e medalhas visuais
   - Fase 16: Integridade do historico e sistema de idiomas sincronizado
   - Fase 17: Fotos em alta resolucao, protecao anti-captura, limites no chat, 6 idiomas offline e otimizacao extrema da IA
   - Fase 18: Administracao segura e duas IAs 100% isoladas com Analista de Relatorios
4. Como funciona a pontuacao e a tabela de alunos
5. Como os dados e contas ficam guardados e sincronizados na nuvem
6. Visual, cores e logotipo da aplicacao

---

## 1. O que e a aplicacao e para que serve

O CaliForm foi feito para quem quer treinar ao ar livre ou em casa de forma organizada, simples e sem complicacoes:

* Treinos divididos por experiencia: Iniciante, Intermedio e Avancado.
* Tempos flexiveis: Treinos rapidos de 5 minutos, treinos de 15 minutos, treinos completos de 1 hora e treinos longos de 2 horas. Tambem e possivel escolher qualquer tempo entre 5 e 120 minutos.
* Partes do corpo bem explicadas: Exercicios focados em Peito, Costas, Bracos, Abdominais, Pernas e Corpo Inteiro.
* Explicacoes passo a passo: Cada exercicio tem a posicao inicial, como fazer o movimento, os musculos trabalhados, dicas de seguranca e os erros que nao deves cometer.
* Treinador com Inteligencia Artificial (IA Coach): Um assistente no telemovel que cria treinos a medida, entende se tiveste uma lesao ou se estas parado ha muito tempo, e adapta o treino aos aparelhos que tens a tua frente.
* Graficos para acompanhar a evolucao: Mostra os minutos treinados em cada dia da semana e uma linha que indica se o teu ritmo esta a subir ou a descer.
* Tabela de pontos entre alunos: Cada treino terminado da pontos para subir na classificacao e manter a motivacao em alta.

---

## 2. Os aparelhos do parque de treino

Todos os treinos e exercicios da aplicacao foram adaptados aos equipamentos reais que encontramos num parque de treino:

1. Barra Baixa (1.75 metros):
   - Fica a uma altura mais acessivel.
   - Serve para quem esta a comecar, para fazer puxadas com os pes apoiados no chao (remadas australianas) e para alongar os ombros e as costas sem perigo.

2. Barra Alta (2.25 metros):
   - Fica bem acima da cabeca, onde os pes nao tocam no chao.
   - Serve para elevacoes completas de costas, movimentos avancados como a subida na barra (muscle-up) e exercicios de abdominais pendurado.

3. Barras Paralelas (1.00 metro):
   - Sao duas barras ao lado uma da outra a altura da cintura.
   - Servem para trabalhar o peito e a parte de tras dos bracos (triceps) atraves de fundos, e para sustentar o corpo no ar com as pernas esticadas (L-sit).

4. Banco Inclinado de Abdominais:
   - E uma cama ou prancha inclinada para apoiar o corpo.
   - Serve para fazer abdominais com diferentes inclinacoes, elevacoes de pernas e exercicios para reforçar a zona da cintura.

5. Solo:
   - O chao de borracha ou relva do proprio parque.
   - Serve para fazer flexoes normais, agachamentos, pranchas e saltos.

---

## 3. Relatorio completo de todas as alteracoes feitas desde o inicio

Aqui esta a lista detalhada de cada etapa de desenvolvimento da aplicacao, desde a primeira ideia ate a versao final:

### Fase 1: Criacao da base da aplicacao
* Criacao de todo o projeto em linguagem Kotlin com o sistema Jetpack Compose, que permite criar ecras modernos e rapidos no Android.
* Escolha das cores desportivas da aplicacao:
  - Fundo escuro para poupar bateria e nao cansar a vista.
  - Cartoes em tons de cinzento escuro para destacar as informacoes.
  - Verde lima brilhante e azul ciano para dar destaque aos botoes e elementos importantes.
* Criacao das primeiras listas de exercicios:
  - Mais de 15 exercicios com textos explicativos simples, tempo de descanso e conselhos para nao magoar as articulacoes.
  - Treinos basicos organizados por niveis (Iniciante, Intermedio e Avancado).
* Criacao do ecra de treino:
  - Cronometro para contar o tempo.
  - Contador de repeticoes e series.
  - Botao para terminar o treino e guardar o resultado.
* Menu de topo com tres linhas (menu hamburguer) para mudar de pagina.

---

### Fase 2: Simplificacao do ecra inicial e adaptacao ao parque real
A pedido do utilizador, a pagina inicial foi completamente refeita para ficar mais limpa, facil e rapida de usar:
* Menos botoes soltos e menos confusao no ecra.
* Divisao clara em tres blocos: Iniciante, Intermedio e Avancado.
* Cada bloco passou a ter opcoes diretas de tempo: 5 minutos, 15 minutos e 1 hora.
* Criacao de imagens de capa escuras e bonitas para cada nivel:
  - Imagem do nivel Iniciante: alguem a treinar no chao e na barra baixa de 1.75m.
  - Imagem do nivel Intermedio: atleta a fazer fundos nas barras paralelas de 1m.
  - Imagem do nivel Avancado: atleta a fazer uma subida completa na barra alta de 2.25m.
* Configuracao exata dos 5 aparelhos do parque de treino no sistema.
* Traducao e revisao de todos os textos para portugues simples e claro.

---

### Fase 3: Menus que abrem ao toque e graficos de treino
* Menus com efeito de acordeao:
  - As caixas de Iniciante, Intermedio e Avancado passam a comecar fechadas para nao ocupar o ecra todo.
  - Quando o utilizador toca num nivel, a caixa abre suavemente e mostra todos os treinos disponiveis. Ao tocar novamente, ela fecha.
* Botoes mais faceis de carregar:
  - Todos os botoes foram ajustados para terem um tamanho minimo de toque de 48 pontos, garantindo que nao falham mesmo que o utilizador esteja com os dedos suados do treino.
* Criacao do Grafico de Progresso Semanal com duas opcoes de visualizacao:
  - Opcao de Barras: mostra quantos minutos treinaste em cada dia da semana (de segunda a domingo).
  - Opcao de Linha: mostra uma linha continua ao longo dos 7 dias. A linha fica verde quando estas a treinar bem e fica vermelha nos dias em que nao treinaste ou treinaste muito pouco.

---

### Fase 4: Contas de utilizador, novo menu e Treinador com Inteligencia Artificial
* Novo menu com animacao suave:
  - O menu de tres linhas no topo agora desce de forma suave e bonita quando e aberto.
  - Foi adicionado um botao claro para "Terminar Sessao" (sair da conta).
* Ecra de Entrada e Registo de Conta:
  - Possibilidade de entrar numa conta existente ou criar uma nova conta de aluno.
  - Campos simples: Nome, Email, Palavra-passe, Nivel de treino e Objetivo principal.
  - Botoes rapidos de teste com Google, Microsoft, Apple e GitHub para entrar de imediato sem ter de escrever tudo.
* Botao do Treinador IA colocado no centro:
  - O botao do Treinador IA foi colocado exatamente no meio da barra inferior, com um fundo verde brilhante para chamar a atencao e ser facil de abrir a qualquer momento.
* Novo ecra do Treinador IA com duas opcoes:
  - Opcao 1 (Conversa e Missoes): Podes conversar por texto com o treinador. Ele sugere treinos no formato de "Missao", com um botao verde para Aceitar (que abre o treino na hora) e um botao vermelho para Recusar.
  - Opcao 2 (Gerador por Aparelhos): Podes assinalar com um visto quais os aparelhos que tens livres no parque e escolher a dificuldade. O telemovel cria logo um treino perfeito para esses aparelhos.
* Tabela de Classificacao de Alunos:
  - Uma lista na pagina de perfil que mostra quem tem mais pontos, estimulando uma competicao saudavel entre os atletas.

---

### Fase 5: Correcao de dois erros e duas grandes melhorias

#### Correcao do Erro 1: Graficos de treino que mostravam sempre os mesmos numeros
* O que estava a acontecer: Todos os alunos viam exatamente os mesmos dados no grafico semanal, mesmo que nunca tivessem feito nenhum treino.
* O que foi corrigido:
  - Agora o grafico le os treinos reais que o aluno completou na ultima semana.
  - Se o aluno e novo e nao fez treinos, o grafico comeca a zeros.
  - Se treinou 15 minutos na terca e 60 minutos na quinta, o grafico mostra exatamente essas barras.
  - Cada aluno tem o seu proprio historico separado no telemovel. Ao mudar de utilizador, os dados nao se misturam.

#### Correcao do Erro 2: A IA respondia com frases prontas e nao entendia lesoes
* O que estava a acontecer: A IA nao compreendia frases como "lesionei-me e quero comecar devagar" e sugeria treinos normais ou pesados.
* O que foi corrigido:
  - Foi criado um sistema inteligente dentro da aplicacao que le com atencao as palavras do utilizador.
  - Se a pessoa escrever que teve uma lesao, que tem dores no ombro, no pulso ou nas costas, a IA responde com muito cuidado e simpatia.
  - Em vez de mandar fazer exercicios pesados, a IA cria uma missao de recuperacao: sugere ficar apenas pendurado na barra baixa de 1.75m para descomprimir as costas e fazer exercicios leves no chao sem forcar as articulacoes.
  - A IA tambem se lembra se treinaste no dia anterior para nao sobrecarregar os mesmos musculos dois dias seguidos.

#### Melhoria 1: Criacao do logotipo oficial do CaliForm
* Criacao de uma imagem oficial com um atleta em movimento de calistenia, com contornos em verde brilhante e azul sobre fundo escuro.
* O logotipo foi transformado no icone oficial que aparece no ecra principal do telemovel em todos os tamanhos de ecra Android.
* O logotipo tambem foi colocado no topo do ecra de entrada e na pagina do Treinador IA.

#### Melhoria 2: Treinos de 2 horas e barra deslizante com bolinha
* Foi adicionada a opcao de treinos longos de 2 horas (120 minutos) para atletas experientes.
* No gerador de treinos, foi colocada uma barra deslizante onde o utilizador arrasta uma bolinha com o dedo para escolher qualquer tempo entre 5 e 120 minutos de forma muito pratica.

---

### Fase 6: Ligacao do Treinador a Inteligencia Artificial do Google Gemini
* Ligacao direta da aplicacao ao servico Google Gemini (modelo 3.8 Flash) atraves do Firebase.
* O treinador passou a responder de forma muito mais natural e humana, como se fosse um treinador pessoal de verdade a falar contigo no parque.
* Foi ensinado a IA o mapa completo do parque, os 5 aparelhos, os exercicios e as regras de seguranca.
* Sistema de seguranca sem falhas: Se a internet falhar no parque ou o sinal estiver fraco, a aplicacao usa imediatamente o seu cerebro local sem deixar o utilizador sem resposta.

---

### Fase 7: Ajuste dos pontos dos treinos e aviso visual quando a IA esta a pensar
* Novo calculo justo de pontos para as missoes:
  - Treinos Iniciantes: dao entre 25 e 100 pontos conforme a duracao (de 5m a 120m).
  - Treinos Intermedios: dao entre 100 e 300 pontos.
  - Treinos Avancados: dao entre 300 e 500 pontos.
  - O cartao da missao no chat mostra agora o valor exato de pontos que vais ganhar (por exemplo: +31 pts, +195 pts, +500 pts).
* Balao animado a avisar que a IA esta a pensar:
  - Quando envias uma mensagem a IA, aparece logo no chat uma mensagem com a foto do treinador, um circulo a rodar e tres pontinhos animados com a frase: "A IA esta a pensar".
  - O ecra desce sozinho para essa mensagem, para que saibas com certeza que a aplicacao esta a trabalhar na tua resposta.

---

### Fase 8: Aprendizagem da IA sobre a aplicacao e correcao de pedidos de treino
* O que estava a acontecer:
  - Quando um aluno pedia "quero uma missao de nivel intermedio" ou dizia "quero uma media e nao de iniciante", a IA por vezes dava um treino de iniciante.
  - Isto acontecia porque o aluno tinha a palavra "iniciante" no seu perfil ou na sua frase (mesmo dizendo "nao iniciante") e o sistema antigo confundia-se. Alem disso, a conversa nao passava as mensagens anteriores ao Gemini.
* O que foi feito para resolver de vez:
  - A conversa agora guarda o historico das ultimas mensagens, para que a IA se lembre do que falaram ha segundos.
  - Foi criado um dicionario com todas as formas como as pessoas pedem treinos:
    * Intermedio / Medio: reconhece palavras como "medio", "media", "intermedio", "intermediario", "moderado", "nivel 2", "meio termo" e negacoes como "nao iniciante", "sem ser iniciante", "nada de iniciante".
    * Iniciante / Facil: reconhece palavras como "facil", "leve", "suave", "basico", "do zero", "comecar agora", "nivel 1". Se tiver a palavra "nao" antes, este nivel e logo cancelado.
    * Avancado / Dificil: reconhece palavras como "avancado", "dificil", "pesado", "puxado", "nivel 3", "maximo", "pro".
  - Verificacao de seguranca: Mesmo que a resposta da IA venha com alguma confusao, o sistema da aplicacao analisa o texto que escreveste e forca a missao a ter o nivel exato que pediste, com os pontos e exercicios certos.
  - Foram adicionados testes automaticos no codigo que confirmam que todos estes casos funcionam perfeitamente sem erros.

---

### Fase 9: Remocao de contas de teste, limpeza total a zeros e preparacao online
* Remocao completa de dados e contas ficticias:
  - Foram apagadas do sistema todas as contas de demonstracao que vinham de exemplo (Alexandre Silva, Diogo Rocha, Goncalo Ramos, Beatriz Costa, Tiago Mendes e Marta Ferreira).
  - Foi criado um mecanismo de purga na memoria do telemovel: se a aplicacao detetar dados antigos de teste guardados de versoes anteriores, limpa-os de imediato para garantir que nada de ficticio aparece no ecra.
* Inicio de conta totalmente limpo e a zeros:
  - A aplicacao agora exige entrada logo no primeiro arranque.
  - O aluno pode entrar diretamente com a sua Conta Google ou registar-se com o seu Nome e Email verdadeiro.
  - Ao criar ou entrar na conta, o aluno comeca com 0 treinos concluidos, 0 minutos, 0 dias de sequencia e 0 pontos.
* Graficos e classificacao 100% reais:
  - Os graficos de evolucao semanal comecam vazios (todos os dias a 0 minutos) e mostram uma mensagem de incentivo para fazer o primeiro treino.
  - As barras e a linha do grafico so comecam a subir a medida que o aluno treina no parque e regista as suas sessoes.
  - A tabela de classificacao e o podio mostram apenas atletas reais. Se for um novo aluno, o sistema indica que a classificacao sera aberta assim que o primeiro treino for registado.
* Remocao de todos os emojis em toda a aplicacao:
  - Foram retirados todos os emojis de todos os ecras, menus, botoes, dialogos e relatorios, deixando o visual limpo, humano, elegante e muito simples de ler.

---

### Fase 10: Nova paleta de cores oficial, correcao do calendario semanal e base de dados de contas
* Nova paleta de cores:
  - Cinzento alterado para cinzento escuro (#22252A) em todos os cartoes e caixas.
  - Verde substituido por vermelho puro (#FF0505) nos botoes principais, marcas de sucesso e destaques.
  - Texto alterado para branco puro (#FFFFFF) para leitura facil e sem reflexos.
  - Elementos de texto personalizados do tema ajustados para vermelho ou para laranja (#FF7A00) onde e necessario maior contraste sobre o fundo escuro.
* Correcao do calendario de evolucao semanal:
  - Foi corrigido o erro em que os treinos de hoje iam parar a segunda-feira.
  - O sistema agora calcula o dia da semana exato (Segunda, Terca, Quarta, Quinta, Sexta, Sabado ou Domingo). Se treinares hoje numa quinta-feira, o tempo acumula na coluna da Quinta-feira (Qui).
* Base de dados rigorosa de contas e inicios de sessao:
  - Nao e possivel iniciar sessao com contas que nao existem: se tentares entrar com um e-mail que nunca foi registado, surge um aviso a vermelho a informar que a conta nao existe.
  - Nao sao permitidos e-mails duplicados: se um aluno tentar criar uma conta com um e-mail que ja existe, surge um aviso a vermelho a indicar que o e-mail ja esta a ser utilizado numa sessao.
  - Nao sao permitidos nomes de utilizador repetidos: cada atleta tem o seu nome unico.
  - Foi adicionado registo de todas as sessoes e palavras-passe na memoria interna do telemovel.

---

### Fase 11: Melhoria de legibilidade e espessura do texto
* Aumento da espessura das letras (tipografia mais encorpada):
  - O texto a vermelho e laranja nos fundos escuros deixou de ser fino. Foi reforcada a espessura para negrito e seminegrito em todos os textos informativos e etiquetas.
  - Nos ecras de treino, detalhes dos exercicios, treinador pessoal e historico, os rotulos agora tem espessura forte e tamanho aumentado para leitura imediata mesmo a luz do sol no parque.
* Contraste de cores otimizado para fundos pretos e cinzentos escuros:
  - Onde o vermelho escuro sobre o preto ficava com pouco brilho, foi introduzido um tom luminoso e contrastante, bem como destaques a laranja desportivo (#FF7A00) e branco puro (#FFFFFF).
  - Os botoes de selecao de filtros agora mostram o fundo preenchido na cor de destaque com texto branco a negrito, tornando obvio qual a opcao escolhida.
  - As abas de navegacao nos detalhes do exercicio mostram texto a branco puro e a linha de destaque bem visivel.
  - Nos graficos semanais, os minutos de cada dia aparecem a branco vivo e os dias a laranja desportivo.

---

### Fase 12: Resumo de textos e melhoria da legibilidade para leitura facil
* Menos texto no ecra (sem excesso de informacoes):
  - Todas as explicacoes de exercicios, treinos, mensagens do treinador, botoes e avisos foram resumidas ao essencial.
  - Foram mantidos todos os dados importantes para treinar em seguranca: alturas exatas das barras (1.75m, 2.25m, 1m), angulos (45 graus, 90 graus), repeticoes, tempos de espera e avisos para evitar lesoes.
* Letras maiores e mais grossas para facilitar a leitura:
  - Foram eliminadas todas as letras muito pequenas e finas que dificultavam a leitura para pessoas com ligeiras dificuldades visuais.
  - O tamanho minimo de letra em toda a aplicacao passou a ser de 12 pontos com espessura forte (seminegrito ou negrito).
  - Os botoes com fundo vermelho passaram a usar texto branco bem marcado e os textos de explicacao cresceram com melhor espaco entre linhas.

---

### Fase 13: Ligacao exata ao calendario real e separacao do historico por conta
* Correcao definitiva do dia da semana nos graficos:
  - Se instalares a aplicacao numa quarta-feira e fizeres um treino nesse dia, o treino conta logo para quarta-feira (Qua).
  - Nos dias seguintes (quinta-feira, sexta-feira ou na semana seguinte), o treino continua preso a data exata em que foi feito e nunca muda de dia sozinho.
  - O calculo da semana (segunda a domingo) funciona de forma certa mesmo em telemoveis com lingua inglesa ou com mudanca de hora.
* Calculo real dos dias seguidos e historico por utilizador:
  - A contagem de dias seguidos conta apenas dias diferentes no calendario e nao aumenta varias vezes no mesmo dia.
  - Cada aluno tem o seu historico guardado separado para que uma conta nova nunca carregue treinos de outra conta.

---

### Fase 14: Migracao para a nuvem com Firebase Authentication e Cloud Firestore
* Ligacao direta ao projeto Firebase oficial (`caliform-8ba84`):
  - Toda a persistencia deixou de depender apenas do telemovel local e passou a usar o Cloud Firestore na base de dados da aplicacao.
  - As regras de seguranca do Firestore foram testadas localmente contra o emulador oficial e publicadas na nuvem para proteger a privacidade de cada aluno.
* Autenticacao persistente com Conta Google (Firebase Auth + Credential Manager):
  - Os alunos iniciam sessao de forma segura com a sua Conta Google atraves do seletor nativo Android (`CredentialManager`).
  - A sessao mantem-se ativa automaticamente quando fechas e voltas a abrir a aplicacao, e pode ser terminada a qualquer momento no menu ou no ecra de Perfil.
* Colecao global `users` e ranking em tempo real entre telemoveis:
  - Ao entrar pela primeira vez, e criado o documento do atleta na colecao `users` com `uid`, `nome`, `pontuacao` inicial a `0` e os restantes dados com tudo zerado.
  - O email privado fica guardado numa subcolecao protegida apenas visivel pelo proprio dono da conta.
  - O ecra de Perfil escuta a colecao `users` ordenada por `pontuacao` de forma decrescente em tempo real, atualizando o ranking e o podio automaticamente sempre que qualquer atleta ganha pontos noutro telemovel.
  - Quando um aluno conclui uma missao ou regista um treino, o historico e gravado na nuvem e a pontuacao, treinos concluidos e minutos sao atualizados diretamente no Firestore com incremento atomico.

---

### Fase 15: Novas logos oficiais e sistema de conquistas e medalhas visuais
* Atualizacao da identidade visual oficial com exatamente duas imagens:
  - Icone oficial da aplicacao (monograma CF em branco com gradiente laranja e vermelho sobre fundo escuro), configurado exclusivamente como icone externo da aplicacao no ecra principal do telemovel Android em todos os tamanhos de ecra, antes de abrir a aplicacao.
  - Banner oficial de carregamento (atleta em planche sob triangulo laranja e vermelho com o texto CALIFORM - MAIS FORTE A CADA DIA), colocado no ecra de carregamento onde aparece a barra de progresso, ajustado integralmente sem cortes.
  - Remocao das imagens antigas de logotipo para evitar variacoes fora do padrao oficial.
* Novo sistema de Conquistas e Medalhas no ecra de Perfil:
  - Secao colocada logo abaixo da tabela de classificacao em tempo real, com grelha uniforme de 2 colunas em cartoes cinzento escuro (#22252A), icones vetoriais e zero emojis.
  - Seis conquistas reais calculadas automaticamente pelos dados do aluno no Firestore: Primeiro Passo (1 treino concluido), Consistencia de Ferro (3 dias seguidos), Atleta Dedicado (7 dias seguidos), Rei das Barras (100 minutos totais), Pupilo da IA (3 missoes concluidas do Treinador IA) e Podio da Escola (Top 3 do ranking global com pontuacao ativa).
  - Cartoes desbloqueados exibem borda luminosa a vermelho ou laranja, etiqueta Conquistada e barra a 100 por cento; cartoes bloqueados mostram barra de progresso com contagem exata em branco legivel.
  - Ao tocar em qualquer conquista abre um dialogo simples em cinzento escuro (#22252A) com explicacao, progresso atual e botao Fechar a vermelho (#FF0505) com area minima de toque de 48dp.
  - Gravacao atomica no Firestore do campo missoesIaConcluidas sempre que o aluno termina uma missao gerada pelo Treinador IA, assumindo zero em contas antigas.

---

### Fase 16: Integridade do historico e sistema de idiomas sincronizado
* Remocao total da opcao de registo manual no Historico:
  - Foi eliminado qualquer botao, cartao ou dialogo que permitisse registar ou adicionar treinos manualmente nos ecras de Historico ou Perfil.
  - Os graficos semanais, minutos totais, dias seguidos, conquistas e pontuacao do ranking global passam a depender exclusivamente de treinos reais cronometrados na aplicacao ou missoes aceites e concluidas com o Treinador IA.
* Seletor de idioma da conta no ecra de Perfil (Todos os idiomas do mundo):
  - Cartao "Idioma / Language" em cinzento escuro (#22252A) com indicador do idioma ativo, botoes de acesso rapido com toque confortavel (minimo 48dp) destacados a vermelho (#FF0505) para os principais idiomas e botao "Todos os Idiomas" que abre um dialogo pesquisavel com toda a lista global padronizada ISO-639 / BCP-47 (mais de 180 idiomas e variantes regionais).
  - Traducao completa e cache local: Portugues, Ingles, Frances e Espanhol funcionam de forma instantanea; para qualquer outro idioma escolhido (Alemao, Italiano, Japones, Arabe, Chines, Ucraniano, entre outros), o servico Gemini 3.8 Flash traduz integralmente os textos da interface e guarda-os em cache local por idioma, adaptando tambem os dias da semana ao idioma selecionado.
  - Sincronizacao automatica na nuvem: o codigo do idioma escolhido (ISO/BCP-47 validado pelas regras do Firestore) e guardado no campo `idioma` do perfil do atleta (`users/{uid}`) e em memoria local por conta, mantendo a preferencia entre sessoes e dispositivos.
  - O Treinador IA adapta de imediato o idioma das respostas, dicas e missoes para o idioma ativo da conta, sempre sem emojis.

---

### Fase 17: Fotos em alta resolucao, protecao anti-captura, limites no chat, 6 idiomas offline e otimizacao extrema da IA
* Fotos de perfil em alta resolucao (fim do desfoque):
  - Remocao completa de qualquer efeito de desfoque e aplicacao de filtragem de alta qualidade (`FilterQuality.High`) tanto nos avatares circulares como no visualizador ampliado em ecra inteiro.
  - Conversao automatica de miniaturas Google (`=s96-c` ou `?sz=96`) para URLs em alta resolucao (`=s1024-c`) atraves de `fotoUrl` sincronizado na conta, e aumento da resolucao das fotos escolhidas da galeria para `480x480` pixeis em JPEG nitido.
* Bloqueio de capturas de ecra nas fotos de perfil (`FLAG_SECURE`):
  - Ao abrir a foto de perfil de qualquer atleta ou a propria foto ampliada no visualizador `ProfilePhotoViewer`, a janela aplica `WindowManager.LayoutParams.FLAG_SECURE` para bloquear capturas e gravacoes de ecra, restaurando os sinalizadores originais ao fechar.
* Limites temporais para editar e apagar mensagens no chat direto:
  - Editar mensagem propria passa a ser permitido exclusivamente ate 10 minutos apos o envio.
  - Apagar mensagem propria passa a ser permitido exclusivamente ate 24 horas apos o envio.
  - Estas duas janelas sao validadas tanto na interface e no repositorio Kotlin como diretamente no servidor atraves das regras do Cloud Firestore.
* Reestruturacao para 6 idiomas nativos 100% funcionais offline:
  - Eliminacao de listas extensas com traducoes incompletas e remocao do servico de traducao dinamica online para garantir resposta instantanea sem internet.
  - Suporte nativo integral, completo e offline em exatamente 6 idiomas oficiais: Portugues (`pt`), Ingles (`en`), Espanhol (`es`), Frances (`fr`), Ucraniano (`uk`) e Russo (`ru`), incluindo dicionario completo da interface, Treinador IA e dias da semana.
* Otimizacao extrema de velocidade do Treinador IA:
  - Arquitetura hibrida com via rapida local imediata (abaixo de 50 ms) para saudacoes, perguntas sobre o parque, equipamentos, seguranca e pedidos de missao/treino estruturado.
  - Streaming em tempo real atraves do Google Gemini Flash para conversas abertas e duvidas personalizadas com contexto reduzido as ultimas 4 mensagens e limite de tokens para resposta fluida sem espera.

---

### Fase 18: Administracao segura e duas IAs 100% isoladas com Analista de Relatorios
* Painel de Administracao e Seguranca na Cloud Firestore:
  - Separador de Administracao protegido por verificacao de permissao em `/admins/{uid}` e bloqueio automatico de acesso direto para contas comuns.
  - Gestao completa de contas (adicionar e revogar administradores por e-mail normalizado, banimento com motivo, limpeza de progresso, eliminacao com dupla confirmacao, ajuste de pontos/conquistas, avisos globais, bloqueio de chats, modo de manutencao e registo de auditoria imutavel em `/admin_logs`).
* Separacao total em duas Inteligencias Artificiais isoladas e zeradas de conhecimento externo (`temperature = 0.0`):
  - **IA 1 - Treinador Pessoal (`UserCoachAiService`)**: Recebe exclusivamente o perfil, equipamentos e sessoes da propria conta do utilizador (`UserCoachContextBuilder`). Bloqueia pedidos de relatorios administrativos, DAU/WAU/MAU, ranking global, outros atletas ou pesquisa na internet antes mesmo de invocar o modelo.
  - **IA 2 - Analista de Relatorios Administrativos (`AdminReportsAiService`)**: Acessivel apenas no novo separador **Relatorios (`AdminTab.REPORTS`)** do Painel de Administracao (`isAdmin == true`). Opera apenas sobre dados exatos agregados (`AdminReportsContextBuilder`): entradas por dia/semana/mes/ano, medias diarias/semanais/anuais, tempo total e medio de app aberta versus tempo de treino, distribuicao por periodo do dia (Manha, Tarde, Noite, Madrugada), picos cronologicos e perfis mais/menos ativos.
* Limpeza e Reinicio Independente (`AiResetManager`):
  - Purga automatica de residuos antigos de `chat_history` no arranque e botoes independentes para reiniciar a sessao da IA Coach e da IA de Relatorios sem cruzamento de memoria, alem de limpeza automatica no logout e na troca de conta.
* Telemetria de Sessao e Regras Zero-Trust:
  - Colecoes `/analytics_sessions/{sessionId}` (escrita validada apenas pelo proprio dono e leitura/listagem exclusiva para administradores) e `/reports_summaries/{summaryId}` (leitura e escrita exclusivamente para administradores), validadas localmente contra o emulador oficial do Firestore.

---

## 4. Como funciona a pontuacao e a tabela de alunos

O CaliForm incentiva os alunos a manterem a regularidade atraves de pontos que sobem na tabela de classificacao:

* Mais tempo de treino da mais pontos.
* Treinos mais dificeis dao mais pontos por minuto do que treinos faceis.
* Concluir uma missao sugerida pela IA da os pontos que estao indicados no cartao.
* A pontuacao fica guardada no perfil do aluno no Firestore e atualiza em tempo real a tabela no ecra de Perfil de todos os dispositivos.

---

## 5. Como os dados e contas ficam guardados e sincronizados na nuvem

* As contas de aluno, pontos, treinos concluidos, exercicios dominados e historico semanal sao guardados na nuvem atraves do Cloud Firestore (projeto `caliform-8ba84`).
* Podes entrar com a tua Conta Google noutro telemovel Android e continuar a acompanhar o teu historico e posicao no ranking global sem perder o progresso.
* Podes usar a aplicacao no parque mesmo com ligacao instavel: os exercicios e cronometros funcionam normalmente e o Firestore sincroniza as atualizacoes assim que houver rede.

---

## 6. Visual, cores e logotipo da aplicacao

* Nome da aplicacao: CaliForm
* Descricao: Treinador de Calistenia e Exercicios de Parque
* Cores principais:
  - Cinzento escuro (#22252A): usado em todos os cartoes e caixas de informacao.
  - Fundo escuro: garante bom contraste sob a luz do sol no parque e poupa bateria.
  - Vermelho (#FF0505): cor principal usada nos botoes principais, cronometros e destaques.
  - Laranja (#FF7A00): usado em titulos e textos de detalhe para excelente contraste e visibilidade.
  - Branco (#FFFFFF): cor de todo o texto principal para leitura rapida e clara.
* Logotipo e Identidade Visual:
  - Icone externo da aplicacao: Monograma oficial CF em branco e gradiente laranja/vermelho sobre fundo escuro (#020202), usado exclusivamente como icone da aplicacao no ecra inicial do telemovel antes de abrir a app.
  - Imagem do ecra de carregamento: Imagem oficial com atleta em planche sob triangulo laranja/vermelho e o lema CALIFORM - MAIS FORTE A CADA DIA, exibida no ecra de carregamento acima da barra de progresso.

---

CaliForm - O teu treinador pessoal para treinar com o peso do corpo em qualquer lugar.
