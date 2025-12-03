package com.vinops.security.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
/**
 * UPDATE usuarios
SET password_hash = 'HASH_DEL_ADMIN'
WHERE username = 'admin';

UPDATE usuarios
SET password_hash = 'HASH_DEL_OPERARIO'
WHERE username = 'operario';

 */
@Component
@Profile("dev")
public class PasswordHashGenerator implements CommandLineRunner {

    private final PasswordEncoder passwordEncoder;

    public PasswordHashGenerator(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        String adminRaw = "admin123";
        String operarioRaw = "operario123";

        String adminHash = passwordEncoder.encode(adminRaw);
        String operarioHash = passwordEncoder.encode(operarioRaw);

        System.out.println("========== GENERADOR HASHES ==========");
        System.out.println("admin123    -> " + adminHash);
        System.out.println("operario123 -> " + operarioHash);
        System.out.println("======================================");
    }
}
