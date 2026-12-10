package com.testing.api.test.auth;

import com.testing.api.UnauthorizedApiTest;
import com.testing.api.client.AuthClient;
import com.testing.api.config.Config;
import com.testing.api.dto.LoginRequestDto;
import com.testing.api.specifications.ResponseSpecs;
import com.testing.api.steps.AuthSteps;
import data.factory.LoginDataFactory;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import static org.hamcrest.Matchers.*;

public class LoginTest extends UnauthorizedApiTest {
    private String sessionId;

    AuthSteps authSteps = new AuthSteps(new AuthClient(Config.getProperties("stand.url")));

    @AfterEach
    void endSession(){
        authSteps.endSession(sessionId);
    }

    @Test
    void shouldReturn200WhenCredentialsAreValid(){
        LoginRequestDto loginRequestDto = LoginDataFactory.validCredentials();

        Response response = authSteps.createUnsignedSession(loginRequestDto);

        sessionId = response.cookie("JSESSIONID");

        response.then()
                .spec(ResponseSpecs.okJson())
                .cookie("JSESSIONID", sessionId)
                .body("state", equalTo("add_authorized"));
    }

    @Test
    void shouldReturn400IfWrongPassword(){
        LoginRequestDto negativeLoginRequestDto = LoginDataFactory.wrongPassword();

        Response response = authSteps.createUnsignedSession(negativeLoginRequestDto);

        response.then()
                .spec(ResponseSpecs.badRequest())
                .body("code", hasItem("login.auth_error"));
    }

    @Test
    void shouldReturn400IfWrongLogin(){
        LoginRequestDto negativeLoginRequestDto = LoginDataFactory.wrongLogin();

        Response response = authSteps.createUnsignedSession(negativeLoginRequestDto);

        response.then()
                .spec(ResponseSpecs.badRequest())
                .body("code", hasItem("login.auth_error"))
                .body("code", hasItem("login.attemp_info"));
    }

    @ParameterizedTest
    @MethodSource("data.factory.LoginDataFactory#invalidCredentials")
    void shouldReturn400IfInvalidCreds(LoginRequestDto loginRequestDto){
        Response response = authSteps.createUnsignedSession(loginRequestDto);

        response.then()
                .spec(ResponseSpecs.badRequest());
    }
}
