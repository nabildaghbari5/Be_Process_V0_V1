package com.beprocces.auth.serviceImpl;

import com.beprocces.auth.DTO.UserProfileDTO;
import com.beprocces.auth.authController.ChangePasswordRequest;
import com.beprocces.auth.file.FileStorageService;
import com.beprocces.auth.file.FileUtils;
import com.beprocces.auth.model.*;
import com.beprocces.auth.repository.GroupsRepository;
import com.beprocces.auth.repository.RoleRepository;
import com.beprocces.auth.repository.UserRepository;
import com.beprocces.auth.reset_password.PasswordResetTokenService;
import com.beprocces.auth.service.UserService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.security.Principal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository ;
    private final GroupsRepository groupsRepository ;
    private final PasswordEncoder passwordEncoder;
    private final PasswordResetTokenService passwordresetTokenService ;
    private final FileStorageService fileStorageService;

    @PersistenceContext
    private EntityManager entityManager;
    @Override
    public User addUser(UserDTO userDTO) {
        return null ;
    }


    @Override
    public List<User> findAll() {
        return userRepository.findAll();
    }

    @Override
    public UserDTO findById(Integer id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found by id " + id));

        return new UserDTO( user.getId() , user.getLastname(), user.getFirstname(), user.getEmail() , null ,null , null , null ,null);
    }

    @Override
    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(()-> new IllegalArgumentException("User nto found by email" + email));
    }

    @Override
    public void deleteById(Integer id) {
        if(!userRepository.existsById(id)){
          throw new IllegalArgumentException("User not found by id  " + id);
        }
         userRepository.deleteById(id);
    }

    @Override
    @Transactional
    public User update(Integer id, UserDTO user) {
        User userExisting = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("USer not found by id  "  + id));
        Role newRole = roleRepository.findById(user.getRoleId())
                        .orElseThrow(() -> new IllegalArgumentException("Role not found by id : " + user.getRoleId()));
        Groups newGroup = groupsRepository.findById(user.getGroupId())
                        .orElseThrow(()-> new IllegalArgumentException("Group not found by id " + user.getGroupId()));

        // Mise à jour des nombres d'utilisateurs pour le rôle
        updateNbrUtilisateurForRole(userExisting.getRole(), newRole);

        // Mise à jour des nombres d'utilisateurs pour le groupe
        updateNbrUtilisateurForGroup(userExisting.getGroups(), newGroup);
        userExisting.setLastname(user.getLastname());
        userExisting.setFirstname(user.getFirstname());
        userExisting.setEmail(user.getEmail());
        userExisting.setFonction(user.getFonction());
        userExisting.setTelephone(user.getTelephone());
        userExisting.setStatus(user.getStatus());
        userExisting.setRole(newRole);
        userExisting.setGroups(newGroup);
        /// implementation rest de code
        return userRepository.save(userExisting);
    }

    /**
     * Met à jour le nombre d'utilisateurs pour un rôle.
     */
    private void updateNbrUtilisateurForRole(Role currentRole, Role newRole) {
        if (currentRole != newRole) {
            if (currentRole != null && currentRole.getNbrUtilisateur() > 0) {
                currentRole.setNbrUtilisateur(currentRole.getNbrUtilisateur() - 1);
            }
            if (newRole != null) {
                newRole.setNbrUtilisateur(newRole.getNbrUtilisateur() + 1);
            }
        }
    }

    /**
     * Met à jour le nombre d'utilisateurs pour un groupe.
     */
    private void updateNbrUtilisateurForGroup(Groups currentGroup, Groups newGroup) {
        if (currentGroup != newGroup) {
            if (currentGroup != null && currentGroup.getNbrUtilisateur() > 0) {
                currentGroup.setNbrUtilisateur(currentGroup.getNbrUtilisateur() - 1);
            }
            if (newGroup != null) {
                newGroup.setNbrUtilisateur(newGroup.getNbrUtilisateur() + 1);
            }
        }
    }

    @Override
    public void changePassword(ChangePasswordRequest request, Principal connectedUser) {
        var user = (User) ((UsernamePasswordAuthenticationToken) connectedUser).getPrincipal();

        // check if the current password is correct
        if(!passwordEncoder.matches(request.getOldPassword() , user.getPassword())){
            throw new IllegalArgumentException("Wrong password ")   ;
        }
        if(!request.getNewPassword().equals(request.getConfirmPassword())){
            throw new IllegalArgumentException("Password are not the same ");
        }
        // update the new  password
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user) ;

    }

    @Override
    public void createPasswordResetTokenForUser(User user, String passwordResetToken) {
        passwordresetTokenService.createPasswordResetTokenForUser(user, passwordResetToken);
    }

    @Override
    public Page<User> findByTypeUser(String typeUser, Pageable page) {
        Pageable sortedPage= PageRequest.of(page.getPageNumber(), page.getPageSize() , Sort.by(Sort.Direction.DESC , "id"));
        return userRepository.findUsersByTypeUser(typeUser , sortedPage);
    }

    @Override
    public User accepterOrRefuserAccount(Integer idUser, String etat) {
        User user = userRepository.findById(idUser).orElse(null);
        if (user == null) {
            return null;
        }
        if (etat.equals("Actif")) {
            user.setStatus("Actif");
        }else {
            user.setStatus("Inactif");
        }
        return userRepository.save(user);
    }
    // remove role from user
    @Override
    public void removeRoleFromUser(Integer userId, Integer roleId) {
        User user= userRepository.findById(userId)
                .orElseThrow(()-> new IllegalArgumentException("User not found with id " + userId));
        if(user.getRole() != null) {
          user.setRole(null);
        }
        userRepository.save(user);
     }

  // remove groups from user
    @Override
    public void removeGroupFromUser(Integer userId, Integer groupId) {
        User user = userRepository.findById(userId)
                .orElseThrow(()-> new IllegalArgumentException("User not found with id " + userId));
        Groups groupExisting = groupsRepository.findById(groupId)
                .orElseThrow(()-> new IllegalArgumentException("Group not found with id " + groupId));
        if (user.getGroups() != null) {
          user.setGroups(null);
          groupExisting.setNbrUtilisateur(groupExisting.getNbrUtilisateur() - 1);
          groupsRepository.save(groupExisting);
          userRepository.save(user);
        }else {
            throw new IllegalArgumentException("The user is not associated with the groupwith id : " + groupId);
        }
    }

    @Override
    public Page<User> search(String columnName, String value, String typeUser, Pageable page) {
        Pageable sortedPage= PageRequest.of(page.getPageNumber(), page.getPageSize() , Sort.by(Sort.Direction.DESC , "id"));
        String queryString = "SELECT u FROM User u  WHERE u.typeUser = :typeUser";
        if ("firstname".equals(columnName)) { // Par exemple, si vous recherchez par 'name'
            queryString += " AND LOWER(u.firstname) LIKE LOWER(CONCAT('%', :value, '%'))";
        }else if("lastname".equals(columnName)){
            queryString += " AND LOWER(u.lastname) LIKE LOWER(CONCAT('%', :value, '%'))";
        } else if ("email".equals(columnName)) { // Autre exemple pour l'email
            queryString += " AND LOWER(u.email) LIKE LOWER(CONCAT('%', :value, '%'))";
        }else if ("groups".equals(columnName)) {
            // Jointure supplémentaire avec les rôles et filtrage par le nom du rôle
            queryString += " AND EXISTS (SELECT r FROM u.groups r WHERE LOWER(r.name) LIKE LOWER(CONCAT('%', :value, '%')))";
        }else if ("lastModifiedDate".equals(columnName)) {
            queryString += " AND LOWER(u.lastModifiedDate) LIKE LOWER(CONCAT('%', :value, '%'))";
        }

        TypedQuery<User> query = entityManager.createQuery(queryString, User.class);
        query.setParameter("typeUser", typeUser);
        query.setParameter("value", value);

        // Créez la requête paginée
        return new PageImpl<>(query.getResultList(), sortedPage, query.getResultList().size());
    }

    @Override
    public Page<User> getUsersByGroupId(Integer groupId, Pageable page) {
        Pageable sortedPage = PageRequest.of(page.getPageNumber(), page.getPageSize(), Sort.by(Sort.Direction.DESC, "id"));
        return userRepository.findUserByGroupId(groupId , sortedPage);
    }

    // Gestion de profil
    @Override
    public UserProfileDTO getProfile(String email) {
        User user = userRepository.findWithProfileByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        return mapToProfileResponse(user);
    }

    @Override
    public void updateProfile(String email, UserProfileDTO dto) {
        User user = userRepository.findWithProfileByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        updateUserFromDto(user, dto);
        userRepository.save(user);
    }

    @Override
    public UserProfileDTO uploadUserImages(MultipartFile profilePicture, MultipartFile coverPicture, Authentication connectedUser) {
        User user = (User) connectedUser.getPrincipal();// Récupération directe de l'utilisateur connecté

        String uploadedProfilePicture = null;
        String uploadedCoverPicture = null;

        if (profilePicture != null && !profilePicture.isEmpty()) {
            uploadedProfilePicture = fileStorageService.saveFile(profilePicture, connectedUser.getName(), "profile");
            user.getProfile().setProfilePicture(uploadedProfilePicture);
        }

        if (coverPicture != null && !coverPicture.isEmpty()) {
            uploadedCoverPicture = fileStorageService.saveFile(coverPicture, connectedUser.getName(), "cover");
            user.getProfile().setCoverPicture(uploadedCoverPicture);
        }

        userRepository.save(user);

        return  mapToProfileResponse(user);
    }

    private void updateUserFromDto(User user, UserProfileDTO dto) {
        user.setFirstname(dto.getFirstname());
        user.setLastname(dto.getLastname());
        user.setFonction(dto.getFonction());
        user.setTelephone(dto.getTelephone());

        UserProfile profile = user.getProfile();
        if(profile == null) {
            profile = new UserProfile();
            profile.setUser(user);
            user.setProfile(profile);
        }

        profile.setVille(dto.getVille());
        profile.setCodePostal(dto.getCodePostal());
        profile.setPays(dto.getPays());
        profile.setDateNaissance(dto.getDateNaissance());
        profile.setWebsite(dto.getWebsite());
        profile.setDescription(dto.getDescription());
    }

    private UserProfileDTO mapToProfileResponse(User user) {
        UserProfile profile = user.getProfile();

        return UserProfileDTO.builder()
                .firstname(user.getFirstname())
                .lastname(user.getLastname())
                .email(user.getEmail())
                .fonction(user.getFonction())
                .telephone(user.getTelephone())
                .ville(profile != null ? profile.getVille() : null)
                .codePostal(profile != null ? profile.getCodePostal() : null)
                .pays(profile != null ? profile.getPays() : null)
                .dateNaissance(profile != null ? profile.getDateNaissance() : null)
                .website(profile != null ? profile.getWebsite() : null)
                .description(profile != null ? profile.getDescription() : null)
                .coverPicture(FileUtils.readFileFromLocation(profile.getCoverPicture()))
                .profilePicture(FileUtils.readFileFromLocation(profile.getProfilePicture()))
                .build();
    }


    @Override
    public int calculateProfileCompletion(UserProfileDTO userProfile) {
        if(userProfile == null){
        return 0 ;
        }

        int totalFields=13;
        int filledFields =0;
        if(StringUtils.hasText(userProfile.getFirstname())) filledFields++ ;
        if (StringUtils.hasText(userProfile.getLastname())) filledFields++;
        if (StringUtils.hasText(userProfile.getEmail())) filledFields++;
        if (StringUtils.hasText(userProfile.getFonction())) filledFields++;
        if (StringUtils.hasText(userProfile.getTelephone())) filledFields++;
        if (StringUtils.hasText(userProfile.getVille())) filledFields++;
        if (StringUtils.hasText(userProfile.getCodePostal())) filledFields++;
        if (StringUtils.hasText(userProfile.getPays())) filledFields++;
        if(StringUtils.hasText(userProfile.getWebsite())) filledFields++;
        if(StringUtils.hasText(userProfile.getDescription()))filledFields++;
        if (userProfile.getDateNaissance() != null) filledFields++;
        if (userProfile.getProfilePicture() != null && userProfile.getProfilePicture().length > 0) filledFields++;
        if (userProfile.getCoverPicture() != null && userProfile.getCoverPicture().length > 0) filledFields++;
        return (filledFields * 100) / totalFields;
    }

}