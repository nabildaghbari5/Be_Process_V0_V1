package com.beprocces.auth.repository;

import com.beprocces.auth.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User ,Integer> {
   @EntityGraph(attributePaths = {"profile"})
   Optional<User> findWithProfileByEmail(String email);
   Optional<User> findByEmail(String email);
   @Query("SELECT u FROM User u WHERE u.typeUser = :typeUser")
   Page<User> findUsersByTypeUser(@Param("typeUser") String typeUser , Pageable pageable);

   @Query("SELECT u FROM User u WHERE u.groups.id = :groupId")
   Page<User> findUserByGroupId(@Param("groupId") Integer groupId, Pageable pageable);


}
