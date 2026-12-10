# Gradle plugins and the build cache

Every Gradle plugin the build uses is loaded by the settings script, not by build scripts. This works around a Gradle issue that otherwise makes nearly every task miss the build cache whenever an entry is added to or removed from the version catalog. This document explains the issue, the workaround, the rules it imposes, how it can break, and how to remove it once Gradle fixes the issue.

## The Gradle issue

Gradle generates type-safe accessors (`libs.…`) from `gradle/libs.versions.toml` and loads them in a classloader that is a parent of the classloaders of plugins requested from build scripts. A task's build cache key includes a hash of the classloader its implementation was loaded from, parents included. So adding or removing a catalog entry changes the cache key of every task implemented by a plugin: Kotlin compilation, lint, unit tests, Dependency Analysis, `checkModuleDependencies`, and `build-logic`'s own `compileKotlin` (its settings also create a `libs` catalog). Changing only a version does not change the accessors, so it does not trigger this.

Upstream: [gradle/gradle#26020](https://github.com/gradle/gradle/issues/26020) ("Version catalog is an implicit input for all custom task types") and its duplicate [gradle/gradle#29998](https://github.com/gradle/gradle/issues/29998). The workaround comes from [this Gradle forum thread](https://discuss.gradle.org/t/adding-library-to-version-catalog-changes-build-classpath-therefore-invalidates-build-cache/48893).

Before the workaround, most PRs changed catalog entries, and CI's Verify job took about 344 s on them instead of about 110 s.

## The workaround

The settings classloader is a parent of the accessors' classloader, so classes loaded there do not depend on the catalog's entries.

- `build-logic/convention/build.gradle.kts` depends at runtime on every plugin the build uses. It lists the plugins from the catalog's `[plugins]` section and depends on their plugin marker artifacts (`<id>:<id>.gradle.plugin:<version>`).
- `settings.gradle.kts` requests `id("skylight.library") apply false`. That loads `build-logic` and, through its runtime dependencies, every plugin into the settings classloader.
- `build-logic/settings.gradle.kts` does the same for `build-logic` itself, with `kotlin-dsl apply false` (it brings the Kotlin Gradle plugin).

## Rules

- **Apply plugins by id, without a version**: `id("org.jetbrains.kotlin.plugin.parcelize")`, not `alias(libs.plugins.kotlin.parcelize)`. A request with a version for a plugin that is already on the classpath fails with "plugin is already on the classpath with an unknown version". In `build-logic/convention/build.gradle.kts`, use `id("org.gradle.kotlin.kotlin-dsl")`, not `` `kotlin-dsl` ``, for the same reason.
- **Adding a plugin**: add it to `[plugins]` in `libs.versions.toml` *and* to the list in `build-logic/convention/build.gradle.kts`, then apply it by id. If you skip the list, the plugin still works, but its tasks miss the build cache whenever catalog entries change, and nothing warns you.
- **Changing a plugin version**: edit `libs.versions.toml` only.

## Trade-off

`build-logic`'s convention plugins now share a classloader with AGP, KGP and the other plugins. So changing convention plugin code (`build-logic/convention/src`) changes the cache key of nearly every task, as a catalog entry change used to. Catalog entry changes are much more common, so this is a net gain. Changing a plugin version invalidated everything before the workaround too.

To get rid of this cost, the plugin dependencies could move to a separate project in `build-logic` that only registers an empty settings plugin, so that the convention plugins load in a child classloader again. That was left out to keep the setup simple.

## How it can break

None of these break the build silently: either the build fails with a clear error, or the build cache just misses more often.

- **Gradle changes where it loads the accessors or settings plugins.** The workaround relies on an internal detail: the accessors' classloader being a child of the settings classloader. If that changes, builds still work, but catalog entry changes make every task miss the cache again. Check with the test below after a Gradle upgrade.
- **A plugin is applied with `alias(...)`.** For a plugin in the list, the build fails (see Rules). For a plugin missing from the list, the build works but its tasks miss the cache when catalog entries change.
- **A plugin has no marker artifact**, or the marker is not in `build-logic`'s repositories (`google()`, `mavenCentral()`, `gradlePluginPortal()`). `build-logic` fails to resolve it. Depend on the plugin's implementation artifact instead (as is already done for AGP, `com.android.tools.build:gradle`).
- **Gradle stops allowing a project plugin to be requested from settings with `apply false`.** The build fails at settings evaluation.

### Testing that the workaround still works

Add an unused catalog entry and check that task cache keys do not change:

```sh
keys() { ./gradlew :build-logic:convention:compileKotlin :core:ui:lintAnalyzeDebug checkModuleDependencies \
  -Dorg.gradle.caching.debug=true --console=plain --rerun-tasks | grep "Build cache key for task" | sort; }
keys > /tmp/before.txt
sed -i '/^\[libraries\]/a dummy-alias = { module = "com.example:dummy", version = "1.0" }' gradle/libs.versions.toml
keys > /tmp/after.txt
git checkout gradle/libs.versions.toml
diff /tmp/before.txt /tmp/after.txt && echo "Workaround works"
```

Afterwards, the next build may fail with KSP's `Number of loaded files in snapshots differs`. Run `./gradlew clean` once to fix it.

## When Gradle fixes the issue

A fix would load the accessors somewhere that is not a parent of plugin classloaders, or leave them out of task implementation hashes. Watch [gradle/gradle#26020](https://github.com/gradle/gradle/issues/26020) and the Gradle release notes. To confirm a fix, remove the workaround on a branch and run the test above: keys that stay the same mean the workaround is no longer needed.

To remove the workaround (undoing the PR that added it, #113):

1. In `settings.gradle.kts`, remove `id("skylight.library") apply false` and its comment.
2. In `build-logic/settings.gradle.kts`, remove the `plugins { `kotlin-dsl` apply false }` block, and in `build-logic/convention/build.gradle.kts`, go back to `` `kotlin-dsl` ``.
3. In `build-logic/convention/build.gradle.kts`, change the plugin dependencies back to `compileOnly` and remove the list of plugin markers.
4. In the root `build.gradle.kts`, declare every plugin with `alias(libs.plugins.<name>) apply false`, so that all modules share one classloader for them, and apply ktlint and Dependency Analysis with `alias(...)`.
5. Optionally, switch the modules back from `id("…")` to `alias(libs.plugins.…)`. Both work once the root declares the plugins.
6. Delete this document and the links to it (`docs/modularization.md`, `.claude/skills/architecture/SKILL.md`).
