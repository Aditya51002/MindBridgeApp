const CATEGORY_KEYWORDS = {
  counselling: ["psychologist", "counsel"],
  mental_health: ["psychologist", "mental_health"],
  student_support: ["university", "student"]
};

class SupportResourceService {
  constructor(provider) {
    this.provider = provider;
  }

  async discover(input) {
    const places = await this.provider.searchNearby(input);
    const retrievedAt = new Date().toISOString();
    const requested = new Set(input.categories);
    const resources = [];

    for (const place of places) {
      const category = this.categoryFor(place, requested);
      if (!category || !place.id || !place.displayName?.text || !place.location) continue;
      resources.push({
        id: `google-places-${place.id}`,
        providerPlaceId: place.id,
        name: place.displayName.text,
        category,
        address: place.formattedAddress || "Address unavailable",
        latitude: place.location.latitude,
        longitude: place.location.longitude,
        distanceMeters: null,
        phoneNumber: place.nationalPhoneNumber || place.internationalPhoneNumber || null,
        websiteUrl: place.websiteUri || null,
        mapsUrl: place.googleMapsUri || null,
        source: "Google Places",
        retrievedAt
      });
    }

    const deduplicated = [...new Map(resources.map((resource) => [resource.providerPlaceId, resource])).values()];
    return { resources: deduplicated, searchRadiusMeters: input.radiusMeters, retrievedAt };
  }

  categoryFor(place, requested) {
    const tokens = [place.primaryType, ...(place.types || [])].filter(Boolean);
    for (const category of requested) {
      if (CATEGORY_KEYWORDS[category]?.some((keyword) => tokens.includes(keyword))) return category;
    }
    return null;
  }
}

module.exports = { SupportResourceService };
