package Client;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class DTODollarResponse {

    @JsonProperty("USDBRL")
    private DTODollar usdBrl;

    @Data
    public static class DTODollar {
        private String code;
        private String codein;
        private String name;
        private String high;
        private String low;
        private String varBid;
        private String pctChange;
        private String bid;
        private String ask;
        private String timestamp;
        private String create_date;
    }
}
