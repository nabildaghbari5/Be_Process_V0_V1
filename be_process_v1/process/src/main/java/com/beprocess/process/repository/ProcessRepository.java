package com.beprocess.process.repository;

import com.beprocess.process.dto.ProcessDto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.beprocess.process.model.Process;

import java.util.List;


@Repository
public interface ProcessRepository extends JpaRepository<Process, Integer> {
}
