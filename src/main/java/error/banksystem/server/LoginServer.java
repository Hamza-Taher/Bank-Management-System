package error.banksystem.server;

import com.sun.net.httpserver.HttpServer;
import error.banksystem.server.handlers.LoginHandler;

import java.net.InetSocketAddress;

public class LoginServer {

    public static void start() throws Exception {

        HttpServer server =
                HttpServer.create(
                        new InetSocketAddress(8080),
                        0
                );

        server.createContext(
                "/login",
                new LoginHandler()
        );

        server.start();

        System.out.println(
                "Server Running At http://localhost:8080"
        );
    }
}