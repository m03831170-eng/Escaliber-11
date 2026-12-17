const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_student_1";
const BOB_UID = "bob_student_2";
const ADMIN_UID = "admin_user_1";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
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

function validUserPayload(uid, extra = {}) {
  const now = new Date(Date.now() - 1000);
  return {
    userId: uid,
    displayName: "Alice Learner",
    email: "alice@example.com",
    preferredLanguage: "ar",
    darkTheme: true,
    xp: 0,
    streakDays: 1,
    aiUsageDate: "2026-12-14",
    aiUsageCount: 0,
    dailyAiLimit: 25,
    role: "student",
    createdAt: now,
    updatedAt: now,
    ...extra,
  };
}

test("Unauthenticated requests are denied across all collections", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("users").get());
  await assertFails(unauth.collection("custom_lessons").where("published", "==", true).get());
});

test("User profile creation, self-update, and privilege escalation prevention", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();

  // Valid create
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID)));

  // Reject self-assigned admin role or inflated dailyAiLimit
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set(validUserPayload(BOB_UID, { role: "admin" }))
  );
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set(validUserPayload(BOB_UID, { dailyAiLimit: 500 }))
  );

  // Valid owner partial update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      preferredLanguage: "en",
      xp: 150,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject owner trying to escalate role or dailyAiLimit or overwrite createdAt
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      role: "admin",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      dailyAiLimit: 100,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 200),
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Cross-user read/list denial
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(aliceDb.collection("users").get());
});

test("Lesson progress, badges, certificates, and AI video scripts subcollections", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  // Progress create & update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("progress").doc("html_beg_1").set({
      lessonId: "html_beg_1",
      sectionId: "html",
      levelId: "beginner",
      completed: true,
      bookmarked: true,
      quizScore: 100,
      quizTotal: 3,
      savedCode: "<h1>Hello</h1>",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("progress").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("progress").get()
  );

  // Badge create
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("badges").doc("first_html").set({
      badgeId: "first_html",
      titleAr: "بداية HTML",
      titleEn: "HTML Starter",
      descriptionAr: "أكملت أول درس HTML",
      descriptionEn: "Completed your first HTML lesson",
      sectionId: "html",
      earnedAt: now,
    })
  );

  // Certificate create
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("certificates").doc("cert_html_beg").set({
      certId: "cert_html_beg",
      userId: ALICE_UID,
      recipientName: "Alice Learner",
      sectionId: "html",
      levelId: "beginner",
      titleAr: "شهادة إتمام HTML للمبتدئين",
      titleEn: "HTML Beginner Completion Certificate",
      verificationCode: "CF-HTML-9021",
      issuedAt: now,
    })
  );

  // AI Video script create & update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("ai_videos").doc("html_beg_1").set({
      lessonId: "html_beg_1",
      titleAr: "شرح الوسوم",
      titleEn: "Tags Explained",
      steps: [
        {
          narrationAr: "نبدأ بكتابة وسم العنوان",
          narrationEn: "We start by writing the heading tag",
          codeLine: "<h1>Welcome</h1>",
          terminalLine: "echo '<h1>Welcome</h1>' > index.html",
        },
      ],
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Admin security: spoofed unverified admin email is rejected; verified admin manages custom lessons and users", async () => {
  const spoofedAdminDb = testEnv.authenticatedContext("spoof_1", {
    email: "cavadocavado598@gmail.com",
    email_verified: false,
  }).firestore();

  const realAdminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "cavadocavado598@gmail.com",
    email_verified: true,
  }).firestore();

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 1000);

  const customLessonPayload = {
    lessonId: "custom_html_1",
    sectionId: "html",
    levelId: "beginner",
    titleAr: "درس إضافي",
    titleEn: "Bonus Lesson",
    summaryAr: "ملخص",
    summaryEn: "Summary",
    contentAr: "محتوى",
    contentEn: "Content",
    starterCode: "<p>Hi</p>",
    terminalCommand: "ls -la",
    terminalOutput: "index.html",
    published: true,
    authorUid: ADMIN_UID,
    createdAt: now,
    updatedAt: now,
  };

  // Spoofed unverified admin cannot create custom lesson or list users
  await assertFails(
    spoofedAdminDb.collection("custom_lessons").doc("custom_html_1").set({
      ...customLessonPayload,
      authorUid: "spoof_1",
    })
  );
  await assertFails(spoofedAdminDb.collection("users").get());

  // Real verified admin can create custom lesson and list users
  await assertSucceeds(
    realAdminDb.collection("custom_lessons").doc("custom_html_1").set(customLessonPayload)
  );
  await assertSucceeds(realAdminDb.collection("users").get());

  // Students can query published custom lessons, but cannot query unpublished or write
  await assertSucceeds(
    aliceDb.collection("custom_lessons").where("published", "==", true).get()
  );
  await assertFails(aliceDb.collection("custom_lessons").get());
  await assertFails(
    aliceDb.collection("custom_lessons").doc("hack").set({
      ...customLessonPayload,
      lessonId: "hack",
      authorUid: ALICE_UID,
    })
  );
});
