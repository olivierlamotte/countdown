# Crunch Countdown

Compte à rebours plein écran à cartes à retourner (JavaFX + TilesFX), avec une
fenêtre de commande (durée, Start / Pause / Stop) et un affichage sur l'écran de
son choix.

## Application macOS autonome

L'application macOS (`Crunch Countdown.app`) embarque son propre Java et JavaFX :
il n'y a rien à installer sur le Mac qui l'utilise.

### Télécharger l'app construite automatiquement

À chaque push, GitHub Actions construit deux `.dmg` (workflow
« Application macOS ») :

- `Crunch-Countdown-…-apple-silicon.dmg` pour les Mac M1 / M2 / M3 / M4 ;
- `Crunch-Countdown-…-intel.dmg` pour les Mac Intel.

Ils se trouvent dans l'onglet **Actions** → dernière exécution → **Artifacts**.
Pour publier une version, pousse un tag : `git tag v1.0.0 && git push origin v1.0.0`.
Les `.dmg` sont alors joints à une Release GitHub.

### Installer

1. Ouvre le `.dmg` et glisse **Crunch Countdown** dans **Applications**.
2. L'app n'est pas signée avec un certificat Apple Developer. Au premier
   lancement, macOS la bloque. Pour l'autoriser :
   - **Réglages Système → Confidentialité et sécurité → « Ouvrir quand même »** ;
   - ou, si macOS dit que l'app « est endommagée », lance dans le Terminal :

     ```bash
     xattr -dr com.apple.quarantine "/Applications/Crunch Countdown.app"
     ```

### Construire l'app soi-même sur un Mac

Prérequis : un JDK 21, par exemple :

```bash
brew install --cask temurin@21
```

Puis, depuis la racine du projet :

```bash
packaging/build-macos.sh
```

Le résultat est dans `dist/` : `Crunch Countdown.app` et
`Crunch Countdown-1.0.0.dmg`. L'app est construite pour l'architecture du Mac
qui la compile (Apple Silicon ou Intel).

Options :

- `packaging/build-macos.sh app-image` : seulement le `.app`, sans `.dmg` ;
- `APP_VERSION=1.2.0 packaging/build-macos.sh` : numéro de version ;
- `MAC_SIGNING_IDENTITY="Nom (TEAMID)" packaging/build-macos.sh` : signature
  avec un certificat « Developer ID Application » installé dans le trousseau.

## Lancer en développement

```bash
./mvnw javafx:run
```
