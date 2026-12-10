# Recense Pro — application mobile Android (Java)

Application du TP guidé « Recense Pro » : liste/recherche des personnes, recensement,
modification, suppression et gestion des localisations, via Retrofit + Gson.

## Tester sans Android Studio

1. Chaque `push` lance GitHub Actions (onglet **Actions** → « Construire l'APK »), qui compile l'APK.
2. Sur le téléphone, ouvrir https://github.com/santoskom/recense-pro/releases/download/apk-mobile/RecensePro.apk, l'ouvrir
   et autoriser « Installer des applis inconnues ».
3. Au premier lancement l'application est en **mode démo** : une fausse API en mémoire
   (`network/DemoApiInterceptor.java`) répond comme l'API recensePro (codes 200/201/204/400/404/409).
   Aucun PC ni serveur n'est nécessaire.
4. Pour utiliser la vraie API : toucher « ⚙ Serveur » sur l'écran principal et saisir
   `http://<IP du PC>:8009/` (même Wi-Fi) ou `http://10.0.2.2:8009/` sur émulateur.

Le code se modifie dans VS Code ; la compilation se fait sur GitHub.
