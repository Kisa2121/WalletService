package Test.TestClasses;

import Wallet.Controllers.WalletController;
import Wallet.DTO.WalletBalanceResponse;
import Wallet.DTO.WalletOperationRequest;
import Wallet.Entity.OperationType;
import Wallet.Entity.Wallet;
import Wallet.Service.WalletService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@AutoConfigureMockMvc
class WalletControllerTest {

    @Autowired
    private WalletController walletController;

    @MockBean
    private WalletService walletService;

    private Wallet wallet;

    @BeforeEach
    void setUp() {
        wallet = Wallet.builder()
                .id(UUID.randomUUID())
                .balance(BigDecimal.valueOf(3000))
                .version(3L)
                .build();
    }

    @Test
    void testCreateWallet() {
        when(walletService.createWallet(any(Wallet.class))).thenReturn(wallet);

        ResponseEntity<Wallet> response = walletController.createWallet(wallet);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(wallet.getId(), response.getBody().getId());
        assertEquals(wallet.getBalance(), response.getBody().getBalance());
    }

    @Test
    void testOperate() {
        WalletOperationRequest request = new WalletOperationRequest();
        request.setWalletId(wallet.getId());
        request.setAmount(BigDecimal.valueOf(1000));
        request.setOperationType(OperationType.DEPOSIT);

        Wallet updatedWallet = Wallet.builder()
                .id(wallet.getId())
                .balance(wallet.getBalance().add(request.getAmount()))
                .version(wallet.getVersion() + 1)
                .build();

        when(walletService.performOperation(any(WalletOperationRequest.class)))
                .thenReturn(WalletBalanceResponse.builder()
                        .walletId(updatedWallet.getId())
                        .balance(updatedWallet.getBalance())
                        .version(updatedWallet.getVersion())
                        .build());

        WalletBalanceResponse response = walletController.operate(request);

        assertEquals(updatedWallet.getId(), response.getWalletId());
        assertEquals(updatedWallet.getBalance(), response.getBalance());
        assertEquals(updatedWallet.getVersion(), response.getVersion());
    }

    @Test
    void testGetBalance() {
        when(walletService.getWallet(wallet.getId())).thenReturn(wallet);

        WalletBalanceResponse response = walletController.getBalance(wallet.getId());

        assertEquals(wallet.getId(), response.getWalletId());
        assertEquals(wallet.getBalance(), response.getBalance());
        assertEquals(wallet.getVersion(), response.getVersion());
    }
}
