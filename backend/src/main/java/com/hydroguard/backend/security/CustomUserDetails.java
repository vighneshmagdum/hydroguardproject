package com.hydroguard.backend.security;

import com.hydroguard.backend.entity.Customer;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@Getter
public class CustomUserDetails implements UserDetails {

    private final Customer customer;

    public CustomUserDetails(Customer customer) {
        this.customer = customer;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(
                new SimpleGrantedAuthority("ROLE_" + customer.getRole().name())
        );
    }

    @Override
    public String getPassword() {
        return customer.getPassword();
    }

    /**
     * Spring Security username.
     * Customers authenticate using their phone number.
     */
    @Override
    public String getUsername() {
        return customer.getPhone();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    /**
     * Uses the value stored in the database.
     */
    @Override
    public boolean isEnabled() {
        return Boolean.TRUE.equals(customer.getEnabled());
    }

    /**
     * Convenience methods for the application.
     */
    public Long getId() {
        return customer.getId();
    }

    public String getFullName() {
        return customer.getFullName();
    }

    public String getEmail() {
        return customer.getEmail();
    }

    public String getPhone() {
        return customer.getPhone();
    }

    public String getRole() {
        return customer.getRole().name();
    }
}