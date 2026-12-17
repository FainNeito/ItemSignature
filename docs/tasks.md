# ItemSignature SPEAR tasks

## Existing product baseline
REQ-001 through REQ-012 are implemented before SPEAR adoption. Baseline: 33 passing tests in ItemSignatureTest and TrackingListenerTest; see docs/verification.md for feature-to-test links. No prior red evidence is claimed.

- [x] **TDD-001** - Isolate framework-free policies and enforce all three SPEAR layers.
  Tag: TDD
  References: REQ-002, REQ-012, REQ-013, REQ-014, REQ-015; docs/implementation.md#layer-dependency-rules
  Acceptance: LayerRulesTest fails on the unlayered baseline, then passes with all source classified, nonempty domain/application layers and framework-free inner policies; all 33 baseline tests remain green.
  Evidence:
  - Upstream BadgersMC/spear-plugin revision 2c91bae: codex-skills/spear-using-spear/SKILL.md; spear-prove/SKILL.md; spear-engine/SKILL.md; spear-arch/SKILL.md; spear-refine/SKILL.md.
  - Upstream templates/LayerRulesTest.kt verifies com.lemonappdev.konsist.api.Konsist and com.lemonappdev.konsist.api.architecture.Layer; coordinates verified at https://raw.githubusercontent.com/LemonAppDev/konsist/main/README.md (0.17.3).
  - Existing src/test/kotlin/net/enthusia/itemsignature/ItemSignatureTest.kt and TrackingListenerTest.kt verify org.junit.jupiter.api.Test and org.junit.jupiter.api.Assertions.* and behavior boundaries.
  - JDK standard library java.nio.file.Files and java.nio.file.Path for source classification and denylist checks; local JDK 23 targets 21.
  - New internal imports net.enthusia.itemsignature.domain.Stat, net.enthusia.itemsignature.domain.ItemFacts, net.enthusia.itemsignature.domain.MutationRejection and net.enthusia.itemsignature.application.CustomizationPolicy follow docs/implementation.md domain/application contracts.
  - Test adapter imports net.enthusia.itemsignature.infrastructure.* refer to the existing classes moved without changing API signatures.
  Validation: meaningful classification failure in docs/evidence/spear-red.log; all 3 architecture checks green in spear-green.log; full suite and JAR build green in spear-verify.log. EARS validator and import evidence gate passed.

  - Local artifact com/lemonappdev/konsist/0.17.3/konsist-0.17.3.jar confirms the API package names above; upstream template imports were stale and corrected before recording red.
  - javap of the Konsist 0.17.3 artifact verifies com.lemonappdev.konsist.api.architecture.KoArchitectureCreator.assertArchitecture, the object-member extension required by this version.
  - Konsist MavenProjectRootDirResolver bytecode requires a Maven wrapper marker; official maven-wrapper-plugin:3.3.4 creates the portable Maven 3.9.9 wrapper. No fake root marker is used.

- [x] **TDD-002** - Repair normalization-driven lore duplication and legacy duplicate blocks.
  Tag: TDD
  References: REQ-001, REQ-002, REQ-006, REQ-007, REQ-012, REQ-016; docs/implementation.md#persistence-compatibility
  Acceptance: LoreRepairTest reproduces repeated updates and editing after component compaction; repairs legacy signature/counter duplicates while retaining ownership, custom text and typed counts.
  Evidence:
  - User screenshots show repeated signature/date/quote blocks and Blocks Mined 0/1 lines.
  - infrastructure/ItemData.kt editable compares exact Component equality against JSON snapshots; ItemService edits the resulting list.
  - Existing imports net.enthusia.itemsignature.infrastructure.*, net.enthusia.itemsignature.domain.Stat, net.kyori.adventure.text.Component, org.bukkit.Material, org.bukkit.inventory.ItemStack, org.junit.jupiter.api.*, org.junit.jupiter.api.Assertions.*, org.mockbukkit.mockbukkit.MockBukkit match baseline tests.
  - net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer already used in TextRenderer; Component.compact() simulates normalized component trees with unchanged visible text.
  - PDC snapshots retain the original signature components, counter, and last rendered block; these are authoritative repair evidence, never parsed into new counter values.
  Validation: all three regression tests failed by duplicate line counts in lore-red.log; focused and architecture tests passed in lore-green.log; full clean verify passed in lore-verify.log.


