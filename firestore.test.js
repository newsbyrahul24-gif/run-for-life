const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_runner_1";
const BOB_UID = "bob_runner_2";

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

function makeValidProfile(uid, ts) {
  return {
    userId: uid,
    displayName: "ShadowRunner",
    bestEndlessScore: 0,
    bestEndlessDistance: 0,
    totalDeaths: 0,
    totalRuns: 0,
    highestUnlockedStage: 1,
    soundEnabled: true,
    createdAt: ts,
    updatedAt: ts,
  };
}

test("Unauthenticated user cannot read or write profile, runs, or stages", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const ts = new Date(Date.now() - 1000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(makeValidProfile(ALICE_UID, ts))
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("runs").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("stages").get()
  );
});

test("Owner can create and partially update PlayerProfile; invalid payloads rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(makeValidProfile(ALICE_UID, created))
  );

  // Partial update of mutable stats
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      bestEndlessScore: 1250,
      bestEndlessDistance: 340,
      totalDeaths: 4,
      totalRuns: 2,
      highestUnlockedStage: 3,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject out-of-bounds stage
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      highestUnlockedStage: 99,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      totalDeaths: 5,
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Cross-user isolation prevents Bob from reading or writing Alice profile, runs, or stages", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(makeValidProfile(ALICE_UID, ts))
  );

  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      totalDeaths: 999,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("runs").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("stages").get()
  );
});

test("EndlessRunRecord creation & list query succeed for owner; updates & @DocumentId id field fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("runs")
      .doc("run_1")
      .set({
        userId: ALICE_UID,
        score: 880,
        distanceMeters: 215,
        trapsCleared: 14,
        durationSeconds: 42,
        causeOfDeath: "Pop-Up Spikes",
        createdAt: ts,
      })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("runs")
      .orderBy("score", "desc")
      .limit(10)
      .get()
  );

  // Runs are immutable
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("runs")
      .doc("run_1")
      .update({ score: 99999 })
  );

  // Reject stray id field
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("runs")
      .doc("run_2")
      .set({
        id: "run_2",
        userId: ALICE_UID,
        score: 100,
        distanceMeters: 20,
        trapsCleared: 1,
        durationSeconds: 5,
        causeOfDeath: "Abyss",
        createdAt: ts,
      })
  );
});

test("StageProgress creation, partial update, and list query succeed for owner", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = new Date(Date.now() - 3000);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("stages")
      .doc("stage_1")
      .set({
        userId: ALICE_UID,
        stageNumber: 1,
        completed: false,
        deaths: 2,
        bestTimeMs: 0,
        createdAt: ts,
        updatedAt: ts,
      })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("stages")
      .doc("stage_1")
      .update({
        completed: true,
        deaths: 3,
        bestTimeMs: 11420,
        updatedAt: new Date(Date.now() - 1000),
      })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("stages").get()
  );

  // Reject mutating stageNumber
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("stages")
      .doc("stage_1")
      .update({
        stageNumber: 10,
        updatedAt: new Date(Date.now() - 500),
      })
  );
});
