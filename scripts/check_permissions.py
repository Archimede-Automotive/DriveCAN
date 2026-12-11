#!/usr/bin/env python3
import pathlib,sys
data=pathlib.Path(sys.argv[1]).read_text()
allowed={"android.permission.BLUETOOTH","android.permission.BLUETOOTH_CONNECT"}
found={line.split("name='",1)[1].split("'",1)[0] for line in data.splitlines() if "name='" in line and "android.permission." in line}
unexpected=found-allowed
assert not unexpected, f"Unexpected Android permissions: {sorted(unexpected)}"
print("PASS: allowlisted Bluetooth permissions only")
