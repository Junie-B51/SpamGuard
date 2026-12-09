# TD Final - Développement des Services et Applications Mobiles
**Étudiante** : NDUE JUNIELLE BARIKI

## Partie A - Exploration de l'API (Tableau des routes)

Voici les résultats obtenus en testant les routes sur la documentation interactive de l'API :

| Méthode | URL | Corps envoyé (JSON) | Code HTTP reçu | Réponse (JSON) |
| :--- | :--- | :--- | :--- | :--- |
| GET | `/api/sante` | Aucun | 200 | `{"statut": "ok"}` |
| GET | `/api/modele` | Aucun | 200 | Infos sur le modèle Naive Bayes (performances) |
| POST | `/api/analyser` | `{"texte": "Votre message"}` | 200 | `{"resultat": "spam", "score": 0.99}` (ou similaire) |

**Fichiers correspondants dans le projet Android :**
- L'interface Java qui décrit les appels est **`ApiService.java`**.
- La classe Java qui correspond à la réponse de `/api/analyser` est **`ReponseAnalyse.java`**.

---

## Partie D - Comprendre les erreurs réseau

| # | Situation provoquée | Méthode appelée | Message ou exception obtenue | Explication en une phrase |
| :--- | :--- | :--- | :--- | :--- |
| 1 | Téléphone en mode avion | `onFailure` | `UnknownHostException` | Le téléphone n'a pas d'accès réseau pour résoudre le nom de domaine. |
| 2 | Faute de frappe dans le nom de domaine | `onFailure` | `UnknownHostException` | Le serveur DNS ne trouve aucune adresse IP correspondant à ce nom mal orthographié. |
| 3 | URL en `http://` au lieu de `https://` | `onFailure` | `SSLException` (ou `CleartextNotPermittedException`) | Android bloque par défaut les requêtes non sécurisées (en clair) depuis Android 9. |
| 4 | Chemin erroné dans ApiService (`api/sant`) | `onResponse` | Code HTTP 404 (Not Found) | La requête a atteint le serveur, mais l'URL demandée n'existe pas sur le serveur. |
| 5 | Texte composé d'espaces, sans vérification | `onResponse` | Code HTTP 422 (Unprocessable Entity) | La requête a atteint le serveur, mais les données ne respectent pas le format attendu. |

---

## Questions de compréhension

**1. Pour passer de l'API locale à l'API hébergée, une seule ligne Java a changé. Pourquoi le reste du code (modèles, ViewModel, écrans) n'a-t-il pas eu besoin d'être modifié ?**
> Parce que l'architecture utilise Retrofit, qui sépare la configuration réseau (l'URL de base) de la logique de l'application. Les modèles, le ViewModel et l'Activity dépendent uniquement de l'interface `ApiService` et des objets de données (le "contrat"), pas de l'adresse physique du serveur. Changer l'URL de base ne modifie donc qu'une seule ligne de configuration.

**2. Pourquoi l'adresse 10.0.2.2 fonctionnait-elle dans l'émulateur, mais pas sur un vrai téléphone ?**
> `10.0.2.2` est une adresse IP virtuelle spéciale réservée uniquement à l'émulateur Android pour pointer vers le `localhost` (127.0.0.1) de l'ordinateur hôte. Un vrai téléphone connecté au Wi-Fi n'a aucune connaissance de cette adresse spéciale, elle ne correspond à aucune machine sur son réseau.

**3. Quelle est la différence entre un appel qui arrive dans onFailure et une réponse 404 ou 422 qui arrive dans onResponse ?**
> `onFailure` est déclenché quand la communication réseau échoue complètement (pas d'internet, serveur introuvable, problème de sécurité SSL). Une réponse 404 ou 422 dans `onResponse` signifie que la requête a réussi à atteindre le serveur, mais que ce dernier a renvoyé une erreur HTTP applicative (respectivement : URL introuvable et données invalides).

**4. Pourquoi n'avez-vous plus besoin du fichier network_security_config.xml ?**
> Ce fichier servait à autoriser le trafic non chiffré (`http://`) vers votre PC local. Maintenant que l'API hébergée utilise le protocole sécurisé `https://`, cette exception n'est plus nécessaire et sa suppression améliore la sécurité de l'application.