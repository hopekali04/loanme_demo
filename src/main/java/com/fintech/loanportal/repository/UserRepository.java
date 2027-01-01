package com.fintech.loanportal.repository;

import com.fintech.loanportal.entity.User;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    @Query("""
            SELECT u FROM User u
            WHERE lower(concat(u.firstName, ' ', u.lastName, ' ', u.email)) LIKE lower(concat('%', :query, '%'))
            """)
    Page<User> search(String query, Pageable page);
}
