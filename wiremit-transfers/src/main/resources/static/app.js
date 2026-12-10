
// 1. Check API health when the page loads
async function checkHealth() {
    const healthStatus = document.getElementById("healthStatus");

    try {
        const response = await fetch("/health");
        const data = await response.json();

        if (!response.ok) {
            throw new Error("API or database is unavailable");
        }

        healthStatus.textContent = "API Status: " + data.status;
        healthStatus.className = "success";

    } catch (error) {
        healthStatus.textContent = "API Status: Unavailable";
        healthStatus.className = "error";
    }
}


// 2. Create a transfer
document.getElementById("createTransferForm")
    .addEventListener("submit", async function(event) {

        event.preventDefault();

        const requestData = {
            customerId: Number(document.getElementById("customerId").value),
            recipientId: Number(document.getElementById("recipientId").value),
            amount: Number(document.getElementById("amount").value)
        };

        try {
            const response = await fetch("/transfers", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify(requestData)
            });

            const data = await response.json();

            displayResult("createTransferResult", data, response.ok);

        } catch (error) {
            displayResult("createTransferResult",
                { message: "Could not connect to the API" }, false);
        }
    });


// 3. Retrieve a transfer by ID
document.getElementById("getTransferForm")
    .addEventListener("submit", async function(event) {

        event.preventDefault();

        const transferId = document.getElementById("transferId").value;

        try {
            const response = await fetch("/transfers/" + transferId);
            const data = await response.json();

            displayTransferDetails("getTransferResult", data, response.ok);

        } catch (error) {
            displayResult("getTransferResult",
                { message: "Could not connect to the API" }, false);
        }
    });


// 4. Cancel a transfer
document.getElementById("cancelTransferForm")
    .addEventListener("submit", async function(event) {

        event.preventDefault();

        const transferId = document.getElementById("cancelTransferId").value;

        try {
            const response = await fetch("/transfers/" + transferId + "/cancel", {
                method: "PATCH"
            });

            const data = await response.json();

            displayTransferDetails("cancelTransferResult", data, response.ok);

        } catch (error) {
            displayResult("cancelTransferResult",
                { message: "Could not connect to the API" }, false);
        }
    });


// 5. Retrieve customer transfers with optional status filter
document.getElementById("customerTransfersForm")
    .addEventListener("submit", async function(event) {

        event.preventDefault();

        const customerId = document.getElementById("historyCustomerId").value;
        const status = document.getElementById("statusFilter").value;

        let url = "/customers/" + customerId + "/transfers";

        if (status) {
            url += "?status=" + encodeURIComponent(status);
        }

        try {
            const response = await fetch(url);
            const data = await response.json();

            if (!response.ok) {
                displayResult("customerTransfersResult", data, false);
                return;
            }

            displayTransfers(data);

        } catch (error) {
            displayResult("customerTransfersResult",
                { message: "Could not connect to the API" }, false);
        }
    });


// 6. Display a single API response
function displayResult(elementId, data, success) {
    const element = document.getElementById(elementId);

    element.className = success
        ? "result"
        : "result error-message";

    element.textContent = JSON.stringify(data, null, 2);
}


// 7. Display transfer details in a readable format
function displayTransferDetails(elementId, transfer, success) {
    const element = document.getElementById(elementId);

    element.className = success
        ? "result"
        : "result error-message";

    if (!success) {
        displayResult(elementId, transfer, false);
        return;
    }

    element.innerHTML = `
        <h3>Transfer Details</h3>
        <p><strong>Transfer ID:</strong> ${transfer.id}</p>
        <p><strong>Customer ID:</strong> ${transfer.customerId}</p>
        <p><strong>Recipient ID:</strong> ${transfer.recipientId}</p>
        <p><strong>Amount:</strong> $${transfer.amount}</p>
        <p><strong>Fee:</strong> $${transfer.fee}</p>
        <p><strong>Total:</strong> $${transfer.amountTotal}</p>
        <p><strong>Status:</strong> ${transfer.status}</p>
        <p><strong>Confirmation Code:</strong>
            ${transfer.confirmationCode || "Not available yet"}
        </p>
        <p><strong>Created At:</strong> ${transfer.createdAt}</p>
    `;
}


// 8. Display customer transfer history
function displayTransfers(transfers) {
    const element = document.getElementById("customerTransfersResult");

    element.className = "result";
    element.innerHTML = "";

    if (transfers.length === 0) {
        element.textContent = "No transfers found.";
        return;
    }

    transfers.forEach(transfer => {
        const item = document.createElement("div");

        item.className = "transfer-item";

        // Display the important transfer information
        item.innerHTML = `
            <h3>Transfer #${transfer.id}</h3>
            <p><strong>Amount:</strong> $${transfer.amount}</p>
            <p><strong>Fee:</strong> $${transfer.fee}</p>
            <p><strong>Total:</strong> $${transfer.amountTotal}</p>
            <p><strong>Status:</strong> ${transfer.status}</p>
            <p><strong>Confirmation Code:</strong>
                ${transfer.confirmationCode || "Not available yet"}
            </p>
            <p><strong>Created At:</strong> ${transfer.createdAt}</p>
        `;

        element.appendChild(item);
    });
}


// Check API health when the page opens
checkHealth();
