package Client;

import io.quarkus.redis.client.RedisClient;
import io.vertx.redis.client.Response;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.jboss.logging.Logger;

import com.fasterxml.jackson.databind.ObjectMapper;


@ApplicationScoped
public class DollarService {

    private static final Logger LOG = Logger.getLogger(DollarService.class);
    private static final String CACHE_KEY = "USD_BRL_RATE";
    private static final int CACHE_TTL_SECONDS = 300; // 5 minutos

    @Inject
    @RestClient
    DollarClient  dollarClient;

    @Inject
    RedisClient redisClient;

    @Inject
    ObjectMapper objectMapper;

    public double getUsdBrlRate() {
        try {
            // 🔹 Verifica se o valor está no cache
            Response cached = redisClient.get(CACHE_KEY);
            if (cached != null) {
                LOG.info("🟢 Valor do dólar obtido do cache Redis.");
                return Double.parseDouble(cached.toString());
            }

            // 🔹 Busca da API externa
            String json = dollarClient.getUsdBrlRate();
            DTODollarResponse response = objectMapper.readValue(json, DTODollarResponse.class);

            double usdRate = Double.parseDouble(response.getUsdBrl().getBid());

            // 🔹 Armazena no cache Redis
            redisClient.setex(CACHE_KEY, String.valueOf(CACHE_TTL_SECONDS), String.valueOf(usdRate));
            LOG.info("🔵 Valor do dólar armazenado no cache Redis: " + usdRate);


            return usdRate;
        } catch (Exception e) {
            LOG.error("Erro ao buscar cotação do dólar", e);
            throw new RuntimeException("Erro ao obter cotação do dólar.");
        }
    }
}
