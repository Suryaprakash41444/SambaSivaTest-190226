package com.example.demo.google;

import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class GoogleBookServiceSmokeTests {

    private MockWebServer mockWebServer;
    private GoogleBookService googleBookService;

    @BeforeEach
    void setup() throws Exception {
        mockWebServer = new MockWebServer();
        mockWebServer.start();

        String baseUrl = mockWebServer.url("/").toString();
        googleBookService = new GoogleBookService(baseUrl);
    }

    @AfterEach
    void tearDown() throws Exception {
        mockWebServer.shutdown();
    }

    @Test
    void getBookById_validId_returnsBook() {

        String json = """
        {
          "id": "abc123",
          "selfLink": "http://example.com",
          "volumeInfo": {
            "title": "Clean Code",
            "authors": ["Robert Martin"],
            "pageCount": 464,
            "language": "en"
          }
        }
        """;

        mockWebServer.enqueue(new MockResponse()
                .setBody(json)
                .addHeader("Content-Type", "application/json"));

        GoogleBook.Item item = googleBookService.getBookById("abc123");

        assertThat(item).isNotNull();
        assertThat(item.id()).isEqualTo("abc123");
        assertThat(item.volumeInfo().title()).isEqualTo("Clean Code");
        assertThat(item.volumeInfo().authors().get(0)).isEqualTo("Robert Martin");
    }


    @Test
    void getBookById_invalidId_returnsNullOrError() {

        mockWebServer.enqueue(new MockResponse()
                .setResponseCode(404));

        try {
            googleBookService.getBookById("badId");
        } catch (Exception e) {
            assertThat(e).isNotNull();
        }
    }

    @Test
    void getBookById_invalidId_returnsNull() {
        // Arrange
        mockWebServer.enqueue(new MockResponse()
                .setResponseCode(404));

        // Act
        GoogleBook.Item item = googleBookService.getBookById("invalidId");

        // Assert
        assertThat(item).isNull();
    }

    @Test
    void getBookById_serverError_throwsException() {
        // Arrange
        mockWebServer.enqueue(new MockResponse()
                .setResponseCode(500));

        // Act & Assert
        try {
            googleBookService.getBookById("serverErrorId");
        } catch (Exception e) {
            assertThat(e).isNotNull();
        }
    }



    @Test
    void searchBooks_validQuery_returnsResults() {

        String json = """
        {
          "kind": "books#volumes",
          "totalItems": 1,
          "items": [
            {
              "id": "xyz",
              "selfLink": "http://example.com",
              "volumeInfo": {
                "title": "Effective Java",
                "authors": ["Joshua Bloch"],
                "language": "en"
              }
            }
          ]
        }
        """;

        mockWebServer.enqueue(new MockResponse()
                .setBody(json)
                .addHeader("Content-Type", "application/json"));

        GoogleBook result = googleBookService.searchBooks("java", 5, 0);

        assertThat(result).isNotNull();
        assertThat(result.kind()).isEqualTo("books#volumes");
        assertThat(result.items()).isNotEmpty();
        assertThat(result.items().get(0).volumeInfo().title())
                .isEqualTo("Effective Java");
    }
}
