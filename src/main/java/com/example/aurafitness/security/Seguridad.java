package com.example.aurafitness.security;

import java.util.Base64;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.server.resource.authentication.*;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
public class Seguridad {
    @Bean BCryptPasswordEncoder encoder() { return new BCryptPasswordEncoder(); }

    @Bean UserDetailsService usuarios(JdbcTemplate db) {
        return correo -> db.query("select * from cuenta where correo=?", (rs,i) ->
            User.withUsername(rs.getString("correo")).password(rs.getString("clave"))
                .roles(rs.getString("rol")).disabled(rs.getBoolean("suspendida")).build(), correo).stream().findFirst()
                .orElseThrow(() -> new UsernameNotFoundException("Cuenta desconocida"));
    }

    @Bean SecretKey llave(@Value("${JWT_SECRET}") String secreto) {
        byte[] bytes = Base64.getDecoder().decode(secreto);
        if (bytes.length < 32) throw new IllegalArgumentException("JWT_SECRET requiere al menos 32 bytes");
        return new SecretKeySpec(bytes,"HmacSHA256");
    }
    @Bean JwtDecoder decoder(SecretKey llave,JdbcTemplate db) {
        var decoder = NimbusJwtDecoder.withSecretKey(llave).build();
        decoder.setJwtValidator(new org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator<>(
            JwtValidators.createDefaultWithIssuer("aura-fitness"), jwt ->
                Boolean.TRUE.equals(db.queryForObject("select exists(select 1 from cuenta where correo=? and not suspendida)",Boolean.class,jwt.getSubject()))
                ? org.springframework.security.oauth2.core.OAuth2TokenValidatorResult.success()
                : org.springframework.security.oauth2.core.OAuth2TokenValidatorResult.failure(new org.springframework.security.oauth2.core.OAuth2Error("invalid_token"))));
        return decoder;
    }
    @Bean @Order(1) SecurityFilterChain api(HttpSecurity http) throws Exception {
        var roles = new JwtGrantedAuthoritiesConverter();
        roles.setAuthoritiesClaimName("roles");
        roles.setAuthorityPrefix("ROLE_");
        var converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(roles);
        return http.securityMatcher("/api/**").csrf(c -> c.disable())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(a -> a.requestMatchers("/api/yo").authenticated().anyRequest().hasRole("ADMIN"))
            .oauth2ResourceServer(o -> o.jwt(j -> j.jwtAuthenticationConverter(converter))).build();
    }
    @Bean SecurityFilterChain web(HttpSecurity http, UserDetailsService usuarios) throws Exception {
        return http.addFilterBefore(new org.springframework.web.filter.OncePerRequestFilter(){
            @Override protected void doFilterInternal(jakarta.servlet.http.HttpServletRequest req,
                    jakarta.servlet.http.HttpServletResponse res,jakarta.servlet.FilterChain chain)
                    throws java.io.IOException,jakarta.servlet.ServletException {
                var auth=org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
                if(auth!=null && auth.getPrincipal() instanceof UserDetails && !usuarios.loadUserByUsername(auth.getName()).isEnabled()){
                    new org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler().logout(req,res,auth);
                    res.sendRedirect(req.getContextPath()+"/login?error");return;
                }
                chain.doFilter(req,res);
            }
        },org.springframework.security.web.access.intercept.AuthorizationFilter.class).authorizeHttpRequests(a -> a.requestMatchers("/admin","/admin/**").hasRole("ADMIN")
            .requestMatchers("/contacto","/contacto/**","/cuenta","/cuenta/**").authenticated()
            .anyRequest().permitAll())
            .formLogin(f -> f.loginPage("/login").permitAll().defaultSuccessUrl("/cuenta",true))
            .logout(l -> l.logoutSuccessUrl("/")).build();
    }
}
