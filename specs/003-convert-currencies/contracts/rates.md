# Currency and rate source contract

A CurrencySource exposes a stable id, a suspending current catalog lookup and a
suspending bulk USD quote lookup with no pair filter. Return provider metadata
and decimal values keyed by code or a classified failure. Neither method accepts
amounts or UI state. A fixed source must support delays, partial results, failures
and call counts. Inject the source, clock and snapshot store into the repository.

## Frankfurter adapter

- GET [current catalog](https://api.frankfurter.dev/v2/currencies) without legacy
  scope. Keep type currency. Use iso_code, name, symbol and subunit_to_unit.
  Ignore unknown fields. Reject malformed catalogs, duplicate currency codes
  or missing USD without replacing a known good catalog.
- GET [USD quotes](https://api.frankfurter.dev/v2/rates?base=USD)
  once per full refresh. Read base, quote, rate and publication date.
  Keep unique positive finite USD quotes for current non-USD catalog codes. Read decimal tokens
  as strings. Ignore unrelated rows. Missing or invalid quotes fail only the
  affected conversions. Publication date never determines freshness.
- Use HTTPS, INTERNET permission, finite connection and read timeouts and closed
  streams. Treat transport failures, non-success responses and malformed data
  as unavailable. Do not log entered amounts or transmit them.

## Repository guarantees

1. On launch, foreground return or provider change, check the active source's
   [daily snapshot](../data-model.md#daily-snapshot). Validate source, coverage,
   values and UTC date. Prefer complete current memory over storage. A current
   complete set requires zero network calls. Configuration recreation preserves
   the refresh state and never initiates another request by itself.
2. Otherwise start one refresh immediately, independent of input. Fetch one
   catalog and one bulk response concurrently. Join pending work for the same
   source. Serialize storage updates without holding a lock across network
   waits. Release pending work on success, failure or cancellation.
3. Match responses from this attempt only. Ignore non-currencies and any
   provider USD row. Use USD = 1. Reject duplicate or invalid quotes for the
   affected code. Compare the UTC start date with completion before publishing.
   If midnight intervened, discard both parts and repeat for the new date.
4. For complete coverage, atomically replace the provider file. Version 2
   stores version, source ID, one completion instant, raw catalog metadata
   and decimal values keyed by code. Version 1 can supply fallback choices
   only. On write failure retain the previous file and retry persistence
   on foreground return from complete current memory, keeping its original
   timestamp even if saving fails again. After process loss or UTC expiry,
   check storage and refresh if no current complete snapshot exists.
5. Failed or partial downloads leave the saved snapshot untouched. Use a
   valid new catalog or fall back to the last readable catalog for selection.
   Only today's valid quotes from a matching new catalog may support partial
   session conversions. Explicit retry and reopening request both parts again.
6. In an open session check the UTC day before conversion. On rollover refresh
   both parts once. Within the day, edits and selections only use local values
   or join pending work. Never retry per keystroke. Late completions cannot
   change another source's state or overwrite the latest edit.
