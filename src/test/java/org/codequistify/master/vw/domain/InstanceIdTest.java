package org.codequistify.master.vw.domain;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

@DisplayName("VW 인스턴스 ID")
class InstanceIdTest {
    @ParameterizedTest(name = "값이 [{0}]이면 거부합니다")
    @NullAndEmptySource
    @ValueSource(strings = {" "})
    void 값이_없으면_ID를_만들_수_없습니다(String value) {
        assertThatThrownBy(() -> new InstanceId(value)).isInstanceOf(IllegalArgumentException.class);
    }
}
