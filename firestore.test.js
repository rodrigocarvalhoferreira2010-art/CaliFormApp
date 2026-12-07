const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const assert = require("node:assert/strict");
const crypto = require("node:crypto");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_001";
const BOB_UID = "bob_uid_002";
const CHARLIE_UID = "charlie_uid_003";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function sha256Hex(email) {
  return crypto.createHash("sha256").update(email.trim().toLowerCase(), "utf8").digest("hex");
}

function buildChatId(uid1, uid2) {
  return [uid1, uid2].sort().join("_");
}

function validNewUserPayload(uid, nome = "Alice Silva") {
  const now = new Date(Date.now() - 2000);
  return {
    uid,
    nome,
    studentLevel: "Nível 1 • Aluno Iniciante",
    avatarInitial: nome.charAt(0).toUpperCase(),
    targetGoal: "Dominar flexões e elevações no parque",
    fotoBase64: "",
    idioma: "pt",
    pontuacao: 0,
    pontuacaoSemanal: 0,
    classeAtual: "BRONZE",
    pontosClasse: 0,
    medalhasOuro: 0,
    medalhasPrata: 0,
    medalhasBronze: 0,
    currentStreakDays: 0,
    totalWorkoutsCompleted: 0,
    totalMinutesTrained: 0,
    missoesIaConcluidas: 0,
    treinosIniciante: 0,
    treinosIntermedio: 0,
    treinosAvancado: 0,
    missoesSeguidasSemRecusar: 0,
    treinosRecuperacaoConcluidos: 0,
    maiorSessaoMinutos: 0,
    totalAmigos: 0,
    mensagensEnviadas: 0,
    melhorPosicaoRanking: 0,
    notifMensagens: true,
    notifMotivacao: true,
    notifAtualizacoes: true,
    masteredExerciseIds: [],
    createdAt: now,
    updatedAt: now,
  };
}

function validHistoryPayload(nowMillis = Date.now() - 1000) {
  return {
    workoutTitle: "Circuito Base 15 min",
    dateFormatted: "Qui, 19/11 • 10:00",
    durationMinutes: 15,
    completedExerciseNames: ["Flexões", "Agachamentos"],
    difficulty: "BEGINNER",
    ratingStars: 5,
    notes: "Treino concluído com boa forma.",
    pointsEarned: 45,
    timestampMillis: nowMillis,
    createdAt: new Date(Date.now() - 1500),
  };
}

function validSeasonInitPayload(uid, weekId = "2026-W47") {
  const now = new Date(Date.now() - 1500);
  return {
    currentWeekId: weekId,
    lastClosedWeekId: "",
    lastClosedByUid: uid,
    lastWinners: [],
    lastClosedAt: now,
    updatedAt: now,
  };
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated user: cannot read or write users, private account, history, friends, email_index, chats, or system/season", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validNewUserPayload(ALICE_UID)));
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("private").doc("account").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("history").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("friends").get());
  await assertFails(unauthDb.collection("email_index").doc(sha256Hex("alice@example.com")).get());
  await assertFails(unauthDb.collection("chats").doc(buildChatId(ALICE_UID, BOB_UID)).get());
  await assertFails(unauthDb.collection("system").doc("season").get());
  await assertFails(unauthDb.collection("system").doc("season").set(validSeasonInitPayload(ALICE_UID)));
});

test("Owner: creates Bronze user with 0 points, updates weekly workout points, queries leaderboard", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validNewUserPayload(ALICE_UID, "Alice Silva"))
  );
  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).set(validNewUserPayload(BOB_UID, "Bruno Costa"))
  );

  // Mon-Fri AI workout increments pontuacao + pontuacaoSemanal + Phase 18 counters
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      pontuacao: 150,
      pontuacaoSemanal: 150,
      totalWorkoutsCompleted: 1,
      totalMinutesTrained: 25,
      missoesIaConcluidas: 1,
      treinosIniciante: 1,
      missoesSeguidasSemRecusar: 1,
      maiorSessaoMinutos: 25,
      currentStreakDays: 1,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  const snap = await assertSucceeds(
    bobDb.collection("users").orderBy("pontuacaoSemanal", "desc").get()
  );
  assert.equal(snap.docs.length, 2);
  assert.equal(snap.docs[0].data().nome, "Alice Silva");
  assert.equal(snap.docs[0].data().pontuacaoSemanal, 150);
  assert.equal(snap.docs[0].data().classeAtual, "BRONZE");
});

test("Security invariants: blocks forged medals/class self-upgrades, invalid season IDs, oversized avatar, and direct cross-user tampering", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validNewUserPayload(ALICE_UID)));
  await assertSucceeds(bobDb.collection("users").doc(BOB_UID).set(validNewUserPayload(BOB_UID, "Bruno Costa")));

  // Owner cannot self-forge gold medals or promote class outside a season rollover
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      medalhasOuro: 5,
      classeAtual: "DIAMANTE",
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // Owner can store valid fotoBase64 <= 120000, but oversized Base64 payload is rejected
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      fotoBase64: "abc123base64thumb",
      updatedAt: new Date(Date.now() - 100),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      fotoBase64: "x".repeat(120001),
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // Bob cannot update Alice's pontuacaoSemanal outside a valid system/season transaction
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      pontuacaoSemanal: 0,
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // Reject invalid weekId format in system/season
  await assertFails(
    aliceDb.collection("system").doc("season").set(validSeasonInitPayload(ALICE_UID, "INVALID_WEEK"))
  );

  // Owner can store valid fotoUrl <= 1024, and oversized URL is rejected
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      fotoUrl: "https://lh3.googleusercontent.com/a/avatar=s1024-c",
      updatedAt: new Date(Date.now() - 100),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      fotoUrl: "x".repeat(1025),
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // Owner can update idioma strictly to the 6 native offline languages (pt, en, es, fr, uk, ru) and unsupported codes fail
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      idioma: "uk",
      updatedAt: new Date(Date.now() - 100),
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      idioma: "ru",
      updatedAt: new Date(Date.now() - 100),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      idioma: "zh-cn",
      updatedAt: new Date(Date.now() - 100),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      idioma: "de",
      updatedAt: new Date(Date.now() - 100),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      idioma: "invalid language!",
      updatedAt: new Date(Date.now() - 100),
    })
  );
});

