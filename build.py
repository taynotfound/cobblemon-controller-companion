#!/usr/bin/env python3
"""Builds pokemon_controls.jar (Pokemon Controller Companion).

Compiles against the exact Minecraft / NeoForge / Cobblemon / Controlify
jars already installed in the Prism instance, so no Gradle or network access is needed.

    python3 build.py                 # build the jar
    python3 build.py --install       # build and copy it into the instance's mods folder
    python3 build.py --instance Foo  # use a different Prism instance
"""
from __future__ import annotations

import argparse
import glob
import os
import re
import shutil
import subprocess
import sys
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parent
HOME = Path.home()
MOD_ID = "pokemon_controls"
VERSION = "1.0.2"

PRISM_CANDIDATES = [
    HOME / ".var/app/org.prismlauncher.PrismLauncher/data/PrismLauncher",
    HOME / ".local/share/PrismLauncher",
    HOME / "snap/prismlauncher/current/.local/share/PrismLauncher",
]


def die(message: str) -> None:
    print("error: " + message, file=sys.stderr)
    raise SystemExit(1)


def find_prism() -> Path:
    env = os.environ.get("PRISM_ROOT")
    if env and Path(env).is_dir():
        return Path(env)
    for candidate in PRISM_CANDIDATES:
        if candidate.is_dir():
            return candidate
    die("could not find a Prism Launcher data directory; set PRISM_ROOT")


def find_jdk(prism: Path) -> Path:
    env = os.environ.get("JAVA_HOME")
    candidates = []
    if env:
        candidates.append(Path(env))
    candidates += [Path(p) for p in glob.glob(str(prism / "java" / "*"))]
    for home in candidates:
        javac = home / "bin" / "javac"
        if javac.is_file():
            try:
                run = subprocess.run([str(javac), "-version"], capture_output=True, text=True)
                text = run.stdout + run.stderr
            except OSError:
                continue
            match = re.search(r"javac (\d+)", text)
            if match and int(match.group(1)) >= 21:
                return home
    die("could not find a Java 21+ JDK (set JAVA_HOME or install one in Prism's java folder)")


def version_key(path: Path):
    return [int(part) if part.isdigit() else part for part in re.split(r"[^0-9]+", path.name) if part]


def newest(paths, what: str) -> Path:
    if not paths:
        die("missing " + what)
    return sorted(paths, key=version_key)[-1]


def find_classpath(prism: Path, instance: Path) -> list[Path]:
    libs = prism / "libraries"
    mods = instance / "minecraft" / "mods"

    def libs_glob(pattern: str) -> list[Path]:
        return [Path(p) for p in glob.glob(str(libs / pattern))]

    mc = newest(libs_glob("net/minecraft/client/1.21.1-*/client-1.21.1-*-srg.jar"), "Minecraft client jar")
    neo_versions = glob.glob(str(libs / "net/neoforged/neoforge/21.1.*"))
    neo = newest([Path(p) for p in neo_versions], "NeoForge version directory")
    neo_universal = newest(list(neo.glob("neoforge-*-universal.jar")), "NeoForge universal jar")
    neo_client = newest(list(neo.glob("neoforge-*-client.jar")), "NeoForge client jar")
    loader = newest(libs_glob("net/neoforged/fancymodloader/loader/*/loader-*.jar"), "FancyModLoader")
    bus = newest(libs_glob("net/neoforged/bus/*/bus-*.jar"), "NeoForge event bus")
    mixin = newest(libs_glob("net/fabricmc/sponge-mixin/*/sponge-mixin-*.jar"), "Sponge Mixin")
    joml = newest(libs_glob("org/joml/joml/*/joml-*.jar"), "JOML")
    guava = newest(libs_glob("com/google/guava/guava/*/guava-*.jar"), "Guava")
    fastutil = newest(libs_glob("it/unimi/dsi/fastutil/*/fastutil-*.jar"), "fastutil")

    def mod(prefix: str) -> Path:
        return newest([Path(p) for p in glob.glob(str(mods / (prefix + "-*.jar"))) if not p.endswith(".disabled")],
                      prefix + " jar")

    def optional_mod(prefix: str):
        candidates = [Path(p) for p in glob.glob(str(mods / (prefix + "-*.jar")))
                      if not p.endswith(".disabled")]
        return newest(candidates, prefix + " jar") if candidates else None

    controlify = mod("controlify")
    cobblemon = mod("Cobblemon")  # only for the two crash-guard mixins (redirect handler types)

    ordered = [mc, neo_universal, neo_client, loader, bus, mixin, joml, guava, fastutil, controlify, cobblemon]
    # Add the rest of the libraries so javac can resolve any transitive signature types.
    seen = {p.resolve() for p in ordered}
    for jar in sorted(libs.rglob("*.jar")):
        if jar.resolve() not in seen:
            ordered.append(jar)
            seen.add(jar.resolve())
    return ordered


def build(args) -> Path:
    prism = find_prism()
    jdk = find_jdk(prism)
    instance = prism / "instances" / args.instance
    if not (instance / "minecraft" / "mods").is_dir():
        die(f"instance not found: {instance}")

    classpath = find_classpath(prism, instance)
    cp = os.pathsep.join(str(p) for p in classpath)

    classes = ROOT / "build" / "classes"
    if classes.exists():
        shutil.rmtree(classes)
    classes.mkdir(parents=True)

    sources = sorted(ROOT.glob("src/**/*.java"))
    if not sources:
        die("no sources found under src/")

    cmd = [
        str(jdk / "bin" / "javac"),
        "-proc:none",
        "--release", "21",
        "-encoding", "UTF-8",
        "-cp", cp,
        "-d", str(classes),
    ] + [str(s) for s in sources]
    print(f"compiling {len(sources)} file(s) with {jdk.name} ...")
    result = subprocess.run(cmd)
    if result.returncode != 0:
        die("javac failed")

    jar_path = ROOT / f"{MOD_ID}-{VERSION}.jar"
    if jar_path.exists():
        jar_path.unlink()
    with zipfile.ZipFile(jar_path, "w", zipfile.ZIP_DEFLATED) as z:
        for base in (classes, ROOT / "resources"):
            for path in sorted(base.rglob("*")):
                if path.is_file():
                    z.write(path, path.relative_to(base))

    print(f"built {jar_path} ({jar_path.stat().st_size} bytes)")

    if args.install:
        target = instance / "minecraft" / "mods" / jar_path.name
        for old in target.parent.glob(f"{MOD_ID}-*.jar"):
            if old.name != jar_path.name:
                (ROOT / "backup").mkdir(exist_ok=True)
                shutil.move(str(old), str(ROOT / "backup" / old.name))
                print(f"moved old {old.name} to backup/")
        shutil.copy2(jar_path, target)
        print(f"installed to {target}")

    return jar_path


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--instance", default="Pokemon")
    parser.add_argument("--install", action="store_true")
    build(parser.parse_args())


if __name__ == "__main__":
    main()
