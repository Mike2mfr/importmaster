# ImportMaster

Application Android pour les acheteurs en Chine : voyage, fournisseurs, achats, acomptes et preuves, scanner, interprète vocal, agenda, expéditions, suivi en % jusqu'au client, coût de revient, clients, sauvegarde.

## Structure
- `web/index.html` : l'application complète (un seul fichier HTML, fonctionne aussi dans un navigateur).
- `android/` : l'enveloppe Android (WebView + fonctions natives).
- `build_apk.sh` : fabrique l'APK signé.

## Fabriquer l'APK
Il faut le SDK Android (platform 34, build-tools 34) et Java 17.

```
cp web/index.html android/assets/index.html
./build_apk.sh android /chemin/vers/cle.jks MOT_DE_PASSE importmaster.apk
```

La clé de signature (`.jks`) n'est **pas** dans ce dépôt. Gardez-la en lieu sûr :
sans elle, on ne peut plus publier de mise à jour qui s'installe par-dessus l'app existante.
