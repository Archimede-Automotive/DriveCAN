# DriveCAN project context

- Ecosystem: Archimede Automotive DriveHome (cockpit/launcher), DriveNav, DriveRoad, DriveWave, DriveLink.
- DriveCAN is a separate native Android OBD-II and CAN diagnostics application, **not** a launcher.
- Target: Ford Fiesta (exact year, generation, engine, ECU and connector support unverified); OSSURET QS8 portrait screen. Do not reference the older 8227L as the hardware target.
- Application ID: com.archimede.drivecan.
- Permanent signing key already configured in GitHub; keep the existing alias drivecan, and do not regenerate or change certificate.
- GitHub repository secrets expected: DRIVECAN_KEYSTORE_BASE64, DRIVECAN_STORE_PASSWORD, DRIVECAN_KEY_PASSWORD, DRIVECAN_KEY_ALIAS, AUTOMOTIVE_DRIVE_CONFIG; variable DRIVECAN_CERT_SHA256. Never log values.
- Only publish downloadable files via immutable GitHub Releases, never Actions artifacts. Private Drive mirror: DriveCAN-latest.apk.
- Safety: read-only, no ECU coding, mileage modification, DTC clearing, actuation, proprietary CAN frames or unsafe network probing. Preserve original display and vehicle warnings.
- No mandatory cloud and no external vehicle telemetry.
- v0.1.0: initial minimal Bluetooth Classic SPP + allowlisted OBD-II Mode 01 diagnostic sampling; no IPC exposed until certificate-authenticated Binder contract is reviewed.
- Unit tests and CI builds are not proof of compatibility with the actual car or adapter.

- v0.2.0: approved GT mockups guide the portrait UI; CAN-BUS preferred when verified, OBD optional. Never show mockup readings as actual values. No verified QS8 transport yet.

- v0.2.1: official approved DriveCAN artwork, preserved PNG, generated legacy/round/adaptive icons. Package and signer unchanged.

- v0.2.2: approved red GT dashboard original frozen in DriveHub; visual acceptance pending. Real data only; no DTC clearance/reading or continuous monitoring added.
