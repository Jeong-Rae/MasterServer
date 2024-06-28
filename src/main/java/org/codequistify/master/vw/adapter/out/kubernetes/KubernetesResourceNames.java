package org.codequistify.master.vw.adapter.out.kubernetes;

import org.codequistify.master.vw.domain.InstanceId;

record KubernetesResourceNames(String pod, String service) {
    private static final String POD_NAME_FORMAT = "pod-%s";
    private static final String SERVICE_NAME_FORMAT = "svc-%s";

    private static final int MAX_POD_NAME_LENGTH = 253;
    private static final int MAX_SERVICE_NAME_LENGTH = 63;

    KubernetesResourceNames {
        if (pod.length() > MAX_POD_NAME_LENGTH) {
            throw new IllegalArgumentException("Pod 이름은 %d자 이하여야 합니다.".formatted(MAX_POD_NAME_LENGTH));
        }
        if (service.length() > MAX_SERVICE_NAME_LENGTH) {
            throw new IllegalArgumentException("Service 이름은 %d자 이하여야 합니다.".formatted(MAX_SERVICE_NAME_LENGTH));
        }

        if (!pod.equals(pod.toLowerCase())) {
            throw new IllegalArgumentException("Pod 이름은 소문자여야 합니다.");
        }
        if (!service.equals(service.toLowerCase())) {
            throw new IllegalArgumentException("Service 이름은 소문자여야 합니다.");
        }
    }

    static KubernetesResourceNames forInstance(InstanceId instanceId) {
        return new KubernetesResourceNames(
                POD_NAME_FORMAT.formatted(instanceId.value()), SERVICE_NAME_FORMAT.formatted(instanceId.value()));
    }
}
