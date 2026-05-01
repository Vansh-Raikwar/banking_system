package com.banking.servlet;

import com.banking.exceptions.AccountNotFoundException;
import com.banking.exceptions.InsufficientFundsException;
import com.banking.service.BankingService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import com.banking.model.Account;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;

public class TransferServlet extends HttpServlet {

    private BankingService bankingService;

    @Override
    public void init() throws ServletException {
        super.init();
        bankingService = new BankingService();
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("loggedInAccount") == null) {
            resp.sendRedirect("login");
            return;
        }

        Account loggedInAccount = (Account) session.getAttribute("loggedInAccount");
        String fromAccount = loggedInAccount.getAccountNo();
        String toAccount = req.getParameter("toAccount");
        String amountStr = req.getParameter("amount");

        try {
            BigDecimal amount = new BigDecimal(amountStr);
            bankingService.transferFunds(fromAccount, toAccount, amount);
            
            // Fetch updated accounts to show new balances immediately
            Account updatedFrom = bankingService.getAccount(fromAccount);
            Account updatedTo = bankingService.getAccount(toAccount);

            // Success
            req.setAttribute("message", "Successfully transferred $" + amount + " to " + toAccount + ".<br>Your new balance: $" + updatedFrom.getBalance() + "<br>" + updatedTo.getOwnerName() + " (" + toAccount + ") new balance: $" + updatedTo.getBalance());
            req.setAttribute("messageType", "success");
        } catch (NumberFormatException e) {
            req.setAttribute("message", "Invalid amount format.");
            req.setAttribute("messageType", "error");
        } catch (IllegalArgumentException | InsufficientFundsException | AccountNotFoundException e) {
            req.setAttribute("message", e.getMessage());
            req.setAttribute("messageType", "error");
        } catch (SQLException | ClassNotFoundException e) {
            req.setAttribute("message", "Database error occurred: " + e.getMessage());
            req.setAttribute("messageType", "error");
        }

        req.getRequestDispatcher("/index.jsp").forward(req, resp);
    }
}
