# JITBreak manager branch

This branch (`jitbreak`) is the manager build used by
[JITBreak](https://github.com/CommandPrompt-Wang/JITBreak-Huawei-Nova5) for the
Huawei nova 5 (SEA-AL00, Kirin 810, kernel 4.14.116, SukiSU-Nova kernel module
35204, UAPI 7).

It is upstream `main` plus one fix: logs saved to the public Download folder
go through MediaStore on Android 10+, so saving the module-install / kernel-flash
log no longer fails with `EACCES` (and no longer crashes the manager).

Notes:

- The JITBreak-specific build is released at
  <https://github.com/CommandPrompt-Wang/SukiSU-Nova/releases/tag/jitbreak-35199>.
  The official manager (v3.0.0, 35000-6) bundles a uapi 6 `ksud` and cannot be
  used with the JITBreak kernel module (35204-7, UAPI 7); update to this build
  instead.
- Build with your own signing key (pass `KEYSTORE_FILE`, `KEYSTORE_PASSWORD`,
  `KEY_ALIAS`, `KEY_PASSWORD` as Gradle properties, see `manager/sign.example.properties`).
  The build published by JITBreak is signed with the JITBreak key
  (certificate SHA-256 `9c537bc759003ca6fdeabcd507caf09ec4bd0c5bdbc9faa36eb747215aa21847`,
  DER size 835 bytes), which is not the upstream release key.
- The JITBreak build bundles `ksud` built from this repository's
  `userspace/ksud`, so its UAPI matches the kernel module.
- Because the manager is verified by the kernel against a certificate, after
  installing this build register it as a dynamic manager with
  `ksud manager add com.sukisu.nova <cert-size> <cert-sha256>` and
  `ksud manager set-enabled true` (see the JITBreak README).
