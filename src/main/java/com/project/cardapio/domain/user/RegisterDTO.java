package com.project.cardapio.domain.user;

public record RegisterDTO(String login, String password, UserRole role) {
}
