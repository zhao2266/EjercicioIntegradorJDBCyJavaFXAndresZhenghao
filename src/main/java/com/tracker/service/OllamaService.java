package com.tracker.service;

import com.tracker.model.Contacto;
import com.tracker.model.Oferta;
import io.github.ollama4j.Ollama;
import io.github.ollama4j.models.generate.OllamaGenerateRequest;
import io.github.ollama4j.models.response.OllamaResult;
import java.util.List;
import java.util.stream.Collectors;

public class OllamaService {

    private static final String DEFAULT_HOST = "http://localhost:11434";
    private static final String DEFAULT_MODEL = "llama3.2";

    private final String host;
    private final String modelo;

    public OllamaService() {
        this(DEFAULT_HOST, DEFAULT_MODEL);
    }

    public OllamaService(String host, String modelo) {
        this.host = host;
        this.modelo = modelo;
    }

    public String generarCartaPresentacion(Oferta oferta, List<Contacto> contactosEmpresa, String notasCandidato) {
        if (oferta == null) {
            throw new IllegalArgumentException("Debes seleccionar una oferta para generar la carta de presentación");
        }
        String prompt = construirPrompt(oferta, contactosEmpresa, notasCandidato);
        try {
            Ollama ollama = new Ollama(host);
            if (!ollama.ping()) {
                throw new IllegalStateException("Ollama no está disponible en " + host + ". Asegúrate de tener el servidor ejecutándose.");
            }
            OllamaGenerateRequest request = OllamaGenerateRequest.builder()
                    .withModel(modelo)
                    .withPrompt(prompt)
                    .build();
            OllamaResult result = ollama.generate(request, null);
            if (result == null || result.getResponse() == null || result.getResponse().isBlank()) {
                throw new IllegalStateException("El modelo " + modelo + " no devolvió contenido.");
            }
            return result.getResponse().trim();
        } catch (IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException(
                    "No se pudo conectar con Ollama (" + host + ") o generar respuesta con el modelo '" + modelo + "': " + e.getMessage(),
                    e
            );
        }
    }

    private String construirPrompt(Oferta oferta, List<Contacto> contactosEmpresa, String notasCandidato) {
        String nombreEmpresa = oferta.getEmpresa() != null ? oferta.getEmpresa().getNombre() : "la empresa";
        String sectorEmpresa = oferta.getEmpresa() != null ? oferta.getEmpresa().getSector() : "no especificado";
        String descripcion = oferta.getDescripcion() != null && !oferta.getDescripcion().isBlank()
                ? oferta.getDescripcion()
                : "No especificada";
        String salario = oferta.getSalario() > 0 ? oferta.getSalario() + " EUR" : "No especificado";
        String listaContactos = (contactosEmpresa == null || contactosEmpresa.isEmpty())
                ? "Ninguno registrado"
                : contactosEmpresa.stream()
                .map(c -> c.getNombre() + (c.getPuesto() != null && !c.getPuesto().isBlank() ? " (" + c.getPuesto() + ")" : ""))
                .collect(Collectors.joining(", "));
        String notasTexto = (notasCandidato != null && !notasCandidato.isBlank())
                ? notasCandidato
                : "Sin notas adicionales";

        return """
                Actúa como un asesor profesional de carrera y redacción de candidaturas.
                Redacta una carta de presentación clara, motivadora, profesional y bien estructurada en español, lista para copiar y pegar en una plataforma de empleo.

                Contexto de la candidatura:
                - Puesto: %s
                - Empresa: %s
                - Sector: %s
                - Estado actual: %s
                - Fecha de postulación: %s
                - Salario de referencia: %s
                - Descripción del puesto: %s
                - Contactos asociados en la empresa: %s
                - Notas personales relevantes: %s

                Instrucciones:
                - Destaca motivación por el puesto y la empresa.
                - Mantén un tono cercano y profesional.
                - Evita rellenos genéricos excesivos y usa placeholders claros solo si falta información del candidato.
                """.formatted(
                oferta.getTitulo(),
                nombreEmpresa,
                sectorEmpresa,
                oferta.getEstado(),
                oferta.getFechaPostulacion(),
                salario,
                descripcion,
                listaContactos,
                notasTexto
        );
    }
}