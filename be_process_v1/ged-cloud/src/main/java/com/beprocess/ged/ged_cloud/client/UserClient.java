package com.beprocess.ged.ged_cloud.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name="auth-service" , url="${application.config.user-url}")
public interface UserClient {

      @GetMapping("/{id}")
      User findById(@PathVariable Integer id) ;

        @GetMapping("/email/{email}")
        User findByEmail(@PathVariable String email) ;

}
