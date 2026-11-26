package com.foodordering.food_ordering_backend.repo;

import com.foodordering.food_ordering_backend.model.User;

public interface UserStore {

    Long getUserRoleIdByName(String roleName);

    User getUserByEmail(String email);

    User getUserByGuid(String userGuid);

    boolean userExistsByEmail(String email);

    Long createUser(User user);

    void updateUserProfile(String userGuid, String name, String phone, String email, Long updatedBy);
}