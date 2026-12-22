const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(msAgo = 5000) {
  return new Date(Date.now() - msAgo);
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

test("Unauthenticated users are denied across all collections", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("users").doc(ALICE_UID).get());
  await assertFails(db.collection("users").doc(ALICE_UID).collection("notes").get());
  await assertFails(db.collection("users").doc(ALICE_UID).collection("tasks").get());
  await assertFails(
    db.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").set({
      title: "Hack",
      content: "Nope",
      notebook: "Study",
      pinned: false,
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
});

test("User profile: owner can create and update domain preferences; list and cross-user denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const t0 = pastDate(10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice Student",
      email: "alice@example.com",
      workspaceMode: "Engineering",
      selectedSubField: "Computer Science (CSE)",
      createdAt: t0,
      updatedAt: t0,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      workspaceMode: "Medical",
      selectedSubField: "MBBS (Medicine)",
      updatedAt: pastDate(1000),
    })
  );

  // Listing users collection is forbidden
  await assertFails(aliceDb.collection("users").get());
  // Bob cannot read or write Alice's profile
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      workspaceMode: "Law",
      updatedAt: pastDate(500),
    })
  );
  // Shadow field rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: pastDate(500),
    })
  );
  // Immutable createdAt cannot change
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: pastDate(100),
      updatedAt: pastDate(100),
    })
  );
});

test("Notes: valid create, pin toggle, list, and security rejection bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const t0 = pastDate(10000);
  const notesRef = aliceDb.collection("users").doc(ALICE_UID).collection("notes");

  await assertSucceeds(
    notesRef.doc("note_1").set({
      title: "Operating Systems Prep",
      content: "Process scheduling notes",
      notebook: "Engineering",
      pinned: false,
      createdAt: t0,
      updatedAt: t0,
    })
  );

  await assertSucceeds(
    notesRef.doc("note_1").update({
      pinned: true,
      updatedAt: pastDate(1000),
    })
  );

  await assertSucceeds(notesRef.get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("notes").get());
  // Reject future timestamp
  await assertFails(
    notesRef.doc("note_2").set({
      title: "Future Note",
      content: "Bad ts",
      notebook: "Study",
      pinned: false,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );
  // Reject @DocumentId `id` field inside body
  await assertFails(
    notesRef.doc("note_3").set({
      id: "note_3",
      title: "Bad ID",
      content: "Has id key",
      notebook: "Study",
      pinned: false,
      createdAt: t0,
      updatedAt: t0,
    })
  );
  // Cross-user delete denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").delete());
  await assertSucceeds(notesRef.doc("note_1").delete());
});

test("Tasks, Habits, Favorites, Assignments, Attendance, and Internships enforce schema & ownership", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const t0 = pastDate(10000);
  const aliceRoot = aliceDb.collection("users").doc(ALICE_UID);

  // Tasks
  await assertSucceeds(
    aliceRoot.collection("tasks").doc("task_1").set({
      title: "Revise Anatomy",
      description: "Upper limb review",
      deadline: "Tomorrow",
      priority: "High",
      category: "Medical",
      completed: false,
      workspaceMode: "Medical",
      createdAt: t0,
      updatedAt: t0,
    })
  );
  await assertFails(
    aliceRoot.collection("tasks").doc("task_bad").set({
      title: "Bad priority",
      description: "",
      deadline: "Today",
      priority: "Urgent",
      category: "Medical",
      completed: false,
      workspaceMode: "Medical",
      createdAt: t0,
      updatedAt: t0,
    })
  );
  await assertSucceeds(
    aliceRoot.collection("tasks").doc("task_1").update({
      completed: true,
      updatedAt: pastDate(1000),
    })
  );

  // Habits
  await assertSucceeds(
    aliceRoot.collection("habits").doc("habit_1").set({
      name: "1 Hour Study",
      completedDatesStr: "",
      streak: 3,
      createdAt: t0,
      updatedAt: t0,
    })
  );
  await assertFails(
    aliceRoot.collection("habits").doc("habit_bad").set({
      name: "Negative streak",
      completedDatesStr: "",
      streak: -1,
      createdAt: t0,
      updatedAt: t0,
    })
  );

  // Favorites
  await assertSucceeds(
    aliceRoot.collection("favorites").doc("fav_github").set({
      url: "https://github.com",
      title: "GitHub",
      category: "Coding",
      createdAt: t0,
      updatedAt: t0,
    })
  );

  // Assignments
  await assertSucceeds(
    aliceRoot.collection("assignments").doc("asgn_1").set({
      title: "Lab Report 1",
      subject: "Physics",
      deadline: "2026-12-30",
      completed: false,
      createdAt: t0,
      updatedAt: t0,
    })
  );

  // Attendance
  await assertSucceeds(
    aliceRoot.collection("attendance").doc("att_1").set({
      subject: "Operating Systems",
      attended: 10,
      total: 12,
      createdAt: t0,
      updatedAt: t0,
    })
  );
  // attended > total rejected
  await assertFails(
    aliceRoot.collection("attendance").doc("att_bad").set({
      subject: "Bad Record",
      attended: 15,
      total: 10,
      createdAt: t0,
      updatedAt: t0,
    })
  );

  // Internships
  await assertSucceeds(
    aliceRoot.collection("internships").doc("app_1").set({
      company: "Acme Corp",
      role: "Engineering Intern",
      status: "Applied",
      notes: "Submitted online",
      appliedDate: "2026-12-21",
      createdAt: t0,
      updatedAt: t0,
    })
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("internships").get()
  );
  await assertFails(
    aliceRoot.collection("internships").doc("app_bad").set({
      company: "Acme Corp",
      role: "Intern",
      status: "Ghosted",
      notes: "",
      appliedDate: "2026-12-21",
      createdAt: t0,
      updatedAt: t0,
    })
  );
});
