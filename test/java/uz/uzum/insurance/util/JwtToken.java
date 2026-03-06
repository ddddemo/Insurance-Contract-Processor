package uz.uzum.insurance.util;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JOSEObjectType;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.JWSSigner;
import com.nimbusds.jose.crypto.Ed25519Signer;
import com.nimbusds.jose.jwk.Curve;
import com.nimbusds.jose.jwk.KeyUse;
import com.nimbusds.jose.util.Base64URL;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import lombok.experimental.UtilityClass;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.nimbusds.jose.jwk.OctetKeyPair;
import org.apache.commons.text.RandomStringGenerator;

@UtilityClass
public class JwtToken {

    public static String createJwtToken(
            boolean isOTPChallengePassed,
            boolean isPasswordChallengePassed,
            Date issuedAt,
            Date expiresAt)
            throws JOSEException, NoSuchAlgorithmException {
        OctetKeyPair jwk = generateJWKs(RandomStringGenerator.builder().get().generate(20));
        JWSSigner signer = new Ed25519Signer(jwk);
        Map<String, Long> events = new HashMap<>();

        if (isOTPChallengePassed) {
            events.put("otp_passed", OffsetDateTime.now().minusHours(1).toEpochSecond());
        }

        if (isPasswordChallengePassed) {
            events.put("password_passed", OffsetDateTime.now().minusHours(1).toEpochSecond());
        }

        JWTClaimsSet claimsSet = new JWTClaimsSet.Builder()
                .issuer("Uzum ID")
                .issueTime(issuedAt)
                .subject("e940f6c3-d111-43be-b07e-8d905fe4488a")
                .audience(List.of("uzum_apps", "market/android"))
                .claim("customer_id", "e940f6c3-d111-43be-b07e-8d905fe4488a")
                .claim("events", events)
                .expirationTime(expiresAt)
                .build();

        JWSHeader header = new JWSHeader.Builder(JWSAlgorithm.EdDSA)
                .keyID(jwk.getKeyID())
                .type(JOSEObjectType.JWT)
                .jwk(jwk.toPublicJWK())
                .build();

        SignedJWT signedJWT = new SignedJWT(header, claimsSet);

        signedJWT.sign(signer);

        return signedJWT.serialize();
    }

    private static OctetKeyPair generateJWKs(String kid) throws NoSuchAlgorithmException {
        KeyPairGenerator keyGen = KeyPairGenerator.getInstance("Ed25519");
        KeyPair keyPair = keyGen.generateKeyPair();

        PublicKey publicKey = keyPair.getPublic();
        PrivateKey privateKey = keyPair.getPrivate();

        byte[] rawPublic = Arrays.copyOfRange(
                publicKey.getEncoded(), publicKey.getEncoded().length - 32, publicKey.getEncoded().length);
        byte[] rawPrivate = Arrays.copyOfRange(
                privateKey.getEncoded(), privateKey.getEncoded().length - 32, privateKey.getEncoded().length);

        Base64URL x = Base64URL.encode(rawPublic);
        Base64URL d = Base64URL.encode(rawPrivate);

        return new OctetKeyPair.Builder(Curve.Ed25519, x)
                .d(d)
                .keyUse(KeyUse.SIGNATURE)
                .algorithm(JWSAlgorithm.EdDSA)
                .expirationTime(Date.from(OffsetDateTime.now().plusMonths(1).toInstant()))
                .keyID(kid)
                .build();
    }
}
