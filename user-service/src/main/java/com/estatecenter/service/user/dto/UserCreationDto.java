package com.estatecenter.service.user.dto;

import java.time.LocalDate;

public record UserCreationDto(String login, char[] password, LocalDate birthDate) {
}
