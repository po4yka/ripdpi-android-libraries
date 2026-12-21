# RIPDPI Android libraries

The Gradle libraries share one version in `gradle.properties`. They release independently of the application and the Rust workspace. The application verifies the pinned Git revision and version. Make library changes in this repository first.

The `Upstream-Commit` trailers link imported history to the original commits in [RIPDPI](https://github.com/po4yka/RIPDPI) through `cbd0aef467b7c32b53ea3bc34c01acf7512c2975`.

## Inputs

Use the revision of these libraries pinned by the application that produces your native archives.
The producer builds `:core:engine-native` from Rust and the pinned helper sources.
It includes the JNI libraries, edition assets and Rust notices in each AAR.
Keep the commit and the checksums of the AARs with your build inputs.
Do not commit the AARs, local SDK paths, signing keys or Gradle caches.

In the application checkout, install the toolchain and native prerequisites from the
contributor setup guide. Use the pinned cargo-about version from `gradle/libs.versions.toml`.
Run these commands at the root of a clean checkout on an ARM64 host.

```sh
out=$(mktemp -d)
python3 scripts/ci/library_sources.py checkout android "$out/libraries"
./gradlew :core:engine-native:assembleStandardDebug :core:engine-native:assembleExtendedDebug \
  -Pripdpi.requireRustNotices=true -Pripdpi.nativeAbisOverride=arm64-v8a
archives="$PWD/core/engine-native/build/outputs/aar"
```

The checkout contains the four data libraries, shared engine models, engine API, Kotlin engine, GeoSite schema, contract fixtures, build plugins, quality rules and Xray build inputs. The application owns the native archive producer.

## Consumer

Set `ANDROID_HOME` and use JDK 21. Supply an absolute path in `ripdpi.nativeAarDir`.
The local Ivy repository resolves only `com.poyka.ripdpi:engine-native`.
Its file names are `engine-native-<edition>-<buildType>.aar`. The edition is
`standard` or `extended`. The build type is `debug` or `release`.
Keep each archive with the `.aar.json` file that the producer writes next to it.
Set `ripdpi.nativeAbisOverride` to the ABIs that the application needs.
Before packaging, Gradle checks the engine version, Kotlin JNI sources, edition,
build type, native libraries, CPU architectures and SHA-256 digest. The manifest
also records the network commit. Obtain both files from a trusted build.
The application checkout uses the Gradle project directly.

The sample in `consumer` is a separate Gradle build. It uses `includeBuild` and depends
on `com.poyka.ripdpi:engine`. For an API-only client use `com.poyka.ripdpi:engine-api`.
It exports `:core:engine-model` without the application settings schema.
If your client needs the `AppSettings` protobuf, also depend on `com.poyka.ripdpi:model`.
An application must select a matching `runtimeEdition`, restrict ABIs to those in the
archive and set `packaging.jniLibs.useLegacyPackaging = true` so the system extracts
executable helpers into `nativeLibraryDir`.

For a local debug check without Xray, run the following from the application checkout.

```sh
"$out/libraries/gradlew" -p "$out/libraries/consumer" assembleStandardDebug assembleExtendedDebug \
  -Pripdpi.nativeAarDir="$archives" -Pripdpi.nativeAbisOverride=arm64-v8a -Pripdpi.requireLibXray=false
python3 scripts/ci/check_android_consumer.py "$out/libraries/consumer/build/outputs/apk" arm64-v8a
```

The sample instrumentation test starts the native proxy, waits for readiness,
checks a SOCKS5 greeting on loopback and stops the proxy. It repeats the test
on the same port and engine instance. Application CI runs this test on API 35.
The debug check uses the Xray stub if no verified AAR is present.
The application CI supplies the verified Xray directory through `ripdpi.prebuiltXrayAarDir` and checks
the Go library and notices with `--require-xray`. Release builds require verified
Xray artifacts for all supported ABIs. Gradle verifies the release manifest before packaging.

From the exported library root, run the library and build plugin tests.

```sh
./gradlew :build-logic:convention:test testDebugUnitTest testStandardDebugUnitTest testExtendedDebugUnitTest \
  -Pripdpi.nativeAarDir="$archives" -Pripdpi.nativeAbisOverride=arm64-v8a -Pripdpi.requireLibXray=false
```
