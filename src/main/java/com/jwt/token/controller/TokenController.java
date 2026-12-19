package com.jwt.token.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.ReactiveAuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jwt.token.jwt.JWTUtility;
import com.jwt.token.jwt.JwtRequest;
import com.jwt.token.jwt.JwtResponse;
import com.jwt.token.jwt.RegisterRequest;
import com.jwt.token.log.LogMDCSetter;
import com.jwt.token.model.UserService;

import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@RestController
@Slf4j
@RequestMapping("/api/student")
public class TokenController {


	private UserService userService;
	private JWTUtility jWTUtility;
	private JwtResponse jwtResponse;
    private ReactiveAuthenticationManager reactiveAuthenticationManager;
	private LogMDCSetter logMDCSetter;
	
	public TokenController(JWTUtility jWTUtility,UserService userService,  JwtResponse jwtResponse,ReactiveAuthenticationManager reactiveAuthenticationManager,LogMDCSetter logMDCSetter) {
		this.jWTUtility = jWTUtility;
		this.userService = userService;
		this.jwtResponse = jwtResponse;
		this.reactiveAuthenticationManager = reactiveAuthenticationManager;
		this.logMDCSetter = logMDCSetter;
	}

	@PostMapping(value = "/register", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Object> postUser(@RequestHeader Map<String, String> headers,@RequestBody RegisterRequest registerRequest) {
		try {
			logMDCSetter.setLogMDC(headers);
			log.info(".........user.getPassword()............ {}", registerRequest.getUsername());
			userService.registerUser(registerRequest);
			return new ResponseEntity<>(registerRequest, HttpStatus.CREATED);
		} catch (Exception e) {
			e.printStackTrace();
			return new ResponseEntity<>(e.getMessage(), HttpStatus.CONFLICT);
		}
	}

	@PostMapping(value = "/token", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<JwtResponse>> getToken(@RequestHeader Map<String, String> headers,
                                                      @RequestBody JwtRequest jwtRequest) {
		logMDCSetter.setLogMDC(headers);
        if (jwtRequest.getUsername() == null || jwtRequest.getPassword() == null) {
        	log.info(".....11....jwtRequest.getUsername()........... {}", jwtRequest.getUsername());
            JwtResponse resp = new JwtResponse();
            resp.setJwtToken("");
            resp.setMessage("UserName or Password is Empty");
            return Mono.just(ResponseEntity.badRequest().body(resp));
        }
        log.info(".......22..jwtRequest.getUsername()........... {}", jwtRequest.getUsername());
        UsernamePasswordAuthenticationToken token =
                new UsernamePasswordAuthenticationToken(jwtRequest.getUsername(), jwtRequest.getPassword());

        return reactiveAuthenticationManager.authenticate(token)
                .map(auth -> {
                	log.info(".......22..auth........... {}", auth);
                	String token1 =jWTUtility.generateToken(auth);
                	log.info(".......22..token1........... {}", token1);
                    JwtResponse resp = new JwtResponse();
                    resp.setJwtToken(token1); // jwtUtility expects Authentication principal
                    resp.setMessage("");
                    
                    return ResponseEntity.ok(resp);
                })
                .onErrorResume(ex -> {
                    JwtResponse resp = new JwtResponse();
                    resp.setJwtToken("");
                    resp.setMessage("UserName or Password is Invalid");
                    return Mono.just(ResponseEntity.status(409).body(resp));
                });
    }

}
