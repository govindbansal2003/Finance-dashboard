package com.zorvyn.assessment.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.*;

import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoleAssignRequest {

    @NotEmpty(message = "At least one role must be specified")
    private Set<String> roles;
}
