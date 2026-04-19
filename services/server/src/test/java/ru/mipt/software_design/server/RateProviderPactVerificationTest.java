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
import java.io.IOException;

@Provider("rate-service")
@PactBroker(url = "${pactbroker.url:http://localhost:9292}")
@ExtendWith(PactVerificationInvocationContextProvider.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class RateProviderPactVerificationTest {

    private ConfigurableApplicationContext context;
    private int port;

    @BeforeAll
    void startApplication() throws IOException {
        SpringApplication app = new SpringApplication(CurrencyRateProviderApplication.class);
        this.context = app.run(
                "--server.port=0",
                "--grpc.server.port=0",
                "--spring.profiles.active=dev"
        );
        this.port = context.getEnvironment().getProperty("local.server.port", Integer.class, 0);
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
