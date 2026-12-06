package projeto.fisio4life.fenix.Dto.exercicioDto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class ExercicioResponseDto {

    private Integer id;

    private String categoria;

    private String nome;

    public ExercicioResponseDto() {}

    public Integer getId() { return id; }
    public void setId(Integer valor) { this.id = valor; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String valor) { this.categoria = valor; }

    public String getNome() { return nome; }
    public void setNome(String valor) { this.nome = valor; }

}
