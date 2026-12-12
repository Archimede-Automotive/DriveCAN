# Approved red GT dashboard
Reference original: https://github.com/Archimede-Automotive/DriveHub/blob/main/assets/DriveCAN/dashboard-GT-approved-2026-12-11.png
Git blob SHA: 70914f1362678968ac840373f1a2e75a1c367c8f; SHA256 d46cd15b349c809ce2eec77f25119861099a768decc690144bc209555152a109. Copied verbatim into drawable-nodpi for decorative crops only. Never display example data from the reference. Physical visual QA pending.

## 2026-12-12 — portrait viewport follow-up (0.2.3)
User acceptance changes supersede the decorative top Archimede strip: remove it, retain the DriveCAN header/settings and five-tab dock. Dashboard uses the actual bounded viewport between Android insets, header and dock. Cluster scales to available width AND height; the nine tiles use equal weighted rows/columns and measured single-line text. Vehicle status remains in the dashboard. Other pages remain scrollable. Original PNG is unchanged; unknown readings remain absent. No changes to transport, permissions, signing or version. Physical QS8 test (including font scale, long readings, touch targets and visual fidelity) remains required.