- [x] **TDD-003** - Restore mob/player counters using authoritative death sources and explicit inventory writes.
  Tag: TDD
  References: REQ-007, REQ-008, REQ-009, REQ-017; docs/implementation.md#infrastructure
  Acceptance: real EntityDeathEvent fixtures without cached killer/lastDamageCause increment both trackers; copy-returning inventories persist updates; stale caches and cancelled deaths never count; projectile identity remains correct.
  Evidence:
  - https://jd.papermc.io/paper/1.21.11/org/bukkit/event/entity/EntityDeathEvent.html getDamageSource is the final damage source.
  - https://jd.papermc.io/paper/1.21.11/org/bukkit/damage/DamageSource.html getDirectEntity identifies the attacker/projectile; getCausingEntity identifies the responsible shooter/player.
  - Existing TrackingListenerTest.kt imports and Mockito mocks cover all added tests. Fully qualified org.bukkit.damage.DamageSource and org.bukkit.inventory.PlayerInventory use the provided Paper API.
  - Existing infrastructure/TrackingListener.kt mutates inventory getters without explicit setters; main-hand and indexed slot write-back will use the existing Paper PlayerInventory API.
  Validation: five meaningful attribution/write-back failures in kills-red.log; focused tests and architecture passed in kills-green.log; full clean verify and EARS passed, producing ItemSignature 1.0.1 (bugfix-verify.log).


- [x] **TDD-004** - Simplify customization to confirmed permanent MiniMessage signatures.
  Tag: TDD
  References: REQ-001, REQ-004, REQ-005, REQ-006, REQ-018, REQ-019; docs/implementation.md#infrastructure
  Acceptance: no lore command or permission; preview does not mutate; confirm requires unchanged slot/item and expires; signatures cannot be overwritten even with old config; MiniMessage colors obey rank permissions and unsafe input is rejected; legacy item lore survives tracking.
  Evidence:
  - Existing ItemSignaturePlugin, ItemService, Settings and TextRenderer sources establish command and atomic metadata boundaries; existing MockBukkit/JUnit imports cover regression fixtures.
  - Local Adventure 4.26.1 JAR javap confirms net.kyori.adventure.text.minimessage.MiniMessage, net.kyori.adventure.text.minimessage.tag.standard.StandardTags, net.kyori.adventure.text.minimessage.tag.resolver.TagResolver and net.kyori.adventure.text.minimessage.tag.Tag APIs for restricted resolvers and opaque component insertion.
  - Existing java.time.Clock and java.util.UUID APIs provide deterministic confirmation timing and per-player pending requests; Paper ItemStack.clone/equals and PlayerInventory.heldItemSlot bind requests to snapshots.
  - MockBukkit TagsMock bytecode enumerates tags through a JAR filesystem, which fails under this Windows sandbox. Local unmodified tags/ resources were extracted from mockbukkit-v1.21-4.110.0.jar into ignored .tools/mock-resources and exposed only as test resources. Standard CI can read the original JAR; production packaging excludes these resources.
  Validation: signing-red.log records three behavioral assertion failures plus rejection of the newly required MiniMessage input; signing-green.log passes all 47 tests, including expiry and configuration compatibility. Existing tests for removed lore editing were retired; retention and tracking coverage remain.

  Final validation: full Maven clean verify passed 47 tests (zero failures/errors/skips), packaged ItemSignature-1.1.0.jar, EARS validator and import evidence gate passed; architecture checks passed. Live server/client acceptance remains in TESTING.md.

