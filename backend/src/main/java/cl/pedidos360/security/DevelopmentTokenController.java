package cl.pedidos360.security;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.Objects;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@Profile("local")
public class DevelopmentTokenController {
  private static final Base64.Encoder URL_ENCODER = Base64.getUrlEncoder().withoutPadding();
  private final String secret;
  private final String issuer;
  private final String username;
  private final String password;

  public DevelopmentTokenController(@Value("${app.jwt.secret}") String secret,
      @Value("${app.jwt.issuer}") String issuer,
      @Value("${app.auth.username}") String username,
      @Value("${app.auth.password}") String password) {
    this.secret = secret;
    this.issuer = issuer;
    this.username = username;
    this.password = password;
  }

  @PostMapping("/api/auth/login")
  public TokenResponse token(@RequestBody LoginRequest request) throws Exception {
    if (request == null || !Objects.equals(username, request.username())
        || !Objects.equals(password, request.password())) {
      throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales incorrectas");
    }

    long now = Instant.now().getEpochSecond();
    String header = URL_ENCODER.encodeToString("{\"alg\":\"HS256\",\"typ\":\"JWT\"}".getBytes(StandardCharsets.UTF_8));
    String claims = URL_ENCODER.encodeToString(("{\"iss\":\"" + issuer
        + "\",\"sub\":\"" + username
        + "\",\"iat\":" + now
        + ",\"exp\":" + (now + 3600) + "}").getBytes(StandardCharsets.UTF_8));
    String unsigned = header + "." + claims;
    Mac mac = Mac.getInstance("HmacSHA256");
    mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
    String jwt = unsigned + "." + URL_ENCODER.encodeToString(mac.doFinal(unsigned.getBytes(StandardCharsets.UTF_8)));
    return new TokenResponse(jwt, "Bearer", 3600, username);
  }

  public record LoginRequest(String username, String password) {}
  public record TokenResponse(String access_token, String token_type, long expires_in, String user) {}
}
