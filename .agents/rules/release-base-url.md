---
trigger: always_on
description: Mandatory pre-release BASE_URL verification for Te-Ecclesia-mobile builds
---

# Mandatory Pre-Release `BASE_URL` Check

Before running **any** release build (`bundleRelease`, `assembleRelease`, iOS Release/Archive, or preparing artifacts for Google Play / App Store):

1. **Always read `local.properties` first** and verify that the active (uncommented) `BASE_URL` is the **production HTTPS URL** and **NOT** a local/LAN address (such as `http://192.168.*`, `http://localhost*`, `http://10.0.*`, or `http://127.0.0.1*`).
2. **If `BASE_URL` points to a local address**, STOP and switch the active line in `local.properties` to the production `BASE_URL` (or ask the user if unsure) **before** running `bundleRelease` / `assembleRelease`.
3. **For iOS release builds**, also check `iosApp/Configuration/Config.xcconfig` and ensure it does not override `BASE_URL` with a local/LAN URL.
4. **Never** hand over or upload a release `.aab`, `.apk`, or `.ipa` built with a local `BASE_URL`.