test("Weekly Sunday 14:00 rollover transaction: atomically awards medals + PC, promotes Bronze -> Prata, resets pontuacaoSemanal, and prevents duplicate close", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validNewUserPayload(ALICE_UID, "Alice Silva")));
  await assertSucceeds(bobDb.collection("users").doc(BOB_UID).set(validNewUserPayload(BOB_UID, "Bruno Costa")));
  await assertSucceeds(aliceDb.collection("system").doc("season").set(validSeasonInitPayload(ALICE_UID, "2026-W47")));

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      pontuacao: 220,
      pontuacaoSemanal: 220,
      totalWorkoutsCompleted: 2,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).update({
      pontuacao: 120,
      pontuacaoSemanal: 120,
      totalWorkoutsCompleted: 1,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  const now = new Date(Date.now() - 200);
  await assertSucceeds(
    bobDb.runTransaction(async (tx) => {
      const seasonRef = bobDb.collection("system").doc("season");
      const aliceRef = bobDb.collection("users").doc(ALICE_UID);
      const bobRef = bobDb.collection("users").doc(BOB_UID);

      const sSnap = await tx.get(seasonRef);
      const aSnap = await tx.get(aliceRef);
      await tx.get(bobRef);

      assert.equal(sSnap.data().currentWeekId, "2026-W47");
      assert.equal(aSnap.data().pontuacaoSemanal, 220);

      tx.update(aliceRef, {
        pontuacaoSemanal: 0,
        medalhasOuro: 1,
        medalhasPrata: 0,
        medalhasBronze: 0,
        classeAtual: "PRATA",
        pontosClasse: 0,
        updatedAt: now,
      });

      tx.update(bobRef, {
        pontuacaoSemanal: 0,
        medalhasOuro: 0,
        medalhasPrata: 1,
        medalhasBronze: 0,
        classeAtual: "BRONZE",
        pontosClasse: 10,
        updatedAt: now,
      });

      tx.update(seasonRef, {
        currentWeekId: "2026-W48",
        lastClosedWeekId: "2026-W47",
        lastClosedByUid: BOB_UID,
        lastWinners: ["1.º Alice Silva (+20 PC)", "2.º Bruno Costa (+10 PC)"],
        lastClosedAt: now,
        updatedAt: now,
      });
    })
  );

  const aliceAfter = await aliceDb.collection("users").doc(ALICE_UID).get();
  assert.equal(aliceAfter.data().pontuacaoSemanal, 0);
  assert.equal(aliceAfter.data().pontuacao, 220);
  assert.equal(aliceAfter.data().medalhasOuro, 1);
  assert.equal(aliceAfter.data().classeAtual, "PRATA");

  await assertFails(
    aliceDb.collection("system").doc("season").update({
      currentWeekId: "2026-W48",
      lastClosedWeekId: "2026-W48",
      lastClosedByUid: ALICE_UID,
      lastWinners: [],
      lastClosedAt: new Date(Date.now() - 100),
      updatedAt: new Date(Date.now() - 100),
    })
  );
});

test("Cross-user isolation: Bob cannot read or write Alice private email or workout history", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validNewUserPayload(ALICE_UID)));
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("private").doc("account").set({
      uid: ALICE_UID,
      email: "alice@gmail.com",
      createdAt: new Date(Date.now() - 2000),
      updatedAt: new Date(Date.now() - 2000),
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("history").doc("hist_001").set(validHistoryPayload())
  );

  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("private").doc("account").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("history").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("history").doc("hist_002").set(validHistoryPayload())
  );
});

test("Settings preferences, notification flags, and account deletion", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  const alicePayload = {
    ...validNewUserPayload(ALICE_UID, "Alice Silva"),
    idioma: "pt-PT",
    tema: "dark",
    descansoPadraoSegundos: 60,
    somCronometro: true,
    vibracaoCronometro: true,
    manterEcraLigado: true,
    aparelhosHabituais: ["Barra Baixa (1.75m)", "Solo"],
    nivelBase: "Iniciante",
    limitacaoFisica: "",
    rankingAnonimo: false,
  };
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(alicePayload));

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      tema: "light",
      descansoPadraoSegundos: 90,
      somCronometro: false,
      vibracaoCronometro: true,
      manterEcraLigado: false,
      aparelhosHabituais: ["Barra Alta (2.25m)", "Barras Paralelas (1.00m)"],
      nivelBase: "Intermédio",
      limitacaoFisica: "Dor no pulso direito",
      rankingAnonimo: true,
      notifMensagens: false,
      notifMotivacao: true,
      notifAtualizacoes: false,
      updatedAt: new Date(Date.now() - 100),
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      tema: "neon",
      updatedAt: new Date(Date.now() - 50),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      descansoPadraoSegundos: 999,
      updatedAt: new Date(Date.now() - 50),
    })
  );

  await assertFails(bobDb.collection("users").doc(ALICE_UID).delete());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).delete());
});

