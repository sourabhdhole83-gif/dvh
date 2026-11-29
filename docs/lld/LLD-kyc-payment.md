# LLD: KYC and Payment modules

Status: Planned for Phase 5. Payment provider is not chosen yet.

## KYC

| Class | Responsibility |
| --- | --- |
| `KycDocument` | Table `kyc_documents`: user, doc type, object key, status, reviewer, reason |
| `KycStatus` | PENDING, APPROVED, REJECTED |
| `KycService` | Upload, view own status, admin review |

Flow:
1. Customer uploads an ID document; the file goes to private storage, only the object key is saved.
2. Admin lists PENDING documents, opens a short-lived signed URL, then approves or rejects with a reason.
3. Booking requires an APPROVED KYC.

Rules: files are never public; accepted types and size are limited; ID images are never written to logs; only the owner and admins can read a document.

## Payment

| Class | Responsibility |
| --- | --- |
| `Payment` | Table `payments`: booking, amount, provider reference (unique), status |
| `PaymentService` | Create payment attempt, handle gateway result |
| `PaymentGateway` | Interface with one implementation per provider |
| `PaymentWebhookController` | Receives the gateway callback |

Flow:
1. Customer starts payment for a PENDING booking; the server uses the booking's stored amount, never one sent by the client.
2. The gateway reports success through a webhook.
3. The server verifies the signature, finds the payment by provider reference, and moves the booking to CONFIRMED in one transaction.

```java
@Transactional                                       // status changes commit together
public void handleWebhook(WebhookEvent event) {
    if (!gateway.verifySignature(event)) {           // reject fake callbacks
        throw new UnauthorizedException("Bad signature"); // 401
    }
    Payment payment = paymentRepository              // find our record for this event
            .findByProviderRef(event.providerRef())  // provider reference is unique
            .orElseThrow(() -> new ResourceNotFoundException("Payment not found")); // 404
    if (payment.getStatus() == PaymentStatus.SUCCESS) {   // same event delivered twice
        return;                                      // idempotent: do nothing
    }
    payment.setStatus(PaymentStatus.SUCCESS);        // mark payment paid
    bookingService.confirm(payment.getBooking().getId()); // PENDING -> CONFIRMED
}
```

Open decisions: gateway choice, refund policy, vendor payouts (later).

## Tests to write

- Duplicate webhook does not create a second state change.
- Invalid signature is rejected.
- Payment after the booking expired does not confirm it (refund path to decide).
