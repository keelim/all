# :core:authentication

This Android library owns the system authentication prompt and maps its outcomes
to the `PrivacyAuthenticator` contract in `:core:common`. Each app owns its lock
preference, session timeout, and content visibility.

`AndroidDeviceAuthenticator` uses strong biometrics and device screen lock where
AndroidX supports that combination. On API 28 and 29 it requests strong biometrics.
The device verifies the user's credential and returns the result to the app.
