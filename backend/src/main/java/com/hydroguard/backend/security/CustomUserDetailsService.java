package com.hydroguard.backend.security;

import com.hydroguard.backend.entity.Customer;
import com.hydroguard.backend.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final CustomerRepository customerRepository;

    /**
     * Used by Spring Security during authentication.
     * Customers authenticate using their phone number.
     */
    @Override
    public UserDetails loadUserByUsername(String phone) throws UsernameNotFoundException {

        Customer customer = customerRepository.findByPhone(phone)
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "Customer not found with phone number: " + phone
                        )
                );

        return new CustomUserDetails(customer);
    }

    /**
     * Used for Admin login.
     */
    public UserDetails loadUserByEmail(String email) {

        Customer customer = customerRepository.findByEmail(email)
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "Admin not found with email: " + email
                        )
                );

        return new CustomUserDetails(customer);
    }
}