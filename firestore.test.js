const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_123";
const BOB_UID = "bob_uid_456";
const CREATOR_UID = "creator_uid_789";
const CREATOR_EMAIL = "hardstylemusic399@gmail.com";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users are blocked from all collections", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("users").doc(ALICE_UID).get());
  await assertFails(db.collection("rooms").where("visibility", "==", "PUBLIC").get());
  await assertFails(db.collection("chat").where("channel", "==", "GLOBAL").get());
  await assertFails(db.collection("leaderboard").where("visibility", "==", "PUBLIC").get());
});

test("User profile: owner CRUD works, cross-user & role escalation blocked", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "AliceShark",
      role: "JUGADOR",
      customTag: "Jugador",
      coins: 5000,
      gems: 80,
      level: 1,
      xp: 0,
      rankedMmr: 100,
      wins: 0,
      kills: 0,
      bossKills: 0,
      selectedSharkId: "normal",
      unlockedSharksCsv: "normal",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Partial update by owner succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "AlicePro",
      kills: 12,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Role escalation blocked for non-creator
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      role: "CREADOR",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cross-user read/write blocked
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ coins: 999999 }));

  // Immutable createdAt mutation blocked
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Future timestamp blocked
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Bob",
      role: "JUGADOR",
      coins: 0,
      gems: 0,
      level: 1,
      xp: 0,
      rankedMmr: 100,
      wins: 0,
      kills: 0,
      selectedSharkId: "normal",
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Creator email spoofing check: unverified email rejected, verified allowed CREADOR", async () => {
  const spoofDb = testEnv.authenticatedContext("spoof_uid", {
    email: CREATOR_EMAIL,
    email_verified: false,
  }).firestore();
  const creatorDb = testEnv.authenticatedContext(CREATOR_UID, {
    email: CREATOR_EMAIL,
    email_verified: true,
  }).firestore();
  const now = new Date(Date.now() - 3000);

  const base = {
    displayName: "SharkDev",
    role: "CREADOR",
    customTag: "Creador",
    coins: 250000,
    gems: 2500,
    level: 65,
    xp: 3200,
    rankedMmr: 2650,
    wins: 342,
    kills: 1248,
    selectedSharkId: "cyber",
    createdAt: now,
    updatedAt: now,
  };

  await assertFails(spoofDb.collection("users").doc("spoof_uid").set({ ...base, userId: "spoof_uid" }));
  await assertSucceeds(creatorDb.collection("users").doc(CREATOR_UID).set({ ...base, userId: CREATOR_UID }));

  // Second verified creator email (sunhnheawyu@gmail.com)
  const secondSpoofDb = testEnv.authenticatedContext("spoof_uid_2", {
    email: "sunhnheawyu@gmail.com",
    email_verified: false,
  }).firestore();
  const secondCreatorDb = testEnv.authenticatedContext("creator_uid_2", {
    email: "sunhnheawyu@gmail.com",
    email_verified: true,
  }).firestore();

  const fullProfile = {
    ...base,
    userId: "creator_uid_2",
    selectedSkinId: "default",
    selectedTrailId: "bubbles",
    selectedDecorId: "none",
    unlockedSharksCsv: "normal,cyber",
    sharkUpgradesCsv: "cyber:5:5:5",
    unlockedSkinsCsv: "default",
    unlockedTrailsCsv: "bubbles",
    unlockedDecorsCsv: "none",
    redeemedCodesCsv: "SHARK2026",
    streakDay: 3,
    lastStreakClaimAt: 1700000000000,
    bannerUnlocked: true,
  };

  await assertFails(secondSpoofDb.collection("users").doc("spoof_uid_2").set({ ...fullProfile, userId: "spoof_uid_2" }));
  await assertSucceeds(secondCreatorDb.collection("users").doc("creator_uid_2").set(fullProfile));
  await assertFails(
    testEnv.authenticatedContext(ALICE_UID).firestore().collection("users").doc("creator_uid_2").get()
  );
});

