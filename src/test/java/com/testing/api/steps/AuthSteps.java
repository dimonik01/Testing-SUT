package com.testing.api.steps;

import com.testing.api.client.AuthClient;
import com.testing.api.config.Config;
import com.testing.api.dto.AuthRequestDto;
import com.testing.api.dto.LoginRequestDto;
import io.restassured.response.Response;

public class AuthSteps {
    private AuthClient authClient;

    public AuthSteps(String standUrl){
        this.authClient = new AuthClient(standUrl);
    }

    public Response createUnsignedSession(LoginRequestDto loginRequestDto){
        return authClient.login(loginRequestDto);
    }

    public Response signSession(String sessionId, AuthRequestDto authRequestDto){
        return authClient.auth(sessionId, authRequestDto);
    }

    public Response createSignedSession(LoginRequestDto loginRequestDto, AuthRequestDto authRequestDto){
        String sessionId = createUnsignedSession(loginRequestDto).cookie("JSESSIONID");
        return signSession(sessionId, authRequestDto);
    }

    public Response endSession (String sessionId){
        return authClient.logout(sessionId);
    }
}
