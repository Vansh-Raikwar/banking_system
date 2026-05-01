<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.banking.model.Account" %>
<%@ page import="com.banking.model.Transaction" %>
<%@ page import="java.util.List" %>
<%
    if (session.getAttribute("loggedInAccount") == null) {
        response.sendRedirect("login.jsp");
        return;
    }
%>
<!DOCTYPE html>
<html>
<head>
    <title>My Dashboard</title>
    <style>
        body {
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
            background-color: #f4f7f6;
            margin: 0;
            padding: 20px;
        }
        .container {
            background-color: #fff;
            padding: 30px;
            border-radius: 8px;
            box-shadow: 0 4px 8px rgba(0,0,0,0.1);
            max-width: 800px;
            margin: 0 auto;
        }
        .header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            border-bottom: 1px solid #eee;
            padding-bottom: 10px;
            margin-bottom: 20px;
        }
        h2 {
            color: #333;
            margin: 0;
        }
        .logout-btn {
            background-color: #dc3545;
            color: white;
            padding: 8px 15px;
            text-decoration: none;
            border-radius: 4px;
        }
        .logout-btn:hover {
            background-color: #c82333;
        }
        .account-card {
            background-color: #f8f9fa;
            border: 1px solid #ddd;
            padding: 20px;
            border-radius: 8px;
            text-align: center;
            margin-bottom: 30px;
        }
        .balance {
            font-size: 2em;
            color: #28a745;
            margin: 10px 0;
        }
        .statement-section {
            margin-top: 20px;
        }
        .statement-table {
            width: 100%;
            border-collapse: collapse;
            margin-top: 10px;
        }
        .statement-table th, .statement-table td {
            padding: 12px;
            text-align: left;
            border-bottom: 1px solid #eee;
        }
        .statement-table th {
            background-color: #f8f9fa;
            color: #666;
        }
        .debit {
            color: #dc3545;
            font-weight: bold;
        }
        .credit {
            color: #28a745;
            font-weight: bold;
        }
        .error {
            background-color: #f2dede;
            color: #a94442;
            padding: 10px;
            border-radius: 4px;
            text-align: center;
        }
        .nav-links {
            margin-top: 20px;
            text-align: center;
        }
        .nav-links a {
            color: #007bff;
            text-decoration: none;
        }
        .nav-links a:hover {
            text-decoration: underline;
        }
    </style>
</head>
<body>

<div class="container">
    <% 
        String errorMessage = (String) request.getAttribute("errorMessage");
        Account account = (Account) request.getAttribute("account");
        List<Transaction> transactions = (List<Transaction>) request.getAttribute("transactions");
        
        if (errorMessage != null) {
    %>
        <div class="error"><%= errorMessage %></div>
    <% 
        } else if (account != null) {
    %>
        <div class="header">
            <h2>Welcome, <%= account.getOwnerName() %>!</h2>
            <a href="logout" class="logout-btn">Log Out</a>
        </div>

        <div class="account-card">
            <h3>Account Number: <%= account.getAccountNo() %></h3>
            <p>Current Balance</p>
            <div class="balance">$<%= account.getBalance() %></div>
        </div>

        <div class="statement-section">
            <h3>Recent Transactions</h3>
            <% if (transactions != null && !transactions.isEmpty()) { %>
                <table class="statement-table">
                    <thead>
                        <tr>
                            <th>Date</th>
                            <th>Description</th>
                            <th>Amount</th>
                        </tr>
                    </thead>
                    <tbody>
                        <% for (Transaction t : transactions) { 
                            boolean isDebit = t.getFromAccount().equals(account.getAccountNo());
                            String otherAccount = isDebit ? t.getToAccount() : t.getFromAccount();
                            String typeLabel = isDebit ? "Transfer to " + otherAccount : "Received from " + otherAccount;
                            String amountClass = isDebit ? "debit" : "credit";
                            String sign = isDebit ? "-" : "+";
                        %>
                            <tr>
                                <td><%= t.getTransactionDate() %></td>
                                <td><%= typeLabel %></td>
                                <td class="<%= amountClass %>"><%= sign %>$<%= t.getAmount() %></td>
                            </tr>
                        <% } %>
                    </tbody>
                </table>
            <% } else { %>
                <p>No transactions found.</p>
            <% } %>
        </div>
    <%      
        } else {
    %>
        <div class="error">Account details not available.</div>
    <%
        }
    %>

    <div class="nav-links">
        <a href="index.jsp">Go to Fund Transfer</a>
    </div>
</div>

</body>
</html>
