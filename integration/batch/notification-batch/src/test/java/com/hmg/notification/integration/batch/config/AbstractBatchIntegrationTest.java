package com.hmg.notification.integration.batch.config;

import com.hmg.notification.modules.csp.aws.ExternalAwsCredentialProvider;
import com.hmg.notification.modules.csp.aws.ExternalAwsPayerCredential;
import com.hmg.notification.modules.csp.aws.SecretProperties;
import com.hmg.notification.modules.csp.aws.clients.AwsPinpointClientFactory;
import com.hmg.notification.modules.csp.aws.clients.AwsS3ClientFactory;
import com.hmg.notification.modules.csp.aws.clients.AwsSecretsManagerClientFactory;
import com.hmg.notification.modules.csp.aws.clients.AwsSesClientFactory;
import com.hmg.notification.modules.csp.aws.clients.AwsSnsClientFactory;
import lombok.extern.slf4j.Slf4j;
import org.opensearch.client.opensearch.OpenSearchClient;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.testcontainers.DockerClientFactory;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.kafka.KafkaContainer;
import org.testcontainers.utility.DockerImageName;

@Slf4j
@ActiveProfiles("test")
public abstract class AbstractBatchIntegrationTest {

    private static final String MYSQL_IMAGE_NAME = "mysql:8.0.35";
    private static final String REDIS_IMAGE_NAME = "redis:7.4.0-alpine";
    private static final String KAFKA_IMAGE_NAME = "apache/kafka-native:3.8.0";

    static final MySQLContainer<?> notificationMySQLContainer =
            new MySQLContainer<>(DockerImageName.parse(MYSQL_IMAGE_NAME))
                    .withUsername("myUsername")
                    .withPassword("myPassword")
                    .withDatabaseName("notification");

    static final GenericContainer<?> redisContainer =
            new GenericContainer<>(DockerImageName.parse(REDIS_IMAGE_NAME))
                    .withExposedPorts(6379);

    static final KafkaContainer kafkaContainer =
            new KafkaContainer(DockerImageName.parse(KAFKA_IMAGE_NAME));

    @MockitoBean
    protected ExternalAwsCredentialProvider externalAwsCredentialProvider;

    @MockitoBean
    protected ExternalAwsPayerCredential externalAwsPayerCredential;

    @MockitoBean
    protected OpenSearchClient openSearchClient;

    @MockitoBean
    protected AwsSecretsManagerClientFactory awsSecretsManagerClientFactory;

    @MockitoBean
    protected AwsS3ClientFactory awsS3ClientFactory;

    @MockitoBean
    protected AwsSesClientFactory awsSesClientFactory;

    @MockitoBean
    protected AwsSnsClientFactory awsSnsClientFactory;

    @MockitoBean
    protected AwsPinpointClientFactory awsPinpointClientFactory;

    @MockitoBean
    protected SecretProperties secretProperties;

    static {
        if (DockerClientFactory.instance().isDockerAvailable()) {
            notificationMySQLContainer.start();
            redisContainer.start();
            kafkaContainer.start();

            // 전체 테스트 종료 후 컨테이너 명시적 종료 및 삭제
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                kafkaContainer.stop();
                redisContainer.stop();
                notificationMySQLContainer.stop();
            }, "testcontainer-shutdown"));
        }
    }

    @BeforeAll
    static void checkDockerAvailable() {
        Assumptions.assumeTrue(
            DockerClientFactory.instance().isDockerAvailable(),
            "Docker is not available - skipping integration tests");
    }

    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) {
        // regional datasources
        for (String region : new String[]{"apns2", "ec1", "uw2"}) {
            String primaryPrefix = "spring.datasource.regions." + region + ".primary.";
            String replicaPrefix = "spring.datasource.regions." + region + ".replica.";

            registry.add(primaryPrefix + "pool-name", () -> region + "-primary");
            registry.add(primaryPrefix + "driver-class-name", () -> "com.mysql.cj.jdbc.Driver");
            registry.add(primaryPrefix + "jdbc-url", notificationMySQLContainer::getJdbcUrl);
            registry.add(primaryPrefix + "username", notificationMySQLContainer::getUsername);
            registry.add(primaryPrefix + "password", notificationMySQLContainer::getPassword);
            registry.add(primaryPrefix + "minimum-idle", () -> 1);
            registry.add(primaryPrefix + "maximum-pool-size", () -> 2);

            registry.add(replicaPrefix + "pool-name", () -> region + "-replica");
            registry.add(replicaPrefix + "driver-class-name", () -> "com.mysql.cj.jdbc.Driver");
            registry.add(replicaPrefix + "jdbc-url", notificationMySQLContainer::getJdbcUrl);
            registry.add(replicaPrefix + "username", notificationMySQLContainer::getUsername);
            registry.add(replicaPrefix + "password", notificationMySQLContainer::getPassword);
            registry.add(replicaPrefix + "minimum-idle", () -> 1);
            registry.add(replicaPrefix + "maximum-pool-size", () -> 2);
        }

        // admin datasource
        registry.add("spring.datasource.admin.name", () -> "admin");
        registry.add("spring.datasource.admin.driver-class-name", () -> "com.mysql.cj.jdbc.Driver");
        registry.add("spring.datasource.admin.url", notificationMySQLContainer::getJdbcUrl);
        registry.add("spring.datasource.admin.username", notificationMySQLContainer::getUsername);
        registry.add("spring.datasource.admin.password", notificationMySQLContainer::getPassword);

        // Redis
        registry.add("spring.data.redis.host", redisContainer::getHost);
        registry.add("spring.data.redis.port", () -> redisContainer.getMappedPort(6379));

        // Kafka
        registry.add("spring.kafka.bootstrap-servers", kafkaContainer::getBootstrapServers);
    }
}
