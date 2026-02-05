package com.beprocces.auth.authController;

import com.beprocces.auth.model.Role;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Builder
public class AuthenticationResponse {
    private String token ;
    @JsonProperty("refresh_token")
    private String refreshToken;
    private Integer id;
    private String firstname;
    private String lastname;
    private String email;
    private Role role ;




}
