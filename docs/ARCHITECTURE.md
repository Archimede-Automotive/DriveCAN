# DriveCAN architecture and security model

## Proposed layers
1. Android UI for setup/diagnostics optimized for the QS8 portrait screen; no cockpit duplication.
2. Interface discovery and transport adapters: Bluetooth Classic SPP first; USB, BLE and QS8 vendor decoder gated on documented access.
3. Single-owner transport coordinator; serialized, rate-limited, bounded read-only requests.
4. Protocol decoders: SAE J1979 standard OBD-II first, later Ford enhanced only after vehicle identification. No guessed PIDs, formulas or CAN IDs.
5. Measurement model with source, units, value, timestamp, validity and quality: REAL, CALCULATED, ESTIMATED, UNAVAILABLE, STALE.
6. Future versioned local Binder/AIDL IPC restricted by verified UID/package and signing certificate allowlist, not mere package names. Start with no exported service.
7. DriveHome consumes available verified values, while DriveNav, DriveWave and DriveLink are explicitly authorized and independently integrated.

## Security gates
- Do not assume a generic ELM327 adapter can passively read full CAN or access MS-CAN. Adapter identity strings can be spoofed.
- No telemetry, passwords, MAC addresses or VIN in diagnostics exports.
- No automatic DTC clearing or active actuation.
- Show a measurement only after a validated response to an approved request. Never map failure or missing values to zero.
- Never remove the original Ford display without an inventory and demonstration that all relevant original functions and safety indications survive.
- No automatic retry storms on a disconnected or unresponsive ECU.
- Restrict UI interactions with vehicle transport to safely parked operation; v0.1.0 is a development diagnostic, not replacement instrumentation.

## Ecosystem audit
DriveHome and DriveLink use native Kotlin and Jetpack Compose, Android SDK 35, Java 17 and Gradle 8.9 CI. DriveRoad has a separate Android adapter and backend. DriveNav has Android Actions and extensive design/context documentation. DriveWave is much less developed. Signing keys vary between apps: no assumption of shared signer.

## Door status foundation — 2026-12-30
See [DriveCAN → DriveHome v1](DRIVECAN_DOOR_STATUS_V1.md). The disabled NWD G5 provider and independent external OBD provider share a read-only door snapshot boundary; existing Mode 01 transport and GT dashboard remain unchanged. No exported service or OEM IPC has been enabled.
