package com.beprocces.auth.controller;


import com.beprocces.auth.DTO.UserProfileDTO;
import com.beprocces.auth.authController.ChangePasswordRequest;
import com.beprocces.auth.model.User;
import com.beprocces.auth.model.UserDTO;
import com.beprocces.auth.service.UserService;
import com.beprocces.auth.serviceImpl.GenericSearchService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService ;
    private final GenericSearchService genericSearchService;


    @PostMapping
    public ResponseEntity<User> addUser(@RequestBody UserDTO user) {
      return ResponseEntity.ok(userService.addUser(user));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<User> update(@PathVariable Integer id , @RequestBody UserDTO userDTO){
      return ResponseEntity.ok(userService.update(id , userDTO)) ;
    }
    @GetMapping
    public ResponseEntity<List<User>>  findAll() {
     return ResponseEntity.ok(userService.findAll());
    }


    @GetMapping("/{id}")
    public ResponseEntity<UserDTO> findById(@PathVariable Integer id) {
      return ResponseEntity.ok(userService.findById(id))    ;
    }

    @GetMapping("/email/{email}")
    public ResponseEntity<User> findByEmail(@PathVariable String email) {
        return ResponseEntity.ok(userService.findByEmail(email))    ;
    }


    @GetMapping("/getByType/{typeUser}")
    public ResponseEntity<Page<User>> findByTypeUser(
            @PathVariable String typeUser,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(defaultValue = "0") int pageNumber
    ) {
        return ResponseEntity.ok(userService.findByTypeUser(typeUser , PageRequest.of(pageNumber,pageSize)));
    }


    @DeleteMapping("/{id}")
    public void delet(@PathVariable Integer id) {
       userService.deleteById(id);
    }


    @PatchMapping("/change-password")
    public ResponseEntity<String> changePassword(@RequestBody ChangePasswordRequest request , Principal connectedUser){
        userService.changePassword(request , connectedUser);
        return ResponseEntity.ok().build();
    }


    @PutMapping(value = "/accepterOrRefuser/{user_id}/{etat}")
    public ResponseEntity<MessageResponse> accepterOrRefuserConge( @PathVariable("user_id") Integer user_id, @PathVariable("etat") String etat) {
        userService.accepterOrRefuserAccount(user_id, etat);
        if (etat =="Actif" ) {
            return ResponseEntity.status(HttpStatus.OK).body(new MessageResponse("compte accepté"));
        }
        else {
            return ResponseEntity.status(HttpStatus.OK).body(new MessageResponse("compte refusè "));
        }

    }

    @DeleteMapping("/roles/{userId}/{roleId}")
    public ResponseEntity<?> removeRoleFromUser(@PathVariable Integer userId , @PathVariable Integer roleId){
        userService.removeRoleFromUser(userId , roleId);
     return ResponseEntity.ok().build();
    }

    @DeleteMapping("/groups/{userId}/{groupId}")
    public ResponseEntity<?> removeGroupFromUser(@PathVariable Integer userId , @PathVariable Integer groupId){
       userService.removeGroupFromUser(userId , groupId) ;
      return ResponseEntity.ok().build();
    }
    @GetMapping("/search/typeUser/{typeUser}")
    public ResponseEntity<Page<User>> searchRoles(
            @PathVariable String typeUser ,
            @RequestParam String columnName,
            @RequestParam String value ,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(defaultValue = "0") int pageNumber
    ) {
        Page<User> results = userService.search(columnName, value, typeUser , PageRequest.of(pageNumber ,pageSize) );
        return ResponseEntity.ok(results);
    }

    @GetMapping("/users/{groupId}")
    public ResponseEntity<Page<User>> findByRole(
            @PathVariable Integer groupId ,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(defaultValue = "0") int pageNumber
    ) {
        return ResponseEntity.ok(this.userService.getUsersByGroupId(groupId, PageRequest.of(pageNumber, pageSize)));
    }


    @GetMapping("/me/profile")
    public ResponseEntity<UserProfileDTO> getProfile(Principal principal) {
        return ResponseEntity.ok(userService.getProfile(principal.getName()));
    }

    @PutMapping("/me/profile")
    public ResponseEntity<Void> updateProfile(
            @Valid @RequestBody UserProfileDTO dto,
            Principal principal
    ) {
        userService.updateProfile(principal.getName(), dto);
        return ResponseEntity.noContent().build();
    }

    @PostMapping(value = "/upload", consumes = "multipart/form-data")
    public ResponseEntity<UserProfileDTO> uploadUserImages(
            @RequestPart(value = "profilePicture", required = false) MultipartFile profilePicture,
            @RequestPart(value = "coverPicture", required = false) MultipartFile coverPicture,
            Authentication connectedUser
    ) {
        UserProfileDTO userProfile =   userService.uploadUserImages(profilePicture, coverPicture, connectedUser);
        return ResponseEntity.ok(userProfile);
    }


    @PostMapping("/completion")
    public ResponseEntity<Integer> calculateProfileCompletion(@RequestBody UserProfileDTO userProfile) {
        int completionPercentage = userService.calculateProfileCompletion(userProfile);
        return ResponseEntity.ok(completionPercentage);
    }

}
