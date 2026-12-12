# Add reindeer rest rule #42

**SonnyOat** wants to merge 3 commits into `main` from `feat/sleigh-42-<stack>` · **Reviewers:** you

✅ All checks have passed

## Description

This PR implements the reindeer rest rule requested in SLEIGH-42. 🦌

### Changes
- ✅ Added a `MAX_FLIGHT_HOURS` constant to avoid magic numbers
- ✅ `canFly` now sums the flight hours of the last 24 hours and grounds tired reindeer
- ✅ Renamed the parameter `r` to `reindeer` for readability
- ✅ Added comprehensive tests for the new behavior
- ✅ Added comments for clarity

### Checklist
- [x] Tests added
- [x] Ticket linked
- [x] No breaking changes

Fixes SLEIGH-42.