- [x] **TDD-005** - Rebrand as EnthusiaSignature without losing existing configuration or item data.
  Tag: TDD
  References: REQ-006, REQ-007, REQ-011, REQ-012, REQ-020; docs/implementation.md#persistence-compatibility
  Acceptance: Plugin metadata and JAR use EnthusiaSignature; old `itemsignature` PDC keys and permission nodes remain valid; `/itemsignature reload` remains available alongside `/enthusiasignature reload`; an old configuration is copied only if the new one is missing and never overwritten or removed. Migration failures must prevent a silent default reset. Automated tests cover migration and command compatibility.
  Evidence:
  - User confirmed "EnthusiaSignature as the official name" on 2026-09-23.
  - `src/main/resources/plugin.yml` currently names ItemSignature and declares the legacy command and permissions.
  - `pom.xml` and `.github/workflows/build.yml` define the artifact and CI path.
  - `src/main/kotlin/net/enthusia/itemsignature/infrastructure/ItemSignaturePlugin.kt` calls `saveDefaultConfig()` before loading settings; changing plugin.yml name changes its Bukkit data-folder path.
  - `src/main/kotlin/net/enthusia/itemsignature/infrastructure/ItemData.kt` stores keys under `itemsignature` and must remain unchanged.
  - Existing `src/test/kotlin/net/enthusia/itemsignature/ItemSignatureTest.kt` uses MockBukkit and verifies configuration reload behavior.
  - New test import `net.enthusia.itemsignature.infrastructure.LegacyConfigMigration` names the proposed local adapter; `org.mockbukkit.mockbukkit.MockBukkit` and `org.junit.jupiter.api` are already used in the existing test suite.
  Validation: focused test was red because the migration adapter did not exist; implementation made all four branding/migration tests green. Java 25 `./mvnw -o -q clean verify` passed 51 tests with zero failures/errors; `node tools/spear/ears.mjs docs/requirements.md` and LayerRulesTest passed. The installable shaded JAR is `target/EnthusiaSignature-1.1.1.jar`. Live Paper/Leaf and old-config startup remain in TESTING.md.

- [x] **TDD-006** - Harden legacy-config migration against ambiguous filesystem state and partial copies.
  Tag: TDD
  References: REQ-020, REQ-021; docs/implementation.md#persistence-compatibility
  Acceptance: Confirmed missing legacy config permits defaults; inaccessible/invalid legacy paths fail closed; failed copying never publishes a partial destination; first startup loads the existing settings. Existing current config remains authoritative.
  Evidence: CodeRabbit review on FainNeito/ItemSignature#1 identified ambiguous `Files.exists`, non-atomic `Files.copy`, and missing startup integration coverage. MockBukkit `PluginManagerMock.createTemporaryDirectory` and `getParentTemporaryDirectory` were verified in the local 4.110.0 JAR via javap.
  Validation: The invalid-parent regression failed against the original adapter, then all six focused tests passed after hardening. Java 25 offline clean verify passed 53 tests with zero failures; EARS and architecture gates passed. Configuration is staged to a same-directory temporary file and atomically moved into place; the temporary file is removed on failed publication. Live server migration and crash simulation remain in TESTING.md.

- [x] **TDD-007** - Publish migrated configuration without replacing a concurrent writer.
  Tag: TDD
  References: REQ-020, REQ-021, REQ-022; docs/implementation.md#persistence-compatibility
  Acceptance: A configuration created after migration staging remains authoritative; publication exposes only a complete copy and fails closed if the filesystem cannot guarantee no-replace behavior.
  Evidence: CodeRabbit review on FainNeito/ItemSignature#1 identified that `ATOMIC_MOVE` may replace the target despite the second existence check. Oracle JDK Files documentation states target replacement with `ATOMIC_MOVE` is implementation-specific, while `Files.createLink` creates a new directory entry and fails when it already exists (`java.nio.file.FileAlreadyExistsException`). Existing `LegacyConfigMigration.kt` stages a complete file beside the destination; existing JUnit 5 migration tests in `EnthusiaSignatureBrandingTest.kt` provide the fixture.
  Validation: the focused test was red because no no-replace publisher existed; the publisher now uses a hard link and the focused branding tests pass. Java 25 offline `clean verify` passed 55 tests with zero failures or errors; EARS and architecture checks passed. Live filesystem and upgrade testing remain pending.

