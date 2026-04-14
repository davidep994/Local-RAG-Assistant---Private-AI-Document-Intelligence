# 🧠 Local RAG Assistant - Private AI Document Intelligence

A production-grade implementation of **Retrieval-Augmented Generation (RAG)** running entirely on a local machine. This API allows users to "talk" to their private PDF documents without data ever leaving the infrastructure.

---

## 🚀 The Architecture

This project demonstrates a full AI pipeline using the latest **Spring AI** framework:

1.  **Document Ingestion:** Reads and parses PDF binary data.
2.  **Text Splitting:** Breaks down text into semantic chunks to respect LLM context windows.
3.  **Embedding Generation:** Uses **Ollama (nomic-embed-text)** to transform text into 768-dimensional vectors.
4.  **Vector Storage:** Stores and indexes embeddings in **ChromaDB** for millisecond similarity searches.
5.  **Retrieval & Generation:** Performs a similarity search to find relevant context and uses **Llama 3** to generate grounded, hallucination-free responses.

---

## 🛠️ Tech Stack

* **Framework:** Spring Boot 3.3.7 & Spring AI
* **Local LLM Server:** Ollama (Models: `llama3`, `nomic-embed-text`)
* **Vector Database:** ChromaDB (Running via Docker)
* **Parsing:** Apache PDFBox via Spring AI PDF Reader

---

## 🛠️ Installation & Setup

### 1. Infrastructure
Ensure Docker is running and spin up the vector store:
```bash
docker-compose up -d
```

### 2. Local AI Models
   Install Ollama and download the required models:
```bash
ollama pull llama3
ollama pull nomic-embed-text
```

### 3. Run the Application
Install Ollama and download the required models:
```bash
./mvnw spring-boot:run
```

---

## 🔌 API Endpoints

### 📤 Ingest Document
GET /api/rag/ingest

Triggers the pipeline to read src/main/resources/manual.pdf, chunk it, and populate the vector database.

### 💬 Ask a Question
GET /api/rag/ask?question=What is the warranty period?

Performs similarity search, injects context into the prompt, and returns the AI-generated answer.

### 🛡️ Key Advantage: Privacy by Design
Unlike GPT-based solutions, this assistant is 100% offline. It is ideal for sensitive corporate data, legal documents, or private technical manuals where data sovereignty is a priority.

---

### 👤 Autor
Davide - Desarrollo y Arquitectura