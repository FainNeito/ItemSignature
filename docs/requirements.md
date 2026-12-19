# ItemSignature requirements
Date: 2026-09-13
SPEAR adoption of an existing Kotlin plugin. REQ-001 through REQ-012 record the approved product baseline; they do not claim a historical SPEAR red/green cycle.

### REQ-001 - Preserve existing lore (revised)
WHEN an item is signed or tracked THE SYSTEM SHALL preserve its existing custom lore without offering lore editing commands.

### REQ-002 - Diary protection
IF an item contains either DiaryKeeper identity marker THEN THE SYSTEM SHALL reject all lore, signing, tracker attachment, and automatic tracker mutations regardless of operator status.

### REQ-003 - LoreItems compatibility
WHEN an EnthusiaLoreItems item is customized THE SYSTEM SHALL preserve its identity PDC and non-lore metadata.

### REQ-004 - Safe text
IF player text contains a configured restricted term, disallowed formatting, unsafe control characters, or an unauthorized glyph THEN THE SYSTEM SHALL reject the edit without mutating the item.

### REQ-005 - Rank permissions
THE SYSTEM SHALL separately authorize signing, standard colors, hex colors, quotes, glyphs, and each tracker type.

### REQ-006 - Permanent signatures
THE SYSTEM SHALL preserve an item's original signer UUID, name, signing instant, and rendered signature across subsequent signing attempts and transfers.

### REQ-007 - Persistent statistics
WHEN a valid tracked action occurs THE SYSTEM SHALL increment the matching item's PDC counter without deriving identity or values from visible lore.

### REQ-008 - Event attribution
WHEN a direct player or bow projectile final blow occurs THE SYSTEM SHALL credit the matching tracker on the responsible weapon using projectile weapon identity for bow kills.

### REQ-009 - Event exclusions
IF a supported event is cancelled or creative counting is disabled for a creative actor THEN THE SYSTEM SHALL leave counters unchanged.

### REQ-010 - Glyph integration
WHEN authorized text contains a supported glyph token THE SYSTEM SHALL resolve it through Nexo with per-glyph permission checks and preserve its font component.

### REQ-011 - Reload safety
IF configuration reload validation fails THEN THE SYSTEM SHALL retain the previous operational settings.

### REQ-012 - Durable data safety
THE SYSTEM SHALL persist typed item metadata, reject unsupported or damaged data, enforce single-item mutations, and saturate counters at the maximum signed 64-bit integer.

### REQ-013 - Architectural isolation
THE SYSTEM SHALL place framework-free item facts and stat types in domain, mutation and counter policies in application, and Paper, Adventure, Nexo, persistence, configuration, and command adapters in infrastructure.

### REQ-014 - Architecture enforcement
WHEN the build runs THE SYSTEM SHALL enforce domain and application dependency boundaries, forbid framework imports and annotations in domain, and reject unclassified production source files.

### REQ-015 - SPEAR workflow
WHEN ItemSignature development changes a requirement THE SYSTEM SHALL provide stable EARS requirements, linked tasks with evidence, explicit phase tracking, a failing test before behavioral implementation, and full validation before task closure.

### REQ-016 - Stable lore reconciliation and upgrade repair
WHEN an item is edited or a tracked action updates it THE SYSTEM SHALL reconcile server-normalized lore into one managed signature block and one tracker line, repair recognizable legacy duplicate blocks and stale counters, and preserve custom lore and original signer data.

### REQ-017 - Reliable final-blow counters
WHEN a supported player final blow kills an entity THE SYSTEM SHALL identify the actor and direct attacker from the death event damage source, commit the updated weapon to its inventory slot, and ignore stale entity damage caches, cancelled deaths, and excluded creative actions.

### REQ-018 - Focused permanent signing
WHEN a player requests signing THE SYSTEM SHALL preview the signature and warn that signing is permanent, apply it only after confirmation within 30 seconds for the same unchanged held item and slot, and expose no lore editing command or permission.

### REQ-019 - MiniMessage signing text
WHEN permitted player text is rendered THE SYSTEM SHALL support MiniMessage named and hex colors, safe decorations and authorized glyphs, reject legacy color codes and unsafe tags, and insert template values as opaque components.

### REQ-020 - EnthusiaSignature compatible rebrand
WHEN an ItemSignature installation is replaced by EnthusiaSignature THE SYSTEM SHALL use EnthusiaSignature as its public plugin and artifact name, preserve existing `itemsignature` PDC and permissions, retain the legacy command, and copy an existing legacy configuration into the new plugin data folder only when the new configuration is absent, without modifying the legacy copy.

### REQ-021 - Fail-closed legacy configuration migration
WHEN legacy configuration discovery or copying fails THE SYSTEM SHALL refuse startup without creating or loading a partial replacement; WHEN legacy configuration is confirmed absent THE SYSTEM MAY use the packaged defaults; WHEN a new configuration already exists THE SYSTEM SHALL leave it authoritative.

