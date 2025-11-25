package com.example.camel.routes;

import org.apache.camel.builder.RouteBuilder;
import org.springframework.stereotype.Component;

@Component
public class MyFirstRoute extends RouteBuilder {

    @Override
    public void configure() throws Exception {
        
        // Example 1: Simple timer-based route
        from("timer:hello?period=10000")
            .setBody(constant("Hello from Apache Camel!"))
            .log("${body}")
            .to("log:com.example.camel?level=INFO");

        // Example 2: REST endpoint
        rest("/api")
            .get("/hello")
                .to("direct:sayHello")
            .post("/process")
                .consumes("application/json")
                .produces("application/json")
                .to("direct:processData");

        // Route handlers
        from("direct:sayHello")
            .setBody(constant("{\"message\": \"Hello from Camel REST API!\"}"))
            .setHeader("Content-Type", constant("application/json"));

        from("direct:processData")
            .log("Received: ${body}")
            .transform().simple("{\"status\": \"processed\", \"data\": ${body}}")
            .setHeader("Content-Type", constant("application/json"));

        // Example 3: File processing
        from("file:input?noop=true")
            .log("Processing file: ${header.CamelFileName}")
            .transform().simple("Processed: ${body}")
            .to("file:output");
    }
}