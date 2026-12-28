package com.garsolutions.localai;

import com.garsolutions.localai.config.PostgresTestConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest
@Import(PostgresTestConfiguration.class)
class LocalAiApplicationTest {

    @Test
    void contextLoads() {
    }

}
