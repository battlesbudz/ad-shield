# Ad Shield

Ad Shield is licensed under GPL-2.0 and is based on [personalDNSfilter](https://github.com/IngoZenz/personaldnsfilter) by Ingo Zenz.

Ad Shield is a small Android app that blocks many ad and tracking domains for games and other apps. Turn blocking on with the main switch. If a game breaks or rewards do not appear, open **This game broke**.

The Fix-it Doctor uses recent per-app blocked-site attribution to offer a 10-minute fix for selected domains or a 60-second reward pass that allows all sites for one app. Fixes auto-revert after expiry; kept fixes remain until removed. It offers at most 25 domains, and excludes hosts downloaded from malware-only sources. Android may report a shared system owner, and attribution is unavailable on Android versions below 10.

The Fold 6 field test reported version 0.1.0 installed, easy permissions, the VPN key icon, and a few minutes of Mystery Dumpling play with no ads. The blocked log showed blocked traffic. Reboot proof is pending.

APK size: 0.1.0 was 634K (649,019 bytes); 0.2.0 was 650K (664,625 bytes), a +15,606-byte increase for the Fix-it Doctor, under the 700K target.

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

The GitHub Actions workflow builds on pushes to `master` and on manual runs. Optional repository secrets `KEYSTORE_B64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, and `KEY_PASSWORD` enable signing. The workflow runs unit tests, uploads the APK artifact, and publishes it to the `v0.2.0` GitHub release.
