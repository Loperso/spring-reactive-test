package com.loperso.reactive.ws.users.service;

import com.loperso.reactive.ws.users.data.UserEntity;
import com.loperso.reactive.ws.users.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.ReactiveAuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;

@Service
public class AuthenticationServiceImpl implements AuthenticationService{

    @Autowired
    ReactiveAuthenticationManager reactiveAuthenticationManager;

    @Autowired
    UserRepository userRepository;

    @Autowired
    JwtService jwtService;

    @Override
    public Mono<Map<String, String>> authenticate(String username, String password) {
        return reactiveAuthenticationManager.authenticate(new UsernamePasswordAuthenticationToken(username, password))
                .then(getUserDetails(username))
                .map(userEntity -> {
                    Map<String, String> map = new HashMap<>();
                    map.put("userId", userEntity.getId().toString());
                    map.put("token", jwtService.generateJwt(userEntity.getId().toString()));
                    return map;
                });
    }

    private Mono<UserEntity> getUserDetails(String username) {
        return userRepository.findByEmail(username);
    }
}
