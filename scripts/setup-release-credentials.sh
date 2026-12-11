#!/usr/bin/env bash
# Run locally from a trusted terminal. Never in GitHub Actions.
set -euo pipefail
set +x
umask 077
REPO=Archimede-Automotive/DriveCAN
ALIAS=drivecan
if [[ "${GITHUB_ACTIONS:-}" == true ]]; then echo "Local setup only" >&2; exit 1; fi
if [[ $# -lt 1 || $# -gt 2 ]]; then
  echo "Usage: bash scripts/setup-release-credentials.sh /secure/path/drivecan.p12 [/secure/path/automotive-rclone.conf]" >&2
  exit 2
fi
KEYSTORE=$1
DRIVE_CONFIG=${2:-}
for cmd in gh keytool openssl python3; do command -v "$cmd" >/dev/null || { echo "Missing $cmd" >&2; exit 1; }; done
gh auth status
gh repo view "$REPO" --json nameWithOwner,visibility --jq 'select(.visibility == "PRIVATE") | .nameWithOwner' | grep -Fx "$REPO" >/dev/null
# Read names only; secrets cannot be recovered from GitHub.
SECRETS=$(gh secret list --repo "$REPO" --json name --jq '.[].name')
VARS=$(gh variable list --repo "$REPO" --json name --jq '.[].name')
exists_secret(){ grep -Fxq "$1" <<<"$SECRETS"; }
existing_pin=
if grep -Fxq DRIVECAN_CERT_SHA256 <<<"$VARS"; then
  existing_pin=$(gh variable get DRIVECAN_CERT_SHA256 --repo "$REPO")
  [[ "$existing_pin" =~ ^[0-9a-f]{64}$ ]] || { echo "Existing certificate pin invalid; stop." >&2; exit 1; }
fi
if [[ ! -f "$KEYSTORE" ]] && { [[ -n "$existing_pin" ]] || grep -q '^DRIVECAN_' <<<"$SECRETS"; }; then
  echo "Existing signing configuration: restore its original keystore; never replace the key." >&2
  exit 1
fi
if [[ -z "$existing_pin" ]] && grep -q '^DRIVECAN_' <<<"$SECRETS"; then
  echo "Existing signing secrets without certificate pin; check manually before provisioning." >&2
  exit 1
fi
if [[ -n "$DRIVE_CONFIG" ]]; then
  python3 - "$DRIVE_CONFIG" <<'PY'
import configparser,json,sys
p=configparser.ConfigParser(interpolation=None)
with open(sys.argv[1]) as f: p.read_file(f)
s=p["automotive"]
assert set(p.sections())=={"automotive"}
assert s.get("type")=="drive" and s.get("scope")=="drive.file"
assert s.get("root_folder_id")=="1_twSInb4tB-lyncU0WT0P2o9xouyxeab"
assert json.loads(s["token"]).get("refresh_token")
print("Existing dedicated Drive configuration: structure verified (token not displayed).")
PY
fi
read -r -s -p "DriveCAN keystore password (minimum 12 characters): " password; printf '\n'
[[ ${#password} -ge 12 ]] || { echo "Password too short" >&2; exit 1; }
if [[ ! -f "$KEYSTORE" ]]; then
  read -r -s -p "Repeat password: " again; printf '\n'
  [[ "$password" == "$again" ]] || { echo "Passwords differ" >&2; exit 1; }
  unset again
  mkdir -p "$(dirname "$KEYSTORE")"
  DRIVECAN_LOCAL_PASSWORD="$password" keytool -genkeypair -storetype PKCS12 -keystore "$KEYSTORE" -alias "$ALIAS" -keyalg RSA -keysize 3072 -validity 10000 -dname "CN=DriveCAN,O=Archimede Automotive" -storepass:env DRIVECAN_LOCAL_PASSWORD -keypass:env DRIVECAN_LOCAL_PASSWORD
fi
# Fail if key is not a private key entry; export only the public certificate.
DRIVECAN_LOCAL_PASSWORD="$password" keytool -list -v -keystore "$KEYSTORE" -alias "$ALIAS" -storepass:env DRIVECAN_LOCAL_PASSWORD | grep -qE 'PrivateKeyEntry' || { echo "Cannot confirm private key entry (English keytool output required)." >&2; exit 1; }
pin=$(DRIVECAN_LOCAL_PASSWORD="$password" keytool -exportcert -keystore "$KEYSTORE" -alias "$ALIAS" -storepass:env DRIVECAN_LOCAL_PASSWORD | openssl dgst -sha256 -r | awk '{print $1}')
[[ "$pin" =~ ^[0-9a-f]{64}$ ]] || exit 1
if [[ -n "$existing_pin" && "$existing_pin" != "$pin" ]]; then
  echo "Permanent certificate mismatch; no settings changed." >&2; exit 1
fi
printf 'Permanent public certificate SHA-256: %s\n' "$pin"
read -r -p "Configure missing GitHub settings for $REPO? Type YES: " confirm
[[ "$confirm" == YES ]] || exit 1
if [[ -z "$existing_pin" ]]; then gh variable set DRIVECAN_CERT_SHA256 --repo "$REPO" --body "$pin"; fi
# Do not overwrite any existing secret. Pass values over stdin, never CLI arguments.
if ! exists_secret DRIVECAN_KEYSTORE_BASE64; then openssl base64 -A -in "$KEYSTORE" | gh secret set DRIVECAN_KEYSTORE_BASE64 --repo "$REPO"; fi
if ! exists_secret DRIVECAN_STORE_PASSWORD; then printf '%s' "$password" | gh secret set DRIVECAN_STORE_PASSWORD --repo "$REPO"; fi
if ! exists_secret DRIVECAN_KEY_PASSWORD; then printf '%s' "$password" | gh secret set DRIVECAN_KEY_PASSWORD --repo "$REPO"; fi
if ! exists_secret DRIVECAN_KEY_ALIAS; then printf '%s' "$ALIAS" | gh secret set DRIVECAN_KEY_ALIAS --repo "$REPO"; fi
unset password
if [[ -n "$DRIVE_CONFIG" ]] && ! exists_secret AUTOMOTIVE_DRIVE_CONFIG; then
  gh secret set AUTOMOTIVE_DRIVE_CONFIG --repo "$REPO" < "$DRIVE_CONFIG"
fi
gh secret list --repo "$REPO" --json name --jq '.[].name'
echo "Signing settings provisioned or preserved. Back up the keystore and password securely, outside the repository."
echo "If AUTOMOTIVE_DRIVE_CONFIG is inherited from the organization, verify DriveCAN is included in its repository access. Otherwise use the existing private rclone configuration."
echo "A successful signed release and Drive checksum verification are still required."
