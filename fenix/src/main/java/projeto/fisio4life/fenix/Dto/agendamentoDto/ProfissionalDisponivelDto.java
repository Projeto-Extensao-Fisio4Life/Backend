package projeto.fisio4life.fenix.Dto.agendamentoDto;

public class ProfissionalDisponivelDto {

    private Integer idFisioterapeuta;
    private String nome;

    public ProfissionalDisponivelDto() {}

    public ProfissionalDisponivelDto(Integer idFisioterapeuta, String nome) {
        this.idFisioterapeuta = idFisioterapeuta;
        this.nome = nome;
    }

    public Integer getIdFisioterapeuta() { return idFisioterapeuta; }
    public void setIdFisioterapeuta(Integer idFisioterapeuta) { this.idFisioterapeuta = idFisioterapeuta; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
}
