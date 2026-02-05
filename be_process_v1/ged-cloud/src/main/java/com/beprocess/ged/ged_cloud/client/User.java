package com.beprocess.ged.ged_cloud.client;

import lombok.*;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class User  {
      private Integer id ;
      private String firstname;
      private String lastname;
      private String email;


}
