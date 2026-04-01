package cn.js.ccit.hospital.config;

import cn.js.ccit.hospital.domain.entity.Role;
import cn.js.ccit.hospital.domain.enums.RoleCode;
import cn.js.ccit.hospital.mapper.RoleMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final RoleMapper roleMapper;

    @Override
    public void run(String... args) {
        Arrays.stream(RoleCode.values()).forEach(code -> {
            Role role = roleMapper.findByCode(code.name());
            if (role == null) {
                Role newRole = new Role();
                newRole.setCode(code.name());
                newRole.setName(code.name());
                newRole.setDescription("系统预置角色 " + code.name());
                roleMapper.insert(newRole);
                log.info("初始化角色: {}", code.name());
            }
        });
    }
}
