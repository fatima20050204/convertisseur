# Convertisseur XML, JSON et YAML

Application web Java qui convertit des documents **XML ⇄ JSON** et **XML ⇄ YAML**, avec validation par un schéma **XSD**.

## Vidéo récapitulative

Ce projet a une vidéo récapitulative qui présente l’application et son fonctionnement en 3 minutes : [regarder la vidéo](LIEN_DE_LA_VIDEO).

## Fonctionnalités

- Lecture du XML avec un parser DOM (`DocumentBuilder`)
- Validation avec `etudiants.xsd`, avec le numéro de ligne des erreurs XML
- Validation du XML produit à partir de JSON ou de YAML
- Import, conversion et téléchargement depuis le navigateur

## Technologies

Java 21, Spring Boot 4, Maven, DOM, `javax.xml.validation`, Jackson 3, HTML, CSS et JavaScript.

## Installation

Il faut un JDK 21 et une connexion Internet au premier lancement.

```bash
git clone https://github.com/fatima20050204/convertisseur.git
cd convertisseur
./mvnw spring-boot:run
```

Sous Windows, utiliser `.\mvnw.cmd spring-boot:run`. Ouvrir ensuite http://localhost:8080.

## Utilisation

1. Choisir le sens de la conversion.
2. Importer un fichier (un exemple : `exemples/etudiants.xml`).
3. Cliquer sur **Convertir**, puis sur **Télécharger**.

### API

`POST /api/convertir` avec les champs `fichier` et `type` (`xml-json`, `json-xml`, `xml-yaml` ou `yaml-xml`).

```bash
curl -F "fichier=@exemples/etudiants.xml" -F "type=xml-json" http://localhost:8080/api/convertir
```

La réponse a le code 200 en cas de succès et 400 en cas d’erreur.

## Règles du schéma

La racine `etudiants` contient au moins un `etudiant`, avec dans cet ordre :

| Élément | Règle |
|---|---|
| `id` | entier positif et unique |
| `nom`, `prenom` | texte non vide |
| `email` | de la forme `x@y.z` |
| `filiere` | texte non vide |
| `note` | nombre de 0 à 20 |

## Structure

```
src/main/java/com/exemple/convertisseur/
├── ConvertisseurApplication.java   démarrage
├── ConversionController.java       API web
├── ConversionService.java          conversions
└── XmlParserService.java           lecture et validation
src/main/resources/
├── etudiants.xsd
└── static/                         interface
```

## Diagrammes UML

### Diagramme de classes

![Diagramme de classes](docs/class-diagram.png)

Code source : [class-diagram.puml](docs/class-diagram.puml)

### Diagramme de séquence

![Diagramme de séquence](docs/sequence-diagram.png)

Code source : [sequence-diagram.puml](docs/sequence-diagram.puml)

### Diagramme de déploiement

![Diagramme de déploiement](docs/deployment-diagram.png)

Code source : [deployment-diagram.puml](docs/deployment-diagram.puml)

## Tests

L’application étant lancée, dans un autre terminal :

```bash
cd tests
bash tests.sh
```

Neuf cas sont vérifiés, avec des fichiers corrects et incorrects.

## Limites

- Seuls les documents conformes à `etudiants.xsd` sont convertis.
- Les valeurs XML deviennent du texte en JSON et en YAML.