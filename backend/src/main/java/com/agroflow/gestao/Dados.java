package com.agroflow.gestao;
import java.math.BigDecimal;
import java.time.LocalDate;
import jakarta.validation.constraints.*;

public class Dados {
    public record Fazenda(
        @NotBlank @Size(max=150) String nome,
        @NotBlank @Size(max=150) String cidade,
        @NotNull @Pattern(regexp="[A-Z]{2}") String estado,
        @NotNull @Positive @Digits(integer=14,fraction=4) BigDecimal areaTotal
    ) {}
    public record Talhao(
        @NotBlank @Size(max=150) String nome,
        @NotNull @Positive @Digits(integer=14,fraction=4) BigDecimal areaHectares,
        @NotBlank @Size(max=150) String tipoSolo,
        @NotNull @Positive Long fazendaId,
        @NotBlank @Size(max=150) String status
    ) {}
    public record Safra(
        @NotBlank @Size(max=150) String cultura,
        @NotBlank @Size(max=150) String temporada,
        @NotNull LocalDate dataPlantio,
        @NotNull LocalDate previsaoColheita,
        LocalDate dataColheita,
        @NotBlank @Size(max=150) String status,
        @NotNull @Positive Long talhaoId
    ) {}
    public record Insumo(
        @NotBlank @Size(max=150) String nome,
        @NotBlank @Size(max=150) String categoria,
        @NotBlank @Size(max=150) String unidadeMedida,
        @NotNull @PositiveOrZero @Digits(integer=14,fraction=4) BigDecimal estoqueMinimo,
        @NotNull @PositiveOrZero @Digits(integer=14,fraction=4) BigDecimal custoUnitario,
        @NotNull @Positive Long fazendaId
    ) {}
    public record Despesa(
        @NotBlank @Size(max=150) String descricao,
        @NotBlank @Size(max=150) String categoria,
        @NotNull @Positive @Digits(integer=14,fraction=4) BigDecimal valor,
        @NotNull LocalDate data,
        @NotNull @Positive Long safraId
    ) {}
    public record Colheita(
        @NotNull @Positive Long safraId,
        @NotNull @Positive @Digits(integer=14,fraction=4) BigDecimal quantidadeProduzida,
        @NotNull @Positive @Digits(integer=14,fraction=4) BigDecimal areaColhida,
        @NotNull LocalDate dataColheita
    ) {}
    public record Movimento(@NotNull @Positive Long insumoId, @NotNull @Positive @Digits(integer=14,fraction=4) BigDecimal quantidade, @Size(max=150) String observacao) {}
}
