package com.loperso.reactive.ws.users.controller;


import com.loperso.reactive.ws.users.dto.AuthenticationRequest;
import com.loperso.reactive.ws.users.service.AuthenticationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.Map;

@RestController
public class AuthenticationController {

    @Autowired
    AuthenticationService authenticationService;

    @PostMapping("/login")
    public Mono<ResponseEntity<Map<String, String>>> login(@RequestBody Mono<AuthenticationRequest> request) {
        return request.flatMap(authRequest  -> authenticationService.authenticate(authRequest.getEmail(), authRequest.getPassword()))
                .map(response -> ResponseEntity
                        .ok()
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + response.get("token"))
                        .header("userId", response.get("userId"))
                        .body(response));

                //Si se quieren capturar exceptiones para retornar status code personalizados
                /*
                .onErrorReturn(BadCredentialsException.class, ResponseEntity.status(HttpStatus.UNAUTHORIZED).build())
                .onErrorReturn(Exception.class, ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build());
                 */
    }
}
