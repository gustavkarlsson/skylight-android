---
name: testing
description: Unit tests — what to test, fakes, Arrange-Act-Assert shape, and coroutine and view model tests. Use when writing or changing a unit test, or adding non-trivial logic that needs one.
---

# Testing

Read the doc first; it is the source of truth:

- [`docs/testing.md`](../../../docs/testing.md): what to test, test doubles, the shape of a test, and coroutine and view model tests.

## Checklist

Before you finish a change that adds or changes non-trivial logic or a test:

1. The non-trivial logic has a JVM unit test; logic tied to Android framework classes is extracted so it can have one.
2. Fakes of other modules' `api` types come from their `fake` modules (created if missing); no mocking library.
3. Assertions use Atrium (`expect(x).toEqual(y)`), as described in the doc.
4. Each test is named with a backtick sentence, checks one behavior, and has Arrange, Act and Assert sections separated by single blank lines.
5. Coroutine tests use `runTest`; a view model gets `backgroundScope` as its `@VM` scope.
6. `./gradlew check` passes.
