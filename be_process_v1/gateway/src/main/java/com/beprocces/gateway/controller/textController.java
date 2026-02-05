package com.beprocces.gateway.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/gateway/api/test")
public class textController {


   @GetMapping
   public  String test(){
     return "Test Api gateway"  ;
   }
}
