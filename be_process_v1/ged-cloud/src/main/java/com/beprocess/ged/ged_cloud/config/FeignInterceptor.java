package com.beprocess.ged.ged_cloud.config;

import feign.RequestInterceptor;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

// Indique a spring que cette classe contient des configurations de beans
@Configuration
public class FeignInterceptor {

    private static final Logger logger = LoggerFactory.getLogger(FeignInterceptor.class);


    @Bean //Crée un composant Spring réutilisable.
    public RequestInterceptor requestInterceptor() {
        return requestTemplate -> {
            String token = getJwtToken();
            if (token != null) {
                logger.info("Token JWT ajouté à l'en-tête Authorization : {}", token);
                // Si token existe : ajoute le header Authorization avec le format Bearer <token>.
                requestTemplate.header("Authorization", "Bearer " + token);
            } else {
                logger.warn("Aucun token JWT trouvé, requête envoyée sans Authorization !");
            }
        };
    }

    /***
     * @return
     * RequestContextHolder : Classe Spring qui donne accès au contexte de la requête HTTP actuelle.
     * getRequestAttributes() : Récupère les attributs de la requête (nécessite que la requête soit dans le même thread).
     * HttpServletRequest request : Représentation objet de la requête entrante.
     * request.getHeader("Authorization") : Récupère directement le header Authorization depuis la requête reçue par le service.
     * authHeader.startsWith("Bearer ") : Vérifie le format standard JWT (Bearer <token>).
     * substring(7) :Extrait le token sans le préfixe Bearer (7 caractères).
     */
    private String getJwtToken() {
        // Récupérer la requête HTTP actuelle
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            String authHeader = request.getHeader("Authorization");
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                return authHeader.substring(7);
            }
        }
        return null;
    }
}