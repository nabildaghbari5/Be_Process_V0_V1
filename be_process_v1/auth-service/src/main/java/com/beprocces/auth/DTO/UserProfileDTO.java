package com.beprocces.auth.DTO;

import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.validator.constraints.URL;

import java.time.LocalDate;
@Builder
@Getter
@Setter
public class UserProfileDTO {
    private String firstname;
    private String lastname;
    private String email;
    private String fonction;
    private String telephone;
    private String ville;
    private String codePostal;
    private String pays;
    private LocalDate dateNaissance;
    private  byte[] profilePicture ;
    private  byte[] coverPicture ;
    @URL
    private String website;
    @Size(max = 500)
    private String description;

}
