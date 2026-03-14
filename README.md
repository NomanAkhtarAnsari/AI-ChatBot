# Read Me First
The following was discovered as part of building this project:

# Getting Started

## Reference Documentation
For further reference, please consider the following sections:

- [Official Apache Maven documentation](https://maven.apache.org/guides/index.html)
- [Spring Boot Maven Plugin Reference Guide](https://docs.spring.io/spring-boot/4.0.3/maven-plugin)
- [Create an OCI image](https://docs.spring.io/spring-boot/4.0.3/maven-plugin/build-image.html)
- [Spring Web](https://docs.spring.io/spring-boot/4.0.3/reference/web/servlet.html)

## Guides
The following guides illustrate how to use some features concretely:

- [Building a RESTful Web Service](https://spring.io/guides/gs/rest-service/)
- [Serving Web Content with Spring MVC](https://spring.io/guides/gs/serving-web-content/)
- [Building REST services with Spring](https://spring.io/guides/tutorials/rest/)

## Maven Parent overrides

Due to Maven's design, elements are inherited from the parent POM to the project POM.
While most of the inheritance is fine, it also inherits unwanted elements like `<license>, <developers>, and others` from the parent.
To prevent this, the project POM contains empty overrides for these elements.
If you manually switch to a different parent and actually want the inheritance, you need to remove those overrides.

# AI ChatBot – Local LLM Chat Assistant

A Spring Boot based AI assistant that integrates with a local LLM using Ollama. The application allows users to send questions, maintain conversation history, and receive AI-generated responses.

The project also stores chat messages in a database and manages conversation context for better responses.

# Features

- AI chat API using local LLM
- Conversation history stored in database
- Automatic conversation summarization
- Soft deletion of old messages
- REST APIs for chat interaction
- Debug endpoint for viewing chat history
- Simple HTML UI for testing APIs
- Tech Stack

## Backend

- Java 17+
- Spring Boot
- Spring Data JPA
- Hibernate
- REST APIs
- AI Model Runtime:
    - Ollama
    - Llama 3 (local model)
- Database:
    - H2 / MySQL / PostgreSQL (configurable)
- Frontend (Testing UI):
    - HTML
    - CSS
    - JavaScript

## Project Architecture

Controller
↓
Service (AI + Prompt Builder)
↓
Repository (JPA)
↓
Database (ChatMessage)

Conversation flow:

- User Message
- Save to DB
- Fetch last 10 active messages
- Build AI Prompt
- Call Ollama API
- Save AI response
- Return result
- Database Entity

Example entity used to store messages:

```java
@Entity
public class ChatMessage  {

  @Id
  @GeneratedValue
  private Long id;

  @Column(length = 5000)
  private String message;

  private Long userId;

  private String role;    // USER / ASSISTANT / SUMMARY

  private boolean active;

  private LocalDateTime timestamp;
}
```

## API Endpoints

- Chat API
    - POST  /ai/chat
    - Example request:
      ```json
      {
        "userId": "user123",
        "message": "Explain multithreading in Java"
      }
      ```
    - Example response:
      ```json
      {
        "response": "Multithreading in Java allows multiple threads..."
      }
      ```

- Ask API
    - GET  /ai/ask
    - Example:
      ```bash
      curl "http://localhost:8080/ai/ask?message=Explain java"
      ```
    - Example response:
      ```json
      {
        "response": "Java is a high-level programming language..."
      }
      ```

- Debug Messages API
    - GET  /debug/messages
    - Returns stored chat history.
    - Example response:
      ```json
      [
        {
          "id": 1,
          "userId": "user123",
          "role": "USER",
          "message": "Explain Java",
          "active": true,
          "timestamp": "2026-03-08T18:13:32"
        }
      ]
      ```

## HTML Test UI

- Two HTML pages are included to test APIs easily.
- 1️⃣ AI API Tester
    - File:
        - ai-api-tester.html
- 2️⃣ Chat Messages Viewer
    - File:
        - chat-history-viewer.html

# Examples

- Open the HTML files in your browser:
    - ai-api-tester.html
    - chat-history-viewer.html

- or test using curl/Postman.

# Conversation Flow

User: Explain Java

AI: Java is a programming language...

User: What is multithreading?

AI: Multithreading allows multiple threads...

Conversation history is stored and reused to build context.

# Future Improvements

- Streaming AI responses
- Vector embeddings for semantic memory
- Code generation support
- Web UI with React
- Multi-user chat sessions
- Token optimization
- ChatGPT-like interface
- Learning Purpose

# This project demonstrates

- Integrating LLMs with Spring Boot
- Prompt engineering
- Conversation memory
- REST API design
- Local AI deployment

# Author

- Noman Akhtar
- Senior Software Developer – Java / Spring Boot
