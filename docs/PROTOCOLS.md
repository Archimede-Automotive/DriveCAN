# Documented protocol scope

- SAE J1979 / ISO 15031-5: OBD Mode 01 (read current powertrain measurements). Official SAE publication: https://www.sae.org/standards-content/j1979_202104/ . Public introductory table: https://www.csselectronics.com/pages/obd2-pid-table-on-board-diagnostics-j1979
- Android Bluetooth Classic SPP RFCOMM: https://developer.android.com/develop/connectivity/bluetooth/connect-bluetooth-devices
- Android Bluetooth permissions: https://developer.android.com/develop/connectivity/bluetooth/bt-permissions
- ELM327 command documentation: https://www.elmelectronics.com/wp-content/uploads/2016/07/ELM327DS.pdf
- Android Binder caller identity: https://developer.android.com/reference/android/os/Binder#getCallingUid()

No manufacturer-specific Ford PID, CAN arbitration ID, decoder command, mileage formula or MS-CAN access is validated yet. No PID availability is assumed purely from the generic specification. A supported-PID bitmap and a correctly parsed actual response are both required before labeling a measurement REAL.
