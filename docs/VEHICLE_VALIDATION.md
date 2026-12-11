# Fiesta, QS8 and adapter field validation

Before specific Ford protocols:
1. Confirm production year, generation, engine, market and installed control modules (no VIN needed in published reports).
2. Identify existing OBD adapter model, Bluetooth Classic SPP/BLE/USB support, and whether it truly supports the required protocols.
3. Record QS8 Android version and the CAN decoder box manufacturer/model; obtain documented vendor interfaces.
4. Inventory the original small Ford display functions: time/date, ODO, trip, outside temperature, fuel range and warnings, diagnostics, radio/phone, indicators and any safety-related messages.
5. With vehicle safely stationary, compare consented OBD Mode 01 readings against original instrumentation and confirm nonresponse/stale-state handling.
6. Do not remove or bypass safety-related instrumentation, warnings, immobilizer or original cluster.
7. Report results without VIN, MAC address or unnecessary identifying information.

Separate software unit tests, emulator visual checks and physical vehicle validation. Passing the first two does not demonstrate ECU compatibility.
