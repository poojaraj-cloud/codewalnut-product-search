const catalog = db.getSiblingDB("catalog");
const products = catalog.getCollection("products");

const fixtures = [
  { _id: "FIX-001", name: "Alpha Drill", nameKey: "alpha drill", category: "TOOLS", priceCents: 10000, active: true },
  { _id: "FIX-002", name: "Alpha Drill", nameKey: "alpha drill", category: "TOOLS", priceCents: 12000, active: true },
  { _id: "FIX-003", name: "Alpha Driver", nameKey: "alpha driver", category: "TOOLS", priceCents: 9000, active: true },
  { _id: "FIX-004", name: "Alpha Hidden", nameKey: "alpha hidden", category: "TOOLS", priceCents: 5000, active: false },
  { _id: "FIX-005", name: "A+B Adapter", nameKey: "a+b adapter", category: "ELECTRONICS", priceCents: 7000, active: true },
  { _id: "FIX-006", name: "AB Adapter", nameKey: "ab adapter", category: "ELECTRONICS", priceCents: 6000, active: true },
  { _id: "FIX-007", name: "Alpha Notebook", nameKey: "alpha notebook", category: "OFFICE", priceCents: 1300, active: true }
];

const categories = ["TOOLS", "OFFICE", "ELECTRONICS"];
const batchSize = 1000;
const expectedFixtureIds = fixtures.map((fixture) => fixture._id);

function makeProduct(id, name, category, priceCents, active) {
  return {
    _id: id,
    name,
    nameKey: name.toLowerCase(),
    category,
    priceCents,
    active
  };
}

function upsertOperations(documents) {
  return documents.map((document) => ({
    replaceOne: {
      filter: { _id: document._id },
      replacement: document,
      upsert: true
    }
  }));
}

try {
  const ping = catalog.runCommand({ ping: 1 });
  if (ping.ok !== 1) {
    throw new Error("MongoDB ping failed for database 'catalog'.");
  }

  products.bulkWrite(upsertOperations(fixtures), { ordered: false });

  for (let i = 0; i < 50000; i += batchSize) {
    const batch = [];

    for (let j = i; j < i + batchSize; j++) {
      const serial = String(j).padStart(6, "0");
      const name = "Item " + serial;
      batch.push(makeProduct(
        "P" + serial,
        name,
        categories[j % 3],
        499 + (j % 500) * 25,
        j % 17 !== 0
      ));
    }

    products.bulkWrite(upsertOperations(batch), { ordered: false });
  }

  const fixtureCount = products.countDocuments({ _id: { $in: expectedFixtureIds } });
  const generatedCount = products.countDocuments({
    _id: { $gte: "P000000", $lte: "P049999" }
  });
  const seededCount = fixtureCount + generatedCount;
  const seededIds = {
    $or: [
      { _id: { $in: expectedFixtureIds } },
      { _id: { $gte: "P000000", $lte: "P049999" } }
    ]
  };
  const activeCount = products.countDocuments({
    ...seededIds,
    active: true
  });
  const inactiveCount = products.countDocuments({
    ...seededIds,
    active: false
  });

  const duplicateNameFixtureCount = products.aggregate([
    { $match: { _id: { $in: expectedFixtureIds } } },
    { $group: { _id: "$name", count: { $sum: 1 } } },
    { $match: { count: { $gt: 1 } } },
    { $group: { _id: null, count: { $sum: "$count" } } }
  ]).toArray();
  const duplicateNameCount = duplicateNameFixtureCount.length === 0
    ? 0
    : duplicateNameFixtureCount[0].count;
  const inactiveFixture = products.findOne({
    _id: "FIX-004",
    name: "Alpha Hidden",
    nameKey: "alpha hidden",
    category: "TOOLS",
    priceCents: 5000,
    active: false
  });

  print("Fixture count: " + fixtureCount);
  print("Generated record count: " + generatedCount);
  print("Total seeded record count: " + seededCount);
  print("Active seeded record count: " + activeCount);
  print("Inactive seeded record count: " + inactiveCount);
  print("Duplicate-name fixture record count: " + duplicateNameCount);
  print("Inactive FIX-004 exists with expected values: " + (inactiveFixture !== null));

  if (fixtureCount !== 7 || generatedCount !== 50000 || seededCount !== 50007
      || activeCount !== 47064 || inactiveCount !== 2943 || duplicateNameCount !== 2
      || inactiveFixture === null) {
    throw new Error("Seed verification failed; expected fixture/generated/total counts of 7/50000/50007.");
  }
} catch (error) {
  print("Seed failed: " + error.message);
  quit(1);
}
