package org.codequistify.master.vw.application.access;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.codequistify.master.global.exception.ErrorCode;
import org.codequistify.master.global.exception.domain.BusinessException;
import org.codequistify.master.vw.application.instance.InstanceAccessReadiness;
import org.codequistify.master.vw.application.port.in.GetOpendVirtualWorkspaceUrlUseCase;
import org.codequistify.master.vw.application.port.out.VirtualWorkspaceInstanceRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GetOpendVirtualWorkspaceUrl implements GetOpendVirtualWorkspaceUrlUseCase {
    private final VirtualWorkspaceInstanceRepository instances;
    private final InstanceAccessReadiness accessReadiness;

    @Override
    @Transactional(readOnly = true)
    public VirtualWorkspaceUrlResult execute(UUID ownerId, long stageId) {
        return instances
                .findCurrentInstance(ownerId, stageId)
                .filter(accessReadiness::isReady)
                .map(instance -> VirtualWorkspaceUrlResult.forStage(stageId))
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.VIRTUAL_WORKSPACE_NOT_CONNECTABLE,
                        HttpStatus.NOT_FOUND,
                        "작업공간의 접속 준비가 완료되면 다시 요청할 수 있습니다."));
    }
}
