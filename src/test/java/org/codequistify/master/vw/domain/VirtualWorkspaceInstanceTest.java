package org.codequistify.master.vw.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.codequistify.master.shared.fixture.DefaultFixture.BASE_INSTANT;
import static org.codequistify.master.shared.fixture.InstanceFixture.DEFAULT_INSTANCE_ID;
import static org.codequistify.master.vw.domain.VirtualWorkspaceInstance.CreationStart;

import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("VW 인스턴스 생명주기")
class VirtualWorkspaceInstanceTest {
    private static final Instant CREATION_STARTED_AT = BASE_INSTANT;
    private static final Instant PROVISIONED_AT = CREATION_STARTED_AT.plusSeconds(10);
    private static final Instant REMOVAL_STARTED_AT = PROVISIONED_AT.plusSeconds(10);
    private static final Instant CONFIRMED_AT = REMOVAL_STARTED_AT.plusSeconds(10);

    @Test
    void 생성을_시작하면_생성_중인_인스턴스와_생성_요청_이벤트를_반환합니다() {
        CreationStart creationStart =
                VirtualWorkspaceInstance.beginCreation(DEFAULT_INSTANCE_ID, 1L, 2L, CREATION_STARTED_AT);

        VirtualWorkspaceInstance instance = creationStart.instance();
        InstanceEvent event = creationStart.event();
        assertThat(instance.id()).isEqualTo(DEFAULT_INSTANCE_ID);
        assertThat(instance.ownerId()).isEqualTo(1L);
        assertThat(instance.stageId()).isEqualTo(2L);
        assertThat(instance.status()).isEqualTo(InstanceStatus.CREATING);
        assertThat(instance.updatedAt()).isEqualTo(CREATION_STARTED_AT);
        assertThat(instance.provisionedAt()).isEmpty();
        assertThat(instance.removedAt()).isEmpty();
        assertThat(instance.hasEnded()).isFalse();
        assertThat(event)
                .isEqualTo(new InstanceEvent(
                        DEFAULT_INSTANCE_ID, InstanceEvent.Type.CREATION_REQUESTED, CREATION_STARTED_AT));
    }

    @Nested
    class 생성_중인_인스턴스 {
        private VirtualWorkspaceInstance instance;

        @BeforeEach
        void setUp() {
            instance = 생성_중인_인스턴스();
        }

        @Test
        void 준비를_완료하면_활성화하고_준비_완료_이벤트를_반환합니다() {
            InstanceEvent event = instance.confirmReady(PROVISIONED_AT);

            assertThat(instance.status()).isEqualTo(InstanceStatus.ACTIVE);
            assertThat(instance.provisionedAt()).contains(PROVISIONED_AT);
            assertThat(instance.updatedAt()).isEqualTo(PROVISIONED_AT);
            assertThat(instance.hasEnded()).isFalse();
            assertThat(event)
                    .isEqualTo(new InstanceEvent(DEFAULT_INSTANCE_ID, InstanceEvent.Type.PROVISIONED, PROVISIONED_AT));
        }

        @Test
        void 남은_리소스가_없이_생성_실패를_확정하면_예약을_해제합니다() {
            instance.confirmCreationFailure(CONFIRMED_AT);

            assertThat(instance.status()).isEqualTo(InstanceStatus.CREATION_FAILED);
            assertThat(instance.updatedAt()).isEqualTo(CONFIRMED_AT);
            assertThat(instance.provisionedAt()).isEmpty();
            assertThat(instance.removedAt()).isEmpty();
            assertThat(instance.hasEnded()).isTrue();
        }

        @Test
        void 부분_생성_정리를_시작하면_준비_완료_시각_없이_예약을_유지합니다() {
            InstanceEvent event = instance.beginRemoval(REMOVAL_STARTED_AT);

            assertThat(instance.status()).isEqualTo(InstanceStatus.REMOVING);
            assertThat(instance.updatedAt()).isEqualTo(REMOVAL_STARTED_AT);
            assertThat(instance.provisionedAt()).isEmpty();
            assertThat(instance.hasEnded()).isFalse();
            assertThat(event)
                    .isEqualTo(new InstanceEvent(
                            DEFAULT_INSTANCE_ID, InstanceEvent.Type.REMOVAL_REQUESTED, REMOVAL_STARTED_AT));
        }
    }

    @Nested
    class 활성_인스턴스 {
        private VirtualWorkspaceInstance instance;

        @BeforeEach
        void setUp() {
            instance = 생성된_인스턴스();
        }

        @Test
        void 제거를_시작하면_제거_요청_이벤트를_반환하고_예약을_유지합니다() {
            InstanceEvent event = instance.beginRemoval(REMOVAL_STARTED_AT);

            assertThat(instance.status()).isEqualTo(InstanceStatus.REMOVING);
            assertThat(instance.updatedAt()).isEqualTo(REMOVAL_STARTED_AT);
            assertThat(instance.provisionedAt()).contains(PROVISIONED_AT);
            assertThat(instance.removedAt()).isEmpty();
            assertThat(instance.hasEnded()).isFalse();
            assertThat(event)
                    .isEqualTo(new InstanceEvent(
                            DEFAULT_INSTANCE_ID, InstanceEvent.Type.REMOVAL_REQUESTED, REMOVAL_STARTED_AT));
        }

        @Test
        void 이미_완료한_준비를_다시_확정하면_거부합니다() {
            assertThatThrownBy(() -> instance.confirmReady(CONFIRMED_AT)).isInstanceOf(IllegalStateException.class);

            assertThat(instance.updatedAt()).isEqualTo(PROVISIONED_AT);
        }
    }

