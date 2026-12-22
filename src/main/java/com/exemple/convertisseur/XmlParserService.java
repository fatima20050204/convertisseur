package com.exemple.convertisseur;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.ErrorHandler;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Service
public class XmlParserService {

    /** Lit un flux XML et construit l'arbre DOM en mémoire. */
    public Document lire(InputStream xml) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        // Sécurité : refuse les DOCTYPE (protection contre les attaques XXE)
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);

        Document document = factory.newDocumentBuilder().parse(xml);
        document.getDocumentElement().normalize();
        return document;
    }

    /** Valide le XML avec etudiants.xsd. Une liste vide signifie : valide. */
    public List<String> valider(byte[] xml) throws Exception {
        List<String> erreurs = new ArrayList<>();

        // 1) Le XML doit d'abord être bien formé
        try {
            lire(new ByteArrayInputStream(xml));
        } catch (SAXParseException e) {
            erreurs.add(message(e));
            return erreurs;
        }

        // 2) Puis respecter le schéma
        SchemaFactory factory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
        Schema schema = factory.newSchema(new ClassPathResource("etudiants.xsd").getURL());
        Validator validator = schema.newValidator();

        validator.setErrorHandler(new ErrorHandler() {
            @Override
            public void warning(SAXParseException e) {
                // les avertissements ne bloquent pas
            }

            @Override
            public void error(SAXParseException e) {
                erreurs.add(message(e));
            }

            @Override
            public void fatalError(SAXParseException e) throws SAXException {
                throw e;
            }
        });

        validator.validate(new StreamSource(new ByteArrayInputStream(xml)));
        return erreurs;
    }

    private String message(SAXParseException e) {
        return "Ligne " + e.getLineNumber() + " : " + e.getMessage();
    }

    /** Retourne un texte qui montre tous les éléments du document. */
    public String decrire(Document document) {
        StringBuilder resultat = new StringBuilder();
        parcourir(document.getDocumentElement(), 0, resultat);
        return resultat.toString();
    }

    private void parcourir(Element element, int niveau, StringBuilder resultat) {
        resultat.append("  ".repeat(niveau)).append(element.getTagName());

        NodeList enfants = element.getChildNodes();
        boolean aDesElements = false;

        for (int i = 0; i < enfants.getLength(); i++) {
            if (enfants.item(i).getNodeType() == Node.ELEMENT_NODE) {
                if (!aDesElements) {
                    resultat.append('\n');
                    aDesElements = true;
                }
                parcourir((Element) enfants.item(i), niveau + 1, resultat);
            }
        }

        if (!aDesElements) {
            resultat.append(" : ").append(element.getTextContent().trim()).append('\n');
        }
    }
}