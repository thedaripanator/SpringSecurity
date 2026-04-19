package com.learningsecurity.jwtBased1.Config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.function.Function;

@Component
public class JwtUtil {

    private static final String SECRET_KEY =
            "mysecretkeymysecretkeymysecretkey123456";

    // Generate signing key
    private Key getSignKey() {
        byte[] keyBytes = SECRET_KEY.getBytes();
        return Keys.hmacShaKeyFor(keyBytes);
    }

    // Generate Token
    public String generateToken(String username) {

        return Jwts.builder()
                .setSubject(username)
                .setIssuedAt(new Date())
                .setExpiration(
                        new Date(System.currentTimeMillis() + 1000 * 60 * 60)
                )
                .signWith(getSignKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    // Extract Username
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    // Extract Claim
    public <T> T extractClaim(String token,
                              Function<Claims, T> resolver) {

        final Claims claims = extractAllClaims(token);
        return resolver.apply(claims);
    }

    // Extract All Claims
    private Claims extractAllClaims(String token) {

        return Jwts.parserBuilder()
                .setSigningKey(getSignKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    // Check Expiry
    private boolean isTokenExpired(String token) {
        return extractClaim(token, Claims::getExpiration)
                .before(new Date());
    }

    // Validate Token
    public boolean validateToken(String token,
                                 String username) {

        final String extractedUsername =
                extractUsername(token);

        return extractedUsername.equals(username)
                && !isTokenExpired(token);
    }
}

/*
============================================================
JWT UTIL NOTES (Attach as Comment in Same File)
============================================================

Purpose:
--------
JwtUtil class is responsible for handling all JWT operations.

Main responsibilities:
1. Generate JWT token after login
2. Extract username from token
3. Read claims from token
4. Validate token
5. Check token expiry
6. Verify token signature

This is the utility class used by JwtFilter and Auth Controller.

============================================================
WHAT IS JWT?
============================================================

JWT = JSON Web Token

Used for stateless authentication.

Structure:

    header.payload.signature

Example:

    eyJhbGciOiJIUzI1NiJ9.
    eyJzdWIiOiJraGFraSJ9.
    xxxxxxxx

------------------------------------------------------------
HEADER:
Contains algorithm used.

{
   "alg":"HS256",
   "typ":"JWT"
}

------------------------------------------------------------
PAYLOAD:
Contains user data / claims.

{
   "sub":"khaki",
   "iat": issue time,
   "exp": expiry time
}

------------------------------------------------------------
SIGNATURE:
Created using secret key.

Used to detect tampering.

============================================================
CLASS LEVEL
============================================================

@Component

Spring automatically creates object of JwtUtil.

Can be injected using:

@Autowired
private JwtUtil jwtUtil;

============================================================
SECRET KEY
============================================================

private static final String SECRET_KEY =
        "mysecretkeymysecretkeymysecretkey123456";

Used to sign and verify token.

Very important:
---------------
If secret key leaks,
anyone can create valid tokens.

In real projects:
Store in application.properties or environment variable.

============================================================
METHOD : getSignKey()
============================================================

private Key getSignKey()

Converts secret string into cryptographic key.

Used for:

1. Signing token while generating
2. Verifying token while reading

------------------------------------------------------------
Internally:
------------------------------------------------------------

byte[] keyBytes = SECRET_KEY.getBytes();

Converts string to bytes.

return Keys.hmacShaKeyFor(keyBytes);

Creates HMAC SHA key for HS256 algorithm.

============================================================
METHOD : generateToken(String username)
============================================================

Called after successful login.

Example:

generateToken("khaki")

Creates JWT token.

------------------------------------------------------------
Inside:
------------------------------------------------------------

Jwts.builder()

Starts token creation.

------------------------------------------------------------

.setSubject(username)

Stores username as subject.

Equivalent payload:

"sub":"khaki"

------------------------------------------------------------

.setIssuedAt(new Date())

Stores token creation time.

"iat"

------------------------------------------------------------

.setExpiration(
   new Date(System.currentTimeMillis() + 1000*60*60)
)

Sets expiry = current time + 1 hour

1000 ms = 1 second
60 sec = 1 minute
60 min = 1 hour

------------------------------------------------------------

.signWith(getSignKey(), SignatureAlgorithm.HS256)

Signs token using:

Algorithm = HS256

If token modified later,
signature check fails.

------------------------------------------------------------

.compact()

Converts token into final string.

Returns:

eyJhbGc...xxxxx

============================================================
METHOD : extractUsername(String token)
============================================================

Reads username from token.

return extractClaim(token, Claims::getSubject);

It extracts:

"sub"

Example:

Token contains:

{
   "sub":"khaki"
}

Returns:

khaki

============================================================
METHOD : extractClaim(...)
============================================================

Generic method used to read any claim.

public <T> T extractClaim(
      String token,
      Function<Claims,T> resolver
)

This makes reusable code.

Examples:

Username:

extractClaim(token, Claims::getSubject)

Expiry:

extractClaim(token, Claims::getExpiration)

============================================================
METHOD : extractAllClaims(token)
============================================================

Reads complete payload from token.

Jwts.parserBuilder()
    .setSigningKey(getSignKey())
    .build()
    .parseClaimsJws(token)
    .getBody();

------------------------------------------------------------
What happens:
------------------------------------------------------------

1. Verifies signature using secret key
2. Ensures token not tampered
3. Decodes payload
4. Returns claims

Claims object contains:

sub
iat
exp

============================================================
METHOD : isTokenExpired(token)
============================================================

Checks whether token expired.

extractClaim(token, Claims::getExpiration)
    .before(new Date());

Meaning:

If expiry time < current time

Then token expired = true

============================================================
METHOD : validateToken(token, username)
============================================================

Used by JwtFilter.

Checks:

1. Token username matches requested user
2. Token not expired

------------------------------------------------------------

final String extractedUsername =
        extractUsername(token);

return extractedUsername.equals(username)
        && !isTokenExpired(token);

------------------------------------------------------------
Returns true only if:

Correct user + token active

============================================================
REAL FLOW
============================================================

LOGIN REQUEST:

username = khaki
password = 1234

If valid:

jwtUtil.generateToken("khaki")

Returns token.

------------------------------------------------------------

NEXT REQUEST:

GET /profile
Authorization: Bearer <token>

JwtFilter calls:

1. extractUsername(token)
2. validateToken(token, username)

If true:

User authenticated.

============================================================
SHORT SUMMARY
============================================================

JwtUtil is the engine of JWT system.

It handles:

Generate token
Read token
Check expiry
Verify token
Validate token

============================================================
IMPORTANT REAL WORLD IMPROVEMENTS
============================================================

1. Move secret key to env file
2. Add roles in claims
3. Use stronger secret key
4. Add refresh token
5. Handle exceptions for expired token
6. Use configurable expiry time

============================================================
*/