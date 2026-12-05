# Experimental Android companion 1.6

This is a test release, not universal phone control. It opens https://jarvis-bsg.lovable.app; the published route bundle was checked on December 5, 2026 and contains the phone bridge, installed-app opening tool and app picker. This release changes only the native companion and needs no additional web publication.

## Implemented
- Retry exact-origin bridge offers until the signed-in page sends a command; stop/navigation allow reconnection. A port offered before login no longer prevents later offers. Active commands are not interrupted by retries.
- Named app launches target the exact confirmed installed launcher component, with a fresh enabled/exported check, rather than re-resolving a package-level launch intent. Work-profile apps outside JARVIS's current Android profile remain unavailable.
- Standalone typed/voice “open YouTube” commands do not need an AI reply; level 4+ and explicit approval are still required.
- Exact installed-app label/package-alias lookup, a chooser for multiple matches, and official website fallback only when no installed match exists. Unknown websites are never guessed; failed/declined launches never trigger fallback.
- Official-site fallback uses an explicitly selected default phone browser, never an app deep link. Opening does not connect an account or make a game playable in the browser.
- Device-native installed-app selection and approval before launching.
- Optional accessibility session restricted to YouTube accessible elements.
- Native consent before sending screen text to the AI and before every click/text entry.
- One-use 30-second screen grants; screen changes and emergency stop invalidate approval.
- Six-action limit, two-minute session timeout and visible native STOP control.
- Other apps' screen access, passwords and sensitive actions remain blocked.

## Checked
- Version 1.6: all 72 web tests passed; native bridge/name/policy/token regression checks passed; all Android sources compiled against API 34; APK v2/v3 signatures and archive integrity verified. Packaged versionCode 7/versionName 1.6, current live address, bridge retry class, direct component launch and 55-site catalog verified. Signed-in browser app picker → level 4 → typed open command → approval → simulated native response → result/log checked without runtime errors. The simulation is not a real-phone launch test.
- Version 1.5: 72 web tests passed; Android Java sources compiled against API 34 and native name/policy tests passed; generated catalog contains 55 approved official sites. Signed-in standalone opening, web approval, log readback, level-3 rejection and decline checked with simulated native responses; no browser runtime errors. JARVIS_v6.apk compiled, signed with a new temporary external key, and delivered December 4, 2026; v2/v3 signatures, archive integrity, current site address and packaged catalog verified. Native safety tests rerun successfully. Matching web changes still need separate publication; real-phone execution remains untested.
- 65 app tests, native PhonePolicy/ScreenGrant checks, Java compilation and APK signature verification.
- Signed-in web controls and audit readback with explicitly simulated native replies; mobile-width layout inspected.

## Not checked
Installation, real microphone input, installed-app launching, YouTube screen access and public comment submission on an Android phone. No emulator or phone was available. The latest-video example is not verified end-to-end, and returning to JARVIS may interrupt a screen workflow. Do not call this release error-free or production-ready.

## Real-device acceptance
1. Use a test device/account; do not test with a real public comment initially.
2. Publish matching web controls separately, sign in, select an installed app under Access → Choose apps, and set level 4.
3. Confirm launch requests; reject one and verify nothing opens.
4. Optionally enable JARVIS through YouTube access → Android accessibility settings after reading the consent notice.
5. Launch YouTube with approval. Check the visible STOP control, explicit read consent, action previews and screen-change rejection.
6. Before any public comment, independently select the channel/video, check upload order and exact text. Decline first and verify nothing submits. Submit only with a fresh explicit approval; verify the posted comment in the app before declaring success. Do not retry an unverified submission.
7. Change foreground app, wait out the approval, and press STOP; ensure all stale actions are rejected.
8. Type then speak “open YouTube” with YouTube installed; confirm the native prompt and verify YouTube comes to the foreground. Repeat with an arbitrary installed app's exact displayed label.
9. On a test device without YouTube installed, repeat the command and verify the fallback prompt shows https://www.youtube.com and opens that page in the default browser. Decline first; nothing must open. Try an unknown app name; no URL should be guessed.
10. At level 3, both commands must be rejected. Test two installed variants, uninstall between request/approval, no default browser, STOP, and sign-out while awaiting approval. Do not claim native launch verification from web simulations.

## Signing
Build with JAVA_HOME, ANDROID_SDK, JARVIS_KEYSTORE and JARVIS_STORE_PASSWORD. Keep the signing key/password outside source control. Version 1.6 uses a new temporary external key because the previous release's signing credentials are unavailable. It will not update an earlier differently signed installation; save important memories before uninstalling the old app (which clears its local app data).