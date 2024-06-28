package org.codequistify.master.vw.application.port.out;

import org.codequistify.master.vw.domain.InstanceId;

public interface InstanceIdGenerator {
    /** 영문 소문자와 숫자로 구성한 8자리 Nano ID를 반환합니다. */
    InstanceId generate();
}
