# Data API

Plugins reach the user's data through a **catalog of entities**, not through tables: a *movement* is what the
application shows (its primary description, its effective type and category), not a row. Queries run in memory with
`BigDecimal`, and amounts of different currencies are never added together.

Declare what you need in `plugin.json`:

```json
"scopes": ["data:movement:read", "data:movement.description:read", "data:movement:write"]
```

| Scope                               | Lets the plugin                                                                 |
|-------------------------------------|---------------------------------------------------------------------------------|
| `data:<entity>:read`                | query the entity (without its sensitive fields)                                 |
| `data:<entity>.<field>:read`        | also read, filter, group and sort by one sensitive field                        |
| `data:<entity>:write`               | change the editable fields of the entity (see below)                            |
| `store:own`                         | keep data of its own (see *Data of your own*)                                   |

The port is `QueryDataServicePort` (and `SaveDataServicePort` for writes), obtained with `context.port(...)`. Every call
is checked against the scopes, so revoking or declaring less takes effect at the next call.

## Entities

| Entity      | Fields (sensitive in *italics*)                                                                       | Editable                 |
|-------------|-------------------------------------------------------------------------------------------------------|--------------------------|
| `movement`  | id, accountId, date, amount (+ `currency`), currency, *description*, type, categoryId, internalTransfer, anomaly | `type`, `categoryId`     |
| `category`  | id, key, name, kind, builtin                                                                          | create (`name`, `kind`)  |
| `account`   | id, institution, kind, last4 (never the number), currency, firstDate, coveredUntil, gapCount           | `alias` (not listed)     |
| `transfer`  | id, outflowId, inflowId, fromAccountId, toAccountId, date, amount (+ `currency`), currency               | no                       |
| `statement` | id, accountId, parser, from, to, reconciliation (no file name or path: they are never stored)         | no                       |
| `taxEntry`  | id, year, block, *concept*, *reference*, amount (+ `currency`), currency                           | no                       |
| `rule`      | id, priority, enabled, builtin, matchMode, *pattern*, type, categoryId                                | create, update, delete   |
| `budget`    | id, categoryId, month, cap (+ `currency`), spent (+ `currency`), currency, share, status (`OK`, `ALERT`, `EXCEEDED`) | no  |
| `document`  | id, status (`FAILED` or `UNSUPPORTED`), code (the reason) — documents stored without a statement; no file name, path or hash | no |
| `summary`   | **dataset** (read only): month, currency, income, expense, net (+ `currency`), as the summary view counts them | no |
| `coverage`  | **dataset** (read only): accountId, kind (`COVERED` or `GAP`), from, to — the runs of days documents cover, and the gaps | no |

`budget` is evaluated on the current month. `summary` and `coverage` are entities like the others (same scopes, filters
and aggregates); they are called datasets because nothing can be written to them.

`entities()` tells a plugin which entities and fields it may see with its scopes.

## Queries

```java
QueryDataServicePort data = context.port(QueryDataServicePort.class);
DataRows rows = data.query(new DataQuery("movement",
        Optional.of(new CompareFilter("currency", Operator.EQ, "COP")),     // filter: EQ NE LT LE GT GE IN CONTAINS IS_NULL, AllFilter / AnyFilter / NotFilter
        List.of(),                                                            // fields (empty: every field you may see)
        List.of(new GroupBy("date", Bucket.MONTH)),                           // group by a field, or a date cut to DAY / MONTH / YEAR
        List.of(new AggregateSpec(AggregateKind.SUM, Optional.of("amount"), "total")),   // COUNT SUM MIN MAX AVG
        List.of(new SortBy("date", false)), 0, 0));                           // sort, limit (0: the server maximum), offset
```

A sum of an amount is always split by its currency field, which is added to the group keys. Text comparisons ignore
case; dates and decimals can be given as text (`2025-01-31`, `12.50`). The answer is `DataRows(rows, truncated)`; each
row maps a field (or aggregate alias) to a `String`, `Long`, `BigDecimal`, `LocalDate` or `Boolean`. A plugin may run 600 queries a minute (`data.rateLimited`), and a query that takes more than 2 seconds stops with `data.timeout`
(the engine checks the time while it filters and groups; it cannot interrupt a database read that is already running). A query that
names an unknown entity, field or aggregate throws `DataQueryFailedException` with a code (`data.unknownField`,
`data.badValue`, ...); a scope you lack throws `PluginPermissionException`.

