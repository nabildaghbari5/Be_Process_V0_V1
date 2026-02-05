package com.beprocess.process.service;

import java.util.List;

import org.springframework.data.domain.Page;

public interface BaseService<T , ID> {
    T create(T dto);
    T update(ID id, T dto) throws RuntimeException;
    T findById(ID id) throws RuntimeException;
    List<T> findAll();
    Page<T> findPage(int pageSize, int pageNumber);
    void delete(ID id) throws RuntimeException;
    void deleteAll(List<T> dto);


}
