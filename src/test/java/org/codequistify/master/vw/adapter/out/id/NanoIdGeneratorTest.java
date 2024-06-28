package org.codequistify.master.vw.adapter.out.id;

import static org.assertj.core.api.Assertions.assertThat;

import org.codequistify.master.vw.application.port.out.InstanceIdGenerator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("VW 인스턴스 ID 생성")
class NanoIdGeneratorTest {
    @Test
    void 생성한_ID는_영문_소문자와_숫자로_구성된_8자리입니다() {
        InstanceIdGenerator generator = new NanoIdGenerator();

        String instanceId = generator.generate().value();

        assertThat(instanceId).matches("[a-z0-9]{8}");
    }
}
