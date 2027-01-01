package se.example.lingonris.claims.security;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "user_account")
class UserAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String username;

    private String passwordHash;

    @Enumerated(EnumType.STRING)
    private Role role;

    private Long customerId;

    private String handlerReference;

    Long getCustomerId() {
        return customerId;
    }

    protected UserAccount() {
    }

    UserAccount(String username, String passwordHash, Role role, Long customerId, String handlerReference) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
        this.customerId = customerId;
        this.handlerReference = handlerReference;
    }

    Long getId() {
        return id;
    }

    String getPasswordHash() {
        return passwordHash;
    }

    Role getRole() {
        return role;
    }

    String getHandlerReference() {
        return handlerReference;
    }

}