package com.loperso.reactive.ws.users.controller;

import com.loperso.reactive.ws.users.dto.CreateUserRequest;
import com.loperso.reactive.ws.users.dto.UserResponse;
import com.loperso.reactive.ws.users.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PostAuthorize;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.net.URI;
import java.time.Duration;
import java.util.UUID;

@RestController
@RequestMapping("/users/v1")
public class UserController {

    @Autowired
    UserService userService;

    @PostMapping(value = "/createUser", consumes = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<UserResponse>> createUser(@RequestBody @Valid Mono<CreateUserRequest> createUserRequest) {

        return userService.createUser(createUserRequest)
                .map((userResponse -> ResponseEntity
                        .status(HttpStatus.CREATED)
                        .location(URI.create("/users/" + userResponse.getId()))
                        .body(userResponse)));
    }


    @GetMapping("/getUser/{userId}")
    //@PreAuthorize("authentication.principal.equals(#userId.toString()) or hasRole('ROLE_ADMIN')")
    @PostAuthorize("returnObject.body != null and (returnObject.body.id.toString().equals(authentication.principal))")
    public Mono<ResponseEntity<UserResponse>> getUser(@PathVariable(value = "userId") UUID userId) {
        return userService.getUser(userId)
                .map(userResponse -> ResponseEntity
                        .status(HttpStatus.FOUND)
                        .body(userResponse))
                .switchIfEmpty(Mono.just(ResponseEntity.status(HttpStatus.NOT_FOUND).build()));
    }

    @GetMapping("/getUsers")
    public Flux<UserResponse> getUsers(@RequestParam(value = "page", defaultValue = "0") int page,
                                       @RequestParam(value = "limit", defaultValue = "50") int limit) {
        return userService.findAll(page, limit);
    }

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<UserResponse> streamUsers() {
        return userService.streamUser();
    }
}