### REQ-022 - Concurrent configuration publication
WHEN a new configuration appears during legacy migration THE SYSTEM SHALL preserve that configuration without replacing it with the staged legacy copy.

### REQ-023 - Legacy namespaced signing command
WHEN ItemSignature is upgraded to EnthusiaSignature THE SYSTEM SHALL continue accepting `/itemsignature:sign` as the same signing command while retaining `/enthusiasignature:sign` and `/sign`.

### REQ-024 - Optional owner-only tracker removal
WHEN a player requests /track remove THE SYSTEM SHALL reject removal by default and, when enabled and permitted, remove only a tracker bearing that player's recorded placer UUID while preserving signatures and unrelated metadata and rejecting protected diaries or legacy trackers without ownership data.


### REQ-025 - Configurable repeated-victim protection
WHEN player kill protection is enabled THE SYSTEM SHALL count at most one eligible tracked kill per killer and victim within the configured cooldown across weapons, without extending the cooldown for blocked or untracked kills; WHEN protection is disabled THE SYSTEM SHALL count every eligible kill.


### REQ-026 - Short admin aliases
WHEN a sender uses /esign or /enthusiasign THE SYSTEM SHALL route to the existing EnthusiaSignature admin command with unchanged permission checks.

### REQ-027 - Item-specific tracker types
WHEN a player attaches one of the twelve equipment trackers THE SYSTEM SHALL enforce its matching material family and individual permission, preserve all existing tracker semantics, and reject counter updates after material substitution.


### REQ-028 - Successful equipment actions
WHEN an eligible equipment action succeeds THE SYSTEM SHALL credit only its identified item for each arrow fired, caught fishing item, sheep sheared, shield disabled, riptide, thrown trident, completed portal ignition, farmland conversion or completed suspicious-block brushing while excluding cancellations, nonmatching actions and excluded creative players.


### REQ-029 - Equipped travel counters
WHEN a noncancelled eligible move occurs THE SYSTEM SHALL add horizontal on-foot ground distance to worn boots or three-dimensional gliding distance to worn elytra in persistent centimeters with fractional carry and meter display, excluding teleports, world changes, riding and non-gliding flight and saturating without overflow.


### REQ-030 - Native spear lunge support
WHEN a runtime supplies Paper's native spear lunge event THE SYSTEM SHALL count noncancelled positive-power player lunges on the actively used spear; IF the event is unavailable THEN THE SYSTEM SHALL keep the plugin operational and reject command attachment of that unavailable tracker with a clear message.

### REQ-031 - Halloween glyph installation
WHEN the supplied Halloween icon bundle is prepared for installation THE SYSTEM SHALL preserve its fifteen textures, validate new glyph IDs, placeholders, characters and asset paths against the supplied current Nexo configuration and generated pack, provide permission-checked signature tokens, and explicitly exclude every new glyph from guild emoji selection.

### REQ-032 - Signature lock marker
IF an item contains the enthusiasignature:locked marker THEN THE SYSTEM SHALL reject signing, tracker attachment, tracker removal, and automatic tracker mutations with a distinct locked-item message, regardless of operator status.

### REQ-033 - Packaged message and label defaults
WHEN a message, tracker name or tracker icon is absent from an existing configuration THE SYSTEM SHALL use the packaged default text instead of the raw key or an empty value.

### REQ-034 - Locked-item signing permission
WHERE a player has the itemsignature.sign.locked permission THE SYSTEM SHALL allow that player to sign an item carrying the enthusiasignature:locked marker, while tracker attachment, removal and automatic counters on that item remain rejected.

### REQ-035 - Gradient signature text
WHEN a player's signature text contains a MiniMessage gradient with two to eight hex color stops THE SYSTEM SHALL render it as a per-character gradient, require the itemsignature.hex permission, and reject named-color stops, phase arguments and other gradient forms as invalid text.
  Validation: gradient-text-red.log records the invalid-text rejection before implementation; full clean verify and the EARS validator pass after it.

### REQ-036 - Preserve custom configuration during automatic updates
WHEN configuration is loaded on startup or reload THE SYSTEM SHALL persist missing packaged defaults and replace only recognized obsolete stock tracker help, preserve custom values and messages, and leave invalid configuration and the active service unchanged after a rejected reload.

### REQ-037 - Bounded tracker hot-path work
WHEN a tracked action updates an item THE SYSTEM SHALL use at most one ItemMeta snapshot, reuse bounded immutable decoded signature and editable-lore snapshots, persist counters and fractional distance immediately, and preserve ownership, protection, validation, external lore and real-time rendering semantics.

IF a movement event adds no eligible distance THEN THE SYSTEM SHALL avoid reading the equipped item metadata.

### REQ-038 - Prevent loss in vanilla flower pots
WHEN an item with signature data would enter a vanilla flower pot THE SYSTEM SHALL prevent lossy conversion without consuming the item, creating a second item or overriding earlier protection decisions; leave plain items and existing removals alone.
