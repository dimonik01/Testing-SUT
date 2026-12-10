package com.testing.api.factory;

import com.testing.api.config.Config;
import com.testing.api.dto.AuthRequestDto;

public class AuthDataFactory {

    private AuthDataFactory(){

    }

    private static AuthRequestDto create(String authCode){
        return new AuthRequestDto(
                authCode
        );
    }

    public static AuthRequestDto validCode(){
        return create(Config.getProperties("positive.otp"));
    }

    public static AuthRequestDto invalidCode(){
        return create("4321");
    }
}
