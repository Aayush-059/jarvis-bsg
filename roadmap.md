# Current Android release
- [x] Build and share Android 1.6/JARVIS_v7.apk with late-sign-in bridge retries and exact installed-launcher targeting; native regression checks, all 72 web tests, Android compilation, APK v2/v3 signatures/archive/catalog/address and published phone-controls bundle verified. Signed-in browser approvals checked with simulated phone replies, not actual device execution. A new temporary signing key requires uninstalling the old app (clears local data).
- [ ] Verify the reported installed-app failure on the user's phone (blocked: app name/error details and a real Android device are not available here).
- [x] Add name-based phone app opening with approved official website fallback, including a shared text/voice command path and honest launch results; Android source version 1.5.
- [x] Validate 72 app tests, Android Java compilation/native policy checks, generated 55-site catalog, and signed-in typed command → approval → simulated native response → log readback; level-3 rejection and decline verified, no browser runtime errors, latest preview build OK.
- [x] Build and deliver Android 1.5 as JARVIS_v6.apk: Java compilation, native safety tests, APK signature/archive integrity, current published address and 55-site packaged catalog verified. Uses a new temporary signing key; older differently signed installations must be uninstalled first (clears local app data).
- [ ] Test Android 1.6 on phones (blocked: actual microphone, installed-app detection, default-browser fallback, and foreground launch readback require a real Android device; matching published controls are now verified in the live site bundle).

# JARVIS additions
- [x] Add experimental Android installed-app picker, approved launches, exact-origin native bridge, optional YouTube accessibility read/click/type, native action confirmation, single-use 30-second screen grants, six-action bounds, session timeout and visible STOP. No unrestricted phone access.
- [x] Validate Android foundation: 65 app tests passed, native policy/grant tests passed, Android compilation and APK v2/v3 signature verified; signed-in UI app selection/audit checked with explicitly simulated native replies and phone-width controls inspected; latest build OK.
- [ ] Verify Android YouTube tasks end-to-end, including channel/latest-upload identity and public comment readback (blocked: no real Android phone/account screen available; native screen actions and microphone unverified). Returning to JARVIS may be needed; continuous cross-app execution is not established.
- [x] Activate Android web controls on published site: December 5 live route bundle contains the exact-origin bridge, Android opening tool and app picker; no web changes or additional publication needed for native version 1.6.
- [x] Expand popular website/service/game destinations: 55 official destinations, searchable Services tab, permission checks and confirmation.
- [x] Expand installed Windows launch support: Edge, Chrome, Firefox, Spotify, Discord and Steam via fixed installation paths; screen control remains Calculator/Notepad/Paint only. Real Windows execution untested.
- [ ] Set up individual-user service connections (blocked: no workspace OAuth clients configured for Gmail, Calendar or Slack; broader services require their own supported authorization).
- [x] Validate before publication: 52 app tests and 25 helper tests passed; signed-in browser opening, approval, log readback and level-1 rejection checked; latest build OK. Non-owner Google exclusion tested in policy, not through a second real account.
- [ ] Universal mobile app/game control (not promised: Android app isolation and service/game restrictions apply; this pilot supports only opt-in YouTube accessible elements). No anti-cheat or platform restriction bypass.
- [x] Publish current JARVIS at the user's explicit request: deployment requested for https://jarvis-bsg.lovable.app; subsequent browser visit returned 200 and displayed current sign-in and developer credit. Individual-account connections and real-device checks remain limitations.
- [x] Walk through available live flows: requesting owner's restored session accepted, sign-out returned to sign-in, microphone recognition and mute controls available, confirmed Wikipedia opening reached its real main page and log readback worked. Password/Google sign-in and actual phone audio remain unverified.
- [ ] Complete conversational/voice-command walkthrough (blocked: live chat request returned HTTP 200 but no assistant reply; preview logs show AI Payment Required/402; real microphone requires a phone). No model response or voice-driven action claimed successful.
- [x] Rebuild and deliver the Windows ZIP pointing to https://jarvis-bsg.lovable.app; ZIP integrity and packaged address verified (real Windows execution untested).
- [ ] Connect Slack (blocked: user declined the Slack connection card).
- [x] Add live web search with sources.
- [x] Add screenshot understanding and confirmed Windows click/type actions.
- [x] Run safety tests and verify available end-to-end flows.
- [x] Publish JARVIS to https://aayush-jarvis.lovable.app.
- [x] Verify live site: passcode unlock, Gmail and Calendar connections respond.
- [ ] AI replies on live site blocked: AI gateway returns "credits used up" (402) despite 3.10 daily credits remaining. Blocked on credit top-up or daily reset (00:00 UTC).
- [ ] Voice walkthrough on a real phone/mic (cannot test headless).

## Multi-user JARVIS
- [x] Enable Lovable Cloud (retry after https://status.lovable.dev clears)
- [x] Sign-in: Google + email/password, with password reset
- [x] Profiles (name) per user; preferred voice later
- [x] Roles table: Aayush = owner/admin (keeps own Gmail/Calendar), everyone else = user
- [x] Per-person data (memory, audit log) isolated by account
- [ ] Later: each user connects their own Google (needs Google developer app setup)