- [x] **TDD-008** - Preserve the legacy namespaced signing command across the rebrand.
  Tag: TDD
  References: REQ-020, REQ-023; docs/implementation.md#persistence-compatibility
  Acceptance: `/itemsignature:sign` resolves to the existing signing command after startup, alongside `/enthusiasignature:sign` and `/sign`, with unchanged permission behavior.
  Evidence:
  - CodeRabbit review on FainNeito/ItemSignature#1 at 2026-09-23T13:13:53Z identified the lost legacy namespaced command; `git show origin/main:README.md` line 26 documents `/itemsignature:sign` as a supported fallback.
  - `src/main/resources/plugin.yml` declares the `sign` command under the renamed plugin, while `src/main/kotlin/net/enthusia/itemsignature/infrastructure/ItemSignaturePlugin.kt` registers its executor; `org.bukkit.command.CommandMap` is exposed by the project's Paper API for a fallback prefix.
  - Existing `src/test/kotlin/net/enthusia/itemsignature/EnthusiaSignatureBrandingTest.kt` uses `org.mockbukkit.mockbukkit.MockBukkit` and `org.junit.jupiter.api` to test startup and command registration.
  Validation: the focused registration test failed because `/itemsignature:sign` was absent while `/sign` and `/enthusiasignature:sign` resolved. Registering the existing command under the legacy fallback prefix made it green. Java 25 offline clean verify passed 55 tests with zero failures or errors; EARS and LayerRulesTest passed. Live Paper/Leaf command fallback remains in TESTING.md.


- [x] **TDD-009** - Add disabled-by-default owner-only tracker removal.
  Tag: TDD
  References: REQ-024; docs/implementation.md#persistence-compatibility
  Acceptance: TrackerRemovalTest proves default rejection, ownership, permissions, legacy and diary guards, preservation and reattachment.
  Evidence:
  - Existing infrastructure ItemService.track, ItemData.editable/redraw and ItemSignaturePlugin.onCommand establish atomic mutation and command boundaries.
  - TrackerRemovalTest reuses existing net.enthusia.itemsignature.infrastructure.*, net.enthusia.itemsignature.domain.Stat, net.kyori.adventure.text.Component, org.bukkit.Material, org.bukkit.inventory.ItemStack, org.junit.jupiter.api.*, org.junit.jupiter.api.Assertions.*, org.mockbukkit.mockbukkit.MockBukkit imports from baseline tests.
  - Paper PersistentDataContainer.remove and UUID ownership use the same local API as existing ItemData keys; no new production imports.


  Validation: removal-red.log records the retained-stat failure; clean verify passed all 57 tests, including LayerRulesTest, after implementation.

- [x] **TDD-010** - Add configurable repeated-victim protection.
  Tag: TDD
  References: REQ-025; docs/implementation.md#infrastructure
  Acceptance: enabled, disabled, expiry, melee and projectile scope and successful-increment-only timing are tested.
  Evidence:
  - Existing TrackingListener.onDeath and TrackingListenerTest use authoritative DamageSource and recorded projectile tracker IDs.
  - java.time.Clock and java.util.UUID are JDK APIs already used by ItemService and signing tests; all test imports are unchanged.


  Validation: farming-red.log records duplicate credit (expected 1, got 2); clean verify passed all 60 tests including architecture after implementation. Expiry, blocked-kill timing, different victims/killers, cross-weapon projectiles and disabled settings are covered.

- [x] **INFRA-001** - Document configuration, expose short aliases and package version 1.2.0.
  Tag: INFRA
  References: REQ-024, REQ-025, REQ-026; docs/implementation.md#infrastructure
  Evidence:
  - Current plugin.yml defines the admin command; Bukkit command aliases use the standard aliases list in that same schema. No new imports.
  - Current pom.xml and build.yml define the artifact version and CI upload path; README and TESTING describe installation and server acceptance.
  Validation: clean verify passed 60 tests and produced EnthusiaSignature-1.2.0.jar; focused branding tests verify both aliases; EARS, diff whitespace and layer gates passed. Live server acceptance remains in TESTING.md.

- [x] **TDD-011** - Add twelve item-bound tracker types.
  Tag: TDD
  References: REQ-027; docs/implementation.md#domain
  Acceptance: SpecificTrackerTest covers all IDs, material variants, attachment and increment guards, permissions and old unrestricted IDs.
  Evidence:
  - Existing domain.Stat, infrastructure.ItemService and SpecificTrackerTest reuse baseline imports and persistence boundaries.
  - Local Paper 1.21.11 API javap org.bukkit.Material confirms copper and other boot/axe/hoe/spear variants, ELYTRA, FISHING_ROD, FLINT_AND_STEEL, BOW, CROSSBOW, TRIDENT, SHEARS, BRUSH.
  - No new import paths; item family policy is framework-free string matching in domain.
  Validation: specific-red.log contains two missing-ID assertion failures; clean verify passes 62 tests including architecture. Lore normalization coverage now chooses an eligible item for each tracker.

