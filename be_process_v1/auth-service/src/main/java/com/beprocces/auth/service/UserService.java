package com.beprocces.auth.service;

import com.beprocces.auth.DTO.UserProfileDTO;
import com.beprocces.auth.authController.ChangePasswordRequest;
import com.beprocces.auth.model.User;
import com.beprocces.auth.model.UserDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.web.multipart.MultipartFile;

import java.security.Principal;
import java.util.List;

public interface UserService {
    User addUser(UserDTO user);
    User update(Integer id, UserDTO user);
    List<User> findAll();
    UserDTO findById(Integer id);
    User findByEmail(String email);
    void deleteById(Integer id);
    void changePassword(ChangePasswordRequest request, Principal connectedUser);

    void createPasswordResetTokenForUser(User user, String passwordResetToken);

    Page<User> findByTypeUser(String typeUser, Pageable pageable);

    User accepterOrRefuserAccount(Integer userId, String etat);

    void removeRoleFromUser(Integer userId, Integer roleId);

    void removeGroupFromUser(Integer userId, Integer groupId);

    Page<User> search(String columnName, String value, String typeUser, Pageable pageable);

    Page<User> getUsersByGroupId(Integer groupId, Pageable pageable);

    UserProfileDTO getProfile(String name);

    void updateProfile(String name, UserProfileDTO dto);

    UserProfileDTO uploadUserImages(MultipartFile profilePicture, MultipartFile coverPicture, Authentication connectedUser);

    int calculateProfileCompletion(UserProfileDTO userProfile);


}
