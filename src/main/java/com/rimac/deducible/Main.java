package com.rimac.deducible;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rimac.deducible.model.CasoPrueba;
import com.rimac.deducible.util.ExtractorDeducible;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class Main {
    public static void main(String[] args) throws Exception {

        ObjectMapper mapper = new ObjectMapper();

        InputStreamReader reader = new InputStreamReader(
            new FileInputStream("src/main/resources/DATOS.json"),
            StandardCharsets.UTF_8
        );

        List<CasoPrueba> pruebas = mapper.readValue(reader, new TypeReference<List<CasoPrueba>>() {});

        for (CasoPrueba caso : pruebas) {
            String response = ExtractorDeducible.extractor(caso.getRequest().getPayload().getText());
            System.out.println("===================INICIO===================");
            System.out.println("Request: " + mapper.writeValueAsString(caso.getRequest()));
            System.out.println("Esperado: " + mapper.writeValueAsString(caso.getResponse()));
            System.out.println("Obtenido: " + response);
            System.out.println("===================FIN======================");
        }
    }
}