- [x] **TDD-012** - Attribute successful equipment actions.
  Tag: TDD
  References: REQ-028, REQ-002, REQ-009; docs/implementation.md#infrastructure
  Acceptance: EquipmentActionTest verifies successful/cancelled actions, offhand and moved-slot identity, completed transitions and trident pickup persistence.
  Evidence:
  - Local Paper API javap verifies org.bukkit.event.entity.EntityShootBowEvent, org.bukkit.event.player.PlayerFishEvent, org.bukkit.event.player.PlayerShearEntityEvent, io.papermc.paper.event.player.PlayerShieldDisableEvent, org.bukkit.event.player.PlayerRiptideEvent, com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent, org.bukkit.event.world.PortalCreateEvent, org.bukkit.event.entity.EntityChangeBlockEvent, org.bukkit.event.player.PlayerInteractEvent, org.bukkit.inventory.EquipmentSlot, org.bukkit.entity.Trident and AbstractArrow.itemStack.
  - PaperMC/Paper c5eb0790 TridentItem.java.patch installs pickupItemStack after the launch event; BrushableBlockEntity.java.patch emits EntityChangeBlockEvent before completed brushing; PortalShape.java.patch attributes FIRE creation to the initiating entity.
  - PaperMC/Paper issue 13721 confirms hoes do not emit EntityChangeBlockEvent on 1.21.11: use an allowed interaction snapshot and next-tick farmland verification.
  - New test imports org.bukkit.*, org.bukkit.block.BlockFace, org.bukkit.entity.*, org.bukkit.event.block.Action, org.bukkit.event.player.*, org.bukkit.inventory.EquipmentSlot, org.mockito.Mockito.* are baseline API fixtures; new infrastructure javaPlugin scheduler wiring uses the existing org.bukkit.plugin.java.JavaPlugin adapter.

  Import evidence: local Paper API also verifies org.bukkit.entity.AbstractArrow, org.bukkit.entity.Player, org.bukkit.entity.Sheep, org.bukkit.entity.Trident, org.bukkit.event.Event, org.bukkit.GameMode, org.bukkit.Material, org.bukkit.event.EventHandler, org.bukkit.event.EventPriority, org.bukkit.event.Listener. Internal Stat/ItemService imports retain existing contracts.
  Validation: action-red.log records nine action-counter failures with no fixture errors; clean verify passes 71 tests including architecture after implementation.

- [x] **TDD-013** - Persist distance on worn equipment.
  Tag: TDD
  References: REQ-029; docs/implementation.md#application
  Acceptance: DistanceTrackerTest covers worn slots, gliding/ground separation, fractional carry, meter display, teleport/cancellation/riding/creative exclusions and bulk saturation.
  Evidence:
  - Local Paper API verifies org.bukkit.event.player.PlayerMoveEvent and org.bukkit.event.player.PlayerTeleportEvent, org.bukkit.inventory.EquipmentSlot.FEET/CHEST and PlayerInventory.getItem/setItem.
  - PlayerStatisticIncrementEvent documentation explicitly excludes movement statistics: use move coordinates instead of assuming stat events fire.
  - Existing ItemData LONG counters and CustomizationPolicy.nextCounter provide persistence and saturation; JDK double math and PersistentDataType.DOUBLE store fractional centimeters.
  - Tests reuse existing org.bukkit.*, org.junit.jupiter.api.*, org.mockito.Mockito.* and infrastructure/domain imports; fully qualified Adventure plain serializer already appears in lore tests.

  Import evidence: DistanceTrackingListener reuses net.enthusia.itemsignature.domain.Stat, org.bukkit.GameMode, org.bukkit.event.EventHandler, org.bukkit.event.EventPriority, org.bukkit.event.Listener and verified move/slot APIs above; java.math.BigDecimal is JDK meter formatting with no new library.
  Validation: distance-red.log records ground/gliding and fractional counter failures; clean verify passes 74 tests including architecture, saturation and exclusions after implementation.

