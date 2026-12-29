# Ratewise Constitution

## Core Principles

### I. Red, Green, Refactor

Every behavior change MUST follow the test-driven development cycle.

1. **Red** — Write the simplest test that expresses the next required behavior. Run it
   first and confirm it fails because that behavior is missing or incorrect.
2. **Green** — Implement the minimum code needed to pass the test. Run the tests and
   confirm they pass before refactoring.
3. **Refactor** — Improve the code while preserving behavior. Run the tests after each
   refactoring step. Begin the next behavior change with a new failing test.

### II. Tests Describe Behavior

Test names MUST describe the expected behavior and the conditions that trigger it.
Assertions MUST make failures clear by identifying the expectation and the observed result.
A developer reading a failure must be able to tell which behavior broke.

### III. Structure Before Behavior

When a behavior change needs preparatory refactoring, developers MUST complete, test,
and commit the structural work first. Structural changes MUST preserve observable behavior.
Each commit MUST contain either structural work or a behavior change and its tests.
This separation lets reviewers verify the behavior change independently.

### IV. One Refactoring at a Time

Developers MUST use established refactoring patterns and identify each by its standard
name, such as Extract Method or Rename Variable. Apply one refactoring at a time.
Run the affected tests before and after each step. Prioritize removing duplication
and making intent easier to understand.

### V. Simple, Explicit Design

Use the simplest solution that satisfies the current tests. Names and code structure
MUST express intent. Keep methods small and focused on a single responsibility.
Make dependencies explicit, eliminate duplication, and minimize mutable state and
side effects so each behavior can be tested in isolation.

## Commit Discipline

Developers MUST commit small, frequent changes as each logical unit of work is complete.
All tests MUST pass before every commit. Each commit subject MUST identify the change
as behavioral or structural and describe its purpose.

- `Behavioral: reject ratings outside the supported range`
- `Structural: extract rating validation into a dedicated method`

## Development Workflow

When work involves both structure and behavior, use this sequence.

1. Run the existing tests to establish a passing baseline. Make one preparatory
   refactoring at a time and rerun the affected tests after each step. Run the full
   suite and commit the structural work.
2. Start the behavior change with a failing test. Implement the smallest passing
   change, run the full suite, and commit the behavior and its test together.
3. Refactor the passing code one step at a time. Verify each step and commit each
   completed structural change separately once all tests pass.

## Governance

This constitution governs Ratewise development and code review. Reviewers MUST verify
that each commit has a single purpose, identifies its change type, and passes all tests.
For behavioral changes, review the failing test and its passing result. For structural
changes, check the test results before and after each refactoring.

Amendments MUST document the proposed change, its rationale, and its impact on existing
work. Project maintainers MUST approve the amendment and record the new version and
amendment date while preserving the original ratification date.

Use semantic versioning. Increment the major version for incompatible changes or
removals, the minor version for new principles or materially expanded requirements,
and the patch version for clarifications that preserve the rules.

**Version**: 1.0.0 | **Ratified**: 2026-12-29 | **Last Amended**: 2026-12-29
