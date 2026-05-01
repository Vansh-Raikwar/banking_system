package com.banking.servlet;

import com.banking.model.Account;
import com.banking.service.BankingService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

public class LoginServlet extends HttpServlet {
    private BankingService bankingService;

    @Override
    public void init() throws ServletException {
        super.init();
        bankingService = new BankingService();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.getRequestDispatcher("/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String accountNo = req.getParameter("accountNo");
        String password = req.getParameter("password");

        try {
            Account account = bankingService.authenticate(accountNo, password);
            if (account != null) {
                HttpSession session = req.getSession();
                session.setAttribute("loggedInAccount", account);
                resp.sendRedirect("dashboard");
            } else {
                req.setAttribute("errorMessage", "Invalid Account Number or Password.");
                req.getRequestDispatcher("/login.jsp").forward(req, resp);
            }
        } catch (Exception e) {
            req.setAttribute("errorMessage", "System error: " + e.getMessage());
            req.getRequestDispatcher("/login.jsp").forward(req, resp);
        }
    }
}
