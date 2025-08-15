package Test.TestClasses;

import Wallet.Entity.Wallet;
import Wallet.Service.WalletService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class WalletIntegrationTest {

    @Autowired
    private WalletService walletService;

    @Test
    void contextLoads() {
        assertNotNull(walletService);
    }

    @Test
    void testWalletBalance() {
        Wallet wallet = Wallet.builder().balance(BigDecimal.valueOf(100)).build();
        wallet = walletService.createWallet(wallet);

        Wallet fetchedWallet = walletService.getWallet(wallet.getId());
        assertNotNull(fetchedWallet);
        assertEquals(0, fetchedWallet.getBalance().compareTo(BigDecimal.valueOf(100)));
    }
}