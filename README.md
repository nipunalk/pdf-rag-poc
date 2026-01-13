# PDF RAG (Retrieval-Augmented Generation) PoC

A Java 21-based proof of concept demonstrating the RAG pattern for AI-powered PDF document analysis using Google's Gemini API.

## Overview

This application demonstrates a practical implementation of the Retrieval-Augmented Generation (RAG) pattern for processing and analyzing PDF documents. It extracts text from PDFs, chunks the content, generates embeddings using Gemini AI, stores them in a vector database, and enables intelligent question-answering based on the document content.

## Architecture

### RAG Pattern Components

1. **Document Ingestion**: PDF text extraction using Apache PDFBox
2. **Text Chunking**: Intelligent text segmentation with configurable chunk size and overlap
3. **Embedding Generation**: Vector embeddings created using Gemini's embedding model
4. **Vector Storage**: In-memory vector store with cosine similarity search
5. **Query Processing**: Question embeddings matched against document chunks
6. **Answer Generation**: Context-aware answers generated using Gemini LLM

## Project Structure

```
pdf-rag-poc/
├── src/main/java/com/ai/poc/
│   ├── PdfRagApplication.java          # Main application entry point
│   ├── config/
│   │   └── AppConfig.java              # Configuration loader
│   ├── model/
│   │   └── DocumentChunk.java          # Document chunk model
│   └── service/
│       ├── PdfExtractionService.java   # PDF text extraction
│       ├── ChunkingService.java        # Text chunking logic
│       ├── GeminiService.java          # Gemini API integration
│       ├── VectorStoreService.java     # Vector storage and similarity search
│       └── RagService.java             # RAG orchestration
├── src/main/resources/
│   ├── application.yml                 # Application configuration
│   └── sample-document.pdf             # Sample PDF for testing
├── build.gradle                        # Gradle build configuration
└── README.md
```

## Prerequisites

- Java 21 or higher
- Gradle 8.x
- Google Gemini API key

## Setup Instructions

### 1. Get Gemini API Key

1. Visit [Google AI Studio](https://makersuite.google.com/app/apikey)
2. Sign in with your Google account
3. Create a new API key
4. Copy the API key

### 2. Configure the Application

Open `src/main/resources/application.yml` and replace the placeholder with your API key:

```yaml
gemini:
  api:
    key: YOUR_ACTUAL_GEMINI_API_KEY_HERE
```

### 3. Build the Project

```bash
./gradlew build
```

On Windows:
```bash
gradlew.bat build
```

### 4. Run the Application

```bash
./gradlew run
```

On Windows:
```bash
gradlew.bat run
```

## Usage

The application runs in two modes:

### 1. Demo Mode
Automatically runs predefined queries against the sample PDF:
- "What is the main topic of this document?"
- "Can you summarize the key points?"
- "What are the important concepts mentioned?"

### 2. Interactive Mode
After demo queries, you can ask your own questions:
```
Your question: What is machine learning?
Answer: [AI-generated response based on document content]

Your question: exit
Goodbye!
```

## Configuration Options

Edit `application.yml` to customize behavior:

```yaml
gemini:
  api:
    model: gemini-1.5-flash              # LLM model for Q&A
    embedding-model: text-embedding-004   # Embedding model

rag:
  chunk-size: 500          # Characters per chunk
  chunk-overlap: 50        # Overlap between chunks
  top-k-results: 3         # Number of chunks to retrieve

pdf:
  resource-path: sample-document.pdf  # PDF file in resources folder
```

## Adding Your Own PDF

1. Place your PDF file in `src/main/resources/`
2. Update the `pdf.resource-path` in `application.yml`
3. Rebuild and run the application

## Key Features

- **PDF Processing**: Extracts text from any PDF document
- **Intelligent Chunking**: Splits text at sentence boundaries for better context
- **Semantic Search**: Uses vector embeddings for accurate content retrieval
- **Context-Aware Answers**: Generates answers based on relevant document sections
- **Configurable**: Easily adjust chunk sizes, model selection, and retrieval parameters
- **Interactive CLI**: Ask questions in real-time about the document

## Technical Details

### RAG Workflow

1. **Indexing Phase**:
   - Load PDF from resources
   - Extract all text content
   - Split text into overlapping chunks
   - Generate embeddings for each chunk using Gemini
   - Store chunks and embeddings in vector store

2. **Query Phase**:
   - Receive user question
   - Generate embedding for the question
   - Find top-K most similar chunks using cosine similarity
   - Pass relevant chunks as context to Gemini LLM
   - Generate and return contextual answer

### Vector Similarity

Uses cosine similarity to measure relevance:
```
similarity = (A · B) / (||A|| × ||B||)
```

### Dependencies

- **Apache PDFBox 3.0.1**: PDF text extraction
- **OkHttp 4.12.0**: HTTP client for Gemini API
- **Gson 2.10.1**: JSON parsing
- **SnakeYAML 2.2**: YAML configuration
- **Lombok 1.18.30**: Reduce boilerplate code
- **SLF4J + Logback**: Logging

## API Rate Limiting

The application includes a 100ms delay between embedding requests to respect API rate limits. Adjust in `RagService.java:24` if needed.

## Troubleshooting

### "Please set your Gemini API key"
- Ensure you've replaced `YOUR_GEMINI_API_KEY_HERE` in `application.yml` with your actual API key

### "PDF file not found"
- Verify the PDF file exists in `src/main/resources/`
- Check the `pdf.resource-path` in `application.yml` matches your filename

### "Embedding request failed"
- Verify your API key is valid
- Check your internet connection
- Ensure you haven't exceeded Gemini API quota

### Build errors
- Verify Java 21 is installed: `java -version`
- Clear Gradle cache: `./gradlew clean`

## Future Enhancements

- Support for multiple PDF documents
- Persistent vector storage (PostgreSQL with pgvector)
- Web UI for document upload and querying
- Support for other document formats (DOCX, TXT)
- Advanced chunking strategies (semantic chunking)
- Caching layer for embeddings
- Streaming responses

## License

This is a proof of concept for educational purposes.

## Resources

- [Gemini API Documentation](https://ai.google.dev/docs)
- [RAG Pattern Overview](https://www.anthropic.com/index/retrieval-augmented-generation)
- [Apache PDFBox](https://pdfbox.apache.org/)
