package Wallet.Service;


import Wallet.DTO.WalletBalanceResponse;
import Wallet.DTO.WalletOperationRequest;
import Wallet.Entity.Operation;
import Wallet.Entity.Wallet;
import Wallet.Entity.OperationType;
import Wallet.Exception.NotEnoughFundsException;
import Wallet.Exception.WalletNotFoundException;
import Wallet.Repository.OperationRepository;
import Wallet.Repository.WalletRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WalletService {

    private final WalletRepository walletRepository;
    private final OperationRepository operationRepository;

    @Transactional
    public Wallet createWallet(Wallet wallet) {
        wallet.setId(null);
        wallet.setBalance(wallet.getBalance() != null ? wallet.getBalance() : BigDecimal.ZERO);
        return walletRepository.save(wallet);
    }

    @Transactional
    public WalletBalanceResponse performOperation(WalletOperationRequest request) {
        Wallet wallet = walletRepository.findById(request.getWalletId())
                .orElseThrow(() -> new WalletNotFoundException("Wallet not found"));

        BigDecimal newBalance = wallet.getBalance();
        if (request.getOperationType() == OperationType.DEPOSIT) {
            newBalance = newBalance.add(request.getAmount());
        } else if (request.getOperationType() == OperationType.WITHDRAW) {
            if (wallet.getBalance().compareTo(request.getAmount()) < 0) {
                throw new NotEnoughFundsException("Not enough funds");
            }
            newBalance = newBalance.subtract(request.getAmount());
        }

        wallet.setBalance(newBalance);
        walletRepository.save(wallet);

        return WalletBalanceResponse.builder()
                .walletId(wallet.getId())
                .balance(wallet.getBalance())
                .version(wallet.getVersion())
                .build();
    }

    @Transactional(readOnly = true)
    public Wallet getWallet(UUID walletId) {
        return walletRepository.findById(walletId)
                .orElseThrow(() -> new WalletNotFoundException("Wallet not found"));
    }
}