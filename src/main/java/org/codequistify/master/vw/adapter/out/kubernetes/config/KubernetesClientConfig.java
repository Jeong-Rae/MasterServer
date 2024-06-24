package org.codequistify.master.vw.adapter.out.kubernetes.config;

import io.fabric8.kubernetes.client.KubernetesClient;
import io.fabric8.kubernetes.client.KubernetesClientBuilder;
import org.codequistify.master.vw.adapter.out.kubernetes.Fabric8KubernetesResourceClient;
import org.codequistify.master.vw.adapter.out.kubernetes.KubernetesPodFactory;
import org.codequistify.master.vw.adapter.out.kubernetes.KubernetesResourceClient;
import org.codequistify.master.vw.adapter.out.kubernetes.KubernetesServiceFactory;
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
            KubernetesPodFactory podFactory,
            KubernetesServiceFactory serviceFactory,
            KubernetesClient kubernetesClient) {
        return new Fabric8KubernetesResourceClient(podFactory, serviceFactory, kubernetesClient);
    }
}
