package data.factory;

import com.testing.api.config.Config;
import com.testing.api.dto.LoginRequestDto;

import java.util.ArrayList;


public class LoginDataFactory {

    private LoginDataFactory(){

    }

    private static LoginRequestDto create(String login, String password){
        return new LoginRequestDto(
                login,
                password,
                Config.getProperties("auth.provider"),
                Config.getProperties("auth.application")
        );
    }

    public static LoginRequestDto validCredentials(){
        return create(
                Config.getProperties("positive.login"),
                Config.getProperties("positive.password")
        );
    }

    public static LoginRequestDto wrongPassword(){
        return create(
                Config.getProperties("positive.login"),
                Config.getProperties("negative.password")
        );
    }

    public static LoginRequestDto wrongLogin(){
        return create(
                Config.getProperties("negative.login"),
                Config.getProperties("positive.password")
        );
    }

    public static ArrayList<LoginRequestDto> invalidCredentials(){
        ArrayList<LoginRequestDto> list = new ArrayList<LoginRequestDto>();
        list.add(wrongLogin());
        list.add(wrongPassword());
        return list;
    }
}