    @Nested
    class 준비_완료_후_제거_중인_인스턴스 {
        private VirtualWorkspaceInstance instance;

        @BeforeEach
        void setUp() {
            instance = 준비_완료_후_제거_중인_인스턴스();
        }

        @Test
        void 제거를_확정하면_제거_시각을_기록하고_예약을_해제합니다() {
            instance.confirmRemoval(CONFIRMED_AT);

            assertThat(instance.status()).isEqualTo(InstanceStatus.REMOVED);
            assertThat(instance.provisionedAt()).contains(PROVISIONED_AT);
            assertThat(instance.removedAt()).contains(CONFIRMED_AT);
            assertThat(instance.updatedAt()).isEqualTo(CONFIRMED_AT);
            assertThat(instance.hasEnded()).isTrue();
        }

        @Test
        void 이미_시작한_제거를_다시_시작하면_거부합니다() {
            assertThatThrownBy(() -> instance.beginRemoval(CONFIRMED_AT)).isInstanceOf(IllegalStateException.class);

            assertThat(instance.updatedAt()).isEqualTo(REMOVAL_STARTED_AT);
        }

        @Test
        void 생성_실패로_종료하려고_하면_거부합니다() {
            assertThatThrownBy(() -> instance.confirmCreationFailure(CONFIRMED_AT))
                    .isInstanceOf(IllegalStateException.class);

            assertThat(instance.hasEnded()).isFalse();
        }
    }

    @Nested
    class 부분_생성을_정리_중인_인스턴스 {
        private VirtualWorkspaceInstance instance;

        @BeforeEach
        void setUp() {
            instance = 부분_생성을_정리_중인_인스턴스();
        }

        @Test
        void 정리를_확인하고_생성_실패를_확정하면_예약을_해제합니다() {
            instance.confirmCreationFailure(CONFIRMED_AT);

            assertThat(instance.status()).isEqualTo(InstanceStatus.CREATION_FAILED);
            assertThat(instance.updatedAt()).isEqualTo(CONFIRMED_AT);
            assertThat(instance.provisionedAt()).isEmpty();
            assertThat(instance.removedAt()).isEmpty();
            assertThat(instance.hasEnded()).isTrue();
        }

        @Test
        void 제거를_확정하려고_하면_거부합니다() {
            assertThatThrownBy(() -> instance.confirmRemoval(CONFIRMED_AT)).isInstanceOf(IllegalStateException.class);

            assertThat(instance.hasEnded()).isFalse();
        }

        @Test
        void 뒤늦게_준비를_확정하려고_하면_거부합니다() {
            assertThatThrownBy(() -> instance.confirmReady(CONFIRMED_AT)).isInstanceOf(IllegalStateException.class);

            assertThat(instance.status()).isEqualTo(InstanceStatus.REMOVING);
            assertThat(instance.provisionedAt()).isEmpty();
        }
    }

    @Test
    void 이미_확정한_제거를_다시_확정하면_거부합니다() {
        VirtualWorkspaceInstance instance = 제거된_인스턴스();

        assertThatThrownBy(() -> instance.confirmRemoval(CONFIRMED_AT.plusSeconds(10)))
                .isInstanceOf(IllegalStateException.class);

        assertThat(instance.removedAt()).contains(CONFIRMED_AT);
    }

    @Test
    void 기존_UUID로_인스턴스를_복원하면_ID를_그대로_보존합니다() {
        String legacyId = "123e4567-e89b-12d3-a456-426614174000";
        InstanceId instanceId = new InstanceId(legacyId);

        VirtualWorkspaceInstance instance = VirtualWorkspaceInstance.restore(
                instanceId, 1L, 2L, InstanceStatus.ACTIVE, PROVISIONED_AT, PROVISIONED_AT, null);

        String restoredId = instance.id().value();
        assertThat(restoredId).isEqualTo(legacyId);
    }

    @Test
    void 제거_확정_시각이_없는_제거_완료_상태는_복원할_수_없습니다() {
        assertThatThrownBy(() -> VirtualWorkspaceInstance.restore(
                        DEFAULT_INSTANCE_ID, 1L, 2L, InstanceStatus.REMOVED, CONFIRMED_AT, PROVISIONED_AT, null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    private static VirtualWorkspaceInstance 생성_중인_인스턴스() {
        return restoreInstance(InstanceStatus.CREATING, CREATION_STARTED_AT, null, null);
    }

    private static VirtualWorkspaceInstance 생성된_인스턴스() {
        return restoreInstance(InstanceStatus.ACTIVE, PROVISIONED_AT, PROVISIONED_AT, null);
    }

    private static VirtualWorkspaceInstance 준비_완료_후_제거_중인_인스턴스() {
        return restoreInstance(InstanceStatus.REMOVING, REMOVAL_STARTED_AT, PROVISIONED_AT, null);
    }

    private static VirtualWorkspaceInstance 부분_생성을_정리_중인_인스턴스() {
        return restoreInstance(InstanceStatus.REMOVING, REMOVAL_STARTED_AT, null, null);
    }

    private static VirtualWorkspaceInstance 제거된_인스턴스() {
        return restoreInstance(InstanceStatus.REMOVED, CONFIRMED_AT, PROVISIONED_AT, CONFIRMED_AT);
    }

    private static VirtualWorkspaceInstance restoreInstance(
            InstanceStatus status, Instant updatedAt, Instant provisionedAt, Instant removedAt) {
        return VirtualWorkspaceInstance.restore(
                DEFAULT_INSTANCE_ID, 1L, 2L, status, updatedAt, provisionedAt, removedAt);
    }
}
