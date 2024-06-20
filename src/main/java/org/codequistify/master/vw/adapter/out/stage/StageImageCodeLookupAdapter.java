package org.codequistify.master.vw.adapter.out.stage;

import lombok.RequiredArgsConstructor;
import org.codequistify.master.domain.stage.domain.Stage;
import org.codequistify.master.domain.stage.service.StageSearchService;
import org.codequistify.master.vw.application.port.out.StageImageCodeLookup;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class StageImageCodeLookupAdapter implements StageImageCodeLookup {
    private final StageSearchService stageSearchService;

    @Override
    public String getImageCode(Long stageId) {
        Stage stage = stageSearchService.getStageById(stageId);
        return stage.imageCode();
    }
}
