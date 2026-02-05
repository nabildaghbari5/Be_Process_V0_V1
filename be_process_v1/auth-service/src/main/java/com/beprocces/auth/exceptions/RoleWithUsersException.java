package com.beprocces.auth.exceptions;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RoleWithUsersException extends  RuntimeException {
     public static String roleName ;
    public RoleWithUsersException(String roleName) {
       super();
       RoleWithUsersException.roleName =roleName ;
    }
}
