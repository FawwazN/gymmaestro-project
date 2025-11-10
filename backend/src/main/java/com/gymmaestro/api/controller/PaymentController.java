package com.gymmaestro.api.controller;

import com.gymmaestro.api.entity.Transaction;
import com.gymmaestro.api.model.request.PaymentRequest;
import com.gymmaestro.api.repository.TransactionRepository;
import com.gymmaestro.api.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/payment")
@RequiredArgsConstructor
@Tag(name = "Payment", description = "API untuk membuat pembayaran dan menangani callback/notification dari Midtrans")
public class PaymentController {

    private final PaymentService paymentService;
    private final TransactionRepository transactionRepository;

    @PostMapping
    @Operation(
            summary = "Buat Pembayaran",
            description = "Membuat transaksi pembayaran baru dan mengirim data ke Midtrans. Mendukung beberapa metode pembayaran seperti bank transfer, QRIS, GoPay, dll."
    )
    public ResponseEntity<?> createPayment(@ModelAttribute PaymentRequest paymentRequest) {
        try {
            Map<String, Object> response = paymentService.createPayment(paymentRequest);

            Transaction trx = transactionRepository.findById(paymentRequest.getTransactionId())
                    .orElseThrow(() -> new RuntimeException("Transaction not found"));

            trx.setCreatedAt(new Date());
            transactionRepository.save(trx);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

   @PostMapping("/callback")
    @Operation(
            summary = "Callback Midtrans",
            description = "Endpoint yang dipanggil oleh Midtrans untuk update status transaksi."
    )
    public ResponseEntity<?> midtransCallback(@RequestBody Map<String, Object> payload) {
        try {
            String orderId = (String) payload.get("order_id");
            String transactionStatus = (String) payload.get("transaction_status");

            System.out.println("Callback diterima: orderId = " + orderId + ", transactionStatus = " + transactionStatus);

            if (orderId == null || transactionStatus == null) {
                return ResponseEntity.badRequest().body("Missing order_id or transaction_status");
            }

            Transaction trx = transactionRepository
                    .findByIdOnlinePayment(orderId)
                    .orElseThrow(() -> new RuntimeException("Transaction not found for orderId: " + orderId));

            trx.setPaymentStatus(transactionStatus);
            trx.setUpdatedAt(new Date());
            transactionRepository.save(trx);

            System.out.println("Transaction updated successfully: " + trx.getId());

            return ResponseEntity.ok("OK");
        } catch (Exception e) {
            System.err.println("Error processing Midtrans callback: " + e.getMessage());
            return ResponseEntity.status(500).body("Internal Server Error");
        }
    }
}
