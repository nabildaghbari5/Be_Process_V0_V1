package com.beprocess.process.controller;

import com.beprocess.process.dto.ProcessDto;
import com.beprocess.process.service.ProcessService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/process/api/v1")
public class ProcessController extends  BaseController<ProcessDto , Integer , ProcessService> {



      protected ProcessController(ProcessService service) {
        super(service);
    }


    @PatchMapping("/update/xml/{processId}")
    public ResponseEntity<ProcessDto> updateXml(@PathVariable Integer processId , @RequestBody String xml){
        System.out.println("::::::::::::::>>>>>>>>>>>>>>" + processId);

        return ResponseEntity.ok(service.updateXml(processId,xml))  ;
       }

}
