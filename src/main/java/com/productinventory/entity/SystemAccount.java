
package com.productinventory.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "SystemAccounts")
public class SystemAccount {

    @Id
    @Column(name = "AccountID")
    private Integer accountId;

    @Column(name = "Role")
    private Integer role;

    @Column(name = "IsActive")
    private Boolean isActive;

    @Column(name = "Username", length = 100)
    private String username;

    @Column(name = "Email", length = 255)
    private String email;

    @Column(name = "Password", length = 255)
    private String password;

    public SystemAccount() {
    }

    public Integer getAccountId() {
        return accountId;
    }

    public void setAccountId(Integer accountId) {
        this.accountId = accountId;
    }

    public Integer getRole() {
        return role;
    }

    public void setRole(Integer role) {
        this.role = role;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
