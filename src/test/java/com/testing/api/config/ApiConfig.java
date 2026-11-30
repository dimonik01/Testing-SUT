package com.testing.api.config;

import io.restassured.config.HttpClientConfig;
import io.restassured.config.LogConfig;
import io.restassured.config.RestAssuredConfig;


public class ApiConfig {

    private static RestAssuredConfig restAssuredConfig;

    private ApiConfig (){
        ApiConfig.restAssuredConfig = createConfig();
    }

    static {
        new ApiConfig();
    }

    private static RestAssuredConfig createConfig(){
        return RestAssuredConfig.config()
                .logConfig(createLogConfig())
                .httpClient(createHttpClientConfig());
    }

    private static LogConfig createLogConfig(){
        return new LogConfig()
                .enableLoggingOfRequestAndResponseIfValidationFails();
    }

    private static HttpClientConfig createHttpClientConfig(){
        return new HttpClientConfig()
                .setParam("http.connection.timeout", 5000)
                .setParam("http.socket.timeout", 10000);
    }

    public static RestAssuredConfig getConfig(){
        return ApiConfig.restAssuredConfig;
    }
}
