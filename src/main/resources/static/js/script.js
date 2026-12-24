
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


async function checkLoanEligibility() {
    const accountNumber =
        document.getElementById("loanAccountNumber").value.trim();

    const resultDiv = document.getElementById("loanResult");

    if (!accountNumber || Number(accountNumber) <= 0) {
        resultDiv.textContent = "Please enter a valid account number.";
        return;
    }

    resultDiv.className = "loan-result";
    resultDiv.textContent = "Checking loan eligibility...";

    try {
        const response = await fetch(
            `${API}/api/transactions/loan-eligibility/${accountNumber}`
        );

        if (!response.ok) {
            const errorData = await response.json();
            throw new Error(
                errorData.message || "Unable to check loan eligibility."
            );
        }

        const result = await response.json();
        resultDiv.replaceChildren();

        // Score section
        const scorePanel = document.createElement("div");
        scorePanel.className = "loan-score-panel";

        const scoreLabel = document.createElement("span");
        scoreLabel.textContent = "INDICATIVE ASSESSMENT SCORE";

        const scoreValue = document.createElement("h2");
        scoreValue.textContent = `${result.assessmentScore}`;

        const scoreOutOf = document.createElement("span");
        scoreOutOf.textContent = "/ 100";

        scorePanel.append(scoreLabel, scoreValue, scoreOutOf);

        // Eligibility status
        const status = document.createElement("div");
        status.className = "loan-status " +
            (result.status.includes("Eligible to apply")
                ? "is-eligible" : "is-review");

        status.textContent = result.status;

        // Account holder
        const holder = document.createElement("p");
        holder.className = "loan-holder";
        holder.textContent = `Account Holder: ${result.accountHolder}`;

        // Financial details
        const metrics = document.createElement("div");
        metrics.className = "loan-metrics";

        const items = [
            ["Transactions", result.totalTransactions],
            ["Total Deposits", `₹${Number(result.totalDeposits).toFixed(2)}`],
            ["Total Withdrawals", `₹${Number(result.totalWithdrawals).toFixed(2)}`],
            ["Current Balance", `₹${Number(result.currentBalance).toFixed(2)}`]
        ];

        items.forEach(([label, value]) => {
            const item = document.createElement("div");
            item.className = "loan-metric";

            const heading = document.createElement("span");
            heading.textContent = label;

            const amount = document.createElement("strong");
            amount.textContent = value;

            item.append(heading, amount);
            metrics.appendChild(item);
        });

        // Disclaimer
        const note = document.createElement("p");
        note.className = "loan-note";
        note.textContent = result.note;

        resultDiv.append(
            scorePanel,
            status,
            holder,
            metrics,
            note
        );

    } catch (error) {
        resultDiv.textContent = error.message;
    }
}
