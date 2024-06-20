package org.codequistify.master.global.config;

import io.fabric8.kubernetes.client.KubernetesClient;
import io.fabric8.kubernetes.client.KubernetesClientBuilder;
import org.codequistify.master.domain.lab.client.Fabric8KubernetesResourceClient;
import org.codequistify.master.domain.lab.client.KubernetesResourceClient;
import org.codequistify.master.domain.lab.factory.PodFactory;
import org.codequistify.master.domain.lab.factory.ServiceFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("!local | deploy | production")
public class KubernetesClientConfig {
    @Bean
    public KubernetesClient kubernetesClient() {
        return new KubernetesClientBuilder().build();
    }

    @Bean
    public KubernetesResourceClient kubernetesResourceClient(
            PodFactory podFactory, ServiceFactory serviceFactory, KubernetesClient kubernetesClient) {
        return new Fabric8KubernetesResourceClient(podFactory, serviceFactory, kubernetesClient);
    }
}
