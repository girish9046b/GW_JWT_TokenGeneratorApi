package com.jwt.token.jwt;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import jakarta.servlet.http.HttpServletRequest;


@Component
public class HeaderTokenValidator {
	
	private static final Logger logger = LoggerFactory.getLogger(HeaderTokenValidator.class);

	private JWTUtility jwtUtility;

	private UserDetailsService userDetailsService;

	public HeaderTokenValidator(JWTUtility jwtUtility, UserDetailsService userDetailsService) {
		super();
		this.jwtUtility = jwtUtility;
		this.userDetailsService = userDetailsService;
	}
		
	public static void add() {
		
		
	}
	public boolean doHeaderTokenValidator(Map<String, String> headers,HttpServletRequest httpServletRequest){
		String token = headers.get("X-Custom-Token");//httpServletRequest.getHeader("Authorization");
		String userName = null;
		logger.info("..........token token......... {}", token);
		if (null != token ) {
			try {
			userName = jwtUtility.getUsernameFromToken(token);
			}
			catch(Exception e) {
				throw new UsernameNotFoundException("Invalid token ,pls check");
			}
		}
		logger.info("..........token userName......... {}--{} ",SecurityContextHolder.getContext().getAuthentication(), userName);
		 if (StringUtils.hasText(token) && jwtUtility.validateToken(token)) {
             String username = jwtUtility.getUsernameFromToken(token);
             UserDetails userDetails = userDetailsService.loadUserByUsername(username);
             UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
             
            // authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            // SecurityContextHolder.getContext().setAuthentication(authentication);
             
             return true;
             
		 }
		return false;
	}

}
