package com.rbd.advancedsecurity.init;

import com.rbd.advancedsecurity.entities.RoleEntity;
import com.rbd.advancedsecurity.enumeration.Authority;
import com.rbd.advancedsecurity.repositories.RoleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class RoleSeeder implements CommandLineRunner {
    @Override
    public void run(String... args) throws Exception {

    }

//    private final RoleRepository roleRepository;
//
//    @Override
//    public void run(String... args) {
//        seedRole("ROLE_USER", Authority.USER);
//        seedRole("ROLE_ADMIN", Authority.ADMIN);
//        seedRole("ROLE_SUPER_ADMIN", Authority.SUPER_ADMIN);
//        seedRole("ROLE_MANAGER", Authority.MANAGER);
//    }
//
//    private void seedRole(String name, Authority authority) {
//        if (!roleRepository.existsByName(name)) {
//            RoleEntity role = RoleEntity.builder()
//                    .name(name)
//                    .authorities(authority)
//                    .build();
//            roleRepository.save(role);
//            log.info("✅ Inserted role: {} with authority: {}", name, authority.getValue());
//        } else {
//            log.info("⚠️ Role {} already exists", name);
//        }
//    }
}
