# Réponses - TD Final SpamGuard

## Partie A - Les routes de l'API

| Méthode | URL | Corps envoyé (JSON) | Code HTTP reçu | Réponse (JSON) |
| :--- | :--- | :--- | :--- | :--- |
| GET | /api/sante | Aucun | 200 | `{"statut": "ok"}` |
| GET | /api/modele | Aucun | 200 | Les infos du modèle (performances, etc.) |
| POST | /api/analyser | `{"texte": "Votre message"}` | 200 | `{"resultat": "spam", "score": 0.99}` |

## Partie D - Test des erreurs réseau

| # | Situation provoquée | Méthode appelée | Message ou exception obtenue | Explication en une phrase |
| :--- | :--- | :--- | :--- | :--- |
| 1 | Téléphone en mode avion | `onFailure` | `UnknownHostException` | Le téléphone n'a pas de réseau, il ne peut pas trouver le serveur. |
| 2 | Faute de frappe dans le nom de domaine | `onFailure` | `UnknownHostException` | Le DNS ne trouve pas l'adresse IP car le nom est mal orthographié. |
| 3 | URL en `http://` au lieu de `https://` | `onFailure` | `SSLException` | Android bloque la connexion car elle n'est pas sécurisée (pas de HTTPS). |
| 4 | Chemin erroné dans ApiService (`api/sant`) | `onResponse` | Code HTTP 404 | La requête a bien atteint le serveur, mais cette page n'existe pas. |
| 5 | Analyse d'un texte avec juste des espaces | `onResponse` | Code HTTP 422 | Le serveur a reçu les données, mais elles sont invalides pour FastAPI. |
