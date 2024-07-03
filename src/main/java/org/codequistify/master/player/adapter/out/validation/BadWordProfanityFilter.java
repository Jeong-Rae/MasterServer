package org.codequistify.master.player.adapter.out.validation;

import com.vane.badwordfiltering.BadWordFiltering;
import lombok.RequiredArgsConstructor;
import org.codequistify.master.player.domain.ProfanityFilter;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
public class BadWordProfanityFilter implements ProfanityFilter {
    private final BadWordFiltering badWordFiltering;

    @Override
    public boolean containsProfanity(String name) {
        return badWordFiltering.check(name);
    }
}
