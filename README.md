# Températures Maison

Widget Android qui affiche autant de températures que voulu envoyées par Home Assistant,
sans accès à distance (ni Tailscale, ni port ouvert) et sans notification visible.

Circuit : HA (toutes les 30 min) → app Home Assistant du téléphone
(`command_broadcast_intent`) → cette appli → widget.

## Compiler l'APK

- **GitHub** : chaque push sur `main` compile l'APK release (signé avec `app/release.jks`)
  et le dépose sur la branche `apk`.
- **Android Studio** : ouvrir le dossier → *Build → Build APK(s)*.

Clé de signature fixe : les nouvelles versions s'installent par-dessus l'ancienne.

## Installer

1. Installer l'APK sur le téléphone.
2. **Ouvrir l'appli une fois** (sinon Android ne lui transmet pas les messages).
3. Ajouter le widget : appui long sur l'écran d'accueil → Widgets → « Températures Maison ».
4. Dans HA, coller `home-assistant-automation.yaml`, puis « Exécuter » pour tester.

## Format envoyé par HA

Extra `data` : `Extérieur=8.2|Salon=19.8|Cuisine=20.4`
(ni `,` ni `:` ni `;` dans les noms de pièces).
