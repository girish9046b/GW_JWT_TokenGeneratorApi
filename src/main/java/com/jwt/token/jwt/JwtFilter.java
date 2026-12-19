package com.jwt.token.jwt;

//import org.slf4j.log;
//import org.slf4j.logFactory;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;

import com.jwt.token.log.LogMDCSetter;

import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@Component
@Order(2)
public class JwtFilter implements WebFilter {

	
	private JWTUtility jwtUtility;

	private UserDetailsService userDetailsService;
	
	private LogMDCSetter logMDCSetter;
	
	public JwtFilter(JWTUtility jwtUtility, UserDetailsService userDetailsService,LogMDCSetter logMDCSetter) {
	super();
	this.jwtUtility = jwtUtility;
	this.userDetailsService = userDetailsService;
	this.logMDCSetter = logMDCSetter;
}

//	    @Override
//	    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
//	        try {
//	        	logMDCSetter.setLogMDC(request.getHeaders());
//	            String jwt = getJwtFromRequest(request);
//	            if (StringUtils.hasText(jwt) && jWTUtility.validateToken(jwt)) {
//	                String username = jWTUtility.getUsernameFromToken(jwt);
//	                UserDetails userDetails = userDetailsService.loadUserByUsername(username);
//	                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
//	                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
//	                SecurityContextHolder.getContext().setAuthentication(authentication);
//	            }
//	        } catch (Exception ex) {
//	            logger.error("Could not set user authentication in security context", ex);
//	        }
//	        filterChain.doFilter(request, response);
//	    }
//
//	    private String getJwtFromRequest(HttpServletRequest request) {
//	        String bearerToken = request.getHeader("X-Custom-Token");
//	       // if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
//	        //    return bearerToken.substring(7);
//	       // }
//	        return bearerToken;
//	    }
	    
	    
//	//private static final log log = logFactory.getlog(JwtFilter.class);
//
//	private JWTUtility jwtUtility;
//
//	private UserDetailsService userDetailsService;
//	
//	private LogMDCSetter logMDCSetter;
//
//
//
//	public JwtFilter(JWTUtility jwtUtility, UserDetailsService userDetailsService,LogMDCSetter logMDCSetter) {
//		super();
//		this.jwtUtility = jwtUtility;
//		this.userDetailsService = userDetailsService;
//		this.logMDCSetter = logMDCSetter;
//	}
//
//
	@Override
	public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
		 // Logic before request goes to controller (similar to doFilterInternal)
//        String authorization = exchange.getRequest().getHeaders().getFirst("Authorization");
		String token = exchange.getRequest().getHeaders().getFirst("X-Custom-Token");
		logMDCSetter.setLogMDC(exchange.getRequest().getHeaders());
        log.info(".......11...token userName......... {}--{}--{} ",exchange,exchange.getRequest(),exchange.getRequest().getHeaders());
        

		log.info(".......22...token userName...ReactiveSecurityContextHolder...... {} ",ReactiveSecurityContextHolder.getContext().map(SecurityContext::getAuthentication));
		log.info(".......22...token userName...token...... {} ",token);
		
		 if (StringUtils.hasText(token) && jwtUtility.validateToken(token)) {
             String username = jwtUtility.getUsernameFromToken(token);
             UserDetails userDetails = userDetailsService.loadUserByUsername(username);
             UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
             
            // authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            // SecurityContextHolder.getContext().setAuthentication(authentication);
             
             return chain.filter(exchange)
	                    .contextWrite(ReactiveSecurityContextHolder.withAuthentication(authentication));
             
		 }
		

		
		
		
        // Proceed with filter chain
//filterChain.doFilter((HttpServletRequest) exchange.getRequest(), (HttpServletRequest) exchange.getResponse());
        return chain.filter(exchange);
	}
	

	
	
//	 @Override
//	    public Mono<Void> filter1(ServerWebExchange exchange, WebFilterChain chain) {
//	        // Logic before request goes to controller (similar to doFilterInternal)
//	        String authorization = exchange.getRequest().getHeaders().getFirst("X-Custom-Token");
//	        String token = null;
//			String userName = null;
//
//			if (null != authorization && authorization.startsWith("Bearer ")) {
//				token = authorization.substring(7);
//				try {
//				userName = jwtUtility.getUsernameFromToken(token);
//				}
//				catch(Exception e) {
//					throw new UsernameNotFoundException("Invalid token ,pls check");
//				}
//			}
//			log.info("..........token userName......... {}", userName);
//			if (null != userName && SecurityContextHolder.getContext().getAuthentication() == null) {
//				User user = userService.getUserByName(userName);
//				log.info("..........token userName......... {} , {} ", user.getUserName(), user.getPassword());
//
//				if (jwtUtility.isValidateToken(token, user)) {
//					log.info(".........isValidateToken......... {} , {} ", user.getUserName(), user.getPassword());
//					UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken = new UsernamePasswordAuthenticationToken(
//							user, null,null);
//
//					usernamePasswordAuthenticationToken
//							.setDetails(new WebAuthenticationDetailsSource().buildDetails(httpServletRequest));
//
//					SecurityContextHolder.getContext().setAuthentication(usernamePasswordAuthenticationToken);
//				}
//
//			}
//	        // Proceed with filter chain
//	        return chain.filter(exchange);
//	    }
//	 
//	 
//	@Override
//	protected void doFilterInternal(HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse,
//			FilterChain filterChain) throws ServletException, IOException {
//		String authorization = httpServletRequest.getHeader("X-Custom-Token");
//		String token = null;
//		String userName = null;
//
//		if (null != authorization && authorization.startsWith("Bearer ")) {
//			token = authorization.substring(7);
//			try {
//			userName = jwtUtility.getUsernameFromToken(token);
//			}
//			catch(Exception e) {
//				throw new UsernameNotFoundException("Invalid token ,pls check");
//			}
//		}
//		log.info("..........token userName......... {}", userName);
//		if (null != userName && SecurityContextHolder.getContext().getAuthentication() == null) {
//			User user = userService.getUserByName(userName);
//			log.info("..........token userName......... {} , {} ", user.getUserName(), user.getPassword());
//
//			if (jwtUtility.isValidateToken(token, user)) {
//				log.info(".........isValidateToken......... {} , {} ", user.getUserName(), user.getPassword());
//				UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken = new UsernamePasswordAuthenticationToken(
//						user, null,null);
//
//				usernamePasswordAuthenticationToken
//						.setDetails(new WebAuthenticationDetailsSource().buildDetails(httpServletRequest));
//
//				SecurityContextHolder.getContext().setAuthentication(usernamePasswordAuthenticationToken);
//			}
//
//		}
//		filterChain.doFilter(httpServletRequest, httpServletResponse);
//	}


}
