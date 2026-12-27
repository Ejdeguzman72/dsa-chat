
package com.dsa.chat.service;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AIChatServiceTest {

    @Mock
    private RestClient restClient;

    @Mock
    private RestClient.RequestBodyUriSpec requestBodyUriSpec;

    @Mock
    private RestClient.RequestBodySpec requestBodySpec;

    @Mock
    private RestClient.ResponseSpec responseSpec;

    private AIChatService aiChatService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    public void setUp() {

        aiChatService = new AIChatService("test-api-key");

        ReflectionTestUtils.setField(
                aiChatService,
                "restClient",
                restClient
        );
    }

    @Test
    public void askAITest() {

        String message = "Hello AI";
        String expected = "Hello! How can I help you?";

        JsonNode response = objectMapper.readTree("""
                {
                    "output": [
                        {
                            "type": "message",
                            "content": [
                                {
                                    "type": "output_text",
                                    "text": "Hello! How can I help you?"
                                }
                            ]
                        }
                    ]
                }
                """);

        mockRestClient();

        when(responseSpec.body(JsonNode.class))
                .thenReturn(response);

        String actual = aiChatService.askAI(message);

        assertEquals(expected, actual);

        verify(restClient, times(1)).post();

        verify(requestBodyUriSpec, times(1))
                .uri("/responses");

        verify(requestBodySpec, times(1)).body(
                Map.of(
                        "model", "gpt-4.1-mini",
                        "instructions",
                        "You are a helpful AI assistant in a chatroom.",
                        "input", message
                )
        );

        verify(responseSpec, times(1))
                .body(JsonNode.class);
    }

    @Test
    public void askAINullResponseTest() {

        mockRestClient();

        when(responseSpec.body(JsonNode.class))
                .thenReturn(null);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> aiChatService.askAI("Hello AI")
        );

        assertEquals(
                "AI returned an empty response",
                exception.getMessage()
        );
    }

    @Test
    public void askAIEmptyOutputTest() {

        JsonNode response = objectMapper.readTree("""
                {
                    "output": []
                }
                """);

        mockRestClient();

        when(responseSpec.body(JsonNode.class))
                .thenReturn(response);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> aiChatService.askAI("Hello AI")
        );

        assertEquals(
                "AI returned no text",
                exception.getMessage()
        );
    }

    @Test
    public void askAIEmptyContentTest() {

        JsonNode response = objectMapper.readTree("""
                {
                    "output": [
                        {
                            "type": "message",
                            "content": []
                        }
                    ]
                }
                """);

        mockRestClient();

        when(responseSpec.body(JsonNode.class))
                .thenReturn(response);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> aiChatService.askAI("Hello AI")
        );

        assertEquals(
                "AI returned no text",
                exception.getMessage()
        );
    }

    @Test
    public void askAINoOutputTextTest() {

        JsonNode response = objectMapper.readTree("""
                {
                    "output": [
                        {
                            "content": [
                                {
                                    "type": "refusal",
                                    "refusal": "Unable to answer"
                                }
                            ]
                        }
                    ]
                }
                """);

        mockRestClient();

        when(responseSpec.body(JsonNode.class))
                .thenReturn(response);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> aiChatService.askAI("Hello AI")
        );

        assertEquals(
                "AI returned no text",
                exception.getMessage()
        );
    }

    @Test
    public void askAIMultipleOutputsTest() {

        String expected = "This is the AI response.";

        JsonNode response = objectMapper.readTree("""
                {
                    "output": [
                        {
                            "type": "reasoning"
                        },
                        {
                            "type": "message",
                            "content": [
                                {
                                    "type": "output_text",
                                    "text": "This is the AI response."
                                }
                            ]
                        }
                    ]
                }
                """);

        mockRestClient();

        when(responseSpec.body(JsonNode.class))
                .thenReturn(response);

        String actual = aiChatService.askAI("Hello AI");

        assertEquals(expected, actual);
    }

    @Test
    public void askAIMultipleContentTest() {

        String expected = "Valid AI response";

        JsonNode response = objectMapper.readTree("""
                {
                    "output": [
                        {
                            "content": [
                                {
                                    "type": "other"
                                },
                                {
                                    "type": "output_text",
                                    "text": "Valid AI response"
                                }
                            ]
                        }
                    ]
                }
                """);

        mockRestClient();

        when(responseSpec.body(JsonNode.class))
                .thenReturn(response);

        String actual = aiChatService.askAI("Hello AI");

        assertEquals(expected, actual);
    }

    @Test
    public void askAIMissingOutputTest() {

        JsonNode response = objectMapper.readTree("{}");

        mockRestClient();

        when(responseSpec.body(JsonNode.class))
                .thenReturn(response);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> aiChatService.askAI("Hello AI")
        );

        assertEquals(
                "AI returned no text",
                exception.getMessage()
        );
    }

    @Test
    public void askAIRestClientExceptionTest() {

        mockRestClient();

        when(responseSpec.body(JsonNode.class))
                .thenThrow(
                        new RestClientException("API request failed")
                );

        RestClientException exception = assertThrows(
                RestClientException.class,
                () -> aiChatService.askAI("Hello AI")
        );

        assertEquals(
                "API request failed",
                exception.getMessage()
        );
    }

    @Test
    public void askAINullMessageTest() {

        assertThrows(
                NullPointerException.class,
                () -> aiChatService.askAI(null)
        );

        verifyNoInteractions(restClient);
    }

    private void mockRestClient() {

        when(restClient.post())
                .thenReturn(requestBodyUriSpec);

        when(requestBodyUriSpec.uri("/responses"))
                .thenReturn(requestBodySpec);

        when(requestBodySpec.body(anyMap()))
                .thenReturn(requestBodySpec);

        when(requestBodySpec.retrieve())
                .thenReturn(responseSpec);
    }
}
