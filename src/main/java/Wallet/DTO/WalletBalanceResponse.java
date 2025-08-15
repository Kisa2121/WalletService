package Wallet.DTO;

import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WalletBalanceResponse {
    private UUID walletId;
    private BigDecimal balance;
    private Long version;
}