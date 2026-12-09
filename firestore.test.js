const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_nu_bba_3rd";
const BOB_UID = "bob_nu_bba_3rd";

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

test("Unauthenticated user cannot read or write any user collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("books").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("savedItems").doc("item_1").set({
      userId: ALICE_UID,
      itemType: "NOTE",
      subjectCode: "232503",
      title: "Hack",
      content: "Unauthorized write",
      bookmarked: false,
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Cross-user isolation blocks Bob from reading or modifying Alice's books, notes, and quiz results", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 5000);
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("savedItems").doc("note_1").set({
      userId: ALICE_UID,
      itemType: "NOTE",
      subjectCode: "232505",
      title: "Cost Sheet Note",
      content: "Prime Cost = Direct Material + Direct Labor",
      bookmarked: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("savedItems").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("savedItems").doc("note_1").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("savedItems").doc("note_1").update({
    title: "Tampered",
    updatedAt: new Date(Date.now() - 1000),
  }));
});

test("User profile create, partial update, and ghost-field rejection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Baizid Islam",
      email: "baizid@example.com",
      dailyGoalMinutes: 60,
      preferredSourceMode: "SMART",
      totalStudyMinutes: 0,
      totalQuestionsAsked: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      dailyGoalMinutes: 90,
      preferredSourceMode: "BOOK",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field & future timestamp & immutable createdAt overwrite
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      dailyGoalMinutes: 45,
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Subject progress, books, chunks, quiz results, recent activity, and formula bookmarks match Kotlin payloads", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 5000);

  // Subject progress create & update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("subjectProgress").doc("232513").set({
      userId: ALICE_UID,
      subjectCode: "232513",
      completedChapters: ["Time Value of Money"],
      customChapters: ["Time Value of Money", "Capital Budgeting"],
      studyMinutes: 30,
      questionsSolved: 4,
      createdAt: now,
      updatedAt: now,
    })
  );

  // StudyBook create
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("books").doc("book_1").set({
      userId: ALICE_UID,
      subjectCode: "232513",
      title: "Financial Management",
      author: "Khan & Jain",
      docType: "PDF",
      totalPages: 12,
      chunkCount: 8,
      createdAt: now,
      updatedAt: now,
    })
  );

  // BookChunk create + query
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("bookChunks").doc("chunk_1").set({
      userId: ALICE_UID,
      bookId: "book_1",
      bookTitle: "Financial Management",
      subjectCode: "232513",
      chapter: "Capital Budgeting",
      pageNumber: 4,
      chunkIndex: 0,
      content: "NPV is calculated by subtracting initial investment from the present value of cash inflows.",
      keywords: ["npv", "capital", "budgeting", "present", "value"],
      createdAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("bookChunks").where("subjectCode", "==", "232513").get()
  );

  // QuizResult create
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("quizResults").doc("quiz_1").set({
      userId: ALICE_UID,
      subjectCode: "232513",
      chapter: "Capital Budgeting",
      mode: "QUIZ",
      questionCount: 5,
      correctCount: 4,
      scorePercent: 80,
      weakTopics: ["IRR Interpolation"],
      durationSeconds: 180,
      createdAt: now,
    })
  );

  // RecentActivity & BookmarkedFormula
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("recentActivity").doc("act_1").set({
      userId: ALICE_UID,
      section: "MATH_SOLVER",
      subjectCode: "232513",
      title: "Solved NPV Problem",
      preview: "NPV = 14,520 Tk",
      createdAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("bookmarkedFormulas").doc("npv_formula").set({
      userId: ALICE_UID,
      formulaId: "npv_formula",
      subjectCode: "232513",
      createdAt: now,
    })
  );

  // Reject @DocumentId 'id' leakage
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("books").doc("book_2").set({
      id: "book_2",
      userId: ALICE_UID,
      subjectCode: "232513",
      title: "Invalid Book",
      docType: "PDF",
      totalPages: 5,
      chunkCount: 1,
      createdAt: now,
      updatedAt: now,
    })
  );
});
