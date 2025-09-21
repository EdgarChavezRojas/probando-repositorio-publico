package org.example.apprrhh.auth.application.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest( @NotBlank @Email @JsonAlias({"username","userEmail"}) String email,
                            @NotBlank String password) {
}
