# Server acceptance checks

Run automated tests with `mvn clean verify` before testing on Paper/Leaf 1.21.11.

1. Start with EnthusiaSignature alone. As a non-op, use `/sign`, read the permanent warning/preview, then `/sign confirm`. Confirm the item stays unchanged before confirmation, then gains the name and date. Retry signing and verify rejection. Verify EnthusiaSignature registers no `/lore` command.
2. Trade/drop the signed item, reconnect and restart. Confirm the original signer and date remain. Confirm no command can replace the signature.
3. Test VIP standard colors, Premium hex and quotes, and an unprivileged player. Check the name color and italic quote with a client. Confirm quotes cannot inject new lore lines.
4. Try `Admin`, `A<red>dm</red>in`, `A d m i n`, fullwidth `Ａｄｍｉｎ`, newline tags and private glyph characters. Verify edits are rejected atomically.
5. Install DiaryKeeper. Give a real diary, then try signing and each tracker, including as operator. Confirm the diary's lore and identity remain byte-for-byte unchanged. Repeat with a diary while DiaryKeeper is absent.
6. Give an EnthusiaLoreItems item. Preserve its existing lore, sign it and attach a tracker. Confirm its instance identity and custom model/display name remain intact. Exercise its normal ownership/tracking behavior afterward.
7. Attach each tracker. Mine blocks, kill a mob, and win a PvP fight. Confirm only the selected stat changes. Verify cancelled/protected block breaks and creative actions do not count under defaults.
8. Fire a tracked bow/crossbow, switch to a tracked sword before impact, and verify only the bow increments. Move the bow to another inventory slot and repeat. Drop it before impact and verify no different item is credited.
9. With Nexo and its pack installed, configure the actual glyph IDs. Try `:id:`, `%nexo_id%`, and `<glyph:id>` with and without the Nexo glyph permission. Confirm font/texture rendering, icon fallback for a missing ID, and that arbitrary MiniMessage tags do not execute.
10. Change settings and use `/enthusiasignature reload` (and verify the legacy `/itemsignature reload` still works). Invalid date/timezone/limits or malformed YAML must reject the reload while previous settings keep working. Existing signatures retain their original rendering/date; future signatures and tracker redraws use new formats.

Automated tests simulate Paper with MockBukkit; they do not replace real-client Nexo resource-pack validation or tests of other plugins' future canonical item refreshes.
11. Upgrade an affected 1.0.0 item with duplicated lore to 1.1.0. Perform a matching tracked action. Verify a single managed block, preserved custom lore/signer/date/counter, and no recurrence after repeated actions or restart. Test melee mob and PvP kills in Survival.

12. Preview signing, change the item or slot, and confirm: nothing signs. Repeat after 30 seconds, cancellation, permission removal, and reload. Test a quote with <red>, <#FF0000>, italic and glyph tags; legacy ampersand input must fail. Verify confirmation retains the reviewed message and original external lore.

13. On a copy of a server with `plugins/ItemSignature/config.yml`, remove the old JAR and start only EnthusiaSignature. Confirm the old config is unchanged, `plugins/EnthusiaSignature/config.yml` contains the same custom values, both admin command names work, existing signed/tracked items retain their `itemsignature:*` data, and LuckPerms grants still apply. Repeat with a custom new config already present; it must not be overwritten. Never test first-run migration against the sole production copy.


14. With removal disabled, verify /track remove changes nothing and is absent from tab completion. Enable settings.tracking.allow-removal, reload using /esign reload, and remove a tracker you placed. Confirm signature, custom lore and external identity survive, and a new tracker starts at zero. Trade a tracked item and verify the recipient cannot remove it; test an old tracker without tracker_owner, a diary and a player denied itemsignature.track.remove.
15. With anti-farming enabled, kill the same player twice with a tracked weapon. Only the first should count. Switch weapons or use a bow against that same victim; no further credit until cooldown-seconds expires. A different victim or killer must count independently. Disable protection and verify repeated credit; reload must preserve active cooldowns, restart resets them. Confirm mob and block counts still work.

16. Grant each new itemsignature.track.<id> permission independently. Hold its matching item to attach; reject wrong items and verify filtered tab completion. Wear tracked boots/elytra, exercise walking and gliding, and check meter display, fractional carry, transfers/restart, cancellations, teleports, swimming/riding, creative exclusions and saturation.
17. Use each action tracker on a real Paper/Leaf server: multishot arrows versus crossbow fireworks; fishing catch versus bite/cast/hooked entity; sheep versus mooshroom shearing; actual shield disable; riptide versus throw. Throw/recover a tracked trident repeatedly, including loyalty, slot switches, offhand and cancelled spawn, to verify pickup metadata and signatures persist.
18. Ignite nether portals with tracked flint and steel in either hand; reject ordinary fire, cancelled creation and destination portal generation. Till multiple soil types and confirm only actual farmland increments once. Finish suspicious sand/gravel brushing and verify only completion counts. Test an offhand brush; holding two brushes is ambiguous on the older event and must not credit the wrong one.
19. On Paper 1.21.11, verify unsupported lunge attachment gives a clear message and all other trackers remain available. On a runtime supplying native EntityLungeEvent, use a Lunge-enchanted spear in each hand and verify one count per activation, not ordinary attacks; cancelled or zero-power lunges must not count. API-contract checks and a native-event fixture are not live client acceptance.
20. Repeat new tracker actions on a real Diary and an EnthusiaLoreItems item, exercise that plugin's own canonical refresh, and verify signatures, custom lore, identity, models and item ownership. Tracker removal stays disabled by default; when enabled, it discards distance fractions as well as counts and only works for the recorded placer.

Performance acceptance for 1.3.6: on staging with the intended Paper runtime, exercise many signed tracked boots/elytras plus mining/combat and capture a comparable Spark profile during busy play. Verify live stat lore, item swaps/transfers, external lore edits, reload, restart persistence and corrupt-data rejection. Unit operation-budget and 32-item workload tests establish reduced duplicate reads and bounded immutable decoding; they do not establish a server TPS gain or eliminate per-action lore redraw cost.

## Flower pot regression
- Sign and confirm one named poppy in survival. Check that using it on an empty flower pot leaves the same poppy in its original hand with the full components, the pot empty and one private warning. Repeat in the off hand with a sapling, then after reload and server save/restart.
- Confirm an earlier protection denial gives no second message. Try the same pot with an unsigned plant, remove it, and try breaking it. Only the ordinary drops should exist. Repeat with a hopper below the pot and after an explosion; never mint another signed stack.
- A third-party mechanic that skips Paper's flower-pot manipulation event needs separate verification.
