package model;

// Enum gravado no banco como texto ("ATIVO" ou "FINALIZADO") graças ao @Enumerated(EnumType.STRING)
public enum StatusAluguel {
    ATIVO,
    FINALIZADO
}
