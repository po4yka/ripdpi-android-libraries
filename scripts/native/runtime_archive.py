"""Bind the engine native archive to its Android bindings and build variant."""

import argparse
from hashlib import sha256
import json
import os
from pathlib import Path
import re
import subprocess
import sys
from tempfile import TemporaryDirectory
from zipfile import ZipFile

SDK = Path(__file__).resolve().parents[2]
LIBRARIES = ("ripdpi", "ripdpi-relay", "ripdpi-warp", "ripdpi-amneziawg", "ripdpi-tunnel")
MACHINES = {"armeabi-v7a": 40, "arm64-v8a": 183, "x86": 3, "x86_64": 62}


def binding_digest() -> str:
    source = SDK / "core/engine/src/main"
    digest = sha256()
    for path in sorted(source.rglob("*.kt")):
        data = path.read_bytes().replace(b"\r\n", b"\n")
        if b"external fun" in data:
            digest.update(path.relative_to(source).as_posix().encode() + b"\0" + data + b"\0")
    if digest.digest() == sha256().digest():
        raise ValueError("Missing JNI bindings")
    return digest.hexdigest()


def check_exports(library: Path, producer: Path) -> None:
    crate = library.name[3:-3] + "-android"
    baseline = producer / "native/rust/crates/android" / crate / "jni-symbols.baseline"
    run = ["bash", producer / ".github/scripts/check-jni-symbols.sh", library, baseline]
    subprocess.run(run, check=True)


def validate_libraries(archive: ZipFile, abis: list[str], producer: Path | None) -> None:
    expected = {f"jni/{abi}/lib{lib}.so" for abi in abis for lib in LIBRARIES}
    actual = [name for name in archive.namelist() if name.startswith("jni/") and name.endswith(".so")]
    if len(actual) != len(set(actual)) or not expected.issubset(actual):
        raise ValueError(f"Wrong native library set for {abis}: {actual}")
    with TemporaryDirectory() as directory:
        for name in actual:
            _, abi, filename = name.split("/")
            if abi not in abis:
                raise ValueError(f"Undeclared ABI in {name}")
            with archive.open(name) as stream:
                header = stream.read(20)
            if header[:4] != b"\x7fELF" or int.from_bytes(header[18:20], "little") != MACHINES[abi]:
                raise ValueError(f"Wrong ELF architecture for {name}")
            if producer and name in expected:
                library = Path(directory) / filename
                library.write_bytes(archive.read(name))
                check_exports(library, producer)


def check(aar: Path, edition: str, build_type: str, requested: set[str], producer: Path | None = None) -> None:
    sidecar = aar.with_suffix(".aar.json")
    settings = (SDK / "gradle.properties").read_text()
    version, = re.findall(r"^version=(.+)$", settings, re.M)
    if producer:
        pins = json.loads((producer / "gradle/library-sources.json").read_text())
        if pins["android"]["version"] != version:
            raise ValueError("The pinned Android version differs from the engine")
        network = pins["network"]["commit"]
        abis = sorted(requested)
    else:
        record = json.loads(sidecar.read_text())
        network = record["networkRevision"]
        abis = record["abis"]
    if not re.fullmatch("[0-9a-f]{40}", network):
        raise ValueError("Invalid network revision")
    if not requested or not requested.issubset(abis) or sorted(set(abis)) != abis or not set(abis) <= MACHINES.keys():
        raise ValueError(f"Invalid or missing ABI: {abis} for {sorted(requested)}")
    with ZipFile(aar) as archive:
        validate_libraries(archive, abis, producer)
        if producer:
            manifest = producer / "native/rust/network/crates/dpi/ripdpi-strategy-config/assets" / edition / "lua/lua-manifest.json"
            if archive.read("assets/lua/lua-manifest.json") != manifest.read_bytes():
                raise ValueError("Wrong native edition")
    with aar.open("rb") as stream:
        digest = sha256()
        for chunk in iter(lambda: stream.read(1024 * 1024), b""):
            digest.update(chunk)
    expected = {
        "schema": 1, "engineVersion": version, "jniContractSha256": binding_digest(),
        "networkRevision": network, "edition": edition, "buildType": build_type,
        "abis": abis, "sha256": digest.hexdigest(),
    }
    if producer:
        sidecar.write_text(json.dumps(expected, indent=2) + "\n")
    elif record != expected:
        errors = [key for key in expected if record.get(key) != expected[key]]
        raise ValueError(f"Incompatible native AAR {aar}: {errors}")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("aar", type=Path)
    parser.add_argument("edition", choices=("standard", "extended"))
    parser.add_argument("build_type", choices=("debug", "release"))
    parser.add_argument("abis")
    parser.add_argument("--producer", type=Path)
    args = parser.parse_args()
    if args.producer and sys.platform == "darwin" and "ANDROID_HOME" in os.environ:
        ndk, = re.findall(r"^ripdpi.nativeNdkVersion=(.+)$", (args.producer / "gradle.properties").read_text(), re.M)
        tools = Path(os.environ["ANDROID_HOME"]) / "ndk" / ndk / "toolchains/llvm/prebuilt/darwin-x86_64/bin"
        os.environ["PATH"] = str(tools) + os.pathsep + os.environ["PATH"]
    check(args.aar, args.edition, args.build_type, set(args.abis.split(",")), args.producer)