## Writes

```java
SaveDataServicePort save = context.port(SaveDataServicePort.class);
save.save(SaveRequest.of("movement", movementId, Map.of("categoryId", categoryId)));
```

- Only the editable fields of an entity can be written:

  | Entity | Editable fields | Create | Delete |
  |---|---|---|---|
  | `movement` | `type`, `categoryId` | no | no |
  | `category` | `name`, `kind` | yes | no |
  | `rule` | `matchMode`, `pattern`, `sign`, `enabled`, `type`, `categoryId`, `accountKind`, `institution`, `minAmount`, `maxAmount`, `dayOfMonth`, `lastDayOfMonth` | yes (`matchMode` and `pattern` required) | yes |
  | `account` | `alias` | no | no |

- A movement classification written by a plugin has the origin `PLUGIN`: it wins over the rules (which never overwrite
  it) and loses to a classification the user set by hand. Writing over one the user set fails with `data.conflict`.
- Leave `id` empty in a `SaveRequest` to create a row (the entities marked above).
- The write goes through the use case that owns the rules, never SQL.
- Every change is logged in `change_log` with your plugin id as the actor (the editable fields before and after, never
  text of the documents). *Settings → Plugins → Undo changes* reverts all of them, newest first, and leaves the rows
  the user changed afterwards.
- A plugin is told through `EntityChanged` (permission `READ_CHANGES`) about changes made by Arqueo or other plugins,
  never about its own.

Before the first write of a plugin ever, Arqueo copies the database to a `backups` folder next to it (the latest five are kept), and a plugin may make at most 600 writes a minute (`data.rateLimited`).

### Deleting and batches

```java
context.port(DeleteDataServicePort.class).delete(new DeleteRequest("rule", ruleId));
context.port(SaveAllDataServicePort.class).saveAll(new SaveAllRequest(saves, deletes));
```

- A batch applies the saves in order, then the deletes. If one fails, the ones already applied are put back and none
  stays. A row may appear only once in a batch (`data.conflict`), at most 1 000 changes.
- A batch is one entry of the change log (so *Undo changes* reverts all of it as one step) and its events are sent once
  the whole batch is in. Writes in a batch count towards the 600 a minute.
- Undo of a deleted rule creates it again, with a new id at the end of the order. Undo of a created category is listed
  as a conflict (categories cannot be deleted).
- Isolated plugins (`"isolation":"process"`) can only `save`; delete and batches are for in-process plugins.

### Big batches need the user's answer

The user sets, in *Settings → Plugins*, how many rows a plugin may change in one batch without asking (100 by default, 1 to
1 000). A `saveAll` with more changes is **not applied**: it fails with `data.needsConfirmation` and waits in Settings,
where the user applies it (as one change, one undo) or rejects it. The plugin is not told the answer; it can look at the
data (or listen to `EntityChanged`) to see whether the changes arrived. A batch that nobody answers is gone when Arqueo
closes. Single writes are not held; they are limited to 600 a minute.

### What the user sees

*Settings → Plugins* lists, for every approved plugin, **What changed** (every change, newest first, with whether it was
undone) next to **Undo changes**.

## Data of your own

With the scope `store:own` a plugin keeps records in collections of its own through `PluginStoreServicePort`:

```java
PluginStoreServicePort store = context.port(PluginStoreServicePort.class);
store.put("notes", "n1", Map.of("text", "remember this", "pinned", "true"));
List<StoredRecord> notes = store.list("notes");
store.delete("notes", "n1");
```

- The plugin id is part of every key: a plugin never sees the records of another, and the application's entities never
  read them. They live in Arqueo's database, so they are backed up with it and survive a new version of the plugin.
- Names (collection, record id, field) use letters, digits, dots, hyphens and underscores up to 100 characters; a value is
  text up to 10 000 characters; a plugin keeps at most 10 000 records (`data.quotaExceeded`). Updating an existing record is
  always allowed.
- Deleting is soft: the row is marked, not erased.
