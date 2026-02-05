package com.beprocess.process.mapper;

import com.beprocess.process.dto.ProcessDto;
import com.beprocess.process.model.Process;
import org.mapstruct.Mapper;

@Mapper
public interface ProcessMapper extends  BaseMapper<ProcessDto, Process> {
}