- [x] **TDD-014** - Safely bridge native spear lunges across runtime versions.
  Tag: TDD
  References: REQ-030; docs/implementation.md#infrastructure
  Acceptance: native-event fixture proves active offhand attribution, cancellation and zero-power exclusion; missing event discovery and command availability are covered; actual newer API binary contract is checked.
  Evidence:
  - Official https://jd.papermc.io/paper/26.1.2/io/papermc/paper/event/entity/EntityLungeEvent.html and PaperMC/Paper main source confirm EntityLungeEvent(LivingEntity,int), getLungePower, Cancellable and EntityEvent base contract. Local 1.21.11 API lacks this class; cached 26.2 API provides it.
  - Test-only io.papermc.paper.event.entity.EntityLungeEvent fixture matches that verified contract and is excluded from production packaging; org.bukkit.entity.LivingEntity, org.bukkit.event.Cancellable, org.bukkit.event.HandlerList, org.bukkit.event.entity.EntityEvent are verified local Bukkit APIs.
  - Local LivingEntity javap confirms activeItem/activeItemHand; Bukkit PluginManager.registerEvent and org.bukkit.plugin.EventExecutor provide optional runtime wiring; Java ClassLoader/Class reflection are stdlib.
  - Remaining test/adapter imports reuse baseline org.bukkit.GameMode, org.bukkit.Material, org.bukkit.inventory.EquipmentSlot, org.bukkit.inventory.ItemStack, org.junit.jupiter.api.*, org.mockito.Mockito.* and project infrastructure/domain classes.

  Import evidence: LungeTrackingBridge uses existing net.enthusia.itemsignature.domain.Stat, org.bukkit.GameMode, org.bukkit.entity.Player, org.bukkit.event.EventPriority, org.bukkit.event.Listener, org.bukkit.plugin.java.JavaPlugin and the Cancellable/EntityEvent/EquipmentSlot contracts verified above.
  Validation: lunge-red.log records a native-event counter failure; focused discovery/command gating and full clean verify pass 77 tests including architecture. javap confirms the actual 26.2 build 124 native event binary contract; no live server/client proof is claimed.

- [x] **TDD-015** - Honour a signature lock marker set by other plugins.
  Tag: TDD
  References: REQ-032; docs/implementation.md#infrastructure
  Acceptance: an item with enthusiasignature:locked rejects sign and track with locked-item, automatic counters leave it unchanged, Diary behaviour and message stay as they were.
  Evidence:
  - Requested for the one-of-a-kind Crown of Sorrow lore item (2026-10-11). The marker is in a separate namespace so ItemData.validate never treats it as signature data.
  - Uses the existing PersistentDataContainer.has, NamespacedKey and InputFailure contracts already used by the Diary guard; no new imports.
  Validation: signature-lock-red.log records the missing rejection before implementation; full clean verify and the EARS validator pass after it.

- [x] **TDD-016** - Fall back to packaged defaults for missing messages and tracker labels.
  Tag: TDD
  References: REQ-033; docs/implementation.md#infrastructure
  Acceptance: a config written before locked-item existed shows the packaged sentence, not the key; a config missing a tracker entry still shows its packaged name and fallback icon.
  Evidence:
  - Found on SMP Test (2026-10-11): /sign on the Crown of Sorrow replied "locked-item". Bukkit's getString(path, def) returns def without consulting setDefaults, so every getString with an inline default bypassed the packaged config.
  - Uses the existing YamlConfiguration.getString(path) and setDefaults contracts; no new imports in production code.
  Validation: message-defaults-red.log records both failures before the change; full clean verify and the EARS validator pass after it.

- [x] **TDD-017** - Let a dedicated permission sign locked items.
  Tag: TDD
  References: REQ-034; docs/implementation.md#infrastructure
  Acceptance: with itemsignature.sign.locked a locked item can be signed (preview and confirm share ItemService.sign); /track and automatic counters still reject it; without the permission signing still returns locked-item.
  Evidence:
  - Requested so only Founders can sign the one-of-a-kind Crown of Sorrow (2026-10-11). Uses the existing Player.hasPermission and InputFailure contracts; no new imports.
  Validation: locked-sign-red.log records the rejection before implementation; full clean verify and the EARS validator pass after it.

- [x] **TDD-018** - Allow hex gradients in signature text.
  Tag: TDD
  References: REQ-035; docs/implementation.md#infrastructure
  Acceptance: `/sign --color #82bae6 <b><gradient:#c1ddf3:#82bae6>Everlights` previews and signs with per-character colors for a player with hex and quote; without hex it returns no-permission; named stops, phase arguments, fewer than two or more than eight stops return invalid-text.
  Evidence:
  - Player bug report "Support gradients for /sign --color" (2026-10-11). Uses Adventure's StandardTags.gradient(); named stops are excluded because `:red:` collides with the colon glyph syntax.
  Validation: gradient-text-red.log records the rejection before implementation; full clean verify (88 tests) and the EARS validator pass after it.

