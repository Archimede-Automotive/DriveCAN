# DriveCAN — Archimede Automotive

Native offline read-only diagnostics foundation for Ford Fiesta and OSSURET QS8 portrait Android screen. DriveHome remains the cockpit/launcher; DriveCAN is not a launcher.

## Status — 0.2.1 diagnostic build
- Limited Bluetooth Classic SPP (paired device) ELM-style transport and fixed allowlisted SAE J1979 Mode 01 sampling.
- Diagnostic UI, supported PID capability checks, unavailable/stale indicators; no fabricated Ford signals.
- No Ford enhanced PIDs, mileage, steering controls, HS/MS-CAN, QS8 CAN decoder, live IPC or DTC clearing is claimed.
- **Physical Fiesta/QS8/adapter compatibility has not been validated.**
- The original Ford display and all safety functions must remain installed.

## Security
No INTERNET permission; no external telemetry; no coding, control frames, ECU changes or mileage modification. Fixed bounded diagnostic probing only, user initiated while stationary. Source, quality, unit, timestamp and validity are part of the measurement contract.

## Release distribution
Only GitHub Releases (never Actions artifacts). The permanent existing drivecan signing key and SHA-256 certificate pin are checked in CI. APK and .sha256 checksum are published under immutable versioned tags, then independently verified for optional Google Drive mirror (DriveCAN-latest.apk). See [release setup](docs/RELEASE_SETUP.md).

[Actions](../../actions) · [Releases](../../releases)

## Project documents
- [Architecture and threat model](docs/ARCHITECTURE.md)
- [Protocol sources and limitations](docs/PROTOCOLS.md)
- [Vehicle validation / original Ford display audit](docs/VEHICLE_VALIDATION.md)
- [Roadmap](ROADMAP.md)
- [Project context](PROJECT_CONTEXT.md)

GT portrait interface, new vector app icon, independent source settings, real-sample fusion with expiry and optional OBD, local report sharing. QS8 decoder remains unverified; no CAN readings are fabricated. Visual comparison on QS8 pending.

Official approved PNG is stored in branding/drivecan-icon.png. CI generates legacy, round and adaptive launcher icons from the original artwork before compiling. No visual redraw.
