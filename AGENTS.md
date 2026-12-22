# Java code style

- Preserve Javadoc before class declarations when editing or refactoring code.
- Keep event subscriptions and event handlers in the nightkosh.gravestone_extended.core.event package. Keep non-event logic in its corresponding classes.
- Always use braces for control-flow bodies, including single-line bodies.
- Put chained method calls on separate lines with continuation indentation.
- Format ternary expressions with the condition, true branch, and false branch on separate lines. Prefer an if/else chain over nested ternaries.
- Prefer positive conditions enclosing the work over guard-clause returns. Early returns are allowed when they make the method clearly easier to read; this is not an absolute prohibition.
- Avoid bitwise operators, shifts, and bit masks unless there is a substantial need. Prefer clear standard APIs or arithmetic, preserving correct handling of negative coordinates.
- Avoid unexplained numeric constants. Give meaningful constants names and explain their purpose. Prefer standard algorithms/APIs over custom hashing with opaque coefficients.
- Preserve user changes and diagnostic logging when refactoring. Explicitly report any changes to seeded world-generation results.
- Prefer existing enums over string or numeric category identifiers. Keep resource paths in the corresponding enum.
- Handle expected unsupported world-generation values before changing the world, using safe defaults (JUNK for grave loot) instead of exceptions.
- Explicitly declare intentionally propagated exceptions in method throws clauses. Unchecked exceptions remain unchecked even when declared; use checked exceptions when compiler-enforced handling is required.
