package com.beprocces.auth;

import com.beprocces.auth.model.Groups;
import com.beprocces.auth.model.Role;
import com.beprocces.auth.model.User;
import com.beprocces.auth.repository.GroupsRepository;
import com.beprocces.auth.repository.RoleRepository;
import com.beprocces.auth.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

// C
@SpringBootApplication
@EnableJpaAuditing
@EnableAsync
public class AuthServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(AuthServiceApplication.class, args);
	}


	@Bean
	public CommandLineRunner runner(
			RoleRepository roleRepository,
			GroupsRepository groupsRepository ,
			UserRepository userRepository ,
			PasswordEncoder passwordEncoder
	 ) {
		return args -> {
			// Vérifier si le rôle "USER" existe, sinon l'ajouter
			if (roleRepository.findByName("USER").isEmpty()) {
				roleRepository.save(
						Role.builder()
								.name("USER")
								.nbrUtilisateur(0)
								.description("Rôle par défaut")
								.permissions(Arrays.asList("Création", "Suppression", "Consultation"))
								.status("Actif")
								.build()
				);
			}
			// Vérifier si le rôle "ADMIN" existe, sinon l'ajouter
			if (roleRepository.findByName("ADMIN").isEmpty()) {
				roleRepository.save(
						Role.builder()
								.name("ADMIN")
								.nbrUtilisateur(0)
								.description("Rôle par défaut")
								.permissions(Arrays.asList("Création", "Suppression", "Consultation"))
								.status("Actif")
								.build()
				);
			}

			// Vérifier si le groupe "UTILISATEUR" existe, sinon l'ajouter
			if (groupsRepository.findByName("UTILISATEUR").isEmpty()) {
				groupsRepository.save(
						Groups.builder()
								.name("UTILISATEUR")
								.nbrUtilisateur(0)
								.description("Groupe par défaut")
								.build()
				);
			}
			// save user admin
			if(!userRepository.findByEmail("n.daghbari@bewisetech.fr").isPresent()){
				Role adminRole = roleRepository.findByName("ADMIN")
								.orElseThrow(()-> new RuntimeException(("ROLE ADMIN not Found")));
	   		   userRepository.save(
					   User.builder()
							   .email("n.daghbari@bewisetech.fr")
							   .firstname("Nabil")
							   .lastname("Daghbari")
							   .fonction("DEVELOPER")
							   .password(passwordEncoder.encode("12345678"))
							   .role(adminRole)
					           .accountLocked(false)
							   .enabled(true)
							   .createdDate(LocalDate.now())
							   .build()
			   );
			}
		};
	}


}
