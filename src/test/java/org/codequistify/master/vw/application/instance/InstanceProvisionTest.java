package org.codequistify.master.vw.application.instance;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.codequistify.master.shared.fixture.InstanceFixture.DEFAULT_INSTANCE_ID;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.util.Optional;
import org.codequistify.master.global.exception.ErrorCode;
import org.codequistify.master.global.exception.domain.BusinessException;
import org.codequistify.master.vw.application.port.out.VirtualWorkspaceInstanceRepository;
import org.codequistify.master.vw.application.port.out.VirtualWorkspaceProvisioner;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("인스턴스 등록")
class InstanceProvisionTest {
    @Nested
    class 등록이_충돌하면 {
        private final long ownerId = 1L;
        private final long stageId = 2L;
        private final String idempotencyKey = "create-instance";
        private VirtualWorkspaceInstanceRepository instances;
        private InstanceProvision provision;

        @BeforeEach
        void setUp() {
            instances = mock(VirtualWorkspaceInstanceRepository.class);
            given(instances.findRegistrationByIdempotencyKey(ownerId, stageId, idempotencyKey, null))
                    .willReturn(Optional.empty());
            given(instances.tryAdd(any(), eq(idempotencyKey), isNull())).willReturn(false);
            provision =
                    new InstanceProvision(mock(VirtualWorkspaceProvisioner.class), instances, () -> DEFAULT_INSTANCE_ID);
        }

        @Test
        void 생성_실패_오류_코드를_반환합니다() {
            assertThatThrownBy(() -> provision.register(ownerId, stageId, idempotencyKey, null))
                    .isInstanceOfSatisfying(BusinessException.class,
                            failure -> assertThat(failure.getErrorCode()).isEqualTo(ErrorCode.SHELL_CREATE_FAILED));
        }

        @Test
        void 기존_등록을_다시_조회하지_않습니다() {
            assertThatThrownBy(() -> provision.register(ownerId, stageId, idempotencyKey, null))
                    .isInstanceOf(BusinessException.class);

            verify(instances).findRegistrationByIdempotencyKey(ownerId, stageId, idempotencyKey, null);
        }
    }
}
