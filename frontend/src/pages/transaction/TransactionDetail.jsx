import React from "react";

const TransactionDetail = ({ transaction }) => {
    return (
        <div className="text-white space-y-2">
            <h3 className="text-xl font-bold">Transaction Detail</h3>
            <p><strong>ID:</strong> {transaction.id}</p>
            <p><strong>Date:</strong> {new Date(transaction.createdAt).toLocaleString()}</p>
            <p><strong>Member ID:</strong> {transaction.id_member || "N/A"}</p>
            <p><strong>Reservation ID:</strong> {transaction.id_reservation || "N/A"}</p>
            <p><strong>Promo ID:</strong> {transaction.id_promo || "N/A"}</p>
            <p><strong>Cashier ID:</strong> {transaction.id_cashier || "N/A"}</p>
            <p><strong>Payment Method:</strong> {transaction.payment_method}</p>
            <p><strong>Overall Total:</strong> Rp {transaction.overall_total.toLocaleString()}</p>
            <p><strong>Payment Total:</strong> Rp {transaction.payment_total.toLocaleString()}</p>
            <p><strong>Payment Status:</strong> {transaction.paymentStatus || "N/A"}</p>

            {transaction.transactionDetail?.length > 0 && (
                <div className="mt-4">
                    <h4 className="font-semibold">Sessions</h4>
                    <ul className="list-disc list-inside">
                        {transaction.transactionDetail.map((detail) => (
                            <li key={detail.id}>
                                Session ID: {detail.id_session} – Subtotal: Rp {detail.sub_total.toLocaleString()}
                            </li>
                        ))}
                    </ul>
                </div>
            )}
        </div>
    );
};

export default TransactionDetail;
