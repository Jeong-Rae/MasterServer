package org.codequistify.master.vw.application.terminal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import java.util.Optional;
import org.codequistify.master.global.exception.ErrorCode;
import org.codequistify.master.global.exception.domain.BusinessException;
import org.codequistify.master.vw.application.port.out.StageImageCodeLookup;
import org.codequistify.master.vw.application.port.out.TerminalCreationLock;
import org.codequistify.master.vw.application.port.out.VirtualWorkspaceProvisioner;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import org.springframework.http.HttpStatus;

@DisplayName("터미널 생성")
class CreateTerminalTest {
    private final Long playerId = 7L;
    private final Long stageId = 11L;
    private final String playerUid = "Player+A/B";

    private TerminalCreationLock creationLock;
    private StageImageCodeLookup stageLookup;
    private VirtualWorkspaceProvisioner provisioner;
    private TerminalCreationLock.Lease lease;
    private CreateTerminal createTerminal;

    @BeforeEach
    void setUp() {
        creationLock = mock(TerminalCreationLock.class);
        stageLookup = mock(StageImageCodeLookup.class);
        provisioner = mock(VirtualWorkspaceProvisioner.class);
        lease = mock(TerminalCreationLock.Lease.class);
        createTerminal = new CreateTerminal(creationLock, stageLookup, provisioner);
    }

    @Test
    void 터미널을_생성하면_리소스를_순서대로_처리하고_접속_정보를_반환합니다() {
        String stageCode = "S1001";
        given(creationLock.tryAcquire(playerId, stageId)).willReturn(Optional.of(lease));
        given(stageLookup.getImageCode(stageId)).willReturn(stageCode);

        TerminalAccess access = createTerminal.execute(playerId, playerUid, stageId);

        InOrder flow = inOrder(creationLock, stageLookup, provisioner, lease);
        flow.verify(creationLock).tryAcquire(playerId, stageId);
        flow.verify(stageLookup).getImageCode(stageId);
        flow.verify(provisioner).deleteExistingResources(playerUid, stageCode);
        flow.verify(provisioner).createResources(playerUid, stageCode);
        flow.verify(provisioner).awaitReadiness(playerUid, stageCode);
        flow.verify(lease).close();
        assertThat(access)
                .isEqualTo(new TerminalAccess(
                        "wss://lab.pol.or.kr?uid=player%2Ba%2Fb&stage=s1001", "?uid=player%2Ba%2Fb&stage=s1001"));
    }

    @Test
    void 생성_중인_터미널에_다시_요청하면_터미널_생성_중_예외를_던집니다() {
        given(creationLock.tryAcquire(playerId, stageId)).willReturn(Optional.empty());

        assertThatThrownBy(() -> createTerminal.execute(playerId, playerUid, stageId))
                .isInstanceOf(TerminalCreationInProgressException.class);
        verifyNoInteractions(stageLookup, provisioner);
    }

    @Test
    void 스테이지가_없으면_스테이지_없음_오류를_반환하고_잠금을_해제합니다() {
        given(creationLock.tryAcquire(playerId, stageId)).willReturn(Optional.of(lease));
        given(stageLookup.getImageCode(stageId))
                .willThrow(new BusinessException(ErrorCode.STAGE_NOT_FOUND, HttpStatus.NOT_FOUND));

        assertThatThrownBy(() -> createTerminal.execute(playerId, playerUid, stageId))
                .isInstanceOfSatisfying(BusinessException.class, failure -> {
                    assertThat(failure.getErrorCode()).isEqualTo(ErrorCode.STAGE_NOT_FOUND);
                    assertThat(failure.getHttpStatus()).isEqualTo(HttpStatus.NOT_FOUND);
                });
        verifyNoInteractions(provisioner);
        verify(lease).close();
    }

    @Test
    void Pod_준비_확인에서_시간이_초과되면_생성_오류를_반환하고_잠금을_해제합니다() {
        String stageCode = "S1001";
        given(creationLock.tryAcquire(playerId, stageId)).willReturn(Optional.of(lease));
        given(stageLookup.getImageCode(stageId)).willReturn(stageCode);
        doThrow(new BusinessException(ErrorCode.PSHELL_CREATE_FAILED, HttpStatus.INTERNAL_SERVER_ERROR))
                .when(provisioner)
                .awaitReadiness(playerUid, stageCode);

        assertThatThrownBy(() -> createTerminal.execute(playerId, playerUid, stageId))
                .isInstanceOfSatisfying(BusinessException.class, failure -> {
                    assertThat(failure.getErrorCode()).isEqualTo(ErrorCode.PSHELL_CREATE_FAILED);
                    assertThat(failure.getHttpStatus()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
                });
        verify(lease).close();
    }
}
