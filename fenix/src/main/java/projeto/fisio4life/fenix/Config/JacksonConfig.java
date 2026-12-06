package projeto.fisio4life.fenix.Config;

import java.time.format.DateTimeFormatter;
import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.ext.javatime.ser.LocalDateTimeSerializer;
import tools.jackson.databind.ext.javatime.ser.LocalTimeSerializer;
import tools.jackson.databind.module.SimpleModule;

/**
 * Padroniza a serialização temporal da API sempre com segundos.
 * A desserialização continua usando o formato ISO padrão, aceitando
 * tanto "HH:mm" quanto "HH:mm:ss" na entrada.
 */
@Configuration
public class JacksonConfig {

    private static final DateTimeFormatter TIME_FORMATTER =
            DateTimeFormatter.ofPattern("HH:mm:ss");

    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    @Bean
    public JsonMapperBuilderCustomizer temporalSecondsCustomizer() {
        return builder -> {
            SimpleModule module = new SimpleModule("Fisio4LifeTemporalSeconds");
            module.addSerializer(new LocalTimeSerializer(TIME_FORMATTER));
            module.addSerializer(new LocalDateTimeSerializer(DATE_TIME_FORMATTER));
            builder.addModule(module);
        };
    }
}
