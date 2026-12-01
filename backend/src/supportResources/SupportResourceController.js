const ALLOWED_CATEGORIES = new Set(["counselling", "mental_health", "student_support"]);

function validateNearbyRequest(body = {}) {
  const { latitude, longitude, radiusMeters, categories } = body;
  if (!Number.isFinite(latitude) || latitude < -90 || latitude > 90) return "latitude must be between -90 and 90";
  if (!Number.isFinite(longitude) || longitude < -180 || longitude > 180) return "longitude must be between -180 and 180";
  if (!Number.isInteger(radiusMeters) || radiusMeters < 1000 || radiusMeters > 20000) return "radiusMeters must be between 1000 and 20000";
  if (!Array.isArray(categories) || categories.length === 0 || categories.some((item) => !ALLOWED_CATEGORIES.has(item))) {
    return "categories must contain supported support-resource categories";
  }
  return null;
}

class SupportResourceController {
  constructor(service) {
    this.service = service;
    this.nearby = this.nearby.bind(this);
  }

  async nearby(request, response) {
    const validationError = validateNearbyRequest(request.body);
    if (validationError) return response.status(400).json({ success: false, message: validationError });

    try {
      const data = await this.service.discover(request.body);
      return response.json({
        success: true,
        message: data.resources.length ? "Nearby resources retrieved successfully" : "No suitable nearby resources found",
        data
      });
    } catch (error) {
      const status = error.statusCode === 429 ? 503 : 502;
      return response.status(status).json({
        success: false,
        message: "The support-resource provider is unavailable. Please try again later."
      });
    }
  }
}

module.exports = { SupportResourceController, validateNearbyRequest };
