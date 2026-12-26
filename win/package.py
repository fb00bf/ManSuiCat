"""Build both self-contained Windows x64 downloads with JDK 17, Python 3.9+ and NSIS 3."""

from hashlib import sha256
from pathlib import Path, PureWindowsPath
import re
import shutil
import subprocess
from tempfile import TemporaryDirectory
from zipfile import ZipFile, ZIP_DEFLATED


ROOT = Path(__file__).resolve().parents[1]
WORK = ROOT / ".local/win-package"
DEPS = ROOT / ".local/deps"
OUT = ROOT / "dist/release"
JRE = "zulu17.70.201-ca-jre17.0.21.1-win_x64"
JRE_SHA256 = "7ac4b62ed405c724dfd5731442f77a655d0bfc8dd3e92921702292280aa75f55"


def fetch(dest, url, expected):
    def matches(path):
        digest = sha256()
        with path.open("rb") as stream:
            for block in iter(lambda: stream.read(1024 * 1024), b""):
                digest.update(block)
        return digest.hexdigest() == expected

    if not dest.exists() or not matches(dest):
        with TemporaryDirectory(dir=WORK) as temp:
            download = Path(temp) / dest.name
            subprocess.run(["curl", "-fsSL", "--retry", "3", "--connect-timeout", "20",
                            "-o", download, url], check=True)
            if not matches(download):
                raise ValueError(f"SHA-256 mismatch for {url}")
            download.replace(dest)
    return dest


def build_app(app, version):
    jars = app / "deps"
    jars.mkdir(parents=True)
    groups = {"asm": "org/ow2/asm", "nashorn": "org/openjdk/nashorn", "jna": "net/java/dev/jna",
              "jackson": "com/fasterxml/jackson/core", "aircompressor": "io/airlift"}
    for manifest in ("src/dependencies.sha256", "win/jna.sha256"):
        for line in (ROOT / manifest).read_text().splitlines():
            if not line.strip():
                continue
            digest, filename = line.split()
            artifact, release = Path(filename).stem.rsplit("-", 1)
            group = groups[artifact.split("-")[0]]
            url = f"https://repo.maven.apache.org/maven2/{group}/{artifact}/{release}/{filename}"
            shutil.copyfile(fetch(DEPS / filename, url, digest), jars / filename)

    def java(tool, *args):
        classpath = ["-cp", app / "ManSuiCat.jar"] if tool == "Pack.java" else []
        subprocess.run(["java", "-Dfile.encoding=UTF-8", "-Djava.awt.headless=true",
                        *classpath, ROOT / "src/build" / tool, *args], check=True)

    sources = ROOT / "src/embedded"
    java("Build.java", ROOT, "win", sources, jars, app)
    java("Pack.java", ROOT, sources, app)
    java("Icons.java", ROOT / "assets/ManSuiCat.jpg", app, "win")
    # Fail before publication if a release was built from mismatched sources.
    with ZipFile(app / "ManSuiCat.jar") as engine:
        if version.encode() not in engine.read("com/group_finity/mascot/Main.class"):
            raise ValueError("Wrong application version")
        engine.getinfo("com/group_finity/mascot/win/NativeFactoryImpl.class")
        engine.getinfo("META-INF/services/com.group_finity.mascot.NativeFactory")


def build(stage, version):
    bundle = stage / "ManSuiCat"
    build_app(bundle / "app", version)
    jre = fetch(WORK / f"{JRE}.zip", f"https://cdn.azul.com/zulu/bin/{JRE}.zip", JRE_SHA256)
    with ZipFile(jre) as archive:
        archive.extractall(stage)
    # Retain the runtime's notices, legal directory and exact release metadata.
    (stage / JRE).rename(bundle / "runtime")

    def nsis(*flags):
        subprocess.run(["makensis", "-V2", "-NOCD", "-INPUTCHARSET", "UTF8",
                        f"-DVERSION={version}", *flags, ROOT / "win/package.nsi"],
                       cwd=stage, check=True)

    # Relative paths work even when the installation directory contains a
    # semicolon. Explicit jar names keep old dependency versions off the path.
    app = bundle / "app"
    jars = [app / "ManSuiCat.jar", *sorted((app / "deps").glob("*.jar"))]
    classpath = ";".join(str(PureWindowsPath("..", p.relative_to(app))) for p in jars)
    nsis("-DLAUNCHER", f"-DCLASSPATH={classpath}")
    # Derive both the uninstall list and the ZIP from the exact same payload.
    # Never recursively delete a directory that could contain user files.
    with (stage / "remove.nsh").open("w", encoding="utf-8") as script, \
            (stage / "directories.nsh").open("w", encoding="utf-8") as dirs, \
            ZipFile(stage / "portable.zip", "w", compression=ZIP_DEFLATED) as portable:
        for path in sorted(bundle.rglob("*"), reverse=True):
            relative = PureWindowsPath(path.relative_to(bundle))
            if path.is_dir():
                dirs.write(f'!insertmacro CheckDirectory "$OldDir\\{relative}"\n')
                script.write(f'RMDir "$OldDir\\{relative}"\n')
            else:
                script.write(f'Delete "$OldDir\\{relative}"\n')
                portable.write(path, path.relative_to(stage))
    nsis()
    for name, suffix in (("ManSuiCatInstaller.exe", "setup.exe"), ("portable.zip", "portable.zip")):
        artifact = OUT / f"ManSuiCat-{version}-windows-x64-{suffix}"
        (stage / name).replace(artifact)
        print(artifact)


if __name__ == "__main__":
    for directory in (WORK, DEPS, OUT):
        directory.mkdir(exist_ok=True, parents=True)
    main = (ROOT / "src/main/java/com/group_finity/mascot/Main.java").read_text(encoding="utf-8")
    version = re.search(r'String VERSION = "(\d+\.\d+\.\d+)"', main).group(1)
    with TemporaryDirectory(dir=WORK) as tmp:
        build(Path(tmp), version)
