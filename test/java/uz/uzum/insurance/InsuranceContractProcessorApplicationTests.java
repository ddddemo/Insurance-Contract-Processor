package uz.uzum.insurance;

import com.nimbusds.jose.JOSEException;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import uz.uzum.insurance.util.JwtToken;

import java.security.NoSuchAlgorithmException;
import java.time.OffsetDateTime;
import java.util.Date;

@SpringBootTest
class InsuranceContractProcessorApplicationTests {

    @Test
    void contextLoads() throws NoSuchAlgorithmException, JOSEException {
        Date issuedAt = Date.from(OffsetDateTime.now().minusMonths(1).toInstant());
        Date expiresAt = Date.from(OffsetDateTime.now().plusMonths(1).toInstant());
        JwtToken.createJwtToken(true, true, issuedAt, expiresAt);
    }

}
