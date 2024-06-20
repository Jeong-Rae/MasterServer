package org.codequistify.master.domain.lab.factory;

import io.fabric8.kubernetes.api.model.Service;
import org.codequistify.master.domain.stage.domain.StageImageType;

public interface ServiceFactory {
    Service create(StageImageType stageImage, int port, String uid);
}
