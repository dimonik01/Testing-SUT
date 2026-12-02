package com.testing.api;

import com.testing.api.client.AuthClient;
import com.testing.api.dto.AuthRequestDto;
import com.testing.api.dto.LoginRequestDto;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeAll;

import static io.restassured.RestAssured.given;

public class AuthorizedApiTest {

    @BeforeAll
    static void setup(){
    }

}
