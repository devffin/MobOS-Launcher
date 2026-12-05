# MobOS Launcher

Lanceur Android simple et installable sur Galaxy A13 (Android 8+). Il remplace l’écran d’accueil avec l’identité MobOS : **ni widgets, ni écran séparé pour la liste des applications**.

Version actuelle : **1.0-alpha.3** (`versionCode 3`).

## Installer

1. Télécharger l’APK depuis la page [Releases](https://github.com/devffin/MobOS-Launcher/releases) (ou construire localement).
2. Autoriser l’installation d’applications inconnues pour le gestionnaire de fichiers utilisé.
3. Installer l’APK, puis appuyer sur le bouton Accueil et choisir **MobOS**.
   - Ou : Paramètres → Applications → Applications par défaut → Écran d’accueil → MobOS.

## Construire

Depuis ce dossier :

```powershell
.\gradlew.bat assembleDebug
```

Pour une APK de release (signée avec la clé debug, adaptée à l’alpha) :

```powershell
.\gradlew.bat assembleRelease
```

Java 17+ et un SDK Android installé sont nécessaires (`local.properties` pointe vers le SDK local). L’APK de debug est générée dans `app/build/outputs/apk/debug/`, l’APK de release dans `app/build/outputs/apk/release/`.

## Interface

- Horloge et date réelles uniquement, rafraîchies juste après chaque changement de minute (pas de retard de 30 s).
- Dock à quatre emplacements : Téléphone / Messages / Appareil photo / Réglages MobOS par défaut. Un appui long sur un emplacement ouvre le choix de l’application (ou « Par défaut ») ; les réglages permettent de tout réinitialiser.
- Réglages MobOS avec une page d’accueil listant trois catégories cliquables : **Apparence**, **Lanceur**, **Avancé**. Chaque catégorie ouvre sa propre page avec un bouton « ‹ Réglages », conservée même après changement de palette ; le Retour système ramène à la liste des catégories. La page Apparence est un menu de trois sous-catégories cliquables, **Fond d’écran**, **Icônes** et **Heure et date**, chacune affichant sa valeur actuelle. La sous-page Heure et date permet d’activer ou masquer l’heure et la date indépendamment, et de choisir leur style : quatre styles d’heure (Grand, Fin, Gras, Compact) et trois styles de date (Longue, Courte, Accent), présentés à taille réelle grâce au `ClockStyle` partagé avec l’accueil. Chaque option active est entourée d’un filet d’accent et chaque sous-page a un bouton « ‹ Apparence » ; le Retour système y ramène aussi. La sous-page Fond d’écran présente les trois fonds par une miniature de leur dégradé réel avec le nom en petit dessous ; les couleurs des fonds et des aperçus partagent les mêmes ressources (`wall_*` dans `colors.xml`), donc la miniature correspond exactement au fond appliqué. La sous-page Icônes présente les sept palettes de la même manière ; la page Lanceur contient l’application par défaut et le rejeu de l’intro ; la page Avancé contient la remise à zéro du dock et l’effacement des favoris, protégés par une confirmation et signalés par des boutons rouges, ainsi que « À propos ». Le fond des réglages suit le fond choisi.
- Recherche dans les réglages : un champ sur la page d’accueil des réglages filtre toutes les pages (nom, chemin et mots-clés), sans tenir compte des accents ni de la casse. Les résultats sont classés par pertinence ; un appui ouvre la bonne page, fait défiler jusqu’au réglage et l’entoure brièvement. Les catégories sont masquées pendant la recherche et un message indique quand rien n’est trouvé. Cette recherche reste réservée aux réglages : l’accueil du lanceur n’a toujours ni recherche ni widget.
- Hiérarchie et retours : chaque page sous Réglages affiche un fil d’Ariane cliquable (« Réglages › Apparence › … ») en plus du bouton « ‹ » et du Retour système. Chaque page rouverte revient en haut, pour que le fil et le bouton Retour restent visibles même après avoir consulté un réglage situé bas dans la page.
- Pack d’icônes MobOS local au launcher : Téléphone, Messages, Appareil photo, Galerie, Photos, Calculatrice, Agenda, Horloge, Contacts, Notes, Fichiers, Enregistreur vocal, Navigateur, YouTube, Play Store, Réglages et logo M. Ce sont des vectoriels dont les couleurs passent par les attributs de thème (`attrs.xml`, `styles.xml`) et les couleurs de base de `res/values/colors.xml`. Sept palettes sont proposées dans la sous-page Icônes des réglages : Aurore, Nuit, Aube, Menthe, Blanc monochrome, Dégradé Ciel et Dégradé Flamme. Chacune est présentée par un aperçu de quatre icônes (Téléphone, Messages, Appareil photo, Galerie) avec le nom de la couleur en petit dessous. Les aperçus sont fidèles au lanceur : les vectoriels sont gonflés avec le thème de la palette (`iconAccent` / `iconInk`), donc les quatre icônes d’une même rangée partagent exactement les couleurs réelles de cette palette, sans teinte arbitraire. Les palettes Dégradé Ciel et Dégradé Flamme appliquent leur dégradé au masque alpha des icônes, comme dans le lanceur. Les dégradés sont appliqués aux traits et aux pleins des icônes via leur masque alpha, pas à une tuile derrière elles ; les icônes système conservées ne sont jamais teintées ni recouvertes d’un dégradé, que ce soit dans le tiroir, le dock ou les favoris. Il ne modifie pas les icônes du reste du téléphone ; les applications non reconnues gardent leur icône système. F-Droid et YT Studio utilisent également leur icône système d’origine.
- **Glissement vers le haut** : fait glisser un panneau « Toutes les applications » depuis le bas du même écran, avec effet de profondeur puis apparition en cascade des icônes. Glissement vers le bas depuis le titre, appui sur la poignée ou le fond, ou bouton Retour : referme le panneau. Le glissement est détecté sur tout l’écran, sans bloquer les clics du dock.
- Retour tactile animé sur le dock et les applications, fondus de l’horloge et du fond d’écran, transitions d’entrée/sortie des réglages.
- Animation de démarrage MobOS au lancement de l’icône (2,4 s) : révélation décalée du logo, de la marque et du pied de page, changements d’étape en fondu puis fondu vers l’accueil. Si l’on quitte l’écran avant la fin, l’animation est annulée au lieu de relancer l’accueil ensuite ; le bouton « Rejouer l’animation » la relance à la demande.
- **Recherche** : champ de filtrage dans le tiroir uniquement (nom ou paquet), jamais sur l’accueil. La recherche ignore la casse et les accents : « telephone » trouve « Téléphone ».
- **Favoris** : appui long sur une application du tiroir pour l’épingler ; la barre dédiée apparaît au-dessus de la grille, appui long sur un favori pour le retirer. L’ordre d’épinglage est conservé d’une session à l’autre.
- **Raccourcis d’application** : appui long sur une icône du tiroir pour Ouvrir, voir les Infos, Désinstaller (applications non système), gérer les favoris ou ouvrir le Play Store.
- **Gestes** : double appui sur l’accueil ou sur le titre du tiroir pour ouvrir/fermer le panneau ; glissement horizontal sur l’accueil pour changer de fond d’écran. Le fond change par un fondu sur un calque dédié : l’horloge et le dock ne clignotent pas, y compris quand on revient d’une application. Les swipes rapides sont mis en file et enchaînés proprement.

Volontairement absents de l’accueil : la barre supérieure (heure, batterie, engrenage), le texte « Chez vous », les cartes widgets et la recherche. La liste des applications, la recherche et les favoris restent masqués jusqu’au geste, puis se déploient par-dessus l’accueil sans changer d’écran.

## Limites (sans root ni ROM)

Un lanceur ne peut pas remplacer **l’écran verrouillé**, **la barre d’état** ni **l’animation de démarrage du téléphone** : ces éléments appartiennent au système (One UI). Les modifier demande une ROM personnalisée, donc un bootloader déverrouillé. L’animation MobOS fournie ici joue au lancement de l’application, pas au démarrage physique de l’appareil.
