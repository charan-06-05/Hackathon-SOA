package com.swiftdispatch.gateway.route;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.config.YamlPropertiesFactoryBean;
import org.springframework.core.io.ClassPathResource;

import java.util.Properties;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("API Gateway LoadBalancer Eureka Route Verification Tests")
class LoadBalancedRouteConfigurationTest {

    @Test
    @DisplayName("Verify application.yml configures lb:// routing for all microservices")
    void testProductionRoutesUseLoadBalancer() {
        YamlPropertiesFactoryBean yaml = new YamlPropertiesFactoryBean();
        yaml.setResources(new ClassPathResource("application.yml"));
        Properties props = yaml.getObject();

        assertThat(props).isNotNull();

        // 1. Verify AUTH-SERVICE route uses lb:// scheme
        assertThat(props.getProperty("spring.cloud.gateway.routes[0].id")).isEqualTo("auth-service-route");
        assertThat(props.getProperty("spring.cloud.gateway.routes[0].uri")).isEqualTo("lb://AUTH-SERVICE");

        // 2. Verify SHIPMENT-SERVICE route uses lb:// scheme
        assertThat(props.getProperty("spring.cloud.gateway.routes[1].id")).isEqualTo("shipment-service-route");
        assertThat(props.getProperty("spring.cloud.gateway.routes[1].uri")).isEqualTo("lb://SHIPMENT-SERVICE");

        // 3. Verify TRACKING-SERVICE route uses lb:// scheme
        assertThat(props.getProperty("spring.cloud.gateway.routes[2].id")).isEqualTo("tracking-service-route");
        assertThat(props.getProperty("spring.cloud.gateway.routes[2].uri")).isEqualTo("lb://TRACKING-SERVICE");

        // 4. Verify NOTIFICATION-SERVICE route uses lb:// scheme
        assertThat(props.getProperty("spring.cloud.gateway.routes[3].id")).isEqualTo("notification-service-route");
        assertThat(props.getProperty("spring.cloud.gateway.routes[3].uri")).isEqualTo("lb://NOTIFICATION-SERVICE");
    }

    @Test
    @DisplayName("Verify API Gateway has Eureka client enabled and registers with Eureka")
    void testEurekaClientConfiguration() {
        YamlPropertiesFactoryBean yaml = new YamlPropertiesFactoryBean();
        yaml.setResources(new ClassPathResource("application.yml"));
        Properties props = yaml.getObject();

        assertThat(props).isNotNull();
        assertThat(props.getProperty("eureka.client.register-with-eureka")).isEqualTo("true");
        assertThat(props.getProperty("eureka.client.fetch-registry")).isEqualTo("true");
        assertThat(props.getProperty("eureka.instance.instance-id")).isEqualTo("${spring.application.name}:${server.port}");
    }
}
