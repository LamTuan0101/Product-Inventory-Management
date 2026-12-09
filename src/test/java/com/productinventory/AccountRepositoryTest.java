package com.productinventory;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase.Replace;
import org.springframework.test.context.ContextConfiguration;

import com.productinventory.entity.SystemAccount;
import com.productinventory.enums.Role;
import com.productinventory.product_inventory.ProductInventoryApplication;
import com.productinventory.repository.AccountRepository;

@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop")
@AutoConfigureTestDatabase(replace = Replace.ANY)
@ContextConfiguration(classes = ProductInventoryApplication.class)
class AccountRepositoryTest {

    @Autowired
    private AccountRepository accountRepository;

    @Test
    void findByEmailReturnsMatchingAccount() {
        var email = "account@example.test";
        var account = new SystemAccount(1, "test-account", email, "test-password", Role.ADMIN.getCode(), true);
        accountRepository.saveAndFlush(account);

        assertThat(accountRepository.findByEmail(email))
                .hasValueSatisfying(found -> assertThat(found.getAccountId()).isEqualTo(account.getAccountId()));
    }

    @Test
    void findByEmailReturnsEmptyForUnknownEmail() {
        assertThat(accountRepository.findByEmail("missing@example.test")).isEmpty();
    }
}
