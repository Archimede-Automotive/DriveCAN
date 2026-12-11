# DriveCAN — release and private Drive provisioning

This repository is private. Provision a new permanent Android signing key on a trusted local machine; do not generate or store private keys in the repository, CI logs, chat, or a public folder. Keep the original encrypted PKCS12 and password backed up securely.

## Setup
Install GitHub CLI (`gh`), Java JDK (`keytool`), OpenSSL, Python 3 and Bash. Authenticate locally with `gh auth login` using an account authorized to manage Actions secrets and variables in Archimede-Automotive/DriveCAN. Run from a clone:

```bash
bash scripts/setup-release-credentials.sh "$HOME/.archimede-keys/drivecan.p12"
```

If the existing automotive rclone configuration is available as a secure local file, optionally pass its path as the second argument. The script validates the dedicated drive.file remote and pinned folder before adding a missing repository secret. Never print its contents or copy the credentials into source code. If using the organization's existing AUTOMOTIVE_DRIVE_CONFIG secret, grant DriveCAN access in organization settings; no second OAuth authorization or new folder is required.

The setup script uses the same PKCS12 password for both store and key (required by the usual Java PKCS12 provider) and alias drivecan. It does not replace existing signing secrets or a permanent certificate pin. On partial failure retain the original local keystore; rerun only with the same file and password. It cannot verify the values of existing write-only secrets.

## Required GitHub settings
Secrets: DRIVECAN_KEYSTORE_BASE64, DRIVECAN_STORE_PASSWORD, DRIVECAN_KEY_PASSWORD, DRIVECAN_KEY_ALIAS, AUTOMOTIVE_DRIVE_CONFIG (repository or authorized organization secret).
Variable: DRIVECAN_CERT_SHA256 (lowercase hexadecimal public certificate fingerprint, not a secret).

## Release integration (not yet enabled)
Use application ID com.archimede.drivecan. First review the public certificate fingerprint and pin it independently in the release workflow and any client verifier. Build, run tests, sign using permanent key, verify the package, exact signer and release asset SHA-256, publish a versioned immutable APK in GitHub Releases. Only then mirror the verified APK.

The prepared script `scripts/sync-latest-apk.py DriveCAN` expects DRIVECAN_CERT_SHA256, AUTOMOTIVE_DRIVE_CONFIG, authenticated GH_TOKEN and Android apksigner/rclone. It copies only the latest verified released APK to the existing dedicated private Drive folder as DriveCAN-latest.apk, verifies the returned MD5 and refuses certificate or release digest mismatches. Do not execute it until the application and signed release exist. Use serialized release/mirror jobs, and independently compare the workflow's pinned certificate with the configured variable before passing it to the script. No signing or mirror workflow has been activated by this setup commit.

No telemetry, OBD commands or CAN-BUS operations are implemented by this setup.
