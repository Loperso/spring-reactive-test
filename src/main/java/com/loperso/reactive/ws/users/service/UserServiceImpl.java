package com.loperso.reactive.ws.users.service;

import com.loperso.reactive.ws.users.config.SinksConfig;
import com.loperso.reactive.ws.users.data.UserEntity;
import com.loperso.reactive.ws.users.dto.CreateUserRequest;
import com.loperso.reactive.ws.users.dto.UserResponse;
import com.loperso.reactive.ws.users.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Sinks;
import reactor.core.scheduler.Schedulers;

import java.util.ArrayList;
import java.util.UUID;

@Service
public class UserServiceImpl implements UserService{

    @Autowired
    UserRepository userRepository;

    @Autowired
    PasswordEncoder passwordEncoder;

    @Autowired
    Sinks.Many<UserResponse> usersSink;

    @Override
    public Mono<UserResponse> createUser(Mono<CreateUserRequest> createUserRequestMono) {

        return createUserRequestMono
                .flatMap(userRequest -> Mono.fromCallable(() -> UserEntity.builder()
                        .firstName(userRequest.getFirstName())
                        .lastName(userRequest.getLastName())
                        .email(userRequest.getEmail())
                        .password(passwordEncoder.encode(userRequest.getPassword()))
                        .build()).subscribeOn(Schedulers.boundedElastic()))
                .flatMap(userEntity -> userRepository.save(userEntity))
                .map(userEntity -> UserResponse.builder()
                        .id(userEntity.getId())
                        .firstName(userEntity.getFirstName())
                        .lastName(userEntity.getLastName())
                        .email(userEntity.getEmail())
                        .build())
                .doOnSuccess(savedUser -> usersSink.tryEmitNext(savedUser));
    }

    @Override
    public Mono<UserResponse> getUser(UUID id) {
        return userRepository.findById(id)
                .mapNotNull(userEntity -> UserResponse.builder()
                        .id(userEntity.getId())
                        .firstName(userEntity.getFirstName())
                        .lastName(userEntity.getLastName())
                        .email(userEntity.getEmail())
                        .build());
    }

    @Override
    public Flux<UserResponse> findAll(int page, int limit) {
        if(page>0) page--;
        Pageable pageable = PageRequest.of(page, limit);
        return userRepository.findAllBy(pageable)
                .map(userEntity -> UserResponse.builder()
                        .id(userEntity.getId())
                        .firstName(userEntity.getFirstName())
                        .lastName(userEntity.getLastName())
                        .email(userEntity.getEmail())
                        .build());
    }

    @Override
    public Mono<UserDetails> findByUsername(String username) {
        return userRepository.findByEmail(username)
                .map(userEntity -> User.builder()
                        .username(userEntity.getEmail())
                        .password(userEntity.getPassword())
                        .authorities(new ArrayList<>())
                        .build());
    }

    @Override
    public Flux<UserResponse> streamUser() {
        return usersSink.asFlux()
                .publish()
                .autoConnect(1);
    }
}
