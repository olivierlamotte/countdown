#!/usr/bin/env bash
#
# Construit l'application autonome « Crunch Countdown » pour macOS.
#
# Produit, dans dist/ :
#   - Crunch Countdown.app  (application autonome : contient son propre Java + JavaFX)
#   - Crunch Countdown-<version>.dmg  (image disque à distribuer)
#
# Prérequis sur le Mac qui construit : un JDK 21 (ex. « brew install --cask temurin@21 »).
# Maven n'a pas besoin d'être installé : le wrapper ./mvnw du projet est utilisé.
# L'application produite n'a besoin de rien : Java est embarqué dedans.
#
# Usage :
#   packaging/build-macos.sh            # .app + .dmg
#   packaging/build-macos.sh app-image  # seulement le .app
#
# Le script fonctionne aussi sous Linux (il produit alors une app-image Linux),
# ce qui sert uniquement à tester l'empaquetage.

set -euo pipefail

APP_NAME="Crunch Countdown"
APP_VERSION="${APP_VERSION:-1.0.0}"
BUNDLE_ID="fr.utbm.crunch.countdown"
MODULE="fr.utbm.crunch.crunchcountdownv2"
MAIN_CLASS="fr.utbm.crunch.crunchcountdownv2.Main"

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

OS="$(uname -s)"
TYPE="${1:-}"
if [[ -z "$TYPE" ]]; then
  if [[ "$OS" == "Darwin" ]]; then TYPE="dmg"; else TYPE="app-image"; fi
fi

command -v jpackage >/dev/null || { echo "jpackage introuvable : installe un JDK 21 (pas un JRE)." >&2; exit 1; }
JAVA_MAJOR="$(java -XshowSettings:properties -version 2>&1 | awk -F'= ' '/java.specification.version/ {print $2}')"
if [[ "${JAVA_MAJOR%%.*}" -lt 21 ]]; then
  echo "JDK 21 ou plus récent requis (trouvé : $JAVA_MAJOR)." >&2; exit 1
fi

MVN="./mvnw"
[[ -x "$MVN" ]] || MVN="mvn"

BUILD="$ROOT/target/macos"
LIBS="$BUILD/libs"
DIST="$ROOT/dist"
rm -rf "$BUILD" "$DIST/$APP_NAME.app" "$DIST/$APP_NAME"
mkdir -p "$LIBS" "$DIST"

echo "==> Compilation"
"$MVN" -B -q -DskipTests clean package

echo "==> Copie des dépendances (JavaFX pour cette plateforme, TilesFX…)"
"$MVN" -B -q dependency:copy-dependencies -DincludeScope=runtime -DoutputDirectory="$LIBS"
# Les artefacts JavaFX sans classificateur sont des jars vides : seuls ceux
# de la plateforme (ex. javafx-base-21-mac-aarch64.jar) contiennent le code.
find "$LIBS" -name 'javafx-*.jar' ! -name 'javafx-*-*-*.jar' -delete
cp target/crunchcountdownV2-*-SNAPSHOT.jar "$LIBS/" 2>/dev/null || true
find "$LIBS" -name '*-shaded.jar' -delete

ARGS=(
  --type "$TYPE"
  --name "$APP_NAME"
  --app-version "$APP_VERSION"
  --vendor "UTBM Crunch Lab"
  --description "Compte à rebours à cartes à retourner"
  --module-path "$LIBS"
  --module "$MODULE/$MAIN_CLASS"
  --dest "$DIST"
  --jlink-options "--strip-debug --no-header-files --no-man-pages --strip-native-commands"
  --java-options "-Xmx512m"
)

if [[ "$OS" == "Darwin" ]]; then
  ARGS+=(
    --icon "$ROOT/packaging/macos/CrunchCountdown.icns"
    --mac-package-identifier "$BUNDLE_ID"
    --mac-package-name "$APP_NAME"
  )
  # Signature facultative avec un certificat « Developer ID Application ».
  # Sans elle, l'app est signée ad hoc : elle marche, mais Gatekeeper
  # demande une autorisation au premier lancement (voir README).
  if [[ -n "${MAC_SIGNING_IDENTITY:-}" ]]; then
    ARGS+=(--mac-sign --mac-signing-key-user-name "$MAC_SIGNING_IDENTITY")
  fi
else
  ARGS+=(--icon "$ROOT/packaging/macos/CrunchCountdown.png")
fi

echo "==> jpackage ($TYPE)"
jpackage "${ARGS[@]}"

echo
echo "Terminé. Contenu de $DIST :"
ls -1 "$DIST"
