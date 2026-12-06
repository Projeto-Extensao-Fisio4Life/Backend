package projeto.fisio4life.fenix.Entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "documento_prontuario")
public class DocumentoProntuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_documento", nullable = false)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "fk_prontuario", nullable = false)
    private Prontuario prontuario;

    @Column(name = "nome_arquivo", nullable = false, length = 120)
    private String nomeArquivo;

    @Column(name = "tipo_documento", nullable = false, length = 45)
    private String tipoDocumento;

    @Column(name = "s3_key", nullable = false, length = 255)
    private String s3Key;

    @Column(name = "url_documento", nullable = false, length = 500)
    private String urlDocumento;

    @Column(name = "data_upload", nullable = false)
    private LocalDateTime dataUpload;

    public DocumentoProntuario() {}
    public Integer getId() { return id; }
    public void setId(Integer valor) { this.id = valor; }
    public Prontuario getProntuario() { return prontuario; }
    public void setProntuario(Prontuario valor) { this.prontuario = valor; }
    public String getNomeArquivo() { return nomeArquivo; }
    public void setNomeArquivo(String valor) { this.nomeArquivo = valor; }
    public String getTipoDocumento() { return tipoDocumento; }
    public void setTipoDocumento(String valor) { this.tipoDocumento = valor; }
    public String getS3Key() { return s3Key; }
    public void setS3Key(String valor) { this.s3Key = valor; }
    public String getUrlDocumento() { return urlDocumento; }
    public void setUrlDocumento(String valor) { this.urlDocumento = valor; }
    public LocalDateTime getDataUpload() { return dataUpload; }
    public void setDataUpload(LocalDateTime valor) { this.dataUpload = valor; }
}
