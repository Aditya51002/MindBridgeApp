# Nearby Support Resources

## Scope and architecture
Phase 8 adds a Compose screen, NearbySupportViewModel, Retrofit client, and one-time LocationRepository. The Android app sends only latitude, longitude, radius, and selected categories to POST /api/v1/support-resources/nearby; it never calls Google Places directly.

The backend Express service contains SupportResourceController, SupportResourceService, SupportResourceProvider, and GooglePlacesProvider. Provider DTOs remain internal; the service returns normalized resources. No resource or location cache is implemented because Google Places storage and display policies must be reviewed for the deployed product.

## Android location flow
1. The student opens Nearby Support; no location is requested automatically.
2. A student-initiated current-location action explains the one-time foreground use.
3. The UI requests coarse and fine location together. Android may grant approximate location.
4. FusedLocationProviderClient getCurrentLocation performs one bounded request.
5. Permission denial, permanent denial, disabled services, unavailable location, and timeout each show a distinct message and manual coordinate entry remains available.

There is no background permission, foreground service, continuous update, coordinate logging, coordinate persistence, or background location work. Google Maps Compose is intentionally excluded: the product displays cards and delegates navigation to external intents.

## API contract
Request fields are latitude, longitude, radiusMeters, and categories. Latitude is -90..90, longitude is -180..180, radius is 1000..20000 metres, and supported categories are counselling, mental_health, and student_support.

Successful responses contain success, message, and data.resources. Each resource includes provider place ID, name, normalized category, address, coordinates, optional phone/website/maps links, source, and retrieval time. Empty arrays are successful no-result searches. Invalid requests are HTTP 400; provider, quota, and network failures are surfaced as HTTP 502/503 without exposing provider details.

## Google Places setup
1. Create a Google Cloud project with billing enabled.
2. Enable Places API (New) and restrict a server-side key to that API.
3. Copy backend/.env.example to backend/.env and set GOOGLE_PLACES_API_KEY.
4. Install backend dependencies with npm install in backend/, then run npm start.
5. Configure the Android Retrofit base URL for the deployed backend; never place the Google key in Android.

The provider uses Nearby Search (New), DISTANCE ranking, a bounded circle, and a non-wildcard field mask. Categories are conservative type matches; results are not claimed to be clinically verified or currently available. Google Maps Platform attribution, display, and retention rules must be approved before production launch.

## Safety, errors, and tests
The screen says CalmWeek is not an emergency service and directs urgent situations to local emergency services or a trusted person. External phone, website, and directions use Android intents.

Run backend tests with npm test in backend/. Android unit tests should cover ViewModel permission/location/search states with fake repositories; instrumentation tests should cover the permission education, manual entry, empty, error, and result states. Automated backend tests use fake providers and never contact Google.
