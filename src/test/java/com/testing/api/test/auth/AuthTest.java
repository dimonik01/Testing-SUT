package com.testing.api.test.auth;

import com.testing.api.UnauthorizedApiTest;
import com.testing.api.client.AuthClient;
import com.testing.api.config.Config;
import com.testing.api.dto.AuthRequestDto;
import com.testing.api.dto.LoginRequestDto;
import com.testing.api.specifications.ResponseSpecs;
import com.testing.api.steps.AuthSteps;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.*;

public class AuthTest extends UnauthorizedApiTest {
    private String sessionId;

    AuthSteps authSteps = new AuthSteps(new AuthClient(Config.getProperties("stand.url")));

    @AfterEach
    void endSession(){
        authSteps.endSession(sessionId);
    }

    @Test
    void shouldReturn200IfSignSuccessful(){
        LoginRequestDto loginRequestDto = new LoginRequestDto(
                Config.getProperties("positive.login"),
                Config.getProperties("positive.password"),
                Config.getProperties("auth.provider"),
                Config.getProperties("auth.application")
        );
        AuthRequestDto authRequestDto = new AuthRequestDto("1234");

        Response response = authSteps.createSignedSession(loginRequestDto, authRequestDto);
        sessionId = response.cookie("JSESSIONID");

        response.then()
                        .spec(ResponseSpecs.okJson())
                        .body("state", equalTo("logged"))
                        .body("customerType", anyOf(equalTo("physical"), equalTo("corporate"), equalTo("solotrader")))
                        .body("relationType", anyOf(equalTo("1"), equalTo("2"), equalTo("0")))
                        .body("docSignProvider", equalTo("sms_otp"))
                        .body("loginType", equalTo("login"));
    }

    @Test
    void shouldReturn400IfWrongCode(){
        LoginRequestDto loginRequestDto = new LoginRequestDto(
                Config.getProperties("positive.login"),
                Config.getProperties("positive.password"),
                Config.getProperties("auth.provider"),
                Config.getProperties("auth.application")
        );
        AuthRequestDto authRequestDto = new AuthRequestDto("4321");

        Response response = authSteps.createSignedSession(loginRequestDto, authRequestDto);
        sessionId = response.cookie("JSESSIONID");

        response.then()
                .spec(ResponseSpecs.badRequest())
                .body("code", hasItem("login.otp_attemp"))
                .body("message", hasItem(matchesPattern("Введен неправильный одноразовый ключ\\. Осталось \\d+ попытки\\.")));
    }

    @Test
    void shouldRestrictUserAccessForRepeatedWrongSignAttempts(){
        LoginRequestDto loginRequestDto = new LoginRequestDto(
            Config.getProperties("positive.login"),
            Config.getProperties("positive.password"),
            Config.getProperties("auth.provider"),
            Config.getProperties("auth.application")
        );
        AuthRequestDto authRequestDto = new AuthRequestDto("654321");

        Response loginResponse = authSteps.createUnsignedSession(loginRequestDto);
        sessionId = loginResponse.cookie("JSESSIONID");

        for (int i = 0; i < 2; i++) {
            Response authResponse = authSteps.signSession(sessionId, authRequestDto);
            authResponse.then()
                        .spec(ResponseSpecs.badRequest());
        }

        Response authResponse = authSteps.signSession(sessionId, authRequestDto);
        authResponse.then()
                .spec(ResponseSpecs.badRequest())
                .body("code", hasItem("login.blocked_time"))
                .body("message", hasItem(matchesPattern("Подпись заблокирована до \\d\\d\\.\\d\\d\\.\\d\\d\\d\\d \\d\\d:\\d\\d:\\d\\d")));
    }
}
