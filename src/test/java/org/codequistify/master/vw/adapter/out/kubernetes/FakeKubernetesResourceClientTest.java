package org.codequistify.master.vw.adapter.out.kubernetes;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.codequistify.master.shared.fixture.InstanceFixture.DEFAULT_INSTANCE_ID;

import org.codequistify.master.global.exception.ErrorCode;
import org.codequistify.master.global.exception.domain.BusinessException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("로컬 쿠버네티스 클라이언트")
class FakeKubernetesResourceClientTest {
    @Test
    void Service_생성을_요청하면_지원하지_않는_작업이라는_오류를_반환합니다() {
        FakeKubernetesResourceClient client = new FakeKubernetesResourceClient();

        assertThatThrownBy(() -> client.createService(DEFAULT_INSTANCE_ID))
                .isInstanceOfSatisfying(BusinessException.class,
                        failure -> assertThat(failure.getErrorCode()).isEqualTo(ErrorCode.SHELL_UNAVAILABLE_LOCALLY));
    }
}
