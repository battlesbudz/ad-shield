# Ad Shield

Ad Shield is a personal experiment by a parent of two children. One begged for an ad blocker; the younger one rage-quits when ads interrupt a game. Games the kids like became so bloated with ads that they were nearly unplayable, and downloads are sold with ads in them. Parents often cannot tell which servers a game contacts. This project tries to flag fishy and known-bad addresses and notify a parent when an indicator appears.

The device is a small, slow tablet. The priorities are a small app, safety, transparency, and blocking that actually works. X-ray records destination counters on-device; it does not use an account, cloud service, or analytics.

Ad Shield is licensed under GPL-2.0 and is based on [personalDNSfilter](https://github.com/IngoZenz/personaldnsfilter) by Ingo Zenz. The `stalkerware-indicators` list is from [AssoEchap/stalkerware-indicators](https://github.com/AssoEchap/stalkerware-indicators), licensed CC BY 4.0.

## Status interface

Companion apps signed with the same key can read Ad Shield status through the read-only status provider using a signature permission. The interface exposes status only and has no remote toggle.

## X-ray

Open **X-ray: where apps talk** from the main screen. It groups DNS destinations by the app attribution already used by Fix-it Doctor. X-ray keeps app first/last seen times, category counts, and up to 200 domains per app for 30 days in the app work directory. Writes are batched and throttled.

Allowed traffic is recorded when the owner is already known or when an active Doctor rule needs the existing owner lookup. X-ray does not make a new `getConnectionOwnerUid` call just to label an allowed query. Some allowed traffic can be absent when Android cannot match a request to an app or reports a shared system owner.

Categories use these exact rules, in order: a domain found in `MALWARESOURCES.TXT` is **known-bad** and names its catching list; otherwise a suffix match in the bundled company map uses that map's ads or trackers category; otherwise a blocked domain is **ads**; otherwise it is **unknown**. Company matching is suffix-only on DNS label boundaries. Unmapped domains stay unknown. Known-bad lists are blocking lists too, so enabling one can block its domains; this does not add a separate X-ray blocking rule.

In 0.3.2, X-ray records blocked destinations in the shared filter path and lists all installed apps. Some allowed destinations may still be missing when Android cannot match a request to an app; unknown stays unknown. Company names use an Exodus Privacy tracker snapshot (ODbL 1.0), curated suffixes, and HaGeZi native tracker lists (GPL-3.0), downloaded unmodified at runtime. Data sources are Exodus Privacy tracker data (ODbL 1.0, bundled snapshot), HaGeZi native tracker lists (GPL-3.0, downloaded unmodified), AssoEchap stalkerware indicators (CC BY 4.0), and personalDNSfilter upstream.

X-ray lists requested and granted camera, microphone, location, contacts, and storage permissions. A flag is a reason to look, not an accusation. Known-bad notifications are limited to one per app per day, respect each app's mute switch and Android notification permission. Other activity appears in the in-app digest.

## Limits

Ad Shield sees DNS domain names and the app Android attributes to a request. It cannot see inside encrypted traffic. It cannot prove a negative: an app may use its own encrypted DNS, direct IP addresses, or a domain that also serves ordinary traffic. **No known-bad destinations seen** means only that no matching destination was recorded. It never means an app is safe or has no spyware.

## Fix-it Doctor

Fix-it Doctor uses recent per-app blocked-site attribution to offer a 10-minute fix for selected domains or a 60-second reward pass that allows all sites for one app. Fixes auto-revert after expiry; kept fixes remain until removed. Doctor offers at most 25 domains and excludes hosts downloaded from malware-only sources. Attribution is unavailable on Android versions below 10 and can be ambiguous for shared system owners.

## APK size

Version 0.2.0: 664,610 bytes. The target for 0.3.0 is under 764,610 bytes. Version 0.3.0: 675,333 bytes (+10,723 vs. 0.2.0); rebuilds may differ by a few bytes.

## First-time setup

1. Turn blocking on and allow the Android VPN connection when asked.
2. Open **Setup checklist**. In VPN settings, tap the gear next to Ad Shield and turn on **Always-on VPN**.
3. Set the app battery use to **Unrestricted** so Android is less likely to stop it in the background.

Autostart and filtering are enabled in the fresh-install configuration. The bundled filter sources update every seven days. Existing saved configuration is kept when upgrading, with the retired `1Hosts-light` entry removed while preserving other list choices. 1Hosts Lite was removed from the defaults because it has been unmaintained since 2026-09-03; the other defaults cover it. Fresh installs enable the existing NetAPI compromised source and the AssoEchap stalkerware-indicators source; these malware-only sources populate `MALWAREHOSTS.TXT` for Doctor exclusion and `MALWARESOURCES.TXT` for X-ray source names. To opt in on an existing installation, enable these sources in list settings.

The AssoEchap source is downloaded from https://raw.githubusercontent.com/AssoEchap/stalkerware-indicators/master/generated/hosts. It is a plain domain-per-line list accepted by the existing host parser.

## Build

Use JDK 17 and Android SDK platform 36 with build-tools 36.0.0. Then run:

```sh
./gradlew assembleRelease
```

A local release can use `../signing.properties` with `storeFile`, `storePassword`, `keyAlias`, and `keyPassword`. If that file is absent, Gradle configures an unsigned release build. CI handles release signing and publishes the APK.
