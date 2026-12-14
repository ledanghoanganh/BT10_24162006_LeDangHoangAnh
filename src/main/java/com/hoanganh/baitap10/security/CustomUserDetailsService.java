package com.hoanganh.baitap10.security;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.hoanganh.baitap10.entity.User;
import com.hoanganh.baitap10.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String login) throws UsernameNotFoundException {
        String key = (login == null) ? "" : login.trim();
        User user = userRepository.findByUsernameOrEmailWithRole(key)
                .orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy username/email: " + key));
        return CustomUserDetails.fromUser(user);
    }
}
