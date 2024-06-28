package org.codequistify.master.vw.adapter.out.kubernetes;

import static org.assertj.core.api.Assertions.assertThat;
import static org.codequistify.master.shared.fixture.InstanceFixture.DEFAULT_INSTANCE_ID;

import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@DisplayName("Kubernetes 인스턴스 리소스 식별")
class KubernetesWorkspaceLabelsTest {
    @ParameterizedTest(name = "{0}={1} 라벨을 인스턴스 리소스로 식별하는지 여부는 {2}입니다")
    @CsvSource({"tier, instance, true", "tire, term, false", "tier, backend, false"})
    void 인스턴스_분류_라벨이_있는_리소스를_식별합니다(String key, String value, boolean expected) {
        Map<String, String> labels = Map.of("app", "pol", key, value, "vw-instance-id", DEFAULT_INSTANCE_ID.value());

        boolean workspace = KubernetesWorkspaceLabels.isWorkspace(labels);

        assertThat(workspace).isEqualTo(expected);
    }
}
