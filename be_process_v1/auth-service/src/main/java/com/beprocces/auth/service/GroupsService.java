package com.beprocces.auth.service;

import com.beprocces.auth.DTO.GroupRequest;
import com.beprocces.auth.model.Groups;
import com.beprocces.auth.model.Role;
import com.beprocces.auth.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface GroupsService {
    Groups addGroups(GroupRequest Groups);
    List<Groups> findAll();
    Page<Groups> findAll(Pageable pageable);
    Groups findById(Integer id);
    Groups update(Integer id, GroupRequest Groups);
    void deleteById(Integer id);
    Page<User> search(String columnName, String value, Integer groupId, Pageable pageable);

    List<Role> findRoleByGroupId(Integer groupId);
}




