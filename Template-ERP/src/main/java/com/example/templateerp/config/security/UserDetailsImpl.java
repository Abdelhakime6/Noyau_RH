package com.example.templateerp.config.security;

import com.example.templateerp.dao.Entities.User;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.*;
import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;

@Getter
@AllArgsConstructor
public class UserDetailsImpl implements UserDetails {

    private final Integer id;
    private final String email;
    private final String password;
    private final boolean isActive;
    private final Collection<? extends GrantedAuthority> authorities;

    public static UserDetailsImpl build(User user) {
        Set<String> authorityNames = new HashSet<>();

        System.out.println("Building UserDetails for user: " + user.getEmail());
        System.out.println("ProfileType: " + (user.getProfileType() != null ? user.getProfileType().getType() : "null"));

        if (user.getProfileType() != null) {
            // Get all permissions for this profile type
            Set<String> profilePermissions = user.getProfileType().getProfilePermissions()
                    .stream()
                    .map(pp -> pp.getPermission().getAction())
                    .collect(Collectors.toSet());

            System.out.println("Profile permissions: " + profilePermissions);

            // Add profile permissions
            authorityNames.addAll(profilePermissions);

            // Also add the profile type as an authority for backward compatibility
            String profileType = user.getProfileType().getType();
            authorityNames.add(profileType);

            System.out.println("Added profile type authority: " + profileType);
        } else {
            System.out.println("No ProfileType found for user: " + user.getEmail());
        }

        // Add additional permissions if they exist
        if (user.getAdditionalPermissions() != null && !user.getAdditionalPermissions().isEmpty()) {
            Set<String> additionalPermissions = user.getAdditionalPermissions()
                    .stream()
                    .map(uap -> uap.getPermission().getAction())
                    .collect(Collectors.toSet());

            System.out.println("Additional permissions: " + additionalPermissions);

            // Add additional permissions to the authority set
            authorityNames.addAll(additionalPermissions);
        } else {
            System.out.println("No additional permissions found for user: " + user.getEmail());
        }

        // Convert to GrantedAuthority list
        List<GrantedAuthority> authorities = authorityNames.stream()
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toList());

        System.out.println("Final authorities (profile + additional): " + authorityNames);

        return new UserDetailsImpl(
                user.getId(),
                user.getEmail(),
                user.getPasswordHash(),
                user.getIsActive(),
                authorities
        );
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return isActive;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return isActive;
    }
}