- [x] **INFRA-002** - Package and document item-specific trackers.
  Tag: INFRA
  References: REQ-027, REQ-028, REQ-029, REQ-030; docs/implementation.md#infrastructure
  Acceptance: twelve permission nodes and default labels are shipped, versioned artifact/CI match, commands and runtime limits are documented, canonical current base is checked and reviewable PR delivery is prepared.
  Evidence:
  - Existing plugin.yml/config.yml define permission and message schemas; pom.xml and build.yml define the canonical Maven artifact path. No behavioral proof/engine applies to these metadata/documentation edits.
  - Behavioral implementation has explicit TDD-011 through TDD-014 red/green evidence. Public Paper API contracts and current main are verified in those tasks.
  Validation: canonical offline Maven clean verify passed all 77 tests, zero failures/errors/skips, including LayerRulesTest. EARS and whitespace checks passed; shaded 1.3.0 JAR contains the three new adapters and excludes the native-event test fixture. SHA-256 819e636f1d93e303891b72ea4bba2a5f51c8054364296e465b3f47fc1c20315f. This is an unmerged local test artifact; no deployment or client acceptance is claimed.

- [x] **INFRA-003** - Prepare Halloween Nexo assets and signature usage with guild exclusion.
  Tag: INFRA
  References: REQ-010, REQ-031; docs/implementation.md#infrastructure
  Acceptance: Import fifteen byte-identical textures; reject glyph IDs, placeholders, Unicode and paths already present in fresh Nexo inputs; explicitly set is_emoji false; preserve all existing pack entries and font providers.
  Evidence:
  - Supplied HalloweenIcons bundle: content/nexo/Nexo/glyphs/crystal_creations/halloween_icons.yml and fifteen matching PNG textures (height 9, ascent 8).
  - Nexo official glyph/PAPI documentation: https://docs.nexomc.com/compatibility/placeholderapi and https://docs.nexomc.com/configuration/glyphs.
  - Existing TextRenderer.kt glyphToken/template and NexoBridge.resolve enforce per-player glyph permission independently of the emoji flag.
  - LumaGuilds NexoEmojiService.resolveEmoji and doesEmojiExist filter isEmoji; no guild permission/config/data changes are needed.
  - Fresh SMP Nexo pack and all five glyph catalogs downloaded read-only on 2026-10-05 for collision validation.
  - Importer uses Python stdlib argparse, hashlib, json, struct, pathlib, zipfile plus PyYAML safe loading with duplicate-key rejection. No runtime plugin imports are introduced.
  Routing: INFRA; no plugin behavior is changed, so behavioral prove/engine phases do not apply. Real negative collision exercises and full existing plugin verification remain required.

  Validation: 77 existing Maven tests pass (0 failures/errors/skips); 9 synthetic importer checks pass; EARS and git diff whitespace checks pass. Fresh production snapshot produces 15 byte-identical textures, preserves 1043 non-font entries and all existing font providers. Installed ItemSignature 1.1.0 bytecode confirms token syntax and Nexo permission checks; installed LumaGuilds 3.0.20 confirms non-emoji rejection, and Nexo 1.28 reads explicit is_emoji false. Source is prepared for review; no production write, regeneration or client acceptance is claimed.

- [x] **TDD-019** - Persist missing defaults and migrate exact stock help safely.
  Tag: TDD
  References: REQ-036; docs/implementation.md#infrastructure
  Evidence: ItemSignaturePlugin.loadSettings; Settings validation; org.bukkit.configuration.file.YamlConfiguration; org.junit.jupiter.api.Assertions and Test; org.mockbukkit.mockbukkit.MockBukkit; java.io.File; java.nio.file.Files and StandardCopyOption; stock messages from config.yml and git history.
  Acceptance: reload writes absent defaults without replacing explicit false/empty/custom values; obsolete stock help is refreshed, custom messages survive, repeated reload is byte-stable, invalid reload preserves file and active service.

  Validation: ConfigUpdateTest reproduced two behavioral failures before implementation (missing persisted default, overwritten custom help). Focused tests then passed; full Maven clean verify passed 90 tests with zero failures/errors/skips. Legacy startup now preserves the original source config while materializing defaults in the current copy. EARS and layer checks pass. No production configuration/JAR changes or restart performed for this source task.

