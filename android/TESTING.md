# Experimental Android companion 1.4

This is a test release, not universal phone control. It opens the published JARVIS site; the new web controls require separate publication of the matching web changes.

## Implemented
- Device-native installed-app selection and approval before launching.
- Optional accessibility session restricted to YouTube accessible elements.
- Native consent before sending screen text to the AI and before every click/text entry.
- One-use 30-second screen grants; screen changes and emergency stop invalidate approval.
- Six-action limit, two-minute session timeout and visible native STOP control.
- Other apps' screen access, passwords and sensitive actions remain blocked.

## Checked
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

## Signing
Build with JAVA_HOME, ANDROID_SDK, JARVIS_KEYSTORE and JARVIS_STORE_PASSWORD. Keep the signing key/password outside source control. The experimental APK uses a temporary key and will not update an earlier differently signed installation; uninstall the old app first (which clears its local app data).