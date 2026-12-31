package io.github.john7440.ludopass.account;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AccountService implements UserDetailsService {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;

    public AccountService(AppUserRepository appUserRepository, PasswordEncoder passwordEncoder) {
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * The database decides if the name is free, so two registrations at the same time cannot both win
     */
    @Transactional
    public AccountResponse register(RegisterRequest request) {
        AppUser user = new AppUser(request.username(), passwordEncoder.encode(request.password()));
        try {
            return new AccountResponse(appUserRepository.save(user).getUsername());
        } catch (DataIntegrityViolationException exception) {
            throw new UsernameTakenException();
        }
    }

    /**
     * Called by Spring Security, which compares the password itself
     */
    @Override
    public UserDetails loadUserByUsername(String username) {
        AppUser user = appUserRepository.findByUsernameIgnoreCase(username).orElseThrow(() -> new UsernameNotFoundException("Unknown user"));
        return User.withUsername(user.getUsername()).password(user.getPasswordHash()).roles("USER").build();
    }
}