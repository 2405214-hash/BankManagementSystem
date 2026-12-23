
const API = "http://localhost:8086";

async function createAccount() {
    const name = document.getElementById("holderName").value.trim();
    const message = document.getElementById("message");

    if (!name) {
        message.textContent = "Please enter account holder name.";
        return;
    }

    try {
        const response = await fetch(
            `${API}/api/accounts?name=${encodeURIComponent(name)}`,
            { method: "POST" }
        );

        if (!response.ok) {
            throw new Error("Account creation failed.");
        }

        const account = await response.json();

        message.textContent =
            `Account created successfully! Account Number: ${account.accountNumber}`;

        document.getElementById("holderName").value = "";
        document.getElementById("accountNumber").value = account.accountNumber;

        displayAccount(account);

    } catch (error) {
        message.textContent = error.message;
    }
}

function displayAccount(account) {
    document.getElementById("accountHolder").textContent =
        account.accountHolder;

    document.getElementById("balance").textContent =
        `₹${Number(account.balance).toFixed(2)}`;

    document.getElementById("displayAccount").textContent =
        account.accountNumber;
}

async function checkBalance() {
    const accountNumber =
        document.getElementById("accountNumber").value;

    const message = document.getElementById("message");

    if (!accountNumber || Number(accountNumber) <= 0) {
        message.textContent = "Please enter a valid account number.";
        return;
    }

    try {
        const response = await fetch(
            `${API}/api/accounts/${accountNumber}`
        );

        if (!response.ok) {
            const errorData = await response.json();
            throw new Error(errorData.message || "Unable to fetch account details.");
        }

        const account = await response.json();

        displayAccount(account);
        message.textContent = "Account details fetched successfully!";

    } catch (error) {
        message.textContent = error.message;
    }
}

async function depositMoney() {
    const accountNumber = document.getElementById("accountNumber").value;
    const amount = document.getElementById("depositAmount").value;
    const message = document.getElementById("message");

    if (!accountNumber || !amount || Number(amount) <= 0) {
        message.textContent = "Enter valid account number and amount.";
        return;
    }

    try {
        const response = await fetch(
            `${API}/api/transactions/deposit?accountNumber=${accountNumber}&amount=${amount}`,
            { method: "POST" }
        );

        const result = await response.text();
        message.textContent = result;

        if (response.ok && result.includes("successfully")) {
            document.getElementById("depositAmount").value = "";
            await checkBalance();
        }

    } catch (error) {
        message.textContent = error.message;
    }
}

async function withdrawMoney() {
    const accountNumber = document.getElementById("accountNumber").value;
    const amount = document.getElementById("withdrawAmount").value;
    const message = document.getElementById("message");

    if (!accountNumber || !amount || Number(amount) <= 0) {
        message.textContent = "Enter valid account number and amount.";
        return;
    }

    try {
        const response = await fetch(
            `${API}/api/transactions/withdraw?accountNumber=${accountNumber}&amount=${amount}`,
            { method: "POST" }
        );

        const result = await response.text();
        message.textContent = result;

        if (response.ok && result.includes("successfully")) {
            document.getElementById("withdrawAmount").value = "";
            await checkBalance();
        }

    } catch (error) {
        message.textContent = error.message;
    }
}


async function loadHistory() {

    const accountNumber =
        document.getElementById("accountNumber").value;

    const transactionList =
        document.getElementById("transactionList");

    const message =
        document.getElementById("message");

    if (!accountNumber || Number(accountNumber) <= 0) {
        message.textContent = "Please enter a valid account number.";
        return;
    }

    try {
        const response = await fetch(
            `${API}/api/transactions/${accountNumber}`
        );

        if (!response.ok) {
            const errorData = await response.json();
            throw new Error(errorData.message || "Unable to fetch account details.");
        }

        const transactions = await response.json();

        transactionList.innerHTML = "";

        if (transactions.length === 0) {
            transactionList.innerHTML =
                '<tr><td colspan="4">No transactions found.</td></tr>';

            message.textContent = "No transaction history available.";
            return;
        }

        transactions.forEach(transaction => {

            const row = document.createElement("tr");

            row.innerHTML = `
                <td>${transaction.transactionId}</td>
                <td>${transaction.type}</td>
                <td>₹${Number(transaction.amount).toFixed(2)}</td>
                <td>${transaction.date}</td>
            `;

            transactionList.appendChild(row);
        });

        message.textContent = "Transaction history loaded successfully!";

    } catch (error) {
        message.textContent = error.message;
    }
}
