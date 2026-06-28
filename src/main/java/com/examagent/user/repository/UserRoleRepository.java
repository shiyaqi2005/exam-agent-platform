package com.examagent.user.repository;

import com.examagent.user.entity.UserRole;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserRoleRepository extends JpaRepository<UserRole, Long> {

    @Query("""
            select ur.role.code
            from UserRole ur
            where ur.user.id = :userId
            order by ur.primaryRole desc, ur.role.code asc
            """)
    List<String> findRoleCodesByUserId(@Param("userId") Long userId);
}
