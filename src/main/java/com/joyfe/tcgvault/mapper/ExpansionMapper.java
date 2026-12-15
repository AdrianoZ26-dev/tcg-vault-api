package com.joyfe.tcgvault.mapper;

import com.joyfe.tcgvault.dto.ExpansionRequest;
import com.joyfe.tcgvault.dto.ExpansionResponse;
import com.joyfe.tcgvault.model.Expansion;
import org.springframework.stereotype.Component;

@Component
public class ExpansionMapper {

    public Expansion toModel(ExpansionRequest request) {
        return new Expansion(
                request.name(),
                request.code(),
                request.game(),
                request.totalCards(),
                request.releaseDate(),
                request.inPrint(),
                false);
    }

    public ExpansionResponse toResponse(Expansion expansion) {
        return new ExpansionResponse(
                expansion.getId(),
                expansion.getName(),
                expansion.getCode(),
                expansion.getGame(),
                expansion.getTotalCards(),
                expansion.getReleaseDate(),
                expansion.isInPrint());
    }
}
