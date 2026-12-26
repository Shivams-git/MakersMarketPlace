package com.makers.marketplace.repository;

import com.makers.marketplace.domain.User;
import com.makers.marketplace.domain.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
    Page<User> findByRole(Role role, Pageable pageable);
    Page<User> findByRoleAndStoreDescriptionIsNotNull(Role role, Pageable pageable);

    @Query(value = "select distinct u from User u join u.categoryTags tag where u.role = :role and u.storeDescription is not null and lower(tag) = lower(:tag)",
            countQuery = "select count(distinct u.id) from User u join u.categoryTags tag where u.role = :role and u.storeDescription is not null and lower(tag) = lower(:tag)")
    Page<User> findDistinctByRoleAndTag(@Param("role") Role role, @Param("tag") String tag, Pageable pageable);
}
