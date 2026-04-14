package com.example.rag_assistant.services;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RagService {

    private final VectorStore vectorStore;
    private final ChatClient chatClient;

    // Inyectamos las herramientas que Spring AI nos prepara automáticamente
    public RagService(VectorStore vectorStore, ChatClient.Builder chatClientBuilder) {
        this.vectorStore = vectorStore;
        this.chatClient = chatClientBuilder.build();
    }

    /**
     * FASE 1: INGESTIÓN (Leer PDF -> Trocear -> Guardar en ChromaDB)
     */
    public String ingestPdf(Resource pdfFile) {
        // 1. Leer el documento
        PagePdfDocumentReader pdfReader = new PagePdfDocumentReader(pdfFile);
        List<Document> documents = pdfReader.get();

        // 2. Dividir el texto en "Chunks" (fragmentos pequeños) para no saturar la IA
        TokenTextSplitter textSplitter = new TokenTextSplitter();
        List<Document> splitDocuments = textSplitter.apply(documents);

        // 3. Convertir a vectores (Embeddings) y guardar en ChromaDB
        vectorStore.add(splitDocuments);

        return "¡PDF ingerido y vectorizado correctamente! Chunks creados: " + splitDocuments.size();
    }

    /**
     * FASE 2: CONSULTA (Buscar contexto -> Crear Prompt -> Preguntar a LLM)
     */
    public String askQuestion(String question) {

        // 1. Búsqueda por similitud (Versión compatible con 1.0.0-M4)
        // Usamos query(question) y luego configuramos el topK
        List<Document> similarDocuments = vectorStore.similaritySearch(
                SearchRequest.query(question)
                        .withTopK(3)
        );

        // 2. Extraer el texto de esos fragmentos
        String context = similarDocuments.stream()
                .map(Document::getContent)
                .collect(Collectors.joining("\n---\n"));

        // 3. Construir el "Prompt Aumentado"
        String systemPrompt = """
                Eres un asistente técnico experto. Responde a la pregunta del usuario basándote ÚNICA Y EXCLUSIVAMENTE en el siguiente contexto.
                Si la respuesta no está en el contexto, di "No tengo información en el manual sobre eso".
                
                CONTEXTO:
                """ + context;

        // 4. Hacer la llamada a Ollama (Vía ChatClient)
        return chatClient.prompt()
                .system(systemPrompt)
                .user(question)
                .call()
                .content();
    }
}