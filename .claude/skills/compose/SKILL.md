---
name: compose
description: Shared Compose composables and theme in core/ui-compose, and their per-state previews. Use when adding or changing a reusable composable or its previews.
---

# Compose

Read the docs first; they are the source of truth:

- [`docs/compose.md`](../../../docs/compose.md): the shared composables and theme, and their per-state previews.

## Checklist

Before you finish a change that touches a reusable `core/ui-compose` composable:

1. Each state of the composable is covered by a plain `@Preview` wrapped in `SkylightPreview`; `@PreviewScreenSizes` is for screens.
2. `./gradlew check` passes.
