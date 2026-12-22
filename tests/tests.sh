#!/bin/bash
# À lancer à la racine du projet, application démarrée
tester() {  # fichier, type, code attendu
    code=$(curl -s -o /dev/null -w "%{http_code}" -F "fichier=@exemples/$1" -F "type=$2" http://localhost:8080/api/convertir)
    if [ "$code" = "$3" ]; then etat="OK   "; else etat="ECHEC"; fi
    echo "$etat $1 ($2) : attendu $3, obtenu $code"
}
tester correct.xml     xml-json 200
tester correct.xml     xml-yaml 200
tester correct.json    json-xml 200
tester correct.yaml    yaml-xml 200
tester note_25.xml     xml-json 400
tester mal_forme.xml   xml-yaml 400
tester email_faux.json json-xml 400
tester ordre_faux.yaml yaml-xml 400
tester vide.xml        xml-json 400
