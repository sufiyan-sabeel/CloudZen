#!/usr/bin/env bash
# Ставит CloudZen для ПК из последнего релиза на GitHub: ~/.local/share/cloudzen-app, команда `CloudZen`, ярлык в меню.
#   curl -fsSL https://raw.githubusercontent.com/sufiyan-sabeel/CloudZen/main/desktop/get.sh | bash
set -e
REPO=sufiyan-sabeel/CloudZen
URL=$(curl -fsSL "https://api.github.com/repos/$REPO/releases/latest" | grep -o '"browser_download_url": *"[^"]*linux-x64\.tar\.gz"' | head -1 | sed 's/.*"\(https[^"]*\)"/\1/')
[ -n "$URL" ] || { echo "Не нашёл сборку в релизах $REPO"; exit 1; }
TMP=$(mktemp -d); trap 'rm -rf "$TMP"' EXIT
echo "Скачиваю $(basename "$URL")…"
curl -fL# "$URL" -o "$TMP/CloudZen.tar.gz"
tar -xzf "$TMP/CloudZen.tar.gz" -C "$TMP"
APP="$HOME/.local/share/cloudzen-app"
rm -rf "$APP"
mv "$TMP/CloudZen" "$APP"
mkdir -p "$HOME/.local/bin" "$HOME/.local/share/applications" "$HOME/.local/share/icons/hicolor/512x512/apps"
ln -sf "$APP/bin/CloudZen" "$HOME/.local/bin/CloudZen"
cp "$APP/CloudZen.png" "$HOME/.local/share/icons/hicolor/512x512/apps/CloudZen.png"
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
echo "Готово: команда CloudZen и ярлык в меню. Если CloudZen был открыт, закрой его и запусти снова."
