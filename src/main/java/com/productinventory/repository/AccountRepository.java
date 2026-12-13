package com.productinventory.repository;

import com.productinventory.entity.SystemAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AccountRepository
        extends JpaRepository<SystemAccount, Integer> {

    Optional<SystemAccount> findByEmail(String email);

    boolean existsByEmail(String email);
}
