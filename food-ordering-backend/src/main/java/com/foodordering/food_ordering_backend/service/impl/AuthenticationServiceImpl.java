package com.foodordering.food_ordering_backend.service.impl;

import com.foodordering.food_ordering_backend.dtos.request.LoginRequest;
import com.foodordering.food_ordering_backend.dtos.response.LoginResponse;
import com.foodordering.food_ordering_backend.model.User;
import com.foodordering.food_ordering_backend.model.UserSession;
import com.foodordering.food_ordering_backend.repo.UserSessionStore;
import com.foodordering.food_ordering_backend.repo.UserStore;
import com.foodordering.food_ordering_backend.service.AuthenticationService;
import com.foodordering.food_ordering_backend.exception.UnauthorizedException;
import com.foodordering.food_ordering_backend.security.AuthenticatedUser;

import org.mindrot.jbcrypt.BCrypt;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.UUID;

@Service
public class AuthenticationServiceImpl implements AuthenticationService {

        private final UserStore userStore;
        private final UserSessionStore userSessionStore;

        private final SecureRandom secureRandom = new SecureRandom();

        public AuthenticationServiceImpl(UserStore userStore, UserSessionStore userSessionStore) {
                this.userStore = userStore;
                this.userSessionStore = userSessionStore;
        }

        @Override
        public LoginResponse login(LoginRequest request) {

                User user = userStore.getUserByEmail(request.getEmail());

                if (user == null) {
                        throw new UnauthorizedException(
                                        "Invalid email or password",
                                        "INVALID_CREDENTIALS");
                }

                if (!user.getIsActive()
                                || user.getIsDeleted()) {

                        throw new UnauthorizedException(
                                        "User account is inactive",
                                        "USER_INACTIVE");
                }

                boolean passwordValid = BCrypt.checkpw(
                                request.getPassword(),
                                user.getPasswordHash());

                if (!passwordValid) {
                        throw new UnauthorizedException(
                                        "Invalid email or password",
                                        "INVALID_CREDENTIALS");
                }

                String token = generateToken();

                String tokenHash = hashToken(token);

                String sessionGuid = UUID.randomUUID()
                                .toString()
                                .replace("-", "");

                LocalDateTime expiresOn = LocalDateTime.now()
                                .plusHours(24);

                UserSession userSession = new UserSession();

                userSession.setSessionGuid(sessionGuid);
                userSession.setUserId(user.getUserId());
                userSession.setTokenHash(tokenHash);
                userSession.setExpiresOn(expiresOn);

                userSession.setCreatedBy(user.getUserId());
                userSession.setUpdatedBy(user.getUserId());

                userSessionStore.create(userSession);

                String roleName = getRoleNameByRoleId(user.getRoleId());

                LoginResponse response = new LoginResponse();

                response.setToken(token);
                response.setUserGuid(user.getUserGuid());
                response.setName(user.getName());
                response.setEmail(user.getEmail());
                response.setPhone(user.getPhone());
                response.setRoleId(user.getRoleId());
                response.setRole(roleName);

                return response;
        }

        @Override
        public AuthenticatedUser authenticateToken(
                        String token) {

                String tokenHash = hashToken(token);

                UserSession userSession = userSessionStore.getByTokenHash(tokenHash);

                if (userSession == null) {
                        throw new UnauthorizedException(
                                        "Invalid or expired token",
                                        "INVALID_TOKEN");
                }

                AuthenticatedUser authenticatedUser = new AuthenticatedUser();

                authenticatedUser.setUserId(
                                userSession.getUserId());

                authenticatedUser.setUserGuid(
                                userSession.getUserGuid());

                authenticatedUser.setRoleId(
                                userSession.getRoleId());

                authenticatedUser.setRole(
                                getRoleNameByRoleId(userSession.getRoleId()));

                authenticatedUser.setEmail(
                                userSession.getEmail());

                authenticatedUser.setName(
                                userSession.getName());

                return authenticatedUser;
        }

        private String getRoleNameByRoleId(Long roleId) {
                if (roleId == null) {
                        return null;
                }

                Long adminRoleId = userStore.getUserRoleIdByName("ADMIN");
                if (roleId.equals(adminRoleId)) {
                        return "ADMIN";
                }

                Long ownerRoleId = userStore.getUserRoleIdByName("RESTAURANT_OWNER");
                if (roleId.equals(ownerRoleId)) {
                        return "RESTAURANT_OWNER";
                }

                Long customerRoleId = userStore.getUserRoleIdByName("CUSTOMER");
                if (roleId.equals(customerRoleId)) {
                        return "CUSTOMER";
                }

                return null;
        }

        @Override
        public void logout(String token) {

                String tokenHash = hashToken(token);

                UserSession userSession = userSessionStore.getByTokenHash(tokenHash);

                if (userSession == null) {
                        return;
                }

                userSessionStore.deactivate(
                                tokenHash,
                                userSession.getUserId());
        }

        private String generateToken() {

                byte[] randomBytes = new byte[32];

                secureRandom.nextBytes(randomBytes);

                return Base64.getUrlEncoder()
                                .withoutPadding()
                                .encodeToString(randomBytes);
        }

        private String hashToken(String token) {

                try {

                        MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");

                        byte[] hash = messageDigest.digest(
                                        token.getBytes(
                                                        StandardCharsets.UTF_8));

                        StringBuilder stringBuilder = new StringBuilder();

                        for (byte value : hash) {

                                stringBuilder.append(
                                                String.format(
                                                                "%02x",
                                                                value));
                        }

                        return stringBuilder.toString();

                } catch (NoSuchAlgorithmException exception) {

                        throw new IllegalStateException(
                                        "Unable to hash authentication token",
                                        exception);
                }
        }
}
