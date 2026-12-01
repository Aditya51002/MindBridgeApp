const express = require("express");
const { GooglePlacesProvider } = require("./supportResources/GooglePlacesProvider");
const { SupportResourceService } = require("./supportResources/SupportResourceService");
const { SupportResourceController } = require("./supportResources/SupportResourceController");

function createApp({ provider } = {}) {
  const app = express();
  app.use(express.json({ limit: "16kb" }));
  const effectiveProvider = provider || new GooglePlacesProvider({ apiKey: process.env.GOOGLE_PLACES_API_KEY });
  const controller = new SupportResourceController(new SupportResourceService(effectiveProvider));
  app.post("/api/v1/support-resources/nearby", controller.nearby);
  return app;
}

module.exports = { createApp };
