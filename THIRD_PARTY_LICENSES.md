# Third-party licenses

The following components keep their own licenses. The full texts are bundled with Notivisor.
Open "About" and select "Open source licenses" to read them.

## Bundled server

Notivisor includes the [scrcpy server 4.1](https://github.com/Genymobile/scrcpy/releases/tag/v4.1)
in `app/src/main/assets/scrcpy-server`. It mirrors and controls the phone's screen without a
MediaProjection prompt.

Copyright (C) 2018 Genymobile

Copyright (C) 2018-2026 Romain Vimont

Licensed under the [Apache License 2.0](app/src/main/res/raw/license_apache_2_0.txt).

## Libraries

Notivisor uses these libraries without modification.

- AndroidX and Jetpack Compose, Kotlin and kotlinx.coroutines, ZXing, dadb, Okio, Conscrypt,
  Guava, Dagger, AutoValue, Error Prone, J2ObjC and JSR 305 annotations, JSpecify and javax.inject
  use the [Apache License 2.0](app/src/main/res/raw/license_apache_2_0.txt).
- The Shizuku API, Bouncy Castle and Checker Framework qualifiers use the MIT license. Their
  respective notices are included for [Shizuku](app/src/main/res/raw/license_mit_shizuku.txt),
  [Bouncy Castle](app/src/main/res/raw/license_mit_bouncy_castle.txt) and
  [Checker Framework](app/src/main/res/raw/license_mit_checker_qual.txt).
- [libadb-android 3.1.1](https://github.com/MuntashirAkon/libadb-android/tree/3.1.1) offers
  GPL-3.0-or-later or Apache-2.0. Notivisor uses it under
  [Apache-2.0](app/src/main/res/raw/license_apache_2_0.txt).
  Some source files also carry [BSD-3-Clause and MIT notices](app/src/main/res/raw/license_libadb_notices.txt).
