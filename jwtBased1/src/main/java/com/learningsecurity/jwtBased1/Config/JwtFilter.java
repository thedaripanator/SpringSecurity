package com.learningsecurity.jwtBased1.Config;

import com.learningsecurity.jwtBased1.Service.CustomUserDetailsService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private CustomUserDetailsService service;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        String token = null;
        String username = null;

        if (authHeader != null &&
                authHeader.startsWith("Bearer ")) {

            token = authHeader.substring(7);
            username = jwtUtil.extractUsername(token);
        }

        if (username != null &&
                SecurityContextHolder.getContext()
                        .getAuthentication() == null) {

            UserDetails userDetails =
                    service.loadUserByUsername(username);

            if (jwtUtil.validateToken(
                    token,
                    userDetails.getUsername())) {

                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,
                                userDetails.getAuthorities()
                        );

                authToken.setDetails(
                        new WebAuthenticationDetailsSource()
                                .buildDetails(request)
                );

                SecurityContextHolder.getContext()
                        .setAuthentication(authToken);
            }
        }

        filterChain.doFilter(request, response);
    }
}

/*
============================================================
JWT FILTER NOTES (Attach as Comment in Same File)
============================================================

Purpose:
--------
This JwtFilter is used to authenticate every incoming HTTP request
using JWT token authentication in Spring Security.

It runs once for each request because it extends:

    OncePerRequestFilter

This ensures one request = one filter execution.

------------------------------------------------------------
WORKING FLOW
------------------------------------------------------------

Client sends request:

    GET /home
    Authorization: Bearer <jwt_token>

This filter intercepts request before controller execution.

------------------------------------------------------------
STEP 1 : Read Authorization Header
------------------------------------------------------------

String authHeader = request.getHeader("Authorization");

Reads token header from incoming request.

Example:

    Bearer eyJhbGciOiJIUz...

------------------------------------------------------------
STEP 2 : Check Header Format
------------------------------------------------------------

if(authHeader != null && authHeader.startsWith("Bearer "))

Ensures:
1. Header exists
2. Starts with "Bearer "

------------------------------------------------------------
STEP 3 : Extract JWT Token
------------------------------------------------------------

token = authHeader.substring(7);

Removes "Bearer " prefix.

Example:

    Bearer abc123

becomes:

    abc123

------------------------------------------------------------
STEP 4 : Extract Username
------------------------------------------------------------

username = jwtUtil.extractUsername(token);

Reads username from JWT payload.

Example payload:

{
   "sub": "khaki"
}

Username becomes:

    khaki

------------------------------------------------------------
STEP 5 : Check Existing Authentication
------------------------------------------------------------

SecurityContextHolder.getContext().getAuthentication() == null

If user is already authenticated,
no need to authenticate again.

------------------------------------------------------------
STEP 6 : Load User From Database
------------------------------------------------------------

UserDetails userDetails =
        service.loadUserByUsername(username);

Loads real user details from DB.

Contains:
- username
- password
- roles
- authorities

------------------------------------------------------------
STEP 7 : Validate Token
------------------------------------------------------------

jwtUtil.validateToken(token, userDetails.getUsername())

Checks:
1. Username matches
2. Token signature valid
3. Token not expired

------------------------------------------------------------
STEP 8 : Create Authentication Object
------------------------------------------------------------

UsernamePasswordAuthenticationToken authToken =
    new UsernamePasswordAuthenticationToken(
        userDetails,
        null,
        userDetails.getAuthorities()
    );

Creates authenticated user object for Spring Security.

------------------------------------------------------------
STEP 9 : Store Authentication
------------------------------------------------------------

SecurityContextHolder.getContext()
        .setAuthentication(authToken);

Now Spring Security knows:

Current User = Logged In

------------------------------------------------------------
STEP 10 : Continue Request
------------------------------------------------------------

filterChain.doFilter(request, response);

Passes request to next filter/controller.

Without this line request stops.

------------------------------------------------------------
FINAL RESULT
------------------------------------------------------------

If token valid:

    User becomes authenticated
    Protected APIs can be accessed

If token invalid:

    User remains unauthenticated
    Protected APIs return 401 / 403

------------------------------------------------------------
SHORT SUMMARY
------------------------------------------------------------

This filter converts:

    Authorization: Bearer <token>

into:

    Authenticated Spring Security User

for every request.

============================================================
*/