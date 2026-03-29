package ru.mipt.software_design.server;

import au.com.dius.pact.provider.junit5.HttpTestTarget;
import au.com.dius.pact.provider.junit5.PactVerificationContext;
import au.com.dius.pact.provider.junit5.PactVerificationInvocationContextProvider;
import au.com.dius.pact.provider.junitsupport.Provider;
import au.com.dius.pact.provider.junitsupport.State;
import au.com.dius.pact.provider.junitsupport.loader.PactBroker;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestTemplate;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;
import java.util.Map;

@Provider("rate-service")
@PactBroker(url = "http://localhost:9292")
@ExtendWith(PactVerificationInvocationContextProvider.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class RateProviderPactVerificationTest {

    private ConfigurableApplicationContext context;
    private int port;

    @BeforeAll
    void startApplication() {
        SpringApplication app = new SpringApplication(CurrencyRateProviderApplication.class);
        app.setDefaultProperties(Map.of(
                "server.port", "0",
                "spring.profiles.active", "server"
        ));
        this.context = app.run();
        this.port = context.getEnvironment().getProperty("local.server.port", Integer.class, 8080);
    }

    @AfterAll
    void stopApplication() {
        if (context != null) {
            context.close();
        }
    }

    @BeforeEach
    void beforeEach(PactVerificationContext pactContext) {
        if (pactContext != null) {
            pactContext.setTarget(new HttpTestTarget("localhost", port, "/"));
        }
    }

    @TestTemplate
    @ExtendWith(PactVerificationInvocationContextProvider.class)
    void verifyPacts(PactVerificationContext context) {
        context.verifyInteraction();
    }

    @State("query for usd/rub and eur/rub")
    void Query() {
    }
}
