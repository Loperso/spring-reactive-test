package com.loperso.reactive.ws.users.service;

import reactor.core.publisher.Mono;

import javax.security.auth.Subject;

public interface JwtService {

    String generateJwt(String subject);

    Mono<Boolean> validateJwt(String token);

    String extractTokenSubject(String token);
}
