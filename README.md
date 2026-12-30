# Ad Shield

Ad Shield is a small Android app that blocks many ad and tracking domains for games and other apps. Turn blocking on with the main switch. If an app stops working or rewards do not appear, add that app under **Apps that bypass**.

Ad Shield is based on [personalDNSfilter](https://github.com/IngoZenz/personaldnsfilter) by Ingo Zenz and is licensed under GPL-2.0. The original DNS and VPN engine is retained. This fork adds a simpler home screen, a setup checklist, clearer paths to the existing bypass selector and request log, Ad Shield branding, fresh-install defaults, and a release build workflow.

## First-time setup

1. Turn blocking on and allow the Android VPN connection when asked.
2. Open **Setup checklist**. In VPN settings, tap the gear next to Ad Shield and turn on **Always-on VPN**.
3. Set the app battery use to **Unrestricted** so Android is less likely to stop it in the background.

Autostart and filtering are enabled in the fresh-install configuration. The bundled filter sources update every seven days. Existing saved configuration is kept when upgrading.

## Build

Use JDK 17 and Android SDK platform 36 with build-tools 36.0.0. Then run:

```sh
./gradlew assembleRelease
```

A local release can use `../signing.properties` with `storeFile`, `storePassword`, `keyAlias`, and `keyPassword`. If that file is absent, Gradle configures an unsigned release build.

The GitHub Actions workflow builds on pushes to `master` and on manual runs. Optional repository secrets `KEYSTORE_B64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, and `KEY_PASSWORD` enable signing. The workflow uploads the APK artifact and publishes it to the `v0.1.0` GitHub release.
