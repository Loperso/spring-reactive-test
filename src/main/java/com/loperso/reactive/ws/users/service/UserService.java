package com.loperso.reactive.ws.users.service;

import com.loperso.reactive.ws.users.dto.CreateUserRequest;
import com.loperso.reactive.ws.users.dto.UserResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface UserService {
    Mono<UserResponse> createUser(Mono<CreateUserRequest> createUserRequestMono);

    Mono<UserResponse> getUser(UUID id);

    Flux<UserResponse> findAll(int page, int limit);
}
