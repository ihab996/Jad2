const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_jad_123";
const BOB_UID = "bob_jad_456";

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
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated user cannot read or write user profile or progress", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("languageProgress").get());
  await assertFails(unauthDb.collection("leaderboard").get());
});

test("Owner can create and update UserProfile with valid schema", async () => {
  const db = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = new Date(Date.now() - 2000);

  await assertSucceeds(
    db.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "أحمد",
      activeLanguage: "en",
      enrolledLanguages: ["en", "nl"],
      preferredTutor: "ihab",
      dailyGoalMinutes: 15,
      xp: 0,
      coins: 50,
      streakDays: 1,
      lastActiveDay: "2026-12-28",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Valid partial update
  await assertSucceeds(
    db.collection("users").doc(ALICE_UID).update({
      activeLanguage: "nl",
      preferredTutor: "weam",
      xp: 120,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject ghost field
  await assertFails(
    db.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp
  await assertFails(
    db.collection("users").doc(ALICE_UID).update({
      xp: 150,
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Owner can track A1-C2 languageProgress including future extensible language codes", async () => {
  const db = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = new Date(Date.now() - 2000);

  await assertSucceeds(
    db.collection("users").doc(ALICE_UID).collection("languageProgress").doc("en").set({
      languageCode: "en",
      currentLevel: "A1",
      xp: 40,
      completedLessonIds: ["en_a1_u1_l1"],
      completedUnitIds: [],
      passedQuizIds: [],
      skillScores: { vocabulary: 75, grammar: 60 },
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Extensible future language code (e.g. Italian 'it') works seamlessly without rule changes
  await assertSucceeds(
    db.collection("users").doc(ALICE_UID).collection("languageProgress").doc("it").set({
      languageCode: "it",
      currentLevel: "A1",
      xp: 0,
      completedLessonIds: [],
      completedUnitIds: [],
      passedQuizIds: [],
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Invalid CEFR level fails
  await assertFails(
    db.collection("users").doc(ALICE_UID).collection("languageProgress").doc("en").update({
      currentLevel: "Z9",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // List own progress succeeds
  await assertSucceeds(
    db.collection("users").doc(ALICE_UID).collection("languageProgress").get()
  );

  // Cross-user access denied
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("languageProgress").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
});

test("Owner can create AI tutor sessions and immutable messages for Ihab and Weam", async () => {
  const db = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = new Date(Date.now() - 2000);

  const sessionRef = db.collection("users").doc(ALICE_UID).collection("tutorSessions").doc("sess_1");
  await assertSucceeds(
    sessionRef.set({
      tutorId: "weam",
      languageCode: "fr",
      level: "A2",
      mode: "pronunciation",
      topicTitleAr: "تدريب النطق اليومي",
      lastMessagePreview: "Bonjour!",
      messageCount: 1,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  const msgRef = sessionRef.collection("messages").doc("msg_1");
  await assertSucceeds(
    msgRef.set({
      sender: "tutor",
      tutorId: "weam",
      text: "Bonjour! Essaie de dire: Je voudrais un café.",
      arabicExplanation: "تدرّب على نطق حرف r برفق في كلمة voudrais",
      pronunciationScore: 86,
      createdAt: ts,
    })
  );

  // Messages are immutable after creation
  await assertFails(msgRef.update({ text: "Tampered" }));

  // Reject invalid tutorId
  await assertFails(
    db.collection("users").doc(ALICE_UID).collection("tutorSessions").doc("sess_bad").set({
      tutorId: "unknown_bot",
      languageCode: "fr",
      level: "A1",
      mode: "tutor_chat",
      topicTitleAr: "اختبار",
      messageCount: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );
});

test("Leaderboard allows authenticated read and owner-only write; curriculumLanguages is read-only", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("leaderboard").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "أحمد",
      activeLanguage: "en",
      weeklyXp: 320,
      streakDays: 5,
      badgeCount: 3,
      updatedAt: ts,
    })
  );

  await assertSucceeds(bobDb.collection("leaderboard").get());
  await assertFails(bobDb.collection("leaderboard").doc(ALICE_UID).update({ weeklyXp: 99999, updatedAt: ts }));

  await assertSucceeds(aliceDb.collection("curriculumLanguages").get());
  await assertFails(
    aliceDb.collection("curriculumLanguages").doc("it").set({
      code: "it",
      nameAr: "الإيطالية",
      nativeName: "Italiano",
      flagEmoji: "🇮🇹",
      localeTag: "it-IT",
      enabled: true,
      sortOrder: 7,
    })
  );
});
