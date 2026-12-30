# Currency and rate source contract

A CurrencySource exposes a stable id, a suspending current catalog lookup and a
suspending USD quote lookup for a set of non-USD codes. Return provider metadata
and decimal values keyed by code or a classified failure. Neither method accepts
amounts or UI state. A fixed source must support delays, partial results, failures
and call counts. Inject the source, clock and snapshot store into the repository.

## Frankfurter adapter

- GET [current catalog](https://api.frankfurter.dev/v2/currencies) without legacy
  scope. Keep type currency. Use iso_code, name, symbol and subunit_to_unit.
  Ignore unknown fields. Reject malformed catalogs, duplicate currency codes
  or missing USD without replacing a known good catalog.
- GET [USD quotes](https://api.frankfurter.dev/v2/rates?base=USD&quotes=ARS,EUR)
  with encoded requested quotes only. Read base, quote, rate and publication date.
  Accept only requested, unambiguous positive USD quotes. Read decimal tokens
  as strings. Ignore unrelated rows. Missing or invalid quotes fail only the
  affected conversions. Publication date never determines freshness.
- Use HTTPS, INTERNET permission, finite connection and read timeouts and closed
  streams. Treat transport failures, non-success responses and malformed data
  as unavailable. Do not log entered amounts or transmit them.

## Repository guarantees

Read the source snapshot before issuing requests. Compare each fetch instant's
UTC date with the injected clock at use. Reuse current entries, synthesize USD
and combine missing codes in one request. Join in-flight work by source and
code, releasing reservations on completion or failure. Never hold the storage
lock across network calls. Merge successful entries into the newest snapshot
atomically. Preserve unrelated entries and prior timestamps on failures.

An expired catalog may supply choices offline. Expired quotes may never supply
results. If storage is unreadable, reload from the provider. On write failure
retain valid data in memory and allow a later persistence retry. An unavailable
catalog without a saved copy needs a retry action. Source changes isolate all
lookups, snapshots and late completions. See the [model](../data-model.md).
