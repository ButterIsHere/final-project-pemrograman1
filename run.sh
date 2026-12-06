#!/usr/bin/env bash
# Menjalankan Sistem Perpustakaan (Linux / macOS). Hanya butuh JDK 27.
# ./run.sh  atau  ./run.sh --build (compile ulang)
set -euo pipefail
cd "$(dirname "$0")"
DRIVER="lib/mysql-connector-j-9.7.0.jar"
URL="https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/9.7.0/mysql-connector-j-9.7.0.jar"

command -v javac >/dev/null 2>&1 || { echo "[ERROR] JDK tidak ditemukan (Arch: sudo pacman -S jdk-openjdk)." >&2; exit 1; }
VER=$(javac -version 2>&1 | grep -m1 '^javac' | sed -E 's/javac ([0-9]+).*/\1/')
case "$VER" in ''|*[!0-9]*) VER=0 ;; esac
[ "$VER" -ge 27 ] || { echo "[ERROR] Java terdeteksi versi $VER, dibutuhkan 27 atau lebih baru." >&2; exit 1; }

if [ ! -f db.properties ]; then
  cp db.properties.example db.properties
  echo "[INFO] db.properties dibuat. Periksa db.password, lalu jalankan ulang."
  exit 0
fi

if [ ! -f "$DRIVER" ]; then
  echo "[INFO] Driver tidak ada di lib/, mencoba mengunduh..."
  mkdir -p lib
  curl -fL -o "$DRIVER" "$URL" || { rm -f "$DRIVER"; echo "[ERROR] Gagal. Unduh manual dari $URL ke lib/" >&2; exit 1; }
fi

if [ ! -f out/perpus/App.class ] || [ "${1:-}" = "--build" ]; then
  echo "[INFO] Compile..."
  rm -rf out && mkdir out
  find src/main/java -name '*.java' > sources.txt
  javac --release 27 -encoding UTF-8 -d out @sources.txt
  rm -f sources.txt
fi

exec java -cp "out:lib/*" perpus.App