test("Online rooms & live players: filtered list allowed, unfiltered blocked, presence works", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 4000);

  await assertSucceeds(
    aliceDb.collection("rooms").doc("room_public_1").set({
      hostUid: ALICE_UID,
      hostName: "AliceShark",
      name: "Arena Tiburón Pro",
      region: "EU-Oeste",
      biomeId: "coral",
      mode: "MULTIPLAYER",
      maxPlayers: 16,
      currentPlayers: 1,
      visibility: "PUBLIC",
      roomCode: "",
      status: "WAITING",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Filtered query matches rule
  await assertSucceeds(aliceDb.collection("rooms").where("visibility", "==", "PUBLIC").get());
  await assertSucceeds(bobDb.collection("rooms").where("visibility", "==", "PUBLIC").get());

  // Unfiltered query must fail
  await assertFails(bobDb.collection("rooms").get());

  // Bob can update currentPlayers on public room
  await assertSucceeds(
    bobDb.collection("rooms").doc("room_public_1").update({
      currentPlayers: 2,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Bob cannot hijack room name
  await assertFails(
    bobDb.collection("rooms").doc("room_public_1").update({
      name: "Hacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Both players write their own live presence doc
  await assertSucceeds(
    aliceDb.collection("rooms").doc("room_public_1").collection("players").doc(ALICE_UID).set({
      playerUid: ALICE_UID,
      displayName: "AliceShark",
      role: "JUGADOR",
      customTag: "Jugador",
      sharkId: "white",
      roomVisibility: "PUBLIC",
      posX: 400,
      posY: 500,
      angleRad: 0.1,
      hp: 100,
      maxHp: 100,
      score: 50,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    bobDb.collection("rooms").doc("room_public_1").collection("players").doc(BOB_UID).set({
      playerUid: BOB_UID,
      displayName: "BobShark",
      role: "JUGADOR",
      customTag: "Jugador",
      sharkId: "tiger",
      roomVisibility: "PUBLIC",
      posX: 620,
      posY: 480,
      angleRad: -0.2,
      hp: 120,
      maxHp: 120,
      score: 80,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Reading filtered live players in room works
  await assertSucceeds(
    aliceDb.collection("rooms").doc("room_public_1").collection("players").where("roomVisibility", "==", "PUBLIC").get()
  );

  // Cross-player overwrite blocked
  await assertFails(
    bobDb.collection("rooms").doc("room_public_1").collection("players").doc(ALICE_UID).update({
      hp: 0,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Global chat: filtered read & immutable messages enforced, broadcast restricted to creator", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const creatorDb = testEnv.authenticatedContext(CREATOR_UID, {
    email: CREATOR_EMAIL,
    email_verified: true,
  }).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("chat").doc("msg_1").set({
      senderUid: ALICE_UID,
      senderName: "AliceShark",
      senderRole: "JUGADOR",
      customTag: "Jugador",
      channel: "GLOBAL",
      serverId: "eu_west",
      text: "Hola a todos!",
      broadcast: false,
      createdAt: now,
    })
  );

  // Regular player cannot broadcast or spoof CREADOR role
  await assertFails(
    aliceDb.collection("chat").doc("msg_bad").set({
      senderUid: ALICE_UID,
      senderName: "AliceShark",
      senderRole: "CREADOR",
      channel: "GLOBAL",
      serverId: "eu_west",
      text: "Fake broadcast",
      broadcast: true,
      createdAt: now,
    })
  );

  // Verified creator can broadcast
  await assertSucceeds(
    creatorDb.collection("chat").doc("msg_creator").set({
      senderUid: CREATOR_UID,
      senderName: "SharkDev",
      senderRole: "CREADOR",
      customTag: "Creador",
      channel: "GLOBAL",
      serverId: "eu_west",
      text: "¡Bienvenidos a Shark Online!",
      broadcast: true,
      createdAt: now,
    })
  );

  // Messages are immutable
  await assertFails(aliceDb.collection("chat").doc("msg_1").update({ text: "Edited" }));

  // Filtered global query works
  await assertSucceeds(aliceDb.collection("chat").where("channel", "==", "GLOBAL").get());
  await assertFails(aliceDb.collection("chat").get());
});

test("Leaderboard: public query succeeds, private writes isolated", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("leaderboard").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "AliceShark",
      role: "JUGADOR",
      customTag: "Jugador",
      level: 10,
      rankedMmr: 650,
      wins: 14,
      kills: 82,
      selectedSharkId: "white",
      region: "EU-Oeste",
      visibility: "PUBLIC",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(bobDb.collection("leaderboard").where("visibility", "==", "PUBLIC").get());
  await assertFails(bobDb.collection("leaderboard").doc(ALICE_UID).update({ rankedMmr: 0 }));
});

test("App update config: signed-in users can read, only verified creator can write", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const creatorDb = testEnv.authenticatedContext(CREATOR_UID, {
    email: CREATOR_EMAIL,
    email_verified: true,
  }).firestore();
  const now = new Date(Date.now() - 2000);

  await assertFails(
    aliceDb.collection("appConfig").doc("latest").set({
      versionCode: 2,
      versionName: "1.1",
      downloadUrl: "https://example.com/app.apk",
      notes: "Spoofed update",
      updatedAt: now,
    })
  );

  await assertSucceeds(
    creatorDb.collection("appConfig").doc("latest").set({
      versionCode: 2,
      versionName: "1.1",
      downloadUrl: "https://github.com/sharkonline/releases/latest",
      notes: "Nuevo banner GIF y racha de 7 días",
      updatedAt: now,
    })
  );

  await assertSucceeds(aliceDb.collection("appConfig").doc("latest").get());
  await assertFails(aliceDb.collection("appConfig").get());
});

test("Promo codes: creator creates/lists, signed-in players get & redeem +1 atomically", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const creatorDb = testEnv.authenticatedContext(CREATOR_UID, {
    email: CREATOR_EMAIL,
    email_verified: true,
  }).firestore();
  const now = new Date(Date.now() - 2000);

  const codeDoc = {
    code: "SHARK-8112",
    type: "COINS",
    value: 5000,
    sharkId: "",
    maxUses: 1000,
    usedCount: 0,
    durationLabel: "PERM",
    description: "Disfruta",
    createdBy: "SharkDev",
    createdAt: now,
    updatedAt: now,
  };

  // Player cannot create or list codes
  await assertFails(aliceDb.collection("promoCodes").doc("SHARK-8112").set(codeDoc));
  await assertFails(aliceDb.collection("promoCodes").get());

  // Creator creates and lists codes
  await assertSucceeds(creatorDb.collection("promoCodes").doc("SHARK-8112").set(codeDoc));
  await assertSucceeds(creatorDb.collection("promoCodes").get());

  // Signed-in player reads exact code and increments usedCount by +1
  await assertSucceeds(aliceDb.collection("promoCodes").doc("SHARK-8112").get());
  await assertSucceeds(
    aliceDb.collection("promoCodes").doc("SHARK-8112").update({
      usedCount: 1,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Player cannot alter value or jump usedCount by >1
  await assertFails(
    aliceDb.collection("promoCodes").doc("SHARK-8112").update({
      value: 999999,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    aliceDb.collection("promoCodes").doc("SHARK-8112").update({
      usedCount: 5,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});
