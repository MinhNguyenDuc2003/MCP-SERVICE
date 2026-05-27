package com.minh.admin.dto;

import com.minh.enumeration.MessageReaction;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReactionRequestDto {

    @NotNull
    private MessageReaction reaction;
}
