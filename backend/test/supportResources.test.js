const test = require("node:test");
const assert = require("node:assert/strict");
const { SupportResourceService } = require("../src/supportResources/SupportResourceService");
const { validateNearbyRequest } = require("../src/supportResources/SupportResourceController");

test("validation rejects invalid nearby requests", () => {
  assert.ok(validateNearbyRequest({ latitude: 100, longitude: 1, radiusMeters: 5000, categories: ["counselling"] }));
  assert.equal(validateNearbyRequest({ latitude: 1, longitude: 1, radiusMeters: 5000, categories: ["counselling"] }), null);
});

test("normalization removes duplicates and preserves optional contacts", async () => {
  const provider = { searchNearby: async () => [
    { id: "a", displayName: { text: "Student Counselling" }, primaryType: "psychologist", types: [], location: { latitude: 1, longitude: 2 }, nationalPhoneNumber: "+1", websiteUri: "https://example.org" },
    { id: "a", displayName: { text: "Duplicate" }, primaryType: "psychologist", types: [], location: { latitude: 1, longitude: 2 } }
  ] };
  const result = await new SupportResourceService(provider).discover({ latitude: 1, longitude: 2, radiusMeters: 5000, categories: ["counselling"] });
  assert.equal(result.resources.length, 1);
  assert.equal(result.resources[0].phoneNumber, "+1");
  assert.equal(result.resources[0].websiteUrl, "https://example.org");
});