test("Phase 18 email_index: exact SHA-256 get allowed, collection list denied, cross-user write denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const aliceKey = sha256Hex("alice@example.com");
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("email_index").doc(aliceKey).set({
      uid: ALICE_UID,
      nome: "Alice Silva",
      updatedAt: now,
    })
  );

  // Bob can look up exact SHA-256 email key
  const found = await assertSucceeds(bobDb.collection("email_index").doc(aliceKey).get());
  assert.equal(found.data().uid, ALICE_UID);

  // Collection listing must be denied to prevent email harvesting
  await assertFails(bobDb.collection("email_index").get());

  // Bob cannot hijack Alice's email_index or delete it
  await assertFails(
    bobDb.collection("email_index").doc(aliceKey).set({
      uid: ALICE_UID,
      nome: "Hacked",
      updatedAt: now,
    })
  );
  await assertFails(bobDb.collection("email_index").doc(aliceKey).delete());
});

test("Phase 18 friends & direct chat: enforces request -> accept -> chat -> unfriend cleanup and blocks third parties", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validNewUserPayload(ALICE_UID, "Alice Silva")));
  await assertSucceeds(bobDb.collection("users").doc(BOB_UID).set(validNewUserPayload(BOB_UID, "Bruno Costa")));
  await assertSucceeds(charlieDb.collection("users").doc(CHARLIE_UID).set(validNewUserPayload(CHARLIE_UID, "Carlos Dias")));

  const chatId = buildChatId(ALICE_UID, BOB_UID);
  const t0 = new Date(Date.now() - 2000);

  // Before acceptance, Alice cannot create chat thread or send direct messages
  await assertFails(
    aliceDb.collection("chats").doc(chatId).set({
      participantUids: [ALICE_UID, BOB_UID],
      createdAt: t0,
      updatedAt: t0,
    })
  );

  // 1. Alice sends friend request to Bob
  const reqBatch = aliceDb.batch();
  reqBatch.set(aliceDb.collection("users").doc(ALICE_UID).collection("friends").doc(BOB_UID), {
    friendUid: BOB_UID,
    friendName: "Bruno Costa",
    friendFotoBase64: "",
    status: "pending_sent",
    lastMessage: "",
    lastMessageTimestampMillis: 0,
    unreadCount: 0,
    createdAt: t0,
    updatedAt: t0,
  });
  reqBatch.set(aliceDb.collection("users").doc(BOB_UID).collection("friends").doc(ALICE_UID), {
    friendUid: ALICE_UID,
    friendName: "Alice Silva",
    friendFotoBase64: "",
    status: "pending_received",
    lastMessage: "",
    lastMessageTimestampMillis: 0,
    unreadCount: 0,
    createdAt: t0,
    updatedAt: t0,
  });
  await assertSucceeds(reqBatch.commit());

  // 2. Bob accepts friend request and atomically creates chat room
  const t1 = new Date(Date.now() - 1500);
  const acceptBatch = bobDb.batch();
  acceptBatch.update(bobDb.collection("users").doc(BOB_UID).collection("friends").doc(ALICE_UID), {
    status: "accepted",
    updatedAt: t1,
  });
  acceptBatch.update(bobDb.collection("users").doc(ALICE_UID).collection("friends").doc(BOB_UID), {
    status: "accepted",
    friendName: "Bruno Costa",
    friendFotoBase64: "",
    updatedAt: t1,
  });
  acceptBatch.set(bobDb.collection("chats").doc(chatId), {
    participantUids: [ALICE_UID, BOB_UID],
    createdAt: t1,
    updatedAt: t1,
  });
  await assertSucceeds(acceptBatch.commit());

  // 3. Alice sends a message in a batch updating both friend docs + Alice's mensagensEnviadas
  const t2 = new Date(Date.now() - 1000);
  const msgBatch = aliceDb.batch();
  msgBatch.set(aliceDb.collection("chats").doc(chatId).collection("messages").doc("dmsg_001"), {
    senderUid: ALICE_UID,
    recipientUid: BOB_UID,
    text: "Vamos treinar no parque hoje?",
    timestampMillis: Date.now() - 1000,
    createdAt: t2,
  });
  msgBatch.update(aliceDb.collection("users").doc(ALICE_UID).collection("friends").doc(BOB_UID), {
    lastMessage: "Vamos treinar no parque hoje?",
    lastMessageTimestampMillis: Date.now() - 1000,
    unreadCount: 0,
    updatedAt: t2,
  });
  msgBatch.update(aliceDb.collection("users").doc(BOB_UID).collection("friends").doc(ALICE_UID), {
    lastMessage: "Vamos treinar no parque hoje?",
    lastMessageTimestampMillis: Date.now() - 1000,
    unreadCount: 1,
    updatedAt: t2,
  });
  msgBatch.update(aliceDb.collection("users").doc(ALICE_UID), {
    mensagensEnviadas: 1,
    updatedAt: t2,
  });
  await assertSucceeds(msgBatch.commit());

  // Bob can read messages and clear his unreadCount
  const msgs = await assertSucceeds(bobDb.collection("chats").doc(chatId).collection("messages").get());
  assert.equal(msgs.docs.length, 1);
  assert.equal(msgs.docs[0].data().text, "Vamos treinar no parque hoje?");

  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).collection("friends").doc(ALICE_UID).update({
      unreadCount: 0,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Charlie (non-participant) cannot read or write to Alice-Bob chat
  await assertFails(charlieDb.collection("chats").doc(chatId).get());
  await assertFails(charlieDb.collection("chats").doc(chatId).collection("messages").get());
  await assertFails(
    charlieDb.collection("chats").doc(chatId).collection("messages").doc("dmsg_hack").set({
      senderUid: CHARLIE_UID,
      recipientUid: BOB_UID,
      text: "Intruso",
      timestampMillis: Date.now() - 300,
      createdAt: new Date(Date.now() - 300),
    })
  );

  // 4. After unfriending, direct messaging between Alice and Bob is blocked
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("friends").doc(BOB_UID).delete());
  await assertFails(
    bobDb.collection("chats").doc(chatId).collection("messages").doc("dmsg_after_unfriend").set({
      senderUid: BOB_UID,
      recipientUid: ALICE_UID,
      text: "Ainda consegues ler?",
      timestampMillis: Date.now() - 200,
      createdAt: new Date(Date.now() - 200),
    })
  );
});

