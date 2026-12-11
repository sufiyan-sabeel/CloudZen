#!/usr/bin/env bash
# Ставит CloudZen на этот компьютер: ~/.local/share/cloudzen-app, команда `CloudZen`, ярлык в меню.
set -e
cd "$(dirname "$0")"
export JAVA_HOME="${JAVA_HOME:-$HOME/toolchain/jdk}"
systemd-run --user --scope -q -p MemoryMax=3000M -p CPUQuota=150% nice -n 10 \
  ./gradlew createDistributable --no-daemon -Pkotlin.compiler.execution.strategy=in-process --max-workers=2
APP="$HOME/.local/share/cloudzen-app"
rm -rf "$APP"
cp -r build/compose/binaries/main/app/CloudZen "$APP"
mkdir -p "$HOME/.local/bin" "$HOME/.local/share/applications" "$HOME/.local/share/icons/hicolor/512x512/apps"
ln -sf "$APP/bin/CloudZen" "$HOME/.local/bin/CloudZen"
cp src/main/resources/icon.png "$HOME/.local/share/icons/hicolor/512x512/apps/CloudZen.png"
cp src/main/resources/icon.png "$APP/CloudZen.png"
# a menu that doesn't rescan hicolor still finds the icon by its full path
gtk-update-icon-cache -q -t "$HOME/.local/share/icons/hicolor" 2>/dev/null || true
cat > "$HOME/.local/share/applications/CloudZen.desktop" <<D
[Desktop Entry]
Name=CloudZen
Comment=OpenCode with a little cloud
Exec=$APP/bin/CloudZen
Icon=$APP/CloudZen.png
Terminal=false
Type=Application
Categories=Development;
StartupWMClass=CloudZen
D
update-desktop-database -q "$HOME/.local/share/applications" 2>/dev/null || true
echo "Готово: команда CloudZen и ярлык в меню"
