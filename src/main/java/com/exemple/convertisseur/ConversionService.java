package com.exemple.convertisseur;

import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;
import tools.jackson.dataformat.xml.XmlMapper;
import tools.jackson.dataformat.yaml.YAMLMapper;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
public class ConversionService {

    private final XmlParserService parser;
    private final XmlMapper xmlMapper = new XmlMapper();
    private final JsonMapper jsonMapper = new JsonMapper();
    private final YAMLMapper yamlMapper = new YAMLMapper();

    public ConversionService(XmlParserService parser) {
        this.parser = parser;
    }

    public String xmlVersJson(String xml) throws Exception {
        return jsonMapper.writerWithDefaultPrettyPrinter()
                .writeValueAsString(xmlVersArbre(xml));
    }

    public String jsonVersXml(String json) throws Exception {
        return arbreVersXml(jsonMapper.readTree(json));
    }

    public String xmlVersYaml(String xml) throws Exception {
        return yamlMapper.writeValueAsString(xmlVersArbre(xml));
    }

    public String yamlVersXml(String yaml) throws Exception {
        return arbreVersXml(yamlMapper.readTree(yaml));
    }

    /** Partie commune : XML validé, puis arbre avec sa racine. */
    private ObjectNode xmlVersArbre(String xml) throws Exception {
        verifier(xml);
        byte[] octets = xml.getBytes(StandardCharsets.UTF_8);
        String racine = parser.lire(new ByteArrayInputStream(octets))
                .getDocumentElement().getTagName();

        JsonNode contenu = xmlMapper.readTree(xml);
        if (contenu instanceof ObjectNode objet) {
            // Ces attributs désignent le schéma, ce ne sont pas des données
            objet.remove("noNamespaceSchemaLocation");
            objet.remove("schemaLocation");
        }

        ObjectNode resultat = jsonMapper.createObjectNode();
        resultat.set(racine, contenu);
        return resultat;
    }

    /** Partie commune : arbre vers XML, puis validation du résultat. */
    private String arbreVersXml(JsonNode arbre) throws Exception {
        if (!arbre.isObject() || arbre.size() != 1) {
            throw new IllegalArgumentException(
                    "Le document doit avoir une seule clé racine, par exemple \"etudiants\".");
        }

        // La clé unique devient la balise racine
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
                + xmlMapper.writerWithDefaultPrettyPrinter()
                .writeValueAsString(arbre);

        verifier(xml);
        return xml;
    }

    /** Arrête la conversion si le XML ne respecte pas le XSD. */
    private void verifier(String xml) throws Exception {
        List<String> erreurs = parser.valider(xml.getBytes(StandardCharsets.UTF_8));
        if (!erreurs.isEmpty()) {
            throw new IllegalArgumentException(String.join("\n", erreurs));
        }
    }
}