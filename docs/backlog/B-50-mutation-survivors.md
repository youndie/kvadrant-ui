---
id: B-50
title: "What kaputt's mutants say about the overscroll's fixes"
status: open
priority: P3
size: S
stage: stage-3-completeness
blocked_by: []
---

# B-50 — What kaputt's mutants say about the overscroll's fixes

`kvadrant-core` mutates through sborka's `io.github.youndie.sborka.mutation` convention (kaputt, youndie/kaputt#5). The
last four fixes in code (`970b436`, `b47149c`, `c0465ca`, `6c49013`) all changed `KvadrantOverscroll.kt`, so that file
was replayed on `desktop` on 2026-12-22:

```bash
./gradlew --no-configuration-cache :kvadrant-core:mutationTest -Pmutation.targets=desktop -Pmutation.since=970b436~1 \
  "-Pmutation.target=*KvadrantOverscroll.kt"
```

62 mutants on lines changed since `970b436~1`: 25 killed, 37 survived (24 never executed), in 49 s on an M1 (the
instrumented baseline: 13 s). The last fix, `6c49013` (the overscroll as a translation), rewrote what the three before it
wrote, so every counted line is its own: 24 killed, 32 survived.

## Holes — a behaviour no test pins

1. **A finger moving back unwinds first** (`:108–113`, 12 mutants, `:111` and `:113` never executed): the comment above
   them names it the one thing the spring must not get wrong, and no test drags back towards the content while the
   list is compressed.
2. **How deep a drag goes** (`:131`, `leftoverAxis / (viewport * resistance)`, `/` → `*` and `*` → `/`): the drag tests
   see that the content moves past the boundary, not by how much.
3. **The horizontal overscroll** (`:245`, the `0f` of the horizontal branch, never executed), and the vertical one's
   `left` (`:244`, `0` → `±1`): no test overscrolls a horizontal scroller, and none reads the vertical one's x.
4. **`isInProgress`** (`:93`, → `false`): nothing reads it.
5. **The default limit** (`:74`, `DEFAULT_MAX_OFFSET` 0.06 → −0.94 or 1.06, never executed): every test constructs the
   effect with its own `maxOffset`.
6. **The factory's equality** (`:324`, `other.maxOffset == maxOffset` negated, never executed): no test compares two
   factories, which decides whether a recomposition keeps the effect.

## Equivalent

- `:202`, `* sign(axis)` → `/ sign(axis)`: the sign is ±1.
- `:328`, `hashCode` (9 mutants): each mutant is still a function of the three fields `equals` compares, so the
  contract holds and only where a factory falls in a hash table changes.

## Done when

Holes 1–6 each have a test that kills its mutants (rerun the command above), or the behaviour is declared as intended
here with the reason.
