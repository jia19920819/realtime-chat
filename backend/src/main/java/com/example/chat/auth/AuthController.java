package com.example.chat.auth;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.Map;

@RestController @RequestMapping("/api/auth")
public class AuthController {
  private final UserRepository users;
  private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
  private final SecretKey key;
  private final long expiryHours;
  public AuthController(UserRepository users, @Value("${app.jwt.secret}") String secret, @Value("${app.jwt.expiration-hours}") long expiryHours) {
    this.users=users; this.key=Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8)); this.expiryHours=expiryHours;
  }
  public record RegisterRequest(@NotBlank @Size(min=3,max=40) String username, @NotBlank @Email String email, @NotBlank @Size(min=8,max=72) String password, @NotBlank @Size(min=1,max=60) String displayName) {}
  public record LoginRequest(@NotBlank String username, @NotBlank String password) {}
  @PostMapping("/register") public Map<String,Object> register(@Valid @RequestBody RegisterRequest r) {
    if(users.existsByUsername(r.username()) || users.existsByEmail(r.email())) throw new ResponseStatusException(HttpStatus.CONFLICT,"用户名或邮箱已注册");
    AppUser u=new AppUser(); u.username=r.username(); u.email=r.email(); u.displayName=r.displayName(); u.passwordHash=encoder.encode(r.password()); users.save(u); return token(u);
  }
  @PostMapping("/login") public Map<String,Object> login(@Valid @RequestBody LoginRequest r) {
    AppUser u=users.findByUsername(r.username()).filter(x->encoder.matches(r.password(),x.passwordHash)).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED,"用户名或密码错误"));
    if(!"ACTIVE".equals(u.status)) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"账号已停用"); return token(u);
  }
  private Map<String,Object> token(AppUser u) {
    Instant now=Instant.now(); String jwt=Jwts.builder().subject(u.username).claim("uid",u.id).claim("role",u.role).issuedAt(Date.from(now)).expiration(Date.from(now.plusSeconds(expiryHours*3600))).signWith(key).compact();
    return Map.of("token",jwt,"user",Map.of("id",u.id,"username",u.username,"displayName",u.displayName,"email",u.email,"role",u.role));
  }
}
