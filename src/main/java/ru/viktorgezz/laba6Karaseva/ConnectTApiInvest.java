package ru.viktorgezz.laba6Karaseva;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import ru.tinkoff.piapi.core.InvestApi;

@Getter
@Component
public class ConnectTApiInvest {

    private final InvestApi investApi;

    public ConnectTApiInvest(@Value("${token}") String token) {
        this.investApi = InvestApi.create(token);
    }

}
