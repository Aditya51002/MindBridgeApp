const { SupportResourceProvider } = require("./SupportResourceProvider");

const FIELD_MASK = [
  "places.id",
  "places.displayName",
  "places.formattedAddress",
  "places.primaryType",
  "places.types",
  "places.location",
  "places.nationalPhoneNumber",
  "places.internationalPhoneNumber",
  "places.websiteUri",
  "places.googleMapsUri"
].join(",");

const CATEGORY_TYPES = {
  counselling: ["psychologist"],
  mental_health: ["psychologist"],
  student_support: ["university"]
};

class GooglePlacesProvider extends SupportResourceProvider {
  constructor({ apiKey, fetchFn = fetch }) {
    super();
    this.apiKey = apiKey;
    this.fetchFn = fetchFn;
  }

  async searchNearby({ latitude, longitude, radiusMeters, categories }) {
    if (!this.apiKey) throw new Error("GOOGLE_PLACES_API_KEY is not configured");

    const placeTypes = [...new Set(categories.flatMap((category) => CATEGORY_TYPES[category] || []))];
    const response = await this.fetchFn("https://places.googleapis.com/v1/places:searchNearby", {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        "X-Goog-Api-Key": this.apiKey,
        "X-Goog-FieldMask": FIELD_MASK
      },
      body: JSON.stringify({
        includedTypes: placeTypes,
        maxResultCount: 20,
        rankPreference: "DISTANCE",
        locationRestriction: {
          circle: {
            center: { latitude, longitude },
            radius: radiusMeters
          }
        }
      })
    });

    if (!response.ok) {
      const detail = await response.text();
      const error = new Error("Google Places request failed");
      error.statusCode = response.status;
      error.detail = detail;
      throw error;
    }
    const payload = await response.json();
    return payload.places || [];
  }
}

module.exports = { GooglePlacesProvider };