test("Exclusive podium ranks & direct chat edit/delete: enforces valid posicoesRankingAlcancadas, sender-only edit/delete, and blocks recipient/tampering", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      ...validNewUserPayload(ALICE_UID, "Alice Silva"),
      posicoesRankingAlcancadas: [],
    })
  );
  await assertSucceeds(bobDb.collection("users").doc(BOB_UID).set(validNewUserPayload(BOB_UID, "Bruno Costa")));
  await assertSucceeds(charlieDb.collection("users").doc(CHARLIE_UID).set(validNewUserPayload(CHARLIE_UID, "Carlos Dias")));

  // posicoesRankingAlcancadas allows 1..3 up to 3 items and rejects > 3 or invalid entries
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      melhorPosicaoRanking: 1,
      posicoesRankingAlcancadas: [1, 3],
      updatedAt: new Date(Date.now() - 200),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      posicoesRankingAlcancadas: [1, 2, 3, 4],
      updatedAt: new Date(Date.now() - 100),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      posicoesRankingAlcancadas: [4],
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // Establish accepted friendship and chat room between Alice and Bob
  const chatId = buildChatId(ALICE_UID, BOB_UID);
  const t0 = new Date(Date.now() - 3000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const adminDb = ctx.firestore();
    await adminDb.collection("users").doc(ALICE_UID).collection("friends").doc(BOB_UID).set({
      friendUid: BOB_UID,
      friendName: "Bruno Costa",
      friendFotoBase64: "",
      status: "accepted",
      lastMessage: "",
      lastMessageTimestampMillis: 0,
      unreadCount: 0,
      createdAt: t0,
      updatedAt: t0,
    });
    await adminDb.collection("users").doc(BOB_UID).collection("friends").doc(ALICE_UID).set({
      friendUid: ALICE_UID,
      friendName: "Alice Silva",
      friendFotoBase64: "",
      status: "accepted",
      lastMessage: "",
      lastMessageTimestampMillis: 0,
      unreadCount: 0,
      createdAt: t0,
      updatedAt: t0,
    });
    await adminDb.collection("chats").doc(chatId).set({
      participantUids: [ALICE_UID, BOB_UID],
      createdAt: t0,
      updatedAt: t0,
    });
  });

  // Send two messages from Alice
  const ts1 = Date.now() - 2000;
  const ts2 = Date.now() - 1500;
  const t1 = new Date(ts1);
  const t2 = new Date(ts2);
  await assertSucceeds(
    aliceDb.collection("chats").doc(chatId).collection("messages").doc("msg_1").set({
      senderUid: ALICE_UID,
      recipientUid: BOB_UID,
      text: "Primeira mensagem",
      timestampMillis: ts1,
      createdAt: t1,
    })
  );
  const sendBatch = aliceDb.batch();
  sendBatch.set(aliceDb.collection("chats").doc(chatId).collection("messages").doc("msg_2"), {
    senderUid: ALICE_UID,
    recipientUid: BOB_UID,
    text: "Segunda mensagem",
    timestampMillis: ts2,
    createdAt: t2,
  });
  sendBatch.update(aliceDb.collection("users").doc(ALICE_UID).collection("friends").doc(BOB_UID), {
    lastMessage: "Segunda mensagem",
    lastMessageTimestampMillis: ts2,
    unreadCount: 0,
    updatedAt: t2,
  });
  sendBatch.update(aliceDb.collection("users").doc(BOB_UID).collection("friends").doc(ALICE_UID), {
    lastMessage: "Segunda mensagem",
    lastMessageTimestampMillis: ts2,
    unreadCount: 1,
    updatedAt: t2,
  });
  await assertSucceeds(sendBatch.commit());

  // Recipient (Bob) and outsider (Charlie) CANNOT edit or delete Alice's message
  await assertFails(
    bobDb.collection("chats").doc(chatId).collection("messages").doc("msg_2").update({
      text: "Adulterada",
      edited: true,
      editedAt: new Date(Date.now() - 500),
      editedAtMillis: Date.now() - 500,
    })
  );
  await assertFails(bobDb.collection("chats").doc(chatId).collection("messages").doc("msg_2").delete());
  await assertFails(charlieDb.collection("chats").doc(chatId).collection("messages").doc("msg_2").delete());

  // Sender (Alice) CANNOT tamper with immutable senderUid or timestampMillis during edit
  await assertFails(
    aliceDb.collection("chats").doc(chatId).collection("messages").doc("msg_2").update({
      text: "Editada",
      edited: true,
      editedAt: new Date(Date.now() - 500),
      editedAtMillis: Date.now() - 500,
      timestampMillis: Date.now() - 500,
    })
  );

  // Sender (Alice) CAN edit own latest message and update friend previews in batch
  const editTime = new Date(Date.now() - 400);
  const editBatch = aliceDb.batch();
  editBatch.update(aliceDb.collection("chats").doc(chatId).collection("messages").doc("msg_2"), {
    text: "Segunda mensagem editada",
    edited: true,
    editedAt: editTime,
    editedAtMillis: Date.now() - 400,
  });
  editBatch.update(aliceDb.collection("users").doc(ALICE_UID).collection("friends").doc(BOB_UID), {
    lastMessage: "Segunda mensagem editada",
    updatedAt: editTime,
  });
  editBatch.update(aliceDb.collection("users").doc(BOB_UID).collection("friends").doc(ALICE_UID), {
    lastMessage: "Segunda mensagem editada",
    updatedAt: editTime,
  });
  await assertSucceeds(editBatch.commit());

  // Sender cannot tamper with Bob's unreadCount while updating lastMessage on edit
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("friends").doc(ALICE_UID).update({
      lastMessage: "Tamper",
      unreadCount: 99,
      updatedAt: new Date(Date.now() - 300),
    })
  );

  // Sender (Alice) CAN delete own latest message and roll back lastMessage preview in batch
  const delTime = new Date(Date.now() - 200);
  const delBatch = aliceDb.batch();
  delBatch.delete(aliceDb.collection("chats").doc(chatId).collection("messages").doc("msg_2"));
  delBatch.update(aliceDb.collection("users").doc(ALICE_UID).collection("friends").doc(BOB_UID), {
    lastMessage: "Primeira mensagem",
    lastMessageTimestampMillis: ts1,
    updatedAt: delTime,
  });
  delBatch.update(aliceDb.collection("users").doc(BOB_UID).collection("friends").doc(ALICE_UID), {
    lastMessage: "Primeira mensagem",
    lastMessageTimestampMillis: ts1,
    updatedAt: delTime,
  });
  await assertSucceeds(delBatch.commit());

  const remainingSnap = await assertSucceeds(bobDb.collection("chats").doc(chatId).collection("messages").get());
  assert.equal(remainingSnap.docs.length, 1);
  assert.equal(remainingSnap.docs[0].id, "msg_1");

  // Time limits: 11-minute-old message CANNOT be edited (> 10m) but CAN still be deleted (<= 24h),
  // whereas 25-hour-old message CANNOT be deleted (> 24h).
  const elevenMinutesAgo = new Date(Date.now() - 11 * 60 * 1000);
  const twentyFiveHoursAgo = new Date(Date.now() - 25 * 60 * 60 * 1000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const adminDb = ctx.firestore();
    await adminDb.collection("chats").doc(chatId).collection("messages").doc("msg_old_11m").set({
      senderUid: ALICE_UID,
      recipientUid: BOB_UID,
      text: "Mensagem com 11 minutos",
      timestampMillis: elevenMinutesAgo.getTime(),
      createdAt: elevenMinutesAgo,
    });
    await adminDb.collection("chats").doc(chatId).collection("messages").doc("msg_old_25h").set({
      senderUid: ALICE_UID,
      recipientUid: BOB_UID,
      text: "Mensagem com 25 horas",
      timestampMillis: twentyFiveHoursAgo.getTime(),
      createdAt: twentyFiveHoursAgo,
    });
  });

  await assertFails(
    aliceDb.collection("chats").doc(chatId).collection("messages").doc("msg_old_11m").update({
      text: "Tentativa tardia",
      edited: true,
      editedAt: new Date(Date.now() - 50),
      editedAtMillis: Date.now() - 50,
    })
  );
  await assertSucceeds(
    aliceDb.collection("chats").doc(chatId).collection("messages").doc("msg_old_11m").delete()
  );
  await assertFails(
    aliceDb.collection("chats").doc(chatId).collection("messages").doc("msg_old_25h").delete()
  );
});

