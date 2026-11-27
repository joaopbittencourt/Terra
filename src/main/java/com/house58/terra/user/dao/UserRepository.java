package com.house58.terra.user.dao;

import com.house58.terra.user.entity.Team;
import com.house58.terra.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {
    @Query("SELECT u FROM user_operator u WHERE u.email like CONCAT('%',:email,'%') ORDER BY u.id LIMIT 1")
    User findUserByEmail(@Param("email") String email);
}
