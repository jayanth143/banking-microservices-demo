package com.bank.payment.routes;

import org.apache.camel.builder.RouteBuilder;
import org.springframework.stereotype.Component;

@Component
public class PaymentRoutes extends RouteBuilder {

    @Override
    public void configure() {

        // Route 1: Audit all initiated payments to PAYMENT_AUDIT_LOG
        from("direct:auditPayment")
            .to("sql:INSERT INTO PAYMENT_AUDIT_LOG " +
                "(PAYMENT_ID, CUSTOMER_ID, AMOUNT, STATUS, AUDIT_TIME) " +
                "VALUES (:#paymentId, :#customerId, :#amount, :#status, CURRENT_TIMESTAMP)")
            .log("Payment ${header.paymentId} audited");

        // Route 2: Fetch pending payments for batch processing
        from("timer:pendingPaymentCheck?period=60000")
            .to("sql:SELECT PAYMENT_ID, CUSTOMER_ID, AMOUNT, BENEFICIARY_ACCOUNT, " +
                "BENEFICIARY_IFSC FROM PAYMENTS WHERE STATUS = 'PENDING' " +
                "AND INITIATED_AT < DATEADD('MINUTE', -5, CURRENT_TIMESTAMP)")
            .split(body())
            .to("direct:processPayment");

        // Route 3: Update payment status after processing
        from("direct:updatePaymentStatus")
            .to("sql:UPDATE PAYMENTS SET STATUS = :#status, COMPLETED_AT = CURRENT_TIMESTAMP " +
                "WHERE PAYMENT_ID = :#paymentId")
            .log("Payment ${header.paymentId} status updated to ${header.status}");

        // Route 4: High-value payment alert (flag payments >= 50000 for PAN verification)
        from("direct:highValueCheck")
            .choice()
                .when(simple("${header.amount} >= 50000"))
                    .log("High value payment ${header.paymentId} (${header.amount}) - PAN verification required")
                .otherwise()
                    .log("Standard payment ${header.paymentId} - no PAN required");

        // Route 5: Daily reconciliation of completed payments
        from("timer:dailyReconciliation?period=86400000")
            .to("sql:SELECT PAYMENT_ID, SENDER_ACCOUNT, AMOUNT, STATUS " +
                "FROM PAYMENTS " +
                "WHERE STATUS = 'COMPLETED' " +
                "AND DATE(COMPLETED_AT) = CURRENT_DATE")
            .log("Daily reconciliation fetched ${header.CamelSqlRowCount} completed payments");
    }
}
