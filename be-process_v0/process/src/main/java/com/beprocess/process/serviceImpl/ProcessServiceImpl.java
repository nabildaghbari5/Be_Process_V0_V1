package com.beprocess.process.serviceImpl;

import com.beprocess.process.dto.ProcessDto;
import com.beprocess.process.mapper.ProcessMapper;
import com.beprocess.process.model.Process;
import com.beprocess.process.repository.ProcessRepository;
import com.beprocess.process.service.ProcessService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProcessServiceImpl implements ProcessService {

    private  ProcessRepository processRepository ;
    private  ProcessMapper processMapper ;

    public ProcessServiceImpl(ProcessRepository processRepository, ProcessMapper processMapper) {
        this.processRepository = processRepository;
        this.processMapper = processMapper;
    }

    @Override
    public ProcessDto create(ProcessDto dto) {
        return processMapper.toDTO(
          processRepository.save(processMapper.toENTITY(dto))
        );
    }

    @Override
    public ProcessDto update(Integer id, ProcessDto dto) throws RuntimeException {
        Process process = processRepository.findById(id)
                .orElseThrow(()-> new RuntimeException("process not found by id " + id));
        processMapper.partialUpdate(process,dto);
        return processMapper.toDTO(processRepository.save(process));
    }

    @Override
    public ProcessDto findById(Integer id) throws RuntimeException {
        Process process=processRepository.findById(id)
                .orElseThrow(()-> new RuntimeException("procces not found by id " + id ));
        return processMapper.toDTO(process);
    }

    @Override
    public List<ProcessDto> findAll() {
        return processRepository.findAll()
                .stream()
                .map(processMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public Page<ProcessDto> findPage(int pageSize, int pageNumber) {
        Pageable page = PageRequest.of(pageNumber,pageSize ,  Sort.by(Sort.Direction.DESC , "id"));
        return processRepository.findAll(page)
                .map(processMapper::toDTO);
    }

    @Override
    public void delete(Integer id) throws RuntimeException {
        if(!processRepository.existsById(id)){
             throw new IllegalArgumentException("Process not found by id") ;
        }
        processRepository.deleteById(id);
    }

    @Override
    public void deleteAll(List<ProcessDto> dto) {
        if(dto == null || dto.isEmpty()){
           throw new IllegalArgumentException("la liste de process est vide ou null") ;
        }
        processRepository.deleteAll(
                         dto
                        .stream()
                        .map(processMapper::toENTITY)
                        .collect(Collectors.toList())
        );
    }

    @Override
    public ProcessDto updateXml(Integer processId, String xml) {
        Process process = processRepository.findById(processId)
                .orElseThrow(() -> new IllegalArgumentException("Process not found by id : " + processId));
        process.setBpmnDiagram(xml);
        return processMapper.toDTO(processRepository.save(process));
    }
}
