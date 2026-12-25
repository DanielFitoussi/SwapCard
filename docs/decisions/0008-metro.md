# 0008 · Metro for dependency injection

## Context
Classes need their dependencies from outside, so they can be shared and replaced in tests. The project brief (llms.txt), point 2, names Metro.

## Decision
We use Metro for DI.

## Price
- Coding agents know Metro less than other tools, and fall back to Hilt in the middle of a Metro project.

## So do not
- No Hilt or Koin annotations.
- Only `di/` names an implementation.

Metro annotations are allowed in `domain/`.
