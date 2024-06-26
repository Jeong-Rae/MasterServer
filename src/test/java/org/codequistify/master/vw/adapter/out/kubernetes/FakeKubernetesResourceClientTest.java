package org.codequistify.master.vw.adapter.out.kubernetes;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.codequistify.master.domain.stage.domain.StageImageType;
import org.codequistify.master.global.exception.ErrorCode;
import org.codequistify.master.global.exception.domain.BusinessException;
import org.codequistify.master.shared.fixture.PlayerFixture;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

@DisplayName("로컬 터미널 생성")
class FakeKubernetesResourceClientTest {
    @Test
    void 터미널_생성을_요청하면_로컬에서_생성할_수_없다는_오류를_반환합니다() {
        FakeKubernetesResourceClient client = new FakeKubernetesResourceClient();
        StageImageType stageImage = StageImageType.S1001;
        String playerUid = PlayerFixture.DEFAULT_UID;

        assertThatThrownBy(() -> client.createService(stageImage, playerUid))
                .isInstanceOfSatisfying(BusinessException.class, failure -> {
                    assertThat(failure.getErrorCode()).isEqualTo(ErrorCode.PSHELL_UNAVAILABLE_LOCALLY);
                    assertThat(failure.getHttpStatus()).isEqualTo(HttpStatus.NOT_IMPLEMENTED);
                });
    }
}
