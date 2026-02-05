package com.beprocess.process.service;

import com.beprocess.process.dto.ProcessDto;

public interface ProcessService  extends BaseService<ProcessDto, Integer>{
    ProcessDto updateXml(Integer processId, String xml);
}
