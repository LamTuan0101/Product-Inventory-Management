package com.productinventory.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.productinventory.entity.SystemAccount;

public interface AccountRepository
        extends JpaRepository<SystemAccount, Integer> {

    Optional<SystemAccount> findByEmail(String email);
}
