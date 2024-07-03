package org.codequistify.master.authn.adapter.in.web.converter;

import org.codequistify.master.authn.domain.OAuthCredential.Provider;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
final class OAuthProviderConverter implements Converter<String, Provider> {
    @Override
    public Provider convert(String source) {
        Provider provider = Provider.from(source);
        if (provider == Provider.UNKNOWN) {
            throw new IllegalArgumentException("지원하지 않는 OAuth 제공자입니다.");
        }

        return provider;
    }
}
