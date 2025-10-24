package com.rimac.deducible.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rimac.deducible.model.Deducible;
import com.rimac.deducible.model.Response;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ExtractorDeducible {

    public static String extractor(String texto) {

        List<Deducible> deducibles = new ArrayList<>();

        Pattern patron = Pattern.compile(
                "(\\d{1,2})(?:\\.\\d+)?\\s*%[^.]{0,200}?m[ií]n(?:imo)?(?:\\s+de)?\\s+(US\\$|S/\\.|USD|PEN)?\\s*([\\d,]+(?:\\.\\d+)?)",
                Pattern.CASE_INSENSITIVE
        );

        Matcher coincidencias = patron.matcher(texto);
        while (coincidencias.find()) {
            int inicio = coincidencias.start();
            int fin = coincidencias.end();

            int inicioContexto = Math.max(0, inicio - 80);
            String contextoPrevio = texto.substring(inicioContexto, inicio).toLowerCase();
            String porcentajeYMinimo = coincidencias.group(0).toLowerCase();

            String despuesPara = texto.substring(fin, Math.min(texto.length(), fin + 40)).toLowerCase();
            boolean excepcionParaDespues = despuesPara.trim().startsWith("para") && esExcepcion(despuesPara);
            boolean excepcionParaAntes = contextoPrevio.contains("para") && esExcepcion(contextoPrevio);

            if (esExcepcion(contextoPrevio) || esExcepcion(porcentajeYMinimo) || excepcionParaDespues || excepcionParaAntes) {
                continue;
            }

            double valorDeducible = Double.parseDouble(coincidencias.group(1));
            String moneda = coincidencias.group(2);
            double valorCopago = Double.parseDouble(coincidencias.group(3).replace(",", ""));

            String contextoTipo = (texto.substring(Math.max(0, inicio - 70), Math.min(texto.length(), fin + 70))).toLowerCase();
            String tipo;
            if (contextoTipo.contains("multimarca")) {
                tipo = "Multimarca";
            } else if (contextoTipo.contains("concesionario")) {
                tipo = "Concesionario";
            } else {
                tipo = "NO TIPO";
            }

            String contextoMarca = texto.substring(Math.max(0, inicio - 150), inicio);
            String marca = extraerMarcas(contextoMarca);

            String taller = extraerTaller(texto, inicio, fin, coincidencias);

            Deducible deducible = new Deducible();
            deducible.setDeducible((int) valorDeducible);
            deducible.setCopago((int) valorCopago);
            deducible.setMoneda(normalizarMoneda(moneda));
            deducible.setTipo(tipo);
            deducible.setMarca(marca);
            deducible.setTaller(taller);

            deducibles.add(deducible);
        }
        
        Set<Deducible> deduciblesUnicos = new LinkedHashSet<>(deducibles);

        Response respuesta = new Response();
        respuesta.setPayload(new ArrayList<>(deduciblesUnicos));

        ObjectMapper mapper = new ObjectMapper();
        String responseStr = "";
        try {
            responseStr =  mapper.writeValueAsString(respuesta);
        } catch (JsonProcessingException e) {}

        return responseStr;
    }

    private static boolean esExcepcion(String texto) {
        for (String excepcion : Constantes.LISTA_EXCEPCIONES) {
            if (texto.contains(excepcion)) {
                return true;
            }
        }
        return false;
    }
    
    private static String extraerMarcas(String text) {
        Set<String> marcasEncontradas = new LinkedHashSet<>();
        String textFormateado = text.toUpperCase();
        for (String marca : Constantes.LISTA_MARCAS) {
            if (textFormateado.contains(marca)) {
                marcasEncontradas.add(marca.toUpperCase());
            }
        }
        if (!marcasEncontradas.isEmpty()) {
            return String.join(", ", marcasEncontradas);
        }
        return "NO MARCA";
    }

    private static String extraerTaller(String texto, int inicio, int fin, Matcher coincidencias) {
        String[] palabrasGenericas = {"AFILIADOS", "MULTIMARCA", "ESPECIALES", "PREFERENCIALES", "CONCESIONARIO", "RED", "PROPIO", "AUTORIZADOS", "ESPECIAL", "OFICIALES"};
        Pattern p = Pattern.compile("taller(?:es)?\\s+([A-Za-zÁÉÍÓÚÑáéíóúñ0-9]+(?:\\s+[A-Za-zÁÉÍÓÚÑáéíóúñ0-9]+)?)(?![a-zA-ZÁÉÍÓÚÑáéíóúñ0-9])", Pattern.CASE_INSENSITIVE);

        String[] contextos = {
            texto.substring(fin, Math.min(texto.length(), fin + 50)),
            coincidencias.group(0),
            texto.substring(Math.max(0, inicio - 15), inicio)
        };

        for (String ctx : contextos) {
            Matcher m = p.matcher(ctx);
            if (m.find()) {
                String nombre = m.group(1).trim();
                nombre = nombre.split("[.,:;0-9]")[0].trim();
                boolean esGenerico = nombre.length() < 3;
                for (String gen : palabrasGenericas) {
                    if (nombre.equalsIgnoreCase(gen) || nombre.toUpperCase().contains(gen) ||
                        nombre.toLowerCase().startsWith("en caso") || nombre.toLowerCase().startsWith("otros")) {
                        esGenerico = true;
                        break;
                    }
                }
                if (!esGenerico) return nombre;
            }
        }
        return "NO TALLER";
    }

    private static String normalizarMoneda(String valorMoneda) {
        if (valorMoneda == null) return "USD";
        String v = valorMoneda.toUpperCase();
        if (v.contains("PEN") || v.contains("S/")) return "PEN";
        if (v.contains("US") || v.contains("USD")) return "USD";
        return "USD";
    }
}