test("Location timezone and notification daytime window fields validate strictly", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validNewUserPayload(ALICE_UID)));

  // Valid synced timezone and daytime reminder hour (18:30)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      zonaHoraria: "Europe/Lisbon",
      localizacaoTexto: "Lisboa, Portugal",
      notifHora: 18,
      notifMinuto: 30,
      updatedAt: new Date(Date.now() - 50),
    })
  );

  // Nighttime hour (03:00 AM) must be rejected by rules
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      notifHora: 3,
      notifMinuto: 0,
      updatedAt: new Date(Date.now() - 50),
    })
  );
});

test("Admin security boundaries: blocks non-admin privilege escalation, enforces chat lock & ban, allows admin moderation and audit logs", async () => {
  const OWNER_ADMIN_UID = "owner_admin_001";
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ownerAdminDb = testEnv.authenticatedContext(OWNER_ADMIN_UID, {
    email: "rcf.311010@gmail.com",
    email_verified: true,
  }).firestore();

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validNewUserPayload(ALICE_UID, "Alice Silva")));
  await assertSucceeds(bobDb.collection("users").doc(BOB_UID).set(validNewUserPayload(BOB_UID, "Bruno Costa")));

  // 1. Non-admin cannot self-promote, write /admins, /system/config, /admin_logs, or /system/config/broadcasts
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      role: "admin",
      isAdmin: true,
      updatedAt: new Date(Date.now() - 100),
    })
  );
  await assertFails(
    aliceDb.collection("admins").doc(ALICE_UID).set({
      uid: ALICE_UID,
      email: "alice@example.com",
      nome: "Alice",
      addedByUid: ALICE_UID,
      createdAt: new Date(Date.now() - 100),
      updatedAt: new Date(Date.now() - 100),
    })
  );
  await assertFails(
    aliceDb.collection("system").doc("config").set({
      chatsBloqueados: true,
      chatsBloqueioMotivo: "Hack",
      avisoDestaqueAtivo: false,
      modoManutencao: false,
      updatedByUid: ALICE_UID,
      updatedAt: new Date(Date.now() - 100),
    })
  );
  await assertFails(
    aliceDb.collection("admin_logs").doc("log_hack").set({
      adminUid: ALICE_UID,
      adminName: "Alice",
      actionType: "HACK",
      targetSummary: "All",
      details: "Test",
      timestampMillis: Date.now() - 100,
      createdAt: new Date(Date.now() - 100),
    })
  );

  // 2. Bootstrap admin can create /admins/{BOB_UID} and promote Bob in /users/{BOB_UID}
  const now = new Date(Date.now() - 500);
  await assertSucceeds(
    ownerAdminDb.collection("admins").doc(OWNER_ADMIN_UID).set({
      uid: OWNER_ADMIN_UID,
      email: "rcf.311010@gmail.com",
      nome: "Admin Principal",
      addedByUid: OWNER_ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    ownerAdminDb.collection("admins").doc(BOB_UID).set({
      uid: BOB_UID,
      email: "bob@example.com",
      nome: "Bruno Costa",
      addedByUid: OWNER_ADMIN_UID,
      addedByEmail: "rcf.311010@gmail.com",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    ownerAdminDb.collection("users").doc(BOB_UID).update({
      role: "admin",
      isAdmin: true,
      updatedAt: now,
    })
  );

  // 3. Promoted admin (Bob) can lock chats, send global broadcast, write immutable audit log, and ban Alice
  await assertSucceeds(
    bobDb.collection("system").doc("config").set({
      chatsBloqueados: true,
      chatsBloqueioMotivo: "Manutenção de chat",
      avisoDestaqueAtivo: true,
      avisoDestaqueTitulo: "Desafio de Barra",
      avisoDestaqueTexto: "100 elevações esta semana.",
      modoManutencao: false,
      manutencaoMensagem: "",
      updatedByUid: BOB_UID,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    bobDb.collection("system").doc("config").collection("broadcasts").doc("bcast_01").set({
      title: "Aviso Geral",
      message: "Parque renovado!",
      senderUid: BOB_UID,
      senderName: "Bruno Costa",
      timestampMillis: Date.now() - 400,
      createdAt: now,
    })
  );
  await assertSucceeds(
    bobDb.collection("admin_logs").doc("log_01").set({
      adminUid: BOB_UID,
      adminName: "Bruno Costa",
      actionType: "LOCK_CHATS",
      targetSummary: "Global",
      details: "Chats bloqueados",
      timestampMillis: Date.now() - 350,
      createdAt: now,
    })
  );
  // Audit logs are append-only: update/delete must fail even for admin
  await assertFails(
    bobDb.collection("admin_logs").doc("log_01").delete()
  );

  // 4. When chats are locked, direct message creation fails; when unlocked, succeeds; admin can moderate/delete message
  const chatId = buildChatId(ALICE_UID, BOB_UID);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const adminDb = ctx.firestore();
    await adminDb.collection("users").doc(ALICE_UID).collection("friends").doc(BOB_UID).set({
      friendUid: BOB_UID,
      friendName: "Bruno Costa",
      friendFotoBase64: "",
      status: "accepted",
      lastMessage: "",
      lastMessageTimestampMillis: 0,
      unreadCount: 0,
      createdAt: now,
      updatedAt: now,
    });
    await adminDb.collection("users").doc(BOB_UID).collection("friends").doc(ALICE_UID).set({
      friendUid: ALICE_UID,
      friendName: "Alice Silva",
      friendFotoBase64: "",
      status: "accepted",
      lastMessage: "",
      lastMessageTimestampMillis: 0,
      unreadCount: 0,
      createdAt: now,
      updatedAt: now,
    });
    await adminDb.collection("chats").doc(chatId).set({
      participantUids: [ALICE_UID, BOB_UID],
      createdAt: now,
      updatedAt: now,
    });
  });

  await assertFails(
    aliceDb.collection("chats").doc(chatId).collection("messages").doc("m_locked").set({
      senderUid: ALICE_UID,
      recipientUid: BOB_UID,
      text: "Mensagem bloqueada",
      timestampMillis: Date.now() - 200,
      createdAt: now,
    })
  );

  await assertSucceeds(
    bobDb.collection("system").doc("config").update({
      chatsBloqueados: false,
      chatsBloqueioMotivo: "",
      updatedByUid: BOB_UID,
      updatedAt: new Date(Date.now() - 100),
    })
  );

  await assertSucceeds(
    aliceDb.collection("chats").doc(chatId).collection("messages").doc("m_ok").set({
      senderUid: ALICE_UID,
      recipientUid: BOB_UID,
      text: "Mensagem de teste",
      timestampMillis: Date.now() - 90,
      createdAt: new Date(Date.now() - 90),
    })
  );

  // Admin can delete any message for moderation (even across unrelated chat)
  await assertSucceeds(
    ownerAdminDb.collection("chats").doc(chatId).collection("messages").doc("m_ok").delete()
  );

  // 5. Admin bans Alice -> Alice cannot update her own profile once banned
  await assertSucceeds(
    bobDb.collection("users").doc(ALICE_UID).update({
      banido: true,
      banMotivo: "Violação das regras",
      banAtMillis: Date.now() - 50,
      updatedAt: new Date(Date.now() - 50),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      nome: "Tentativa",
      updatedAt: new Date(Date.now() - 20),
    })
  );
});

test("Analytics & Reports isolation: blocks non-admin reads/lists, allows own session telemetry writes, grants full read/write to admins", async () => {
  const OWNER_ADMIN_UID = "owner_admin_reports";
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv.authenticatedContext(OWNER_ADMIN_UID, {
    email: "rcf.311010@gmail.com",
    email_verified: true,
  }).firestore();

  const now = new Date(Date.now() - 1000);
  const sessionId = "sess_alice_001";
  await assertSucceeds(
    aliceDb.collection("analytics_sessions").doc(sessionId).set({
      sessionId,
      uid: ALICE_UID,
      dateKey: "2026-12-03",
      monthKey: "2026-12",
      yearKey: "2026",
      periodOfDay: "TARDE",
      appOpenMinutes: 12,
      workoutMinutes: 15,
      workoutsCompleted: 1,
      startedAtMillis: Date.now() - 60000,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Regular athletes cannot read or list analytics_sessions (even their own or others')
  await assertFails(aliceDb.collection("analytics_sessions").doc(sessionId).get());
  await assertFails(aliceDb.collection("analytics_sessions").get());
  await assertFails(bobDb.collection("analytics_sessions").get());

  // Bob cannot spoof Alice's session telemetry
  await assertFails(
    bobDb.collection("analytics_sessions").doc("sess_spoof").set({
      sessionId: "sess_spoof",
      uid: ALICE_UID,
      dateKey: "2026-12-03",
      monthKey: "2026-12",
      yearKey: "2026",
      periodOfDay: "MANHA",
      appOpenMinutes: 5,
      workoutMinutes: 0,
      workoutsCompleted: 0,
      startedAtMillis: Date.now() - 50000,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Alice can update her own open-app telemetry duration without changing uid or createdAt
  await assertSucceeds(
    aliceDb.collection("analytics_sessions").doc(sessionId).update({
      appOpenMinutes: 20,
      workoutMinutes: 30,
      workoutsCompleted: 2,
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Invalid periodOfDay rejected
  await assertFails(
    aliceDb.collection("analytics_sessions").doc(sessionId).update({
      periodOfDay: "INVALID",
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // Non-admins cannot read, list, or write reports_summaries
  await assertFails(aliceDb.collection("reports_summaries").get());
  await assertFails(
    aliceDb.collection("reports_summaries").doc("rep_daily_2026_12_03").set({
      summaryId: "rep_daily_2026_12_03",
      granularity: "DAILY",
      periodKey: "2026-12-03",
      totalEntries: 1,
      activeUsersCount: 1,
      totalAppOpenMinutes: 20,
      totalWorkoutMinutes: 30,
      peakPeriodOfDay: "TARDE",
      generatedByUid: ALICE_UID,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Admin can list analytics_sessions and write/read reports_summaries
  const analyticsSnap = await assertSucceeds(adminDb.collection("analytics_sessions").get());
  assert.equal(analyticsSnap.docs.length, 1);

  await assertSucceeds(
    adminDb.collection("reports_summaries").doc("rep_daily_2026_12_03").set({
      summaryId: "rep_daily_2026_12_03",
      granularity: "DAILY",
      periodKey: "2026-12-03",
      totalEntries: 1,
      activeUsersCount: 1,
      totalAppOpenMinutes: 20,
      totalWorkoutMinutes: 30,
      peakPeriodOfDay: "TARDE",
      generatedByUid: OWNER_ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    })
  );
  const reportDoc = await assertSucceeds(
    adminDb.collection("reports_summaries").doc("rep_daily_2026_12_03").get()
  );
  assert.equal(reportDoc.data().totalWorkoutMinutes, 30);

  // FIM_DE_TARDE period is accepted on analytics_sessions
  const ftSessionId = "sess_alice_ft_002";
  await assertSucceeds(
    aliceDb.collection("analytics_sessions").doc(ftSessionId).set({
      sessionId: ftSessionId,
      uid: ALICE_UID,
      dateKey: "2026-12-03",
      monthKey: "2026-12",
      yearKey: "2026",
      periodOfDay: "FIM_DE_TARDE",
      appOpenMinutes: 10,
      workoutMinutes: 12,
      workoutsCompleted: 1,
      startedAtMillis: Date.now() - 30000,
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Roles (ADM/Professor/Aluno) & Denuncias security: Professor blocked from admin data; users submit OPEN denuncias, only ADM lists & moderates", async () => {
  const OWNER_ADMIN_UID = "owner_admin_roles";
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ownerAdminDb = testEnv.authenticatedContext(OWNER_ADMIN_UID, {
    email: "rcf.311010@gmail.com",
    email_verified: true,
  }).firestore();

  const now = new Date(Date.now() - 1000);
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validNewUserPayload(ALICE_UID, "Alice Silva")));
  await assertSucceeds(bobDb.collection("users").doc(BOB_UID).set(validNewUserPayload(BOB_UID, "Prof Bruno")));

  // Non-admin cannot promote themselves to professor or admin
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).update({
      role: "professor",
      updatedAt: now,
    })
  );

  // Admin assigns Professor role to Bob (with isAdmin: false)
  await assertSucceeds(
    ownerAdminDb.collection("users").doc(BOB_UID).update({
      role: "professor",
      isAdmin: false,
      updatedAt: now,
    })
  );

  // Professor Bob is strictly blocked from admin collections and reports
  await assertFails(bobDb.collection("admins").get());
  await assertFails(bobDb.collection("admin_logs").get());
  await assertFails(bobDb.collection("analytics_sessions").get());
  await assertFails(bobDb.collection("reports_summaries").get());
  await assertFails(bobDb.collection("denuncias").get());

  // Alice submits a BUG denuncia
  const bugId = "den_bug_001";
  await assertSucceeds(
    aliceDb.collection("denuncias").doc(bugId).set({
      denunciaId: bugId,
      type: "BUG",
      status: "OPEN",
      reporterUid: ALICE_UID,
      reporterName: "Alice Silva",
      targetUid: "",
      targetName: "",
      title: "Cronómetro congela em pausa",
      description: "Ao pausar durante 2 minutos o cronómetro não retoma.",
      adminNotes: "",
      reviewedByUid: "",
      createdAtMillis: Date.now() - 500,
      updatedAtMillis: Date.now() - 500,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Alice submits a USER denuncia targeting Bob
  const userDenId = "den_user_001";
  await assertSucceeds(
    aliceDb.collection("denuncias").doc(userDenId).set({
      denunciaId: userDenId,
      type: "USER",
      status: "OPEN",
      reporterUid: ALICE_UID,
      reporterName: "Alice Silva",
      targetUid: BOB_UID,
      targetName: "Prof Bruno",
      title: "Comportamento impróprio",
      description: "Mensagens repetidas fora do contexto desportivo.",
      adminNotes: "",
      reviewedByUid: "",
      createdAtMillis: Date.now() - 400,
      updatedAtMillis: Date.now() - 400,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Self-report of USER type is rejected, and RESOLVED status on create is rejected
  await assertFails(
    aliceDb.collection("denuncias").doc("den_bad_self").set({
      denunciaId: "den_bad_self",
      type: "USER",
      status: "OPEN",
      reporterUid: ALICE_UID,
      reporterName: "Alice Silva",
      targetUid: ALICE_UID,
      targetName: "Alice Silva",
      title: "Self",
      description: "Self report",
      adminNotes: "",
      reviewedByUid: "",
      createdAtMillis: Date.now() - 300,
      updatedAtMillis: Date.now() - 300,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    aliceDb.collection("denuncias").doc("den_bad_status").set({
      denunciaId: "den_bad_status",
      type: "BUG",
      status: "RESOLVED",
      reporterUid: ALICE_UID,
      reporterName: "Alice Silva",
      targetUid: "",
      targetName: "",
      title: "Bad status",
      description: "Cannot create resolved",
      adminNotes: "",
      reviewedByUid: "",
      createdAtMillis: Date.now() - 300,
      updatedAtMillis: Date.now() - 300,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Alice can read her own denuncia, cannot list all or update status; Bob cannot read Alice's denuncia
  await assertSucceeds(aliceDb.collection("denuncias").doc(bugId).get());
  await assertFails(aliceDb.collection("denuncias").get());
  await assertFails(bobDb.collection("denuncias").doc(bugId).get());
  await assertFails(
    aliceDb.collection("denuncias").doc(bugId).update({
      status: "RESOLVED",
      adminNotes: "Tentativa",
      reviewedByUid: ALICE_UID,
      updatedAtMillis: Date.now(),
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // Admin can list, get, moderate status + notes, and delete
  const denList = await assertSucceeds(ownerAdminDb.collection("denuncias").get());
  assert.equal(denList.docs.length, 2);
  await assertSucceeds(
    ownerAdminDb.collection("denuncias").doc(bugId).update({
      status: "RESOLVED",
      adminNotes: "Corrigido no cronómetro v2.",
      reviewedByUid: OWNER_ADMIN_UID,
      updatedAtMillis: Date.now() - 50,
      updatedAt: new Date(Date.now() - 50),
    })
  );
});

test("School allowlist (/authorized_accounts) and Mini-Ficha onboarding fields security", async () => {
  const OWNER_ADMIN_UID = "owner_admin_auth";
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ownerAdminDb = testEnv.authenticatedContext(OWNER_ADMIN_UID, {
    email: "rcf.311010@gmail.com",
    email_verified: true,
  }).firestore();

  const emailKey = "a".repeat(64);
  const now = new Date(Date.now() - 1000);
  const validAuthDoc = {
    emailKey,
    email: "aluna.escola@caliform.pt",
    presetRole: "user",
    active: true,
    addedByUid: OWNER_ADMIN_UID,
    addedByEmail: "rcf.311010@gmail.com",
    createdAtMillis: Date.now() - 1000,
    updatedAtMillis: Date.now() - 1000,
    createdAt: now,
    updatedAt: now,
  };

  // Non-admin cannot create, list, or delete allowlist entries
  await assertFails(aliceDb.collection("authorized_accounts").doc(emailKey).set(validAuthDoc));
  await assertFails(aliceDb.collection("authorized_accounts").get());

  // Admin can create, list, update status, and delete
  await assertSucceeds(ownerAdminDb.collection("authorized_accounts").doc(emailKey).set(validAuthDoc));
  const listed = await assertSucceeds(ownerAdminDb.collection("authorized_accounts").get());
  assert.equal(listed.docs.length, 1);

  // Signed-in user can get by exact SHA-256 key only (cannot list all school emails)
  await assertSucceeds(aliceDb.collection("authorized_accounts").doc(emailKey).get());
  await assertFails(aliceDb.collection("authorized_accounts").get());

  // Alice creates user doc with miniFichaConcluida = false and submits valid Mini-Ficha update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      ...validNewUserPayload(ALICE_UID, "Nova Aluna"),
      miniFichaConcluida: false,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      primeiroNome: "Joana",
      ultimoNome: "Silva",
      nome: "Joana Silva",
      avatarInitial: "JS",
      genero: "Feminino",
      dataNascimento: "15/05/2008",
      idade: 18,
      nivelBase: "Intermédio",
      studentLevel: "Nível 1 • Aluno Intermédio",
      planoSemanal: "3t/s",
      miniFichaConcluida: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Invalid Mini-Ficha plan or gender is rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      planoSemanal: "99t/s",
      updatedAt: new Date(Date.now() - 200),
    })
  );
});


