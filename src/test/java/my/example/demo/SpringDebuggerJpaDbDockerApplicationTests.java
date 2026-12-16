package my.example.demo;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

// Docker Compose support is skipped in tests by default; enable it so the context has a database.
@SpringBootTest(properties = "spring.docker.compose.skip.in-tests=false")
class SpringDebuggerJpaDbDockerApplicationTests {

    @Test
    void contextLoads() {
    }

}
