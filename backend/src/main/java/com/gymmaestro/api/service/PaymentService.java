package com.gymmaestro.api.service;

import com.gymmaestro.api.entity.Transaction;
import com.gymmaestro.api.model.request.PaymentRequest;
import com.gymmaestro.api.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final TransactionRepository transactionRepository;
    private final RestTemplate midtransRestTemplate;

    @Value("${midtrans.api.url}")
    private String MIDTRANS_API_URL;

    @Value("${midtrans.server.key}")
    private String MIDTRANS_SERVER_KEY;

    public Map<String, Object> createPayment(PaymentRequest request) {
        if (request.getTransactionId() == null) {
            throw new IllegalArgumentException("transactionId wajib diisi untuk melakukan pembayaran.");
        }

        Transaction trx = transactionRepository.findById(request.getTransactionId())
                .orElseThrow(() -> new RuntimeException("Transaksi dengan ID " + request.getTransactionId() + " tidak ditemukan"));

        BigDecimal paymentTotal = trx.getPaymentTotal();
        if (paymentTotal == null || paymentTotal.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Total pembayaran tidak boleh kosong atau nol.");
        }

        String orderId = "GYM-" + UUID.randomUUID().toString().substring(0, 8);

        Map<String, Object> payload = new HashMap<>();
        payload.put("payment_type", request.getPaymentType());

        // ✅ Convert gross_amount to integer
        Map<String, Object> transactionDetails = Map.of(
                "order_id", orderId,
                "gross_amount", paymentTotal.setScale(0, RoundingMode.HALF_UP).intValueExact()
        );
        payload.put("transaction_details", transactionDetails);

        switch (request.getPaymentType()) {
            case "bank_transfer":
                payload.put("bank_transfer", Map.of("bank", "bca"));
                break;
            case "gopay":
                payload.put("gopay", Map.of("enable_callback", false));
                break;
            case "qris":
                payload.put("qris", new HashMap<>());
                break;
            case "echannel":
                payload.put("echannel", Map.of("bill_info1", "Payment", "bill_info2", "Gym Membership"));
                break;
            case "credit_card":
                payload.put("credit_card", Map.of("secure", true));
                break;
            default:
                throw new IllegalArgumentException("Metode pembayaran tidak dikenali: " + request.getPaymentType());
        }

        // Basic Auth
        String plainCreds = MIDTRANS_SERVER_KEY + ":";
        String base64Creds = Base64.getEncoder().encodeToString(plainCreds.getBytes());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Basic " + base64Creds);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(payload, headers);

        try {
            ResponseEntity<Map<String, Object>> response = midtransRestTemplate.exchange(
                    MIDTRANS_API_URL,
                    HttpMethod.POST,
                    entity,
                    new ParameterizedTypeReference<Map<String, Object>>() {}
            );

            Map<String, Object> body = response.getBody();

            if (body == null || !body.containsKey("transaction_id")) {
                System.err.println("Midtrans response invalid: " + body);
                throw new RuntimeException("Gagal membuat transaksi Midtrans. Response tidak valid.");
            }

            trx.setIdOnlinePayment((String) body.get("order_id"));
            trx.setPaymentMethod((String) body.get("payment_type"));
            trx.setPaymentStatus((String) body.get("transaction_status"));
            trx.setUpdatedAt(new Date());
            transactionRepository.save(trx);

            return body;

        } catch (HttpServerErrorException e) {
            System.err.println("Gagal menghubungi Midtrans. Payload: " + payload);
            System.err.println("Status Code: " + e.getStatusCode());
            System.err.println("Response Body: " + e.getResponseBodyAsString());
            throw new RuntimeException("Gagal melakukan permintaan ke Midtrans: " + e.getMessage(), e);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Terjadi kesalahan lain saat memanggil Midtrans", e);
        }
    }

}

