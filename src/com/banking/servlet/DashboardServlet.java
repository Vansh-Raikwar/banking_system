package com.banking.servlet;

import com.banking.model.Account;
import com.banking.model.Transaction;
import com.banking.service.BankingService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

public class DashboardServlet extends HttpServlet {

    private BankingService bankingService;

    @Override
    public void init() throws ServletException {
        super.init();
        bankingService = new BankingService();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("loggedInAccount") == null) {
            resp.sendRedirect("login");
            return;
        }

        Account loggedInAccount = (Account) session.getAttribute("loggedInAccount");

        try {
            // Fetch fresh account details from DB to ensure balance is up to date
            Account account = bankingService.getAccount(loggedInAccount.getAccountNo());
            req.setAttribute("account", account);

            // Fetch transaction history
            List<Transaction> transactions = bankingService.getTransactionsForAccount(loggedInAccount.getAccountNo());
            req.setAttribute("transactions", transactions);
        } catch (SQLException | ClassNotFoundException e) {
            req.setAttribute("errorMessage", "Unable to retrieve account details: " + e.getMessage());
        }

        req.getRequestDispatcher("/dashboard.jsp").forward(req, resp);
    }
}
