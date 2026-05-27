package com.minh.service.security;

import com.minh.constants.CoreMessageCode;
import com.minh.exception.AuthenticationException;
import com.minh.exception.BadRequestException;
import com.minh.model.dto.authentication.PermissionDto;
import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.text.ParseException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Component
public class JwtService {

    @Value("${jwt.issuer}")
    protected String ISSUER;

    @Value("${jwt.signerKey}")
    protected String SIGNER_KEY;

    @Value("${jwt.valid-duration}")
    protected Long VALID_DURATION;

    @Value("${jwt.refreshable-duration}")
    protected Long REFRESHABLE_DURATION;

    public SignedJWT verifyToken(String token, boolean isRefresh) throws JOSEException, ParseException {
        JWSVerifier verifier = new MACVerifier(SIGNER_KEY.getBytes());

        SignedJWT signedJWT = SignedJWT.parse(token);

        Date expiryTime = (isRefresh)
                ? new Date(signedJWT.getJWTClaimsSet().getIssueTime()
                .toInstant().plus(REFRESHABLE_DURATION, ChronoUnit.SECONDS).toEpochMilli())
                : signedJWT.getJWTClaimsSet().getExpirationTime();

        boolean verified = signedJWT.verify(verifier);

        if (!(verified && expiryTime.after(new Date())))
            throw new AuthenticationException(CoreMessageCode.SERVICE_ACCESS_DENIED);

        return signedJWT;
    }

    public String generateToken(Long userId, String username, List<PermissionDto> permissionDtos) throws JOSEException, ParseException {
        JWSHeader jwsHeader = new JWSHeader(JWSAlgorithm.HS512);

        JWTClaimsSet jwtClaimsSet = new JWTClaimsSet.Builder()
                .subject(username)
                .issuer(ISSUER)
                .issueTime(new Date())
                .expirationTime(new Date(
                        Instant.now().plus(VALID_DURATION, ChronoUnit.SECONDS).toEpochMilli()
                ))
                .jwtID(UUID.randomUUID().toString())
                .claim("scope", permissionDtos.stream().map(PermissionDto::getCode).collect(Collectors.joining(",")))
                .claim("username", username)
                .claim("userId", userId)
                .build();

        Payload payload = new Payload(jwtClaimsSet.toJSONObject());

        JWSObject jwsObject = new JWSObject(jwsHeader, payload);

        try {
            jwsObject.sign(new MACSigner(SIGNER_KEY.getBytes()));
            return jwsObject.serialize();
        } catch (JOSEException e) {
            log.error("Cannot create token: {}", String.valueOf(e));
            throw new BadRequestException(CoreMessageCode.JWT_GENERATE_FAIL);
        }
    }

    public String refreshToken(String accessToken, Long userId, String username, List<PermissionDto> permissionDtos) throws ParseException, JOSEException {
        verifyToken(accessToken, true);
        return generateToken(userId, username, permissionDtos);
    }

    private JWTClaimsSet extractClaims(String token, boolean isRefresh) {
        try {
            //Delete Bearer prefix
            token = token.substring("Bearer ".length());
            SignedJWT signedJWT = verifyToken(token, isRefresh);
            return signedJWT.getJWTClaimsSet();
        } catch (JOSEException | ParseException e) {
            log.error("Invalid JWT token", e);
            throw new AuthenticationException(CoreMessageCode.SERVICE_ACCESS_DENIED);
        }
    }

    public String extractUsername(String token) {
        return extractClaims(token, false).getSubject();
    }

    public Long extractUserId(String token) {
        Object userId = extractClaims(token, false).getClaim("userId");
        return userId != null ? Long.valueOf(userId.toString()) : null;
    }

    public List<String> extractPermissions(String token) {
        Object scope = extractClaims(token, false).getClaim("scope");
        if (scope == null) return List.of();

        return Arrays.stream(scope.toString().split(","))
                .map(String::trim)
                .collect(Collectors.toList());
    }

}
