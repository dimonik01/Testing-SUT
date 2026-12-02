package com.testing.api.test.auth;

import com.testing.api.UnauthorizedApiTest;
import com.testing.api.client.AuthClient;
import com.testing.api.config.Config;
import com.testing.api.dto.AuthRequestDto;
import com.testing.api.dto.LoginRequestDto;
import com.testing.api.specifications.ResponseSpecs;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.*;

public class AuthTest extends UnauthorizedApiTest {
    private String sessionId;

    AuthClient authClient = new AuthClient(Config.getProperties("stand.url"));

    @AfterEach
    void endSession(){
        authClient.logout(sessionId);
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

        Response loginResponse = authClient.login(loginRequestDto);
        sessionId = loginResponse.cookie("JSESSIONID");
        Response authResponse = authClient.auth(sessionId, authRequestDto);

        authResponse.then()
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

        Response loginResponse = authClient.login(loginRequestDto);
        sessionId = loginResponse.cookie("JSESSIONID");
        Response authResponse = authClient.auth(sessionId, authRequestDto);

        authResponse.then()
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

        Response loginResponse = authClient.login(loginRequestDto);
        sessionId = loginResponse.cookie("JSESSIONID");

        for (int i = 0; i < 2; i++) {
            Response authResponse = authClient.auth(sessionId, authRequestDto);
            authResponse.then()
                        .spec(ResponseSpecs.badRequest());
        }

        Response authResponse = authClient.auth(sessionId, authRequestDto);
        authResponse.then()
                .spec(ResponseSpecs.badRequest())
                .body("code", hasItem("login.blocked_time"))
                .body("message", hasItem(matchesPattern("Подпись заблокирована до \\d\\d\\.\\d\\d\\.\\d\\d\\d\\d \\d\\d:\\d\\d:\\d\\d")));
    }
}
