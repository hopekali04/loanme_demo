package com.fintech.loanportal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fintech.loanportal.entity.RoleName;
import com.fintech.loanportal.repository.RoleRepository;
import com.fintech.loanportal.support.IntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;

class ApplicationStartupTest extends IntegrationTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private RoleRepository roles;

    @Test
    void migrationsMatchTheEntitiesAndSeedEveryRole() {
        for (RoleName name : RoleName.values()) {
            assertThat(roles.findByName(name)).isPresent();
        }
    }

    @Test
    void healthCheckIsPublic() throws Exception {
        mvc.perform(get("/actuator/health")).andExpect(status().isOk());
    }

    @Test
    void apiDocsArePublic() throws Exception {
        mvc.perform(get("/v3/api-docs")).andExpect(status().isOk());
    }
}
