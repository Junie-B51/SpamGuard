# Projet SpamGuard - TD Final

**Étudiante** : NDUE JUNIELLE BARIKI

## Questions de compréhension

**1. Pour passer de l'API locale à l'API hébergée, une seule ligne Java a changé. Pourquoi le reste du code n'a-t-il pas eu besoin d'être modifié ?**
> Parce que Retrofit sépare l'adresse du serveur du reste de l'application. On a juste changé l'URL de base dans la configuration de Retrofit. Comme le ViewModel et les écrans utilisent l'interface `ApiService` et les modèles Java, ils s'en fichent de savoir si l'API est sur un PC ou sur internet, tant que les routes sont les mêmes.

**2. Pourquoi l'adresse 10.0.2.2 fonctionnait-elle dans l'émulateur, mais pas sur un vrai téléphone ?**
> L'adresse 10.0.2.2 est une adresse spéciale que seul l'émulateur Android comprend pour pointer vers le localhost du PC. Un vrai téléphone ne connaît pas cette adresse, elle n'existe pas sur le réseau Wi-Fi réel.

**3. Quelle est la différence entre un appel qui arrive dans onFailure et une réponse 404 ou 422 qui arrive dans onResponse ?**
> `onFailure` veut dire que la communication a échoué complètement (pas de réseau, serveur éteint, erreur SSL). Une réponse 404 ou 422 dans `onResponse` signifie que le serveur a bien reçu la requête et a répondu, mais qu'il indique une erreur (mauvaise URL ou données invalides).

**4. Pourquoi n'avez-vous plus besoin du fichier network_security_config.xml ?**
> Parce que l'API hébergée utilise maintenant le protocole HTTPS, qui est sécurisé et chiffré par défaut. Le fichier network_security_config.xml servait seulement à contourner la sécurité d'Android pour autoriser du HTTP non sécurisé vers notre PC local.
