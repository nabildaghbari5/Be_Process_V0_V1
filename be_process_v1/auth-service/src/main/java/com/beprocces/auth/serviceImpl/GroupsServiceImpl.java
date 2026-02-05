package com.beprocces.auth.serviceImpl;

import com.beprocces.auth.DTO.GroupRequest;
import com.beprocces.auth.model.Groups;
import com.beprocces.auth.model.Role;
import com.beprocces.auth.model.User;
import com.beprocces.auth.repository.GroupsRepository;
import com.beprocces.auth.repository.RoleRepository;
import com.beprocces.auth.service.GroupsService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class GroupsServiceImpl implements GroupsService {
      private final GroupsRepository groupsRepository ;
      private final RoleRepository roleRepository ;
    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Groups addGroups(GroupRequest groupRequest) {
        Groups newGroup = new Groups();
        newGroup.setName(groupRequest.getName());
        newGroup.setDescription(groupRequest.getDescription());
        newGroup.setNbrUtilisateur(0);
        //chager la liste de role depuis la db
        List<Role> roles = roleRepository.findAllById(groupRequest.getRoleIds());
        if(!roles.isEmpty()){
           newGroup.setRoles(roles);
        }

        return groupsRepository.save(newGroup);
    }

    @Override
    public Groups update(Integer id, GroupRequest groupRequest) {
        Groups existingGroup  = groupsRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Groups not found by id "  + id ));
        existingGroup.setName(groupRequest.getName());
        existingGroup.setDescription(groupRequest.getDescription());
        existingGroup.setLastModifiedDate(LocalDate.now());
       // Obtenir les roles actuels et les nouveaux roles
        List<Role> currentRoles= existingGroup.getRoles();
        List<Role> newRoles = roleRepository.findAllById(groupRequest.getRoleIds());
        // Miseà jourdes roles
        if (groupRequest.getRoleIds() != null) {
            // Cas 1 : Ajouter de nouveaux rôles qui ne sont pas encore dans la liste
            for (Role role : newRoles) {
                if (!currentRoles.contains(role)) {
                    currentRoles.add(role);
                }
            }
            // Cas 2 : Supprimer les rôles qui ne sont pas dans la nouvelle liste
            currentRoles.removeIf(role -> !newRoles.contains(role));
        }
        // Affecter la liste mise à jour au groupe
        existingGroup.setRoles(currentRoles);
        // Enregistrer les modifications
        return groupsRepository.save(existingGroup);
    }


    @Override
    public List<Groups> findAll() {
        return groupsRepository.findAll();
    }

    @Override
    public Page<Groups> findAll(Pageable page) {
        Pageable sortedPage = PageRequest.of(page.getPageNumber(), page.getPageSize(), Sort.by(Sort.Direction.DESC, "id"));
        return groupsRepository.findAll(sortedPage);
    }

    @Override
    public Groups findById(Integer id) {
        return groupsRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Groups not found by id " + id));
    }
    @Override
    public void deleteById(Integer id) {
            if(!groupsRepository.existsById(id)){
                throw new IllegalArgumentException("Groups not found By Id "  + id) ;
            }
            groupsRepository.deleteById(id);
    }

    @Override
    public Page<User> search(String columnName, String value, Integer groupId, Pageable page) {
        Pageable sortedPage=PageRequest.of(page.getPageNumber(), page.getPageSize() , Sort.by(Sort.Direction.DESC , "id"));
        String queryString = "SELECT u FROM User u JOIN u.groups g WHERE g.id = :groupId";

        if ("firstname".equals(columnName)) { // Par exemple, si vous recherchez par 'name'
            queryString += " AND LOWER(u.firstname) LIKE LOWER(CONCAT('%', :value, '%'))";
        }else if("lastname".equals(columnName)){
            queryString += " AND LOWER(u.lastname) LIKE LOWER(CONCAT('%', :value, '%'))";
        } else if ("email".equals(columnName)) { // Autre exemple pour l'email
            queryString += " AND LOWER(u.email) LIKE LOWER(CONCAT('%', :value, '%'))";
        }else if ("roles".equals(columnName)) {
            // Jointure supplémentaire avec les rôles et filtrage par le nom du rôle
            queryString += " AND EXISTS (SELECT r FROM u.roles r WHERE LOWER(r.name) LIKE LOWER(CONCAT('%', :value, '%')))";
        }
        // Ajoutez d'autres conditions pour d'autres colonnes si nécessaire.
        TypedQuery<User> query = entityManager.createQuery(queryString, User.class);
        query.setParameter("groupId", groupId);
        query.setParameter("value", value);
        // Créez la requête paginée
        return new PageImpl<>(query.getResultList(), sortedPage, query.getResultList().size());
    }

    @Override
    public List<Role> findRoleByGroupId(Integer groupId) {
        if(groupId ==null){
            throw new IllegalArgumentException("Group not found id  : " +groupId);
        }
        return groupsRepository.findAllRoleByGroupId(groupId);
    }



}
