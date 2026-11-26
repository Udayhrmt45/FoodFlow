package com.foodordering.food_ordering_backend.repo;

import com.foodordering.food_ordering_backend.model.UserSession;

public interface UserSessionStore {

    Long create(UserSession userSession);

    UserSession getByTokenHash(String tokenHash);

    void deactivate(String tokenHash, Long updatedBy);

    void deactivateAll(Long userId, Long updatedBy);
}