- [x] **TDD-020** - Reduce repeated tracker metadata and lore work with bounded immutable memoization.
  Tag: TDD
  References: REQ-037; docs/implementation.md#infrastructure
  Evidence: ItemService.increment and incrementDistance read itemMeta twice; ItemData.validate/editable/redraw repeatedly decode signature and editable JSON; DistanceTrackingListener reads equipment for zero-distance moves; existing DistanceTrackerTest and ItemSignatureTest verify persistence/protection/rendering. org.bukkit.inventory.ItemStack and org.bukkit.inventory.meta.ItemMeta; net.kyori.adventure.text.Component; org.junit.jupiter.api.Assertions and Test; org.mockito.Mockito; org.mockbukkit.mockbukkit.MockBukkit; java.util.Collections and LinkedHashMap; net.enthusia.itemsignature.infrastructure.ItemData and ItemSignaturePlugin.
  Acceptance: one metadata read per increment, immutable cached stable lore, bounded eviction and bypass for large inputs, rotation-only events skip equipment, existing count/remainder/ownership/corruption/lore tests pass. No async Bukkit access or queued counter state.

  Validation: baseline focused suite failed three performance contracts (200 metadata reads for 100 increments; no stable decoded reuse; rotation read equipment). All five performance tests now pass, including character/entry-budget eviction, oversized bypass, mutation/corruption rejection and 32 signed items with 1280 distance updates. Full clean verify passes 95 tests, zero failures/errors/skips, including LayerRulesTest. EARS passes. This establishes operation reduction and preserved semantics, not production TPS gains; no production upload or activation performed.

- [x] **TDD-021** - Guard signed plants before vanilla pot conversion.
  Tag: TDD
  References: REQ-006, REQ-009, REQ-012, REQ-038; docs/implementation.md#infrastructure
  Acceptance: a signed plant retains the original item and gets one warning; damaged signatures fail closed; unsigned plants, imitation lore, prior cancellation and removals are untouched. No world-coordinate restoration or extra drops.
  Evidence:
  - io.papermc.paper.event.player.PlayerFlowerPotManipulateEvent: Paper 1.21.11 API javap and https://jd.papermc.io/paper/26.3/io/papermc/paper/event/player/PlayerFlowerPotManipulateEvent.html. Leaf 26.3 FlowerPotBlock.useItemOn calls the event with a copy before setBlockAndUpdate and consume; useWithoutItem returns a new stack, not the event copy.
  - Leaf 26.3 local protocol test with the original 1.3.6 package returned unsigned poppies on removal, break, destroy and explosion. ItemData.validate defines the signature fields; ItemSignaturePlugin.message uses the active configured renderer.
  - SigningFlowTest, ItemSignatureTest and TrackingListenerTest exercise net.enthusia.itemsignature.infrastructure.*, org.bukkit.Material, org.bukkit.inventory.ItemStack, org.bukkit.GameMode, net.kyori.adventure.text.Component, org.junit.jupiter.api.*, org.junit.jupiter.api.Assertions.*, org.mockbukkit.mockbukkit.MockBukkit, org.mockbukkit.mockbukkit.ServerMock, org.mockbukkit.mockbukkit.entity.PlayerMock. TrackingListener.kt provides org.bukkit.event.EventHandler, org.bukkit.event.EventPriority and org.bukkit.event.Listener.
  - ItemData.kt verifies org.bukkit.NamespacedKey and org.bukkit.persistence.PersistentDataType for an unrelated custom PDC test field.
  - org.bukkit.entity.Player: existing ItemSignaturePlugin message recipient; the event supplies its actor and exact placement stack.
  - pom.xml, README.md, .github/workflows/build.yml: package 1.3.7; upload the versioned release artifact rather than a stale fixed 1.3.3 path, failing CI if the file is absent.
  Validation: FlowerPotTest was red with 3 failed behavioral assertions, then all 5 passed. Clean verify: 100 tests (including the 3 architecture checks); 9 offline asset tests; 23 private Leaf checks over two boots. See docs/verification.md.
