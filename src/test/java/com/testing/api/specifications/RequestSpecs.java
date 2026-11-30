package com.testing.api.specifications;

import com.testing.api.config.ApiConfig;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

public class RequestSpecs {

    public static RequestSpecification baseRequestSpec(String baseUri){
        return new RequestSpecBuilder()
                .setConfig(ApiConfig.getConfig())
                .setBaseUri(baseUri)
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .build();
    }

    public static RequestSpecification authenticatedRequestSpec(String baseUri, String sessionId){
        return new RequestSpecBuilder()
                .addRequestSpecification(baseRequestSpec(baseUri))
                .addCookie("JSESSIONID", sessionId)
                .build();
    }
}
