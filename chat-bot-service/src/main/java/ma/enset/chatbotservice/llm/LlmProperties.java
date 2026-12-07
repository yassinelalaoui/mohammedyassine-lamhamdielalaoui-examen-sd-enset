package ma.enset.chatbotservice.llm;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Configuration externalisée du fournisseur LLM (aucun secret codé en dur).
 */
@Data
@Component
@ConfigurationProperties(prefix = "ai")
public class LlmProperties {
    private String provider = "openai";
    private String model = "gpt-4o-mini";
    private String apiKey = "";
    private String baseUrl = "https://api.openai.com/v1";
}
