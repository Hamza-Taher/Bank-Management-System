package error.banksystem.server;

import com.sun.net.httpserver.HttpServer;
import error.banksystem.server.auth.SessionManager;
import error.banksystem.server.handlers.AccountHandler;
import error.banksystem.server.handlers.AuthHandler;
import error.banksystem.server.handlers.LoanHandler;
import error.banksystem.server.handlers.LoginHandler;
import error.banksystem.server.handlers.RequestHandler;
import error.banksystem.server.handlers.StaticFileHandler;
import error.banksystem.server.handlers.TransactionHandler;
import error.banksystem.server.handlers.UserHandler;
import error.banksystem.server.handlers.WalletHandler;

import java.net.InetSocketAddress;
import java.util.concurrent.Executors;

public class LoginServer {

    public static void start() throws Exception {
        SessionManager sessionManager = new SessionManager();

        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        registerRoutes(server, sessionManager);
        server.setExecutor(Executors.newFixedThreadPool(8));
        server.start();

        System.out.println("Server Running At http://localhost:8080");
    }

    public static void registerRoutes(HttpServer server, SessionManager sessionManager) {
        AuthHandler authHandler = new AuthHandler(sessionManager);

        server.createContext("/login", new LoginHandler(sessionManager));
        server.createContext("/logout", authHandler);
        server.createContext("/api/me", authHandler);
        server.createContext("/api/accounts", new AccountHandler(sessionManager));
        server.createContext("/api/wallets", new WalletHandler(sessionManager));
        server.createContext("/api/loans", new LoanHandler(sessionManager));
        server.createContext("/api/requests", new RequestHandler(sessionManager));
        server.createContext("/api/transactions", new TransactionHandler(sessionManager));
        server.createContext("/api/users", new UserHandler(sessionManager));
        server.createContext("/", new StaticFileHandler());
    }
}
