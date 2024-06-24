package org.codequistify.master.vw.adapter.out.kubernetes.config;

import org.codequistify.master.vw.adapter.out.kubernetes.FakeKubernetesResourceClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("local & !deploy & !production")
public class LocalKubernetesClientConfig {
    @Bean
    public FakeKubernetesResourceClient fakeKubernetesResourceClient() {
        return new FakeKubernetesResourceClient();
    }
}
