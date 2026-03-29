package ru.mipt.software_design.client;

import au.com.dius.pact.consumer.MockServer;
import au.com.dius.pact.consumer.dsl.PactDslJsonBody;
import au.com.dius.pact.consumer.dsl.PactDslWithProvider;
import au.com.dius.pact.consumer.junit5.PactConsumerTestExt;
import au.com.dius.pact.consumer.junit5.PactTestFor;
import au.com.dius.pact.core.model.PactSpecVersion;
import au.com.dius.pact.core.model.RequestResponsePact;
import au.com.dius.pact.core.model.annotations.Pact;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(PactConsumerTestExt.class)
@PactTestFor(providerName = "rate-service", port = "0", pactVersion = PactSpecVersion.V3)
class RatePrinterPactTest {

    static private final String query = "pair=USD/RUB&pair=EUR/RUB&timestamp_from=1700000000&timestamp_to=1700000006&interval=5";

    @Pact(consumer = "rate-client")
    public RequestResponsePact createPact(PactDslWithProvider builder) {
        PactDslJsonBody responseBody = new PactDslJsonBody()
                .array("items")
                .object()
                .stringValue("pair", "USD/RUB")
                .array("rate")
                .object()
                .stringValue("timestamp", "1700000000")
                .decimalType("rate")
                .closeObject()
                .object()
                .stringValue("timestamp", "1700000005")
                .decimalType("rate")
                .closeObject()
                .closeArray()
                .closeObject()
                .object()
                .stringValue("pair", "EUR/RUB")
                .array("rate")
                .object()
                .stringValue("timestamp", "1700000000")
                .decimalType("rate")
                .closeObject()
                .object()
                .stringValue("timestamp", "1700000005")
                .decimalType("rate")
                .closeObject()
                .closeArray()
                .closeObject()
                .closeArray().asBody();

        return builder
                .given("query for usd/rub and eur/rub")
                .uponReceiving("request for usd/rub & eur/rub rate")
                .path("/api/rate")
                .method("GET")
                .query(query)
                .willRespondWith()
                .status(200).body(responseBody)
                .toPact();
    }

    @Test
    void shouldReturnUsdRubRate(MockServer mockServer) throws Exception {
        HttpClient client = HttpClient.newHttpClient();
        URI uri = URI.create(mockServer.getUrl() + "/api/rate?" + query);

        HttpRequest request = HttpRequest.newBuilder(uri).GET().build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, response.statusCode());
    }
}
