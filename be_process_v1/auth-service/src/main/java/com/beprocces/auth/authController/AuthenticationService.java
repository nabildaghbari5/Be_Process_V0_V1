package com.beprocces.auth.authController;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import org.springframework.http.HttpHeaders;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import com.beprocces.auth.email.EmailService;
import com.beprocces.auth.email.EmailTemplateName;
import com.beprocces.auth.exceptions.AccountNotActivatedException;
import com.beprocces.auth.exceptions.InactiveAccountException;
import com.beprocces.auth.model.Groups;
import com.beprocces.auth.model.Role;
import com.beprocces.auth.model.Token;
import com.beprocces.auth.model.User;
import com.beprocces.auth.repository.GroupsRepository;
import com.beprocces.auth.repository.RoleRepository;
import com.beprocces.auth.repository.TokenRepository;
import com.beprocces.auth.repository.UserRepository;
import com.beprocces.auth.reset_password.PasswordResetToken;
import com.beprocces.auth.security.JwtService;
import com.beprocces.auth.service.UserService;
import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.transaction.annotation.Transactional;

import javax.management.relation.RoleNotFoundException;
import java.io.IOException;
import java.security.Principal;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthenticationService {

    private final UserService userService ;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final RoleRepository roleRepository;
    private final EmailService emailService;
    private final TokenRepository tokenRepository;
    private final GroupsRepository groupsRepository ;
    private String _password ;
    @Value("${application.mailing.frontend.activation-url}")
    private  String activationUrl;
    @Value("${application.mailing.frontend.resetPassword-url}")
    private  String resetPasswordUrl;


    public User register(RegistrationRequest request) throws MessagingException, RoleNotFoundException {
        Role role = new Role();
        Groups group = new Groups();
        if(request.getTypeUser().equals("UserExterne")){
            role = roleRepository.findByName("USER")
                    .orElseThrow(() -> new RoleNotFoundException("ROLE USER was not initiated"));
            group =groupsRepository.findByName("UTILISATEUR")
                    .orElseThrow(()-> new IllegalArgumentException("Group not found by name : "));
        }else {
            if(request.getRoleId() != null){
              role = roleRepository.findById(request.getRoleId())
                      .orElseThrow(() -> new IllegalArgumentException("Role not found by id : " + request.getRoleId()));
              role.setNbrUtilisateur(role.getNbrUtilisateur() + 1);
             }
          if(request.getGroupId() != null){
             group = groupsRepository.findById(request.getGroupId())
                     .orElseThrow(() -> new IllegalArgumentException("Group not found by id"));
              // incrementer le nombre d'utilisateur dans le groups
              group.setNbrUtilisateur(group.getNbrUtilisateur()+ 1);
          }
        }
        // pour stocker un password non crypte
        this._password=request.getPassword();


        // Creation de l'utilisateur
        var user = User.builder()
                .firstname(request.getFirstname())
                .lastname(request.getLastname())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .telephone(request.getTelephone())
                .fonction(request.getFonction())
                .accountLocked(false)
                .typeUser(request.getTypeUser())
                .enabled(false)
                .role(role)
                .groups(group)
                .status(request.getStatus())
                .build();
        userRepository.save(user);
        sendValidationEmail(user);
        return user;
    }

    // Apres inscription envoye un email d'activation de compte
    public void sendValidationEmail(User user) throws MessagingException {
      var newToken = generateAndSaveActivationToken(user);
      // send email
        emailService.sendEmail(
          user.getEmail() ,
          user.fullName(),
          this._password,
          user.getTelephone(),
          user.getFonction(),
           user.getRole(),
          EmailTemplateName.ACTIVATE_ACCOUNT ,
          activationUrl ,
          newToken ,
          "Account activation"
        );
    }

    // générer et save toke d'activation de compte user
    private String generateAndSaveActivationToken(User user) {
     // generate a token
     String    generatedToken = generateActivationCode(6);
     var token = Token.builder()
             .token(generatedToken)
             .createdAt(LocalDateTime.now())
             .expiresAt(LocalDateTime.now().plusMinutes(15))
             .user(user)
             .build();
       tokenRepository.save(token);
        return generatedToken ;
    }

    // le methode qui permet de générer le token sous forme de 6 number ;
    private String generateActivationCode(int length) {
    String  characters = "0123456789";
    StringBuilder codeBuilder = new StringBuilder();
    SecureRandom secureRandom = new SecureRandom();
     for(int i=0 ; i< length ; i++){
         int randomIndex = secureRandom.nextInt(characters.length()); // 0...9
         codeBuilder.append(characters.charAt(randomIndex));
     }
    return codeBuilder.toString() ;
    }
    public AuthenticationResponse authenticate(
            AuthenticationRequest request ,
            HttpServletResponse response
    ) {
        var auth = authenticationManager.authenticate(
        new UsernamePasswordAuthenticationToken(
                request.getEmail(),
                request.getPassword()
          )
        ) ;
        var claims = new HashMap<String , Object>();
         var user = ((User) auth.getPrincipal());
        if ("Inactif".equalsIgnoreCase(user.getStatus())) {
            throw new InactiveAccountException();
         }
         claims.put("fullName" , user.fullName());
         var jwtToken = jwtService.generateToken(claims , user ) ;
         var refreshToken = jwtService.generateRefreshToken(user);
        // Stockage du Refresh Token dans un Cookie HTTP-Only
        /**
         * ResponseCookie.from() pour créer un cookie avec les caractéristiques suivantes :
         * httpOnly : Ce cookie ne peut pas être accédé via JavaScript, ce qui le protège contre des attaques de type XSS.
         * secure : Le cookie ne sera envoyé que via des connexions HTTPS.
         * sameSite : Le cookie est limité aux requêtes provenant du même domaine.
         * maxAge : La durée d'expiration du cookie (ici 7 jours).
         */
        ResponseCookie refreshCookie = ResponseCookie.from("refreshToken", refreshToken)
                .httpOnly(true)
                .secure(true)
                .sameSite("Strict")
                .path("/")
                .maxAge(7 * 24 * 60 * 60) // Expiration : 7 jours
                .build();
        // Le cookie est envoyé avec la réponse, ce qui permet à l'utilisateur de stocker le refresh token dans son navigateur.
        response.addHeader(HttpHeaders.SET_COOKIE, refreshCookie.toString());

        return AuthenticationResponse.builder()
             .token(jwtToken)
             .refreshToken(refreshToken)
             .id(user.getId())
             .email(user.getEmail())
             .firstname(user.getFirstname())
             .lastname(user.getLastname())
             .role(user.getRole())
             .build();
    }

    public AuthenticationResponse refreshToken(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {
        // Récupérer le refreshToken depuis le cookie HTTP-Only
        Cookie[] cookies = request.getCookies();

        if (cookies == null) {
            System.out.println("🚨 Aucun cookie trouvé !");
            return AuthenticationResponse.builder().build();
        }

        String refreshToken = null;
        for (Cookie cookie : cookies) {
            if ("refreshToken".equals(cookie.getName())) {
                refreshToken = cookie.getValue();
                System.out.println(":::::::::::>>>>>>>>>>>" + refreshToken);
                break;
            }
        }

        if (refreshToken == null) {
            System.out.println("🚨 Aucun refreshToken trouvé !");
            return AuthenticationResponse.builder().build();
        }

        // Vérifier la validité du refreshToken
        final String userEmail = jwtService.extractUsername(refreshToken);
        if (userEmail == null) {
            System.out.println("🚨 Impossible d'extraire l'email depuis le refreshToken !");
            return AuthenticationResponse.builder().build();
        }

        var user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur non trouvé"));

        if (!jwtService.isTokenValid(refreshToken, user)) {
            return AuthenticationResponse.builder().build();
        }

        // Générer un nouveau access_token
        var accessToken = jwtService.generateToken(user);

        return AuthenticationResponse.builder()
                .token(accessToken)
                .build();

    }


    @Transactional
    public void activateAccount(String token) throws MessagingException {
        Token savedToken = tokenRepository.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Invalid token"));
        if (LocalDateTime.now().isAfter(savedToken.getExpiresAt())) {
           // sendValidationEmail(savedToken.getUser());
            throw new RuntimeException("Activation token has expired. A new token has been send to the same email address");
        }
        var user = userRepository.findById(savedToken.getUser().getId())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        user.setEnabled(true);
        userRepository.save(user);
        savedToken.setValidatedAt(LocalDateTime.now());
        tokenRepository.save(savedToken);
    }
    /**
     * Mécanisme de reset password
     * @param passwordResetRequest
     * @throws MessagingException
     */
    public void resetPasswordRequest(PasswordResetRequest passwordResetRequest) throws MessagingException {
       User user = userRepository.findByEmail(passwordResetRequest.getEmail())
               .orElseThrow(() -> new IllegalArgumentException("User not found by email" + passwordResetRequest.getEmail()));
        sendResetPasswordEmail(user);
    }

    private void sendResetPasswordEmail(User user) throws MessagingException {
        String passwordResetUrl = "" ;
        // generer le token de reset password
        String passwordResetToken = UUID.randomUUID().toString();

        var token = Token.builder()
                .token(passwordResetToken)
                .createdAt(LocalDateTime.now())
                .expiresAt(LocalDateTime.now().plusMinutes(15))
                .user(user)
                .build();
        tokenRepository.save(token);
        // construire l'url qui contient le path de angular + le parametre token
        passwordResetUrl = this.resetPasswordUrl + "?token=" + passwordResetToken;;

        emailService.sendEmailResetPassword(
                user.getEmail() ,
                user.fullName(),
                EmailTemplateName.RESET_PASSWORD ,
                passwordResetUrl ,
                "Vérification de la demande de réinitialisation de mot de passe"
        );
    }


    public void resetPassword(String token, PasswordResetRequest passwordResetRequest) {
       Token savedToken = tokenRepository.findByToken(token)
               .orElseThrow(()-> new RuntimeException("token invalid"));
       // find user by token
       User user = this.tokenRepository.findUserByToken(token);
       if(LocalDateTime.now().isAfter(savedToken.getExpiresAt())){
         throw new RuntimeException("Activation token has expired. A new token has been send to the same email address") ;
       }
       if(!passwordResetRequest.getNewPassword().equals(passwordResetRequest.getConfirmPassword()) ){
           throw new IllegalArgumentException("Le mot de passe et sa confirmation ne correspondent pas. Veuillez réessayer.");
       }
       user.setPassword(this.passwordEncoder.encode(passwordResetRequest.getNewPassword()));
       userRepository.save(user);
       // mise ajour de token ;
        savedToken.setValidatedAt(LocalDateTime.now());
        tokenRepository.save(savedToken);
    }



}
