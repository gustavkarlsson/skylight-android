# Security

Skylight is a client-only app with no backend it authenticates to, so the security surface is small: credentials, permissions, and the data that leaves the device. These rules keep it small.

## Credentials

- Secrets are never committed. `app/google-services.json` (Firebase/Crashlytics) and `app/play-service-account.json` (publishing) are gitignored, and the signing keystore and its passwords come from Gradle properties. The setup table in [CLAUDE.md](../CLAUDE.md) lists how each is provided.
- Third-party API keys (`openweathermap_api_key`, `mapbox_api_key`, `google_maps_api_key`) are Gradle properties that become `BuildConfig` fields in the one module that uses them. Do not hard-code a key in source, and do not move a key into a module that does not need it.
- A key committed to history is compromised even after it is removed; treat a leaked key as needing rotation.

## Permissions

- Declare a permission in the module that uses it, not centrally in `:app`; the manifest merger combines them. `core:location` declares the location permissions; `core:okhttp` and the network services declare `INTERNET`.
- Request location at runtime through `core:permissions` (`Permission.Location`, `Permission.BackgroundLocation`), and only when the feature needs it. Background location is requested separately from foreground location.
- Do not add a permission without a concrete use in the diff. The only sensitive permissions are the location ones.

## Data leaving the device

- The app sends location and time to third parties: OpenWeatherMap (weather), Mapbox (geocoding), and `skylight-api.com` (Kp index). [data-flow.md](data-flow.md) lists what each call carries.
- Do not log credentials or a precise location. Send location in a request, never in a log line.

## Network

- Every endpoint is HTTPS (`api.openweathermap.org`, `api.mapbox.com`, `skylight-api.com`). Do not introduce cleartext (`usesCleartextTraffic`) or downgrade a scheme.
