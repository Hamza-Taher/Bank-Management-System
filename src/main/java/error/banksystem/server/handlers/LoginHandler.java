package error.banksystem.server.handlers;

import com.google.gson.Gson;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import error.banksystem.database.DBConnection;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class LoginHandler implements HttpHandler {

    private final Gson gson = new Gson();

    static class LoginRequest {

        String username;
        String password;
    }

    @Override
    public void handle(HttpExchange exchange)
            throws IOException {

        if (exchange.getRequestMethod()
                .equalsIgnoreCase("GET")) {

            InputStream inputStream =
                    getClass()
                            .getClassLoader()
                            .getResourceAsStream(
                                    "frontend/login.html"
                            );

            if (inputStream == null) {

                exchange.sendResponseHeaders(
                        404,
                        -1
                );

                return;
            }

            byte[] bytes =
                    inputStream.readAllBytes();

            exchange.getResponseHeaders().add(
                    "Content-Type",
                    "text/html"
            );

            exchange.sendResponseHeaders(
                    200,
                    bytes.length
            );

            exchange.getResponseBody()
                    .write(bytes);

            exchange.close();

            return;
        }

        if (!exchange.getRequestMethod()
                .equalsIgnoreCase("POST")) {

            exchange.sendResponseHeaders(
                    405,
                    -1
            );

            return;
        }

        String response;

        try {

            InputStreamReader reader =
                    new InputStreamReader(
                            exchange.getRequestBody(),
                            StandardCharsets.UTF_8
                    );

            LoginRequest request =
                    gson.fromJson(
                            reader,
                            LoginRequest.class
                    );

            String sql =
                    "SELECT * FROM users WHERE username=?";

            try (
                    Connection con =
                            DBConnection.getConnection();

                    PreparedStatement ps =
                            con.prepareStatement(sql)
            ) {

                ps.setString(
                        1,
                        request.username
                );

                ResultSet rs =
                        ps.executeQuery();

                if (!rs.next()) {

                    response =
                            """
                            {
                              "success": false,
                              "message": "User Not Found"
                            }
                            """;

                } else if (!rs.getString("password")
                        .equals(request.password)) {

                    response =
                            """
                            {
                              "success": false,
                              "message": "Wrong Password"
                            }
                            """;

                } else {

                    response =
                            gson.toJson(
                                    new LoginResponse(
                                            true,
                                            rs.getLong("id"),
                                            rs.getString("username"),
                                            rs.getString("role")
                                    )
                            );
                }
            }

        } catch (Exception e) {

            e.printStackTrace();

            response =
                    """
                    {
                      "success": false,
                      "message": "Server Error"
                    }
                    """;
        }

        byte[] bytes =
                response.getBytes(
                        StandardCharsets.UTF_8
                );

        exchange.getResponseHeaders().add(
                "Content-Type",
                "application/json"
        );

        exchange.getResponseHeaders().add(
                "Access-Control-Allow-Origin",
                "*"
        );

        exchange.sendResponseHeaders(
                200,
                bytes.length
        );

        exchange.getResponseBody()
                .write(bytes);

        exchange.close();
    }

    static class LoginResponse {

        boolean success;
        long userId;
        String username;
        String role;

        public LoginResponse(
                boolean success,
                long userId,
                String username,
                String role) {

            this.success = success;
            this.userId = userId;
            this.username = username;
            this.role = role;
        }
    }
}