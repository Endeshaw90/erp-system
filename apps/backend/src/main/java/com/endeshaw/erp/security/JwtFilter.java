package com.endeshaw.erp.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class JwtFilter extends OncePerRequestFilter {


    @Value("${jwt.secret}")
    private String secretKey;


    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {


        String path = request.getServletPath();


        // Skip login endpoint
        if (path.startsWith("/auth") || path.startsWith("/actuator")) {
            filterChain.doFilter(request, response);
            return;
        }


        String authHeader = request.getHeader("Authorization");


        if (authHeader != null && authHeader.startsWith("Bearer ")) {


            String jwt = authHeader.substring(7);


            try {

                Claims claims = Jwts.parserBuilder()
                        .setSigningKey(
                                Keys.hmacShaKeyFor(
                                        secretKey.getBytes(StandardCharsets.UTF_8)
                                )
                        )
                        .build()
                        .parseClaimsJws(jwt)
                        .getBody();


                String username = claims.getSubject();

                List<String> roles =
                        claims.get("roles", List.class);



                if (username != null && roles != null) {


                    List<SimpleGrantedAuthority> authorities =
                            roles.stream()
                                    .map(role ->
                                            new SimpleGrantedAuthority("ROLE_" + role)
                                    )
                                    .collect(Collectors.toList());



                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(
                                    username,
                                    null,
                                    authorities
                            );


                    SecurityContextHolder
                            .getContext()
                            .setAuthentication(authentication);



                    System.out.println("========== JWT SUCCESS ==========");
                    System.out.println("USER: " + username);
                    System.out.println("ROLES: " + roles);
                    System.out.println("AUTHORITIES: " + authorities);
                    System.out.println("================================");

                }


            } catch (Exception e) {


                System.out.println("========== JWT FAILED ==========");
                System.out.println(e.getMessage());
                System.out.println("===============================");


                SecurityContextHolder.clearContext();
            }

        } else {

            System.out.println("No JWT token found for: " + path);

        }


        filterChain.doFilter(request, response);
    }
}
