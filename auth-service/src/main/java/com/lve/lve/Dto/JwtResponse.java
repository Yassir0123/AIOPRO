package com.lve.lve.Dto;

public class JwtResponse {
    private String token;
    private String type = "Bearer";
    private Integer id;
    private String email;

    public JwtResponse(String accessToken, Integer id, String email) {
        this.token = accessToken;
        this.id = id;
        this.email = email;
    }

    public String getAccessToken() {
        return token;
    }

    public String getTokenType() {
        return type;
    }

    public Integer getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }
}
