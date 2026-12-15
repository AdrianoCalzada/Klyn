package com.klyn.identity;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class DevAuthController {
  private final IdentityService identity;
  private final SecurityContextRepository securityContextRepository;
  private final boolean devAuthEnabled;

  public DevAuthController(IdentityService identity, SecurityContextRepository securityContextRepository,
      @Value("${klyn.dev-auth.enabled:true}") boolean devAuthEnabled) {
    this.identity = identity;
    this.securityContextRepository = securityContextRepository;
    this.devAuthEnabled = devAuthEnabled;
  }

  @PostMapping("/dev/login")
  public SessionView devLogin(
      @RequestParam(required = false) String email,
      @RequestParam(required = false) String name,
      HttpServletRequest request) {
    if (!devAuthEnabled) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    User user = identity.ensureDevUser(email, name);
    var auth = new UsernamePasswordAuthenticationToken(user.getId().toString(), "N/A",
        List.of(new SimpleGrantedAuthority("ROLE_USER")));
    SecurityContext context = SecurityContextHolder.createEmptyContext();
    context.setAuthentication(auth);
    SecurityContextHolder.setContext(context);
    HttpSession session = request.getSession(true);
    session.setAttribute("SPRING_SECURITY_CONTEXT", context);
    securityContextRepository.saveContext(context, request, null);
    return sessionView(identity.sessionFor(user.getId()));
  }

  @GetMapping("/me")
  public SessionView me() {
    var auth = SecurityContextHolder.getContext().getAuthentication();
    if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
      throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
    }
    return sessionView(identity.sessionFor(UUID.fromString(auth.getName())));
  }

  private static SessionView sessionView(IdentityService.SessionUser sessionUser) {
    return new SessionView(sessionUser.id().toString(), sessionUser.email(), sessionUser.displayName(),
        sessionUser.householdId().toString());
  }

  public record SessionView(String id, String email, String displayName, String householdId) {}
}
