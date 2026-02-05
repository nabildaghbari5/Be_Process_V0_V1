package com.beprocces.auth.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class UserDTO {
    private Integer id ;
    private String lastname;
    private String firstname;
    private String email;
    private String fonction;
    private String telephone;
    private String status;
    private Integer roleId;
    private Integer groupId;
}
