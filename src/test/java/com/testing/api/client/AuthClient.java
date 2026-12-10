package com.testing.api.client;
import com.testing.api.dto.AuthRequestDto;
import com.testing.api.dto.LoginRequestDto;
import com.testing.api.specifications.RequestSpecs;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class AuthClient {
    private static final String LOGIN_ENDPOINT = "/json/auth/login";
    private static final String AUTH_ENDPOINT = "/json/auth/auth";
    private static final String LOGOUT_ENDPOINT ="/json/auth/logout";
    private final String standUrl;

    public AuthClient(String standUrl){
        this.standUrl = standUrl;
    }

    public Response login(LoginRequestDto requestBody){
        return given()
                    .spec(RequestSpecs.baseRequestSpec(standUrl))
                    .body(requestBody)
                .when()
                    .post(LOGIN_ENDPOINT);
    }

    public Response auth(String sessionId, AuthRequestDto requestBody){
        return given()
                    .spec(RequestSpecs.authenticatedRequestSpec(standUrl, sessionId))
                    .body(requestBody)
                .when()
                    .post(AUTH_ENDPOINT);
    }

    public Response logout(String sessionId){
        return  given()
                    .spec(RequestSpecs.authenticatedRequestSpec(standUrl, sessionId))
                .when()
                    .post(LOGOUT_ENDPOINT);
    }


}




