# Compose

Conventions for the shared composables and theme in `core:ui-compose`. Screen conventions are in [screens.md](screens.md).

## Previews

Every reusable composable in `core:ui-compose` renders one plain `@Preview` per state — for example a scaffold with and without a back button, or a snackbar shown and hidden. `@PreviewScreenSizes` is for screens, not reusable composables.

Each preview wraps the composable in `SkylightPreview`, which applies the theme and a full-size background.
