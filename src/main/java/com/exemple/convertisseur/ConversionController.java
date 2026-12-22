package com.exemple.convertisseur;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api")
public class ConversionController {

    private static final MediaType TEXTE =
            new MediaType("text", "plain", StandardCharsets.UTF_8);

    private final ConversionService service;

    public ConversionController(ConversionService service) {
        this.service = service;
    }

    @PostMapping("/convertir")
    public ResponseEntity<String> convertir(
            @RequestParam("fichier") MultipartFile fichier,
            @RequestParam("type") String type) {
        try {
            if (fichier.isEmpty()) {
                throw new IllegalArgumentException("Le fichier est vide.");
            }
            String contenu = new String(fichier.getBytes(), StandardCharsets.UTF_8)
                    .replace("\uFEFF", ""); // retire le BOM éventuel

            String resultat = switch (type) {
                case "xml-json" -> service.xmlVersJson(contenu);
                case "json-xml" -> service.jsonVersXml(contenu);
                case "xml-yaml" -> service.xmlVersYaml(contenu);
                case "yaml-xml" -> service.yamlVersXml(contenu);
                default -> throw new IllegalArgumentException("Type inconnu : " + type);
            };

            return ResponseEntity.ok().contentType(TEXTE).body(resultat);

        } catch (Exception e) {
            // Fichier incorrect : code 400 avec l'explication
            return ResponseEntity.badRequest().contentType(TEXTE)
                    .body("Erreur : " + e.getMessage());
        }
    }
}