package com.loperso.reactive.ws.users.service;

import com.loperso.reactive.ws.users.dto.CreateUserRequest;
import com.loperso.reactive.ws.users.dto.UserResponse;
import org.springframework.security.core.userdetails.ReactiveUserDetailsService;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface UserService extends ReactiveUserDetailsService {
    Mono<UserResponse> createUser(Mono<CreateUserRequest> createUserRequestMono);

    Mono<UserResponse> getUser(UUID id);

    Flux<UserResponse> findAll(int page, int limit);

    Flux<UserResponse> streamUser();
}
