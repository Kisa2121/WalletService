package Wallet.Controllers;

import Wallet.Entity.Wallet;
import Wallet.DTO.WalletBalanceResponse;
import Wallet.DTO.WalletOperationRequest;
import Wallet.Service.WalletService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/wallets")
@RequiredArgsConstructor
public class WalletController {

    private final WalletService walletService;

    @PostMapping("/create")
    public ResponseEntity<Wallet> createWallet(@RequestBody Wallet wallet) {
        Wallet savedWallet = walletService.createWallet(wallet);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedWallet);
    }

    @PostMapping
    public WalletBalanceResponse operate(@Valid @RequestBody WalletOperationRequest request) {
        return walletService.performOperation(request);
    }

    @GetMapping("/{walletId}")
    public WalletBalanceResponse getBalance(@PathVariable("walletId") UUID walletId) {
        Wallet wallet = walletService.getWallet(walletId);
        if (wallet == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Wallet not found");
        }
        return WalletBalanceResponse.builder()
                .walletId(wallet.getId())
                .balance(wallet.getBalance())
                .version(wallet.getVersion())
                .build();
    }
